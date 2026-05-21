package com.foodis.recipies.data.db;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "favorite_recipes")
public class FavoriteRecipeEntity {   // one saved recipe equals one row in the favourites table we only save the id name and image cuz thats all the list cell needs to show the full recipe is refetched from the api when u open it

    @PrimaryKey
    @NonNull
    private String mealId;// primary key same value as themealdb idMeal cuz its the primary key sqlite wont let u save the same recipe twice basically no duplicates

    private String mealName;// the name of the meal eg Teriyaki Chicken Casserole

    @Nullable
    private String mealImageUrl;// thumbnail url can be null if themealdb doesnt have one for this meal

    public FavoriteRecipeEntity(@NonNull String mealId, String mealName, @Nullable String mealImageUrl) {
        this.mealId = mealId;
        this.mealName = mealName;
        this.mealImageUrl = mealImageUrl;
    }// room uses this contsructor when reading rows back out of the database

    // getters and setters room needs these to actually access the fields

    @NonNull
    public String getMealId() {
        return mealId;
    }

    public void setMealId(@NonNull String mealId) {
        this.mealId = mealId;
    }

    public String getMealName() {
        return mealName;
    }

    public void setMealName(String mealName) {
        this.mealName = mealName;
    }

    @Nullable
    public String getMealImageUrl() {
        return mealImageUrl;
    }

    public void setMealImageUrl(@Nullable String mealImageUrl) {
        this.mealImageUrl = mealImageUrl;
    }
}
