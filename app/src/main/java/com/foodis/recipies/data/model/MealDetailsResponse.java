package com.foodis.recipies.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class MealDetailsResponse {

    @SerializedName("meals")
    private List<MealDetailsDto> meals;

    public List<MealDetailsDto> getMeals() {
        return meals;
    }
}
