package com.yoav.recipeapp.adapter;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.yoav.recipeapp.R;
import com.yoav.recipeapp.model.Recipe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RecipeSelectionAdapter extends RecyclerView.Adapter<RecipeSelectionAdapter.SelectionViewHolder> {

    private List<Recipe> allRecipes = new ArrayList<>();
    private Set<Long> selectedRecipeIds = new HashSet<>();
    private Map<Long, Integer> desiredServingsMap = new HashMap<>();

    public void setRecipes(List<Recipe> recipes) {
        this.allRecipes = recipes != null ? recipes : new ArrayList<Recipe>();
        this.selectedRecipeIds.clear();
        this.desiredServingsMap.clear();

        for (Recipe r : allRecipes) {
            desiredServingsMap.put(r.getId(), r.getBaseServings());
        }
        notifyDataSetChanged();
    }

    public List<Recipe> getSelectedRecipes() {
        List<Recipe> selected = new ArrayList<>();
        for (Recipe r : allRecipes) {
            if (selectedRecipeIds.contains(r.getId())) {
                selected.add(r);
            }
        }
        return selected;
    }

    public Map<Long, Integer> getDesiredServingsMap() {
        return desiredServingsMap;
    }

    @NonNull
    @Override
    public SelectionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recipe_select, parent, false);
        return new SelectionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SelectionViewHolder holder, int position) {
        Recipe recipe = allRecipes.get(position);
        holder.bind(recipe);
    }

    @Override
    public int getItemCount() {
        return allRecipes.size();
    }

    class SelectionViewHolder extends RecyclerView.ViewHolder {

        CheckBox cbSelect;
        TextView tvName, tvBaseServings;
        EditText etDesiredServings;
        TextWatcher currentTextWatcher;

        public SelectionViewHolder(@NonNull View itemView) {
            super(itemView);
            cbSelect = itemView.findViewById(R.id.cbSelectRecipe);
            tvName = itemView.findViewById(R.id.tvRecipeName);
            tvBaseServings = itemView.findViewById(R.id.tvBaseServings);
            etDesiredServings = itemView.findViewById(R.id.etDesiredServings);
        }

        public void bind(final Recipe recipe) {
            tvName.setText(recipe.getName());
            tvBaseServings.setText("Base Servings: " + recipe.getBaseServings());

            cbSelect.setOnCheckedChangeListener(null);
            cbSelect.setChecked(selectedRecipeIds.contains(recipe.getId()));

            cbSelect.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    if (isChecked) {
                        selectedRecipeIds.add(recipe.getId());
                    } else {
                        selectedRecipeIds.remove(recipe.getId());
                    }
                }
            });

            if (currentTextWatcher != null) {
                etDesiredServings.removeTextChangedListener(currentTextWatcher);
            }

            int servings = desiredServingsMap.containsKey(recipe.getId()) ?
                    desiredServingsMap.get(recipe.getId()) : recipe.getBaseServings();
            etDesiredServings.setText(String.valueOf(servings));

            currentTextWatcher = new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {}

                @Override
                public void afterTextChanged(Editable s) {
                    try {
                        int val = Integer.parseInt(s.toString().trim());
                        if (val > 0) {
                            desiredServingsMap.put(recipe.getId(), val);
                        }
                    } catch (NumberFormatException ignored) {}
                }
            };
            etDesiredServings.addTextChangedListener(currentTextWatcher);
        }
    }
}
