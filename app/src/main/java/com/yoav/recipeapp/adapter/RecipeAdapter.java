package com.yoav.recipeapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.yoav.recipeapp.R;
import com.yoav.recipeapp.model.Ingredient;
import com.yoav.recipeapp.model.Recipe;

import java.util.ArrayList;
import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder> {

    private List<Recipe> recipes = new ArrayList<>();
    private OnRecipeClickListener listener;

    public interface OnRecipeClickListener {
        void onDeleteClick(Recipe recipe);
        void onItemClick(Recipe recipe);
    }

    public RecipeAdapter(OnRecipeClickListener listener) {
        this.listener = listener;
    }

    public void setRecipes(List<Recipe> recipes) {
        this.recipes = recipes != null ? recipes : new ArrayList<Recipe>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recipe, parent, false);
        return new RecipeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        Recipe recipe = recipes.get(position);
        holder.bind(recipe, listener);
    }

    @Override
    public int getItemCount() {
        return recipes.size();
    }

    static class RecipeViewHolder extends RecyclerView.ViewHolder {

        TextView tvName, tvServings, tvIngredientsPreview, tvInstructionsPreview;
        ImageButton btnDelete;

        public RecipeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvRecipeName);
            tvServings = itemView.findViewById(R.id.tvServings);
            tvIngredientsPreview = itemView.findViewById(R.id.tvIngredientsPreview);
            tvInstructionsPreview = itemView.findViewById(R.id.tvInstructionsPreview);
            btnDelete = itemView.findViewById(R.id.btnDeleteRecipe);
        }

        public void bind(final Recipe recipe, final OnRecipeClickListener listener) {
            tvName.setText(recipe.getName());
            tvServings.setText(recipe.getBaseServings() + " Servings");

            StringBuilder sb = new StringBuilder("Ingredients: ");
            if (recipe.getIngredients() != null && !recipe.getIngredients().isEmpty()) {
                for (int i = 0; i < recipe.getIngredients().size(); i++) {
                    Ingredient ing = recipe.getIngredients().get(i);
                    sb.append(ing.getName());
                    if (i < recipe.getIngredients().size() - 1) {
                        sb.append(", ");
                    }
                }
            } else {
                sb.append("None");
            }
            tvIngredientsPreview.setText(sb.toString());

            if (recipe.getInstructions() != null && !recipe.getInstructions().trim().isEmpty()) {
                tvInstructionsPreview.setText("Instructions: " + recipe.getInstructions().trim());
                tvInstructionsPreview.setVisibility(View.VISIBLE);
            } else {
                tvInstructionsPreview.setVisibility(View.GONE);
            }

            btnDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) {
                        listener.onDeleteClick(recipe);
                    }
                }
            });

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) {
                        listener.onItemClick(recipe);
                    }
                }
            });
        }
    }
}
