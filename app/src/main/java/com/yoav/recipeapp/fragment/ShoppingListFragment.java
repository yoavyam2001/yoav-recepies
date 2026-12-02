package com.yoav.recipeapp.fragment;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.yoav.recipeapp.LoginActivity;
import com.yoav.recipeapp.R;
import com.yoav.recipeapp.adapter.MergedIngredientAdapter;
import com.yoav.recipeapp.adapter.RecipeSelectionAdapter;
import com.yoav.recipeapp.db.DatabaseHelper;
import com.yoav.recipeapp.logic.ShoppingListLogic;
import com.yoav.recipeapp.model.MergedIngredient;
import com.yoav.recipeapp.model.Recipe;

import java.util.List;
import java.util.Map;

public class ShoppingListFragment extends Fragment {

    private RecyclerView rvRecipeSelection;
    private RecyclerView rvMergedIngredients;
    private MaterialButton btnGenerateList, btnClearList;
    private TextView tvEmptyShoppingList;

    private RecipeSelectionAdapter selectionAdapter;
    private MergedIngredientAdapter mergedAdapter;
    private DatabaseHelper dbHelper;
    private long userId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_shopping_list, container, false);

        rvRecipeSelection = view.findViewById(R.id.rvRecipeSelection);
        rvMergedIngredients = view.findViewById(R.id.rvMergedIngredients);
        btnGenerateList = view.findViewById(R.id.btnGenerateList);
        btnClearList = view.findViewById(R.id.btnClearList);
        tvEmptyShoppingList = view.findViewById(R.id.tvEmptyShoppingList);

        dbHelper = new DatabaseHelper(requireContext());

        SharedPreferences prefs = requireActivity().getSharedPreferences(LoginActivity.PREF_NAME, Context.MODE_PRIVATE);
        userId = prefs.getLong(LoginActivity.KEY_USER_ID, -1);

        rvRecipeSelection.setLayoutManager(new LinearLayoutManager(getContext()));
        selectionAdapter = new RecipeSelectionAdapter();
        rvRecipeSelection.setAdapter(selectionAdapter);

        rvMergedIngredients.setLayoutManager(new LinearLayoutManager(getContext()));
        mergedAdapter = new MergedIngredientAdapter();
        rvMergedIngredients.setAdapter(mergedAdapter);

        btnGenerateList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                generateShoppingList();
            }
        });

        btnClearList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mergedAdapter.clear();
                tvEmptyShoppingList.setVisibility(View.VISIBLE);
                Toast.makeText(getContext(), "Shopping list cleared", Toast.LENGTH_SHORT).show();
            }
        });

        loadUserRecipes();

        return view;
    }

    private void loadUserRecipes() {
        List<Recipe> recipes = dbHelper.getAllRecipesForUser(userId);
        selectionAdapter.setRecipes(recipes);
    }

    private void generateShoppingList() {
        List<Recipe> selectedRecipes = selectionAdapter.getSelectedRecipes();
        Map<Long, Integer> desiredServings = selectionAdapter.getDesiredServingsMap();

        if (selectedRecipes.isEmpty()) {
            Toast.makeText(getContext(), "Please select at least one recipe", Toast.LENGTH_SHORT).show();
            return;
        }

        List<MergedIngredient> mergedList = ShoppingListLogic.generateMergedShoppingList(selectedRecipes, desiredServings);
        mergedAdapter.setItems(mergedList);

        if (mergedList.isEmpty()) {
            tvEmptyShoppingList.setVisibility(View.VISIBLE);
        } else {
            tvEmptyShoppingList.setVisibility(View.GONE);
            Toast.makeText(getContext(), "Generated " + mergedList.size() + " merged ingredients!", Toast.LENGTH_SHORT).show();
        }
    }
}
