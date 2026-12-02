package com.yoav.recipeapp.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.yoav.recipeapp.model.Ingredient;
import com.yoav.recipeapp.model.Recipe;
import com.yoav.recipeapp.model.User;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "recipe_shop.db";
    private static final int DATABASE_VERSION = 1;

    // Users table
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "id";
    public static final String COLUMN_USER_USERNAME = "username";
    public static final String COLUMN_USER_PASSWORD = "password";

    // Recipes table
    public static final String TABLE_RECIPES = "recipes";
    public static final String COLUMN_RECIPE_ID = "id";
    public static final String COLUMN_RECIPE_USER_ID = "user_id";
    public static final String COLUMN_RECIPE_NAME = "name";
    public static final String COLUMN_RECIPE_INSTRUCTIONS = "instructions";
    public static final String COLUMN_RECIPE_SERVINGS = "servings";

    // Ingredients table
    public static final String TABLE_INGREDIENTS = "ingredients";
    public static final String COLUMN_ING_ID = "id";
    public static final String COLUMN_ING_RECIPE_ID = "recipe_id";
    public static final String COLUMN_ING_NAME = "name";
    public static final String COLUMN_ING_QUANTITY = "quantity";
    public static final String COLUMN_ING_UNIT = "unit";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + " (" +
                COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USER_USERNAME + " TEXT UNIQUE NOT NULL, " +
                COLUMN_USER_PASSWORD + " TEXT NOT NULL" +
                ")";

        String CREATE_RECIPES_TABLE = "CREATE TABLE " + TABLE_RECIPES + " (" +
                COLUMN_RECIPE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_RECIPE_USER_ID + " INTEGER NOT NULL, " +
                COLUMN_RECIPE_NAME + " TEXT NOT NULL, " +
                COLUMN_RECIPE_INSTRUCTIONS + " TEXT, " +
                COLUMN_RECIPE_SERVINGS + " INTEGER NOT NULL, " +
                "FOREIGN KEY(" + COLUMN_RECIPE_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ") ON DELETE CASCADE" +
                ")";

        String CREATE_INGREDIENTS_TABLE = "CREATE TABLE " + TABLE_INGREDIENTS + " (" +
                COLUMN_ING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_ING_RECIPE_ID + " INTEGER NOT NULL, " +
                COLUMN_ING_NAME + " TEXT NOT NULL, " +
                COLUMN_ING_QUANTITY + " REAL NOT NULL, " +
                COLUMN_ING_UNIT + " TEXT, " +
                "FOREIGN KEY(" + COLUMN_ING_RECIPE_ID + ") REFERENCES " + TABLE_RECIPES + "(" + COLUMN_RECIPE_ID + ") ON DELETE CASCADE" +
                ")";

        db.execSQL(CREATE_USERS_TABLE);
        db.execSQL(CREATE_RECIPES_TABLE);
        db.execSQL(CREATE_INGREDIENTS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INGREDIENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RECIPES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // User Operations
    public long registerUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_USERNAME, username.trim());
        values.put(COLUMN_USER_PASSWORD, password);

        long userId = db.insert(TABLE_USERS, null, values);
        return userId;
    }

    public long checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_USER_ID},
                COLUMN_USER_USERNAME + "=? AND " + COLUMN_USER_PASSWORD + "=?",
                new String[]{username.trim(), password},
                null, null, null);

        long userId = -1;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                int idIndex = cursor.getColumnIndex(COLUMN_USER_ID);
                if (idIndex != -1) {
                    userId = cursor.getLong(idIndex);
                }
            }
            cursor.close();
        }
        return userId;
    }

    public User getUserByUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{COLUMN_USER_ID, COLUMN_USER_USERNAME, COLUMN_USER_PASSWORD},
                COLUMN_USER_USERNAME + "=?",
                new String[]{username.trim()},
                null, null, null);

        User user = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_USER_ID));
                String pwd = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD));
                user = new User(id, username, pwd);
            }
            cursor.close();
        }
        return user;
    }

    // Recipe & Ingredient Operations
    public long insertRecipe(Recipe recipe) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        long recipeId = -1;
        try {
            ContentValues recipeValues = new ContentValues();
            recipeValues.put(COLUMN_RECIPE_USER_ID, recipe.getUserId());
            recipeValues.put(COLUMN_RECIPE_NAME, recipe.getName());
            recipeValues.put(COLUMN_RECIPE_INSTRUCTIONS, recipe.getInstructions());
            recipeValues.put(COLUMN_RECIPE_SERVINGS, recipe.getBaseServings());

            recipeId = db.insert(TABLE_RECIPES, null, recipeValues);

            if (recipeId != -1 && recipe.getIngredients() != null) {
                for (Ingredient ing : recipe.getIngredients()) {
                    ContentValues ingValues = new ContentValues();
                    ingValues.put(COLUMN_ING_RECIPE_ID, recipeId);
                    ingValues.put(COLUMN_ING_NAME, ing.getName());
                    ingValues.put(COLUMN_ING_QUANTITY, ing.getQuantity());
                    ingValues.put(COLUMN_ING_UNIT, ing.getUnit());
                    db.insert(TABLE_INGREDIENTS, null, ingValues);
                }
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return recipeId;
    }

    public boolean deleteRecipe(long recipeId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_RECIPES, COLUMN_RECIPE_ID + "=?", new String[]{String.valueOf(recipeId)});
        return rows > 0;
    }

    // JOIN Query: Retrieves all recipes for a user with all their ingredients in one structured result set
    public List<Recipe> getAllRecipesForUser(long userId) {
        List<Recipe> result = new ArrayList<>();
        Map<Long, Recipe> recipeMap = new HashMap<>();

        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT r." + COLUMN_RECIPE_ID + " AS r_id, " +
                "r." + COLUMN_RECIPE_USER_ID + " AS r_user_id, " +
                "r." + COLUMN_RECIPE_NAME + " AS r_name, " +
                "r." + COLUMN_RECIPE_INSTRUCTIONS + " AS r_instructions, " +
                "r." + COLUMN_RECIPE_SERVINGS + " AS r_servings, " +
                "i." + COLUMN_ING_ID + " AS i_id, " +
                "i." + COLUMN_ING_NAME + " AS i_name, " +
                "i." + COLUMN_ING_QUANTITY + " AS i_quantity, " +
                "i." + COLUMN_ING_UNIT + " AS i_unit " +
                "FROM " + TABLE_RECIPES + " r " +
                "LEFT JOIN " + TABLE_INGREDIENTS + " i ON r." + COLUMN_RECIPE_ID + " = i." + COLUMN_ING_RECIPE_ID + " " +
                "WHERE r." + COLUMN_RECIPE_USER_ID + " = ? " +
                "ORDER BY r." + COLUMN_RECIPE_ID + " DESC";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        if (cursor != null) {
            while (cursor.moveToNext()) {
                long recipeId = cursor.getLong(cursor.getColumnIndexOrThrow("r_id"));

                Recipe recipe = recipeMap.get(recipeId);
                if (recipe == null) {
                    long rUserId = cursor.getLong(cursor.getColumnIndexOrThrow("r_user_id"));
                    String rName = cursor.getString(cursor.getColumnIndexOrThrow("r_name"));
                    String rInstructions = cursor.getString(cursor.getColumnIndexOrThrow("r_instructions"));
                    int rServings = cursor.getInt(cursor.getColumnIndexOrThrow("r_servings"));

                    recipe = new Recipe(recipeId, rUserId, rName, rInstructions, rServings);
                    recipeMap.put(recipeId, recipe);
                    result.add(recipe);
                }

                if (!cursor.isNull(cursor.getColumnIndexOrThrow("i_id"))) {
                    long ingId = cursor.getLong(cursor.getColumnIndexOrThrow("i_id"));
                    String ingName = cursor.getString(cursor.getColumnIndexOrThrow("i_name"));
                    double ingQty = cursor.getDouble(cursor.getColumnIndexOrThrow("i_quantity"));
                    String ingUnit = cursor.getString(cursor.getColumnIndexOrThrow("i_unit"));

                    Ingredient ingredient = new Ingredient(ingId, recipeId, ingName, ingQty, ingUnit);
                    recipe.getIngredients().add(ingredient);
                }
            }
            cursor.close();
        }
        return result;
    }

    // JOIN Query for single recipe with ingredients
    public Recipe getRecipeWithIngredients(long recipeId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT r." + COLUMN_RECIPE_ID + " AS r_id, " +
                "r." + COLUMN_RECIPE_USER_ID + " AS r_user_id, " +
                "r." + COLUMN_RECIPE_NAME + " AS r_name, " +
                "r." + COLUMN_RECIPE_INSTRUCTIONS + " AS r_instructions, " +
                "r." + COLUMN_RECIPE_SERVINGS + " AS r_servings, " +
                "i." + COLUMN_ING_ID + " AS i_id, " +
                "i." + COLUMN_ING_NAME + " AS i_name, " +
                "i." + COLUMN_ING_QUANTITY + " AS i_quantity, " +
                "i." + COLUMN_ING_UNIT + " AS i_unit " +
                "FROM " + TABLE_RECIPES + " r " +
                "LEFT JOIN " + TABLE_INGREDIENTS + " i ON r." + COLUMN_RECIPE_ID + " = i." + COLUMN_ING_RECIPE_ID + " " +
                "WHERE r." + COLUMN_RECIPE_ID + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(recipeId)});
        Recipe recipe = null;
        if (cursor != null) {
            while (cursor.moveToNext()) {
                if (recipe == null) {
                    long rUserId = cursor.getLong(cursor.getColumnIndexOrThrow("r_user_id"));
                    String rName = cursor.getString(cursor.getColumnIndexOrThrow("r_name"));
                    String rInstructions = cursor.getString(cursor.getColumnIndexOrThrow("r_instructions"));
                    int rServings = cursor.getInt(cursor.getColumnIndexOrThrow("r_servings"));

                    recipe = new Recipe(recipeId, rUserId, rName, rInstructions, rServings);
                }

                if (!cursor.isNull(cursor.getColumnIndexOrThrow("i_id"))) {
                    long ingId = cursor.getLong(cursor.getColumnIndexOrThrow("i_id"));
                    String ingName = cursor.getString(cursor.getColumnIndexOrThrow("i_name"));
                    double ingQty = cursor.getDouble(cursor.getColumnIndexOrThrow("i_quantity"));
                    String ingUnit = cursor.getString(cursor.getColumnIndexOrThrow("i_unit"));

                    recipe.getIngredients().add(new Ingredient(ingId, recipeId, ingName, ingQty, ingUnit));
                }
            }
            cursor.close();
        }
        return recipe;
    }
}
