package com.foodis.recipies.data.api;

import com.foodis.recipies.data.model.CategoriesResponse;
import com.foodis.recipies.data.model.MealDetailsResponse;
import com.foodis.recipies.data.model.MealsResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface MealApiService {   // retrofit turns this interface into real http calls at runtime we just write method signatures with annotations and retrofit handles the actual implementation @GET is the relative path and @Query appends url params like ?c=beef nothing actaully happens until someone calls enqueue on the returned Call object

    @GET("categories.php")
    Call<CategoriesResponse> getCategories();// all meal categories

    @GET("filter.php")
    Call<MealsResponse> getMealsByCategory(@Query("c") String category);// meals in a specific category

    @GET("search.php")
    Call<MealsResponse> searchMeals(@Query("s") String query);// search meals by name

    @GET("lookup.php")
    Call<MealDetailsResponse> getMealDetails(@Query("i") String mealId);// full details for one specific meal by id
}
