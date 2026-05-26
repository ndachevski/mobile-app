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

import java.util.List;

public class DetailViewModel extends AndroidViewModel {   // the viewmodel for the detail screen it has 2 seperate livedata streams the recipe loads state and weather its been saved as a favourite they are also kept seperate cuz the favourite button needs to work offline it also reads from room even when the recipe load fails

    private final RecipeRepository repository;
    private final MutableLiveData<UiState<MealDetailsDto>> state = new MutableLiveData<>();// the loading sucess error or offline state of the recipe load
    private final MutableLiveData<Boolean> favorite = new MutableLiveData<>();// is this meal saved as a favourite or not

    private String mealId;
    private MealDetailsDto currentMeal;// set once the load is sucessful and used by toggleFavorite share and addToPlan so they dont have to refetch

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
    }// used by the share button cuz it needs the full meal to build the share text

    public void start(String mealId) {   // called by the fragment when it knows the meal id it always re-checks if its a favourite cuz u might have opened a meal u saved earlier but it only does the recipe load the first time so a rotation doesnt refetch everything
        this.mealId = mealId;
        refreshFavorite();
        if (state.getValue() == null) {
            load();
        }
    }

    public void load() {   // loads or reloads on retry the full recipe from themealdb
        if (!NetworkUtils.isOnline(getApplication())) {
            state.setValue(UiState.offline());
            return;
        }// offline check first so we never even start a request that we know will fail
        state.setValue(UiState.loading());
        repository.getMealDetails(mealId, new RepositoryCallback<MealDetailsDto>() {
            @Override
            public void onSuccess(MealDetailsDto data) {
                currentMeal = data;// caches the meal so other methods can use it without refetching
                state.setValue(UiState.success(data));
            }

            @Override
            public void onError(String message) {
                state.setValue(UiState.error(message));
            }
        });
    }

    private void refreshFavorite() {   // checks room to see if this meal is already in the favourites table the repo runs the query on the disk thread and it also posts the result back on the main thread so it is safe to setValue on the livedata inside the callback
        repository.isFavorite(mealId, new RepositoryCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean data) {
                favorite.setValue(data);
            }

            @Override
            public void onError(String message) {
                favorite.setValue(false);// COUNT really shouldnt fail but just in case it does we default to not a favourite so the user can still see the save button
            }
        });
    }

    public void toggleFavorite() {   // save to remove or remove to save depending on current state we optimistically update the livedata on the main thread so the button flips instantly and the actual room write also happens on the background executor inside the repo
        boolean isFav = favorite.getValue() != null && favorite.getValue();
        if (isFav) {
            repository.deleteFavoriteById(mealId);
            favorite.setValue(false);
        } else if (currentMeal != null) {   // the null check is just defensive in practice the favourite button is only visible when state is SUCCESS which is also when currentMeal gets set
            repository.insertFavorite(RecipeRepository.toFavorite(currentMeal));
            favorite.setValue(true);
        }
    }

    public void addToPlan(List<Long> dates, int servings) {   // saves the current recipe to the planner for each selected date the repo executor is single threaded so the writes run in order and we dont need an explicit transaction
        if (currentMeal == null || dates == null || dates.isEmpty()) {
            return;
        }
        for (Long dateMillis : dates) {
            repository.insertPlannedMeal(
                    currentMeal.getIdMeal(),
                    currentMeal.getStrMeal(),
                    currentMeal.getStrMealThumb(),
                    dateMillis,
                    servings);
        }
    }
}
