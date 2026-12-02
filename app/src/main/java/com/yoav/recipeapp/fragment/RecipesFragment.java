package com.yoav.recipeapp.fragment;

import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.yoav.recipeapp.LoginActivity;
import com.yoav.recipeapp.R;
import com.yoav.recipeapp.adapter.RecipeAdapter;
import com.yoav.recipeapp.api.MealDbApi;
import com.yoav.recipeapp.db.DatabaseHelper;
import com.yoav.recipeapp.model.Ingredient;
import com.yoav.recipeapp.model.Recipe;

import java.util.ArrayList;
import java.util.List;

public class RecipesFragment extends Fragment implements RecipeAdapter.OnRecipeClickListener {

    private RecyclerView rvRecipes;
    private TextView tvEmptyRecipes;
    private FloatingActionButton fabAddRecipe;
    private MaterialButton btnImportRecipe;

    private RecipeAdapter adapter;
    private DatabaseHelper dbHelper;
    private long userId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_recipes, container, false);

        rvRecipes = view.findViewById(R.id.rvRecipes);
        tvEmptyRecipes = view.findViewById(R.id.tvEmptyRecipes);
        fabAddRecipe = view.findViewById(R.id.fabAddRecipe);
        btnImportRecipe = view.findViewById(R.id.btnImportRecipe);

        dbHelper = new DatabaseHelper(requireContext());

        SharedPreferences prefs = requireActivity().getSharedPreferences(LoginActivity.PREF_NAME, Context.MODE_PRIVATE);
        userId = prefs.getLong(LoginActivity.KEY_USER_ID, -1);

        rvRecipes.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new RecipeAdapter(this);
        rvRecipes.setAdapter(adapter);

        fabAddRecipe.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddRecipeDialog();
            }
        });

        btnImportRecipe.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showImportRecipeDialog();
            }
        });

        loadRecipes();

        return view;
    }

    private void loadRecipes() {
        List<Recipe> recipes = dbHelper.getAllRecipesForUser(userId);
        adapter.setRecipes(recipes);
        if (recipes.isEmpty()) {
            tvEmptyRecipes.setVisibility(View.VISIBLE);
        } else {
            tvEmptyRecipes.setVisibility(View.GONE);
        }
    }

    @Override
    public void onDeleteClick(final Recipe recipe) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Recipe")
                .setMessage("Are you sure you want to delete '" + recipe.getName() + "'?")
                .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dbHelper.deleteRecipe(recipe.getId());
                        Toast.makeText(getContext(), "Recipe deleted", Toast.LENGTH_SHORT).show();
                        loadRecipes();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onItemClick(Recipe recipe) {
        // Show recipe instructions dialog
        StringBuilder ingSb = new StringBuilder();
        if (recipe.getIngredients() != null) {
            for (Ingredient ing : recipe.getIngredients()) {
                ingSb.append("• ").append(ing.getName()).append(" - ")
                        .append(ing.getQuantity()).append(" ")
                        .append(ing.getUnit() != null ? ing.getUnit() : "").append("\n");
            }
        }

        String msg = "Servings: " + recipe.getBaseServings() + "\n\n" +
                "Ingredients:\n" + ingSb.toString() + "\n" +
                "Instructions:\n" + (recipe.getInstructions() != null ? recipe.getInstructions() : "N/A");

        new AlertDialog.Builder(requireContext())
                .setTitle(recipe.getName())
                .setMessage(msg)
                .setPositiveButton("Close", null)
                .show();
    }

    private void showAddRecipeDialog() {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_add_recipe, null);
        final EditText etName = dialogView.findViewById(R.id.etRecipeName);
        final EditText etServings = dialogView.findViewById(R.id.etBaseServings);
        final EditText etInstructions = dialogView.findViewById(R.id.etInstructions);
        final EditText etIngredientsInput = dialogView.findViewById(R.id.etIngredientsInput);

        new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setPositiveButton("Save", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String name = etName.getText().toString().trim();
                        String servingsStr = etServings.getText().toString().trim();
                        String instructions = etInstructions.getText().toString().trim();
                        String ingredientsRaw = etIngredientsInput.getText().toString().trim();

                        if (TextUtils.isEmpty(name)) {
                            Toast.makeText(getContext(), "Recipe name is required", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        int servings = 4;
                        try {
                            if (!TextUtils.isEmpty(servingsStr)) {
                                servings = Integer.parseInt(servingsStr);
                            }
                        } catch (Exception ignored) {}

                        Recipe recipe = new Recipe();
                        recipe.setUserId(userId);
                        recipe.setName(name);
                        recipe.setBaseServings(servings);
                        recipe.setInstructions(instructions);

                        List<Ingredient> ingredients = parseIngredientsText(ingredientsRaw);
                        recipe.setIngredients(ingredients);

                        dbHelper.insertRecipe(recipe);
                        Toast.makeText(getContext(), "Recipe added successfully!", Toast.LENGTH_SHORT).show();
                        loadRecipes();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private List<Ingredient> parseIngredientsText(String text) {
        List<Ingredient> list = new ArrayList<>();
        if (TextUtils.isEmpty(text)) return list;

        String[] lines = text.split("\n|;");
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;

            String[] parts = line.split(",");
            String name = parts[0].trim();
            double qty = 1.0;
            String unit = "";

            if (parts.length > 1) {
                try {
                    qty = Double.parseDouble(parts[1].trim());
                } catch (Exception ignored) {}
            }
            if (parts.length > 2) {
                unit = parts[2].trim();
            }

            list.add(new Ingredient(name, qty, unit));
        }
        return list;
    }

    private void showImportRecipeDialog() {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_import_meal, null);
        final EditText etSearch = dialogView.findViewById(R.id.etSearchQuery);
        MaterialButton btnSearch = dialogView.findViewById(R.id.btnSearchMeal);
        final ProgressBar progressBar = dialogView.findViewById(R.id.progressBarImport);
        RecyclerView rvResults = dialogView.findViewById(R.id.rvImportResults);

        rvResults.setLayoutManager(new LinearLayoutManager(getContext()));
        final RecipeAdapter importAdapter = new RecipeAdapter(new RecipeAdapter.OnRecipeClickListener() {
            @Override
            public void onDeleteClick(Recipe recipe) {}

            @Override
            public void onItemClick(Recipe recipe) {
                recipe.setUserId(userId);
                dbHelper.insertRecipe(recipe);
                Toast.makeText(getContext(), "Imported '" + recipe.getName() + "' to your recipes!", Toast.LENGTH_SHORT).show();
                loadRecipes();
            }
        });
        rvResults.setAdapter(importAdapter);

        final AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .setNegativeButton("Close", null)
                .create();

        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String query = etSearch.getText().toString().trim();
                if (TextUtils.isEmpty(query)) {
                    Toast.makeText(getContext(), "Enter a dish name to search", Toast.LENGTH_SHORT).show();
                    return;
                }

                progressBar.setVisibility(View.VISIBLE);
                MealDbApi.searchRecipes(query, new MealDbApi.MealDbCallback() {
                    @Override
                    public void onSuccess(List<Recipe> recipes) {
                        progressBar.setVisibility(View.GONE);
                        if (recipes.isEmpty()) {
                            Toast.makeText(getContext(), "No dishes found for '" + query + "'", Toast.LENGTH_SHORT).show();
                        }
                        importAdapter.setRecipes(recipes);
                    }

                    @Override
                    public void onError(String errorMessage) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(getContext(), errorMessage, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        dialog.show();
    }
}
