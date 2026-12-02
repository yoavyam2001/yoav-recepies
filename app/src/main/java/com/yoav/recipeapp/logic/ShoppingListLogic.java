package com.yoav.recipeapp.logic;

import com.yoav.recipeapp.model.Ingredient;
import com.yoav.recipeapp.model.MergedIngredient;
import com.yoav.recipeapp.model.Recipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ShoppingListLogic {

    public static List<MergedIngredient> generateMergedShoppingList(
            List<Recipe> selectedRecipes,
            Map<Long, Integer> desiredServingsMap) {

        if (selectedRecipes == null || selectedRecipes.isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, MergedIngredient> mergedMap = new LinkedHashMap<>();

        for (Recipe recipe : selectedRecipes) {
            int baseServings = recipe.getBaseServings() > 0 ? recipe.getBaseServings() : 1;
            int desiredServings = baseServings;
            if (desiredServingsMap != null && desiredServingsMap.containsKey(recipe.getId())) {
                Integer ds = desiredServingsMap.get(recipe.getId());
                if (ds != null && ds > 0) {
                    desiredServings = ds;
                }
            }

            double factor = (double) desiredServings / baseServings;

            if (recipe.getIngredients() != null) {
                for (Ingredient ing : recipe.getIngredients()) {
                    if (ing.getName() == null || ing.getName().trim().isEmpty()) {
                        continue;
                    }

                    String nameNorm = ing.getName().trim();
                    String unitNorm = ing.getUnit() != null ? ing.getUnit().trim() : "";
                    String key = nameNorm.toLowerCase() + "||" + unitNorm.toLowerCase();

                    double scaledQuantity = ing.getQuantity() * factor;

                    if (mergedMap.containsKey(key)) {
                        MergedIngredient existing = mergedMap.get(key);
                        if (existing != null) {
                            existing.setTotalQuantity(existing.getTotalQuantity() + scaledQuantity);
                        }
                    } else {
                        mergedMap.put(key, new MergedIngredient(nameNorm, scaledQuantity, unitNorm));
                    }
                }
            }
        }

        List<MergedIngredient> resultList = new ArrayList<>(mergedMap.values());
        Collections.sort(resultList, new Comparator<MergedIngredient>() {
            @Override
            public int compare(MergedIngredient o1, MergedIngredient o2) {
                return o1.getName().compareToIgnoreCase(o2.getName());
            }
        });

        return resultList;
    }
}
