package com.yoav.recipeapp.model;

public class MergedIngredient {
    private String name;
    private double totalQuantity;
    private String unit;
    private boolean isBought;

    public MergedIngredient(String name, double totalQuantity, String unit) {
        this.name = name;
        this.totalQuantity = totalQuantity;
        this.unit = unit;
        this.isBought = false;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getTotalQuantity() { return totalQuantity; }
    public void setTotalQuantity(double totalQuantity) { this.totalQuantity = totalQuantity; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public boolean isBought() { return isBought; }
    public void setBought(boolean bought) { isBought = bought; }
}
