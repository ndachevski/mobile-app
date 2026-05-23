package com.foodis.recipies.data.repository;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import com.foodis.recipies.data.api.MealApiService;
import com.foodis.recipies.data.api.RetrofitClient;
import com.foodis.recipies.data.db.AppDatabase;
import com.foodis.recipies.data.db.FavoriteRecipeDao;
import com.foodis.recipies.data.db.FavoriteRecipeEntity;
import com.foodis.recipies.data.db.PlannedMealDao;
import com.foodis.recipies.data.db.PlannedMealEntity;
import com.foodis.recipies.data.model.CategoriesResponse;
import com.foodis.recipies.data.model.CategoryDto;
import com.foodis.recipies.data.model.MealDetailsDto;
import com.foodis.recipies.data.model.MealDetailsResponse;
import com.foodis.recipies.data.model.MealDto;
import com.foodis.recipies.data.model.MealsResponse;
import com.foodis.recipies.utils.AppExecutors;

import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RecipeRepository {   // single source of truth for all data in the app the viewmodels talk only to this class and never directly to retrofit or room that keeps both libraries isolated in one place threading wise retrofit callbacks already arrive on main thread room writes go to the diskIO executor and room reactive reads return livedata so room handles threading for those

    private final MealApiService api;
    private final FavoriteRecipeDao favoriteDao;
    private final PlannedMealDao plannedMealDao;
    private final AppExecutors executors;

    public RecipeRepository(Context context) {
        // all four are singletons under the hood cheap to grab
        this.api = RetrofitClient.getApiService();
        AppDatabase db = AppDatabase.getInstance(context);
        this.favoriteDao = db.favoriteRecipeDao();
        this.plannedMealDao = db.plannedMealDao();
        this.executors = AppExecutors.getInstance();
    }

    // api calls via retrofit they return immediately and deliver result later on main thread

    public void getCategories(final RepositoryCallback<List<CategoryDto>> callback) {   // fetch the category list from categories.php
        api.getCategories().enqueue(new Callback<CategoriesResponse>() {
            @Override
            public void onResponse(@NonNull Call<CategoriesResponse> call,
                                   @NonNull Response<CategoriesResponse> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().getCategories() != null) {
                    callback.onSuccess(response.body().getCategories());
                } else {
                    callback.onError("server");// 4xx / 5xx or bad body shape user gets a generic error either way
                }
            }

            @Override
            public void onFailure(@NonNull Call<CategoriesResponse> call, @NonNull Throwable t) {
                callback.onError("network");// network error dns failure no route timeout etc
            }
        });
    }

    public void getMealsByCategory(String category, final RepositoryCallback<List<MealDto>> callback) {   // fetch meals for a category from filter.php
        api.getMealsByCategory(category).enqueue(mealsCallback(callback));
    }

    public void searchMeals(String query, final RepositoryCallback<List<MealDto>> callback) {   // search meals by name from search.php
        api.searchMeals(query).enqueue(mealsCallback(callback));
    }

    private Callback<MealsResponse> mealsCallback(final RepositoryCallback<List<MealDto>> callback) {   // shared callback for the two meal list endpoints since they have the same response shape imporant note themealdb returns meals as null for empty results and not an empty list so we swap null for an empty list here so callers can distinguish "no results" from "request failed"
        return new Callback<MealsResponse>() {
            @Override
            public void onResponse(@NonNull Call<MealsResponse> call,
                                   @NonNull Response<MealsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<MealDto> meals = response.body().getMeals();
                    callback.onSuccess(meals != null ? meals : Collections.<MealDto>emptyList());
                } else {
                    callback.onError("server");
                }
            }

            @Override
            public void onFailure(@NonNull Call<MealsResponse> call, @NonNull Throwable t) {
                callback.onError("network");
            }
        };
    }

    public void getMealDetails(String mealId, final RepositoryCallback<MealDetailsDto> callback) {   // fetch full recipe details from lookup.php
        api.getMealDetails(mealId).enqueue(new Callback<MealDetailsResponse>() {
            @Override
            public void onResponse(@NonNull Call<MealDetailsResponse> call,
                                   @NonNull Response<MealDetailsResponse> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().getMeals() != null
                        && !response.body().getMeals().isEmpty()) {
                    callback.onSuccess(response.body().getMeals().get(0));// lookup.php always returns single item list for a valid id and index 0 is our meal
                } else {
                    callback.onError("notfound");// either bad id or empty body same outcome either way
                }
            }

            @Override
            public void onFailure(@NonNull Call<MealDetailsResponse> call, @NonNull Throwable t) {
                callback.onError("network");
            }
        });
    }

    // room writes go through executor and reads return livedata or are wrapped manually

    public LiveData<List<FavoriteRecipeEntity>> getFavorites() {   // reactive favourite list room updates this whenever anything changes in the table
        return favoriteDao.getAllFavorites();
    }

    public void insertFavorite(final FavoriteRecipeEntity recipe) {   // submit insert to background thread
        executors.diskIO().execute(() -> favoriteDao.insert(recipe));
    }

    public void deleteFavoriteById(final String mealId) {   // submit delete to background thread
        executors.diskIO().execute(() -> favoriteDao.deleteById(mealId));
    }

    public void isFavorite(final String mealId, final RepositoryCallback<Boolean> callback) {   // run the count query on disk thread then hop back to main thread with the result this is the callback from io pattern the disk query happens then the result is delivered on the main thread
        executors.diskIO().execute(() -> {
            final boolean exists = favoriteDao.countById(mealId) > 0;
            executors.mainThread(() -> callback.onSuccess(exists));
        });
    }

    public static FavoriteRecipeEntity toFavorite(MealDetailsDto meal) {   // build a db entity from the full api object it lives here cuz the repository is the only class that touches both sides of this conversion
        return new FavoriteRecipeEntity(meal.getIdMeal(), meal.getStrMeal(), meal.getStrMealThumb());
    }

    // planned meals same threading rules as favorites

    public LiveData<List<PlannedMealEntity>> getPlannedMeals() {   // reactive list of all planned meals sorted by date then insertion order the planner screen observes this and filters it down to the selected day
        return plannedMealDao.getAllPlannedMeals();
    }

    public void insertPlannedMeal(String mealId, String mealName, String mealImageUrl,
                                  long dateMillis, int servings) {   // adds one planned meal occurence pass 0 for id and room assigns it automatically cuz the entity uses autoGenerate true
        final PlannedMealEntity entity =
                new PlannedMealEntity(0L, mealId, mealName, mealImageUrl, dateMillis, servings);
        executors.diskIO().execute(() -> plannedMealDao.insert(entity));
    }

    public void deletePlannedMealById(final long id) {   // delete a single planned meal by its row id
        executors.diskIO().execute(() -> plannedMealDao.deleteById(id));
    }
}
