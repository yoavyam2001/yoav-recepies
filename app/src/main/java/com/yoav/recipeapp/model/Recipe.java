package com.yoav.recipeapp.model;

import java.util.ArrayList;
import java.util.List;

public class Recipe {
    private long id;
    private long userId;
    private String name;
    private String instructions;
    private int baseServings;
    private List<Ingredient> ingredients;

    public Recipe() {
        this.ingredients = new ArrayList<>();
    }

    public Recipe(long id, long userId, String name, String instructions, int baseServings) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.instructions = instructions;
        this.baseServings = baseServings;
        this.ingredients = new ArrayList<>();
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getInstructions() { return instructions; }
    public void setInstructions(String instructions) { this.instructions = instructions; }

    public int getBaseServings() { return baseServings; }
    public void setBaseServings(int baseServings) { this.baseServings = baseServings; }

    public List<Ingredient> getIngredients() { return ingredients; }
    public void setIngredients(List<Ingredient> ingredients) { this.ingredients = ingredients; }
}
