package com.yoav.recipeapp.adapter;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.yoav.recipeapp.R;
import com.yoav.recipeapp.model.MergedIngredient;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MergedIngredientAdapter extends RecyclerView.Adapter<MergedIngredientAdapter.MergedViewHolder> {

    private List<MergedIngredient> ingredients = new ArrayList<>();

    public void setItems(List<MergedIngredient> items) {
        this.ingredients = items != null ? items : new ArrayList<MergedIngredient>();
        notifyDataSetChanged();
    }

    public void clear() {
        this.ingredients.clear();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MergedViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_merged_ingredient, parent, false);
        return new MergedViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MergedViewHolder holder, int position) {
        MergedIngredient item = ingredients.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return ingredients.size();
    }

    static class MergedViewHolder extends RecyclerView.ViewHolder {

        CheckBox cbBought;
        TextView tvDetails;

        public MergedViewHolder(@NonNull View itemView) {
            super(itemView);
            cbBought = itemView.findViewById(R.id.cbBought);
            tvDetails = itemView.findViewById(R.id.tvIngredientDetails);
        }

        public void bind(final MergedIngredient item) {
            String qtyStr;
            if (item.getTotalQuantity() == (long) item.getTotalQuantity()) {
                qtyStr = String.format(Locale.getDefault(), "%d", (long) item.getTotalQuantity());
            } else {
                qtyStr = String.format(Locale.getDefault(), "%.2f", item.getTotalQuantity());
            }

            String unitStr = item.getUnit() != null && !item.getUnit().trim().isEmpty() ? " " + item.getUnit().trim() : "";
            String text = item.getName() + " - " + qtyStr + unitStr;
            tvDetails.setText(text);

            cbBought.setOnCheckedChangeListener(null);
            cbBought.setChecked(item.isBought());
            updateStrikeThrough(item.isBought());

            cbBought.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                    item.setBought(isChecked);
                    updateStrikeThrough(isChecked);
                }
            });
        }

        private void updateStrikeThrough(boolean isBought) {
            if (isBought) {
                tvDetails.setPaintFlags(tvDetails.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                tvDetails.setAlpha(0.5f);
            } else {
                tvDetails.setPaintFlags(tvDetails.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                tvDetails.setAlpha(1.0f);
            }
        }
    }
}
