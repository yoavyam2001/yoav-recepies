package com.yoav.recipeapp.api;

import android.os.Handler;
import android.os.Looper;

import com.yoav.recipeapp.model.Ingredient;
import com.yoav.recipeapp.model.Recipe;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MealDbApi {

    private static final String BASE_URL = "https://www.themealdb.com/api/json/v1/1/search.php?s=";
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface MealDbCallback {
        void onSuccess(List<Recipe> recipes);
        void onError(String errorMessage);
    }

    public static void searchRecipes(final String query, final MealDbCallback callback) {
        executor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    String encodedQuery = URLEncoder.encode(query.trim(), "UTF-8");
                    URL url = new URL(BASE_URL + encodedQuery);
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("GET");
                    conn.setConnectTimeout(8000);
                    conn.setReadTimeout(8000);

                    int responseCode = conn.getResponseCode();
                    if (responseCode != HttpURLConnection.HTTP_OK) {
                        postError(callback, "Server returned response code " + responseCode);
                        return;
                    }

                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line);
                    }
                    reader.close();

                    JSONObject jsonResponse = new JSONObject(sb.toString());
                    if (jsonResponse.isNull("meals")) {
                        postSuccess(callback, new ArrayList<Recipe>());
                        return;
                    }

                    JSONArray mealsArray = jsonResponse.getJSONArray("meals");
                    List<Recipe> recipeList = new ArrayList<>();

                    for (int i = 0; i < mealsArray.length(); i++) {
                        JSONObject mealObj = mealsArray.getJSONObject(i);
                        String name = mealObj.optString("strMeal", "Unknown Recipe");
                        String instructions = mealObj.optString("strInstructions", "");
                        int defaultServings = 4;

                        Recipe recipe = new Recipe();
                        recipe.setName(name);
                        recipe.setInstructions(instructions);
                        recipe.setBaseServings(defaultServings);

                        List<Ingredient> ingredients = new ArrayList<>();
                        for (int k = 1; k <= 20; k++) {
                            String ingName = mealObj.optString("strIngredient" + k, "").trim();
                            String ingMeasure = mealObj.optString("strMeasure" + k, "").trim();

                            if (!ingName.isEmpty() && !ingName.equalsIgnoreCase("null")) {
                                ParsedMeasure measure = parseMeasure(ingMeasure);
                                Ingredient ingredient = new Ingredient(ingName, measure.quantity, measure.unit);
                                ingredients.add(ingredient);
                            }
                        }
                        recipe.setIngredients(ingredients);
                        recipeList.add(recipe);
                    }

                    postSuccess(callback, recipeList);

                } catch (Exception e) {
                    postError(callback, "Error fetching recipes: " + e.getMessage());
                }
            }
        });
    }

    private static void postSuccess(final MealDbCallback callback, final List<Recipe> recipes) {
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                callback.onSuccess(recipes);
            }
        });
    }

    private static void postError(final MealDbCallback callback, final String message) {
        mainHandler.post(new Runnable() {
            @Override
            public void run() {
                callback.onError(message);
            }
        });
    }

    private static class ParsedMeasure {
        double quantity;
        String unit;

        ParsedMeasure(double quantity, String unit) {
            this.quantity = quantity;
            this.unit = unit;
        }
    }

    private static ParsedMeasure parseMeasure(String rawMeasure) {
        if (rawMeasure == null || rawMeasure.trim().isEmpty() || rawMeasure.equalsIgnoreCase("null")) {
            return new ParsedMeasure(1.0, "");
        }

        String str = rawMeasure.trim();
        // Check for fractions like "1/2", "3/4"
        Pattern fractionPattern = Pattern.compile("^(\\d+)\\s*/\\s*(\\d+)(.*)$");
        Matcher fMatcher = fractionPattern.matcher(str);
        if (fMatcher.find()) {
            double num = Double.parseDouble(fMatcher.group(1));
            double den = Double.parseDouble(fMatcher.group(2));
            double qty = den != 0 ? num / den : 1.0;
            String unit = fMatcher.group(3).trim();
            return new ParsedMeasure(qty, unit);
        }

        // Check for mixed numbers like "1 1/2"
        Pattern mixedPattern = Pattern.compile("^(\\d+)\\s+(\\d+)\\s*/\\s*(\\d+)(.*)$");
        Matcher mMatcher = mixedPattern.matcher(str);
        if (mMatcher.find()) {
            double whole = Double.parseDouble(mMatcher.group(1));
            double num = Double.parseDouble(mMatcher.group(2));
            double den = Double.parseDouble(mMatcher.group(3));
            double qty = whole + (den != 0 ? num / den : 0);
            String unit = mMatcher.group(4).trim();
            return new ParsedMeasure(qty, unit);
        }

        // Check for simple decimal or integer at start
        Pattern numberPattern = Pattern.compile("^(\\d+(?:\\.\\d+)?)(.*)$");
        Matcher nMatcher = numberPattern.matcher(str);
        if (nMatcher.find()) {
            double qty = Double.parseDouble(nMatcher.group(1));
            String unit = nMatcher.group(2).trim();
            return new ParsedMeasure(qty, unit);
        }

        // Fallback if no number found
        return new ParsedMeasure(1.0, str);
    }
}
