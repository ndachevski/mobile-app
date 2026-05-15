package com.foodis.recipies.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class CategoriesResponse {

    @SerializedName("categories")
    private List<CategoryDto> categories;

    public List<CategoryDto> getCategories() {
        return categories;
    }
}
