package com.foodis.recipies.data.db;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "planned_meals")
public class PlannedMealEntity {   // one planned meal occurence in the planned meals table the primary key is an auto generated long and not the meal id so the same recipe can be planned for multiple dates without colliding rows the dateMillis is stored as midnight utc epoch millis it also makes date math easy and matches what MaterialDatePicker returns and a single column indexes better than three

    @PrimaryKey(autoGenerate = true)
    private long id;// auto generated primary key room fills this in on insert

    @NonNull
    private String mealId;// themealdb meal id used to navigate back to the recipe detail screen

    private String mealName;// snapshot of the name at the time it was planned so the planner works offline

    @Nullable
    private String mealImageUrl;// snapshot of the thumbnail url can be null

    private long dateMillis;// midnight utc of the planned date see DateUtil

    private int servings;// how many portions always at least 1

    public PlannedMealEntity(long id, @NonNull String mealId, String mealName,
                             @Nullable String mealImageUrl, long dateMillis, int servings) {
        this.id = id;
        this.mealId = mealId;
        this.mealName = mealName;
        this.mealImageUrl = mealImageUrl;
        this.dateMillis = dateMillis;
        this.servings = servings;
    }// room calls this when materialising rows from sqlite

    // getters and setters room needs these to actaully access the fields

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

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

    public long getDateMillis() {
        return dateMillis;
    }

    public void setDateMillis(long dateMillis) {
        this.dateMillis = dateMillis;
    }

    public int getServings() {
        return servings;
    }

    public void setServings(int servings) {
        this.servings = servings;
    }
}
