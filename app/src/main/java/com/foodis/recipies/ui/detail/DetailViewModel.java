package com.foodis.recipies.ui.detail;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.foodis.recipies.data.model.MealDetailsDto;
import com.foodis.recipies.data.repository.RecipeRepository;
import com.foodis.recipies.data.repository.RepositoryCallback;
import com.foodis.recipies.utils.NetworkUtils;
import com.foodis.recipies.utils.UiState;

public class DetailViewModel extends AndroidViewModel {

    private final RecipeRepository repository;
    private final MutableLiveData<UiState<MealDetailsDto>> state = new MutableLiveData<>();
    private final MutableLiveData<Boolean> favorite = new MutableLiveData<>();

    private String mealId;
    private MealDetailsDto currentMeal;

    public DetailViewModel(@NonNull Application application) {
        super(application);
        this.repository = new RecipeRepository(application);
    }

    public LiveData<UiState<MealDetailsDto>> getState() {
        return state;
    }

    public LiveData<Boolean> getFavorite() {
        return favorite;
    }

    public MealDetailsDto getCurrentMeal() {
        return currentMeal;
    }

    public void start(String mealId) {
        this.mealId = mealId;
        refreshFavorite();
        if (state.getValue() == null) {
            load();
        }
    }

    public void load() {
        if (!NetworkUtils.isOnline(getApplication())) {
            state.setValue(UiState.offline());
            return;
        }
        state.setValue(UiState.loading());
        repository.getMealDetails(mealId, new RepositoryCallback<MealDetailsDto>() {
            @Override
            public void onSuccess(MealDetailsDto data) {
                currentMeal = data;
                state.setValue(UiState.success(data));
            }

            @Override
            public void onError(String message) {
                state.setValue(UiState.error(message));
            }
        });
    }

    private void refreshFavorite() {
        repository.isFavorite(mealId, new RepositoryCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean data) {
                favorite.setValue(data);
            }

            @Override
            public void onError(String message) {
                favorite.setValue(false);
            }
        });
    }

    public void toggleFavorite() {
        boolean isFav = favorite.getValue() != null && favorite.getValue();
        if (isFav) {
            repository.deleteFavoriteById(mealId);
            favorite.setValue(false);
        } else if (currentMeal != null) {
            repository.insertFavorite(RecipeRepository.toFavorite(currentMeal));
            favorite.setValue(true);
        }
    }
}
