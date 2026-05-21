package com.foodis.recipies.data.repository;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import com.foodis.recipies.data.api.MealApiService;
import com.foodis.recipies.data.api.RetrofitClient;
import com.foodis.recipies.data.db.AppDatabase;
import com.foodis.recipies.data.db.FavoriteRecipeDao;
import com.foodis.recipies.data.db.FavoriteRecipeEntity;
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

public class RecipeRepository {

    private final MealApiService api;
    private final FavoriteRecipeDao favoriteDao;
    private final AppExecutors executors;

    public RecipeRepository(Context context) {
        this.api = RetrofitClient.getApiService();
        this.favoriteDao = AppDatabase.getInstance(context).favoriteRecipeDao();
        this.executors = AppExecutors.getInstance();
    }

    public void getCategories(final RepositoryCallback<List<CategoryDto>> callback) {
        api.getCategories().enqueue(new Callback<CategoriesResponse>() {
            @Override
            public void onResponse(@NonNull Call<CategoriesResponse> call,
                                   @NonNull Response<CategoriesResponse> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().getCategories() != null) {
                    callback.onSuccess(response.body().getCategories());
                } else {
                    callback.onError("server");
                }
            }

            @Override
            public void onFailure(@NonNull Call<CategoriesResponse> call, @NonNull Throwable t) {
                callback.onError("network");
            }
        });
    }

    public void getMealsByCategory(String category, final RepositoryCallback<List<MealDto>> callback) {
        api.getMealsByCategory(category).enqueue(mealsCallback(callback));
    }

    public void searchMeals(String query, final RepositoryCallback<List<MealDto>> callback) {
        api.searchMeals(query).enqueue(mealsCallback(callback));
    }

    // shared callback for the two meal list endpoints. themealdb returns meals as null for empty
    // results so we swap that for an empty list before passing it up
    private Callback<MealsResponse> mealsCallback(final RepositoryCallback<List<MealDto>> callback) {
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

    public void getMealDetails(String mealId, final RepositoryCallback<MealDetailsDto> callback) {
        api.getMealDetails(mealId).enqueue(new Callback<MealDetailsResponse>() {
            @Override
            public void onResponse(@NonNull Call<MealDetailsResponse> call,
                                   @NonNull Response<MealDetailsResponse> response) {
                if (response.isSuccessful() && response.body() != null
                        && response.body().getMeals() != null
                        && !response.body().getMeals().isEmpty()) {
                    callback.onSuccess(response.body().getMeals().get(0));
                } else {
                    callback.onError("notfound");
                }
            }

            @Override
            public void onFailure(@NonNull Call<MealDetailsResponse> call, @NonNull Throwable t) {
                callback.onError("network");
            }
        });
    }

    // favourites

    public LiveData<List<FavoriteRecipeEntity>> getFavorites() {
        return favoriteDao.getAllFavorites();
    }

    public void insertFavorite(final FavoriteRecipeEntity recipe) {
        executors.diskIO().execute(() -> favoriteDao.insert(recipe));
    }

    public void deleteFavoriteById(final String mealId) {
        executors.diskIO().execute(() -> favoriteDao.deleteById(mealId));
    }

    public void isFavorite(final String mealId, final RepositoryCallback<Boolean> callback) {
        executors.diskIO().execute(() -> {
            final boolean exists = favoriteDao.countById(mealId) > 0;
            executors.mainThread(() -> callback.onSuccess(exists));
        });
    }

    public static FavoriteRecipeEntity toFavorite(MealDetailsDto meal) {
        return new FavoriteRecipeEntity(meal.getIdMeal(), meal.getStrMeal(), meal.getStrMealThumb());
    }
}
