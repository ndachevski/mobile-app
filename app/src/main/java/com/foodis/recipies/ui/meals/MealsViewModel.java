package com.foodis.recipies.ui.meals;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.foodis.recipies.data.model.MealDto;
import com.foodis.recipies.data.repository.RecipeRepository;
import com.foodis.recipies.data.repository.RepositoryCallback;
import com.foodis.recipies.utils.NetworkUtils;
import com.foodis.recipies.utils.UiState;

import java.util.List;

public class MealsViewModel extends AndroidViewModel {   // viewmodel for the meals screen it handles two different flows 1 show meals in a specific category CATEGORY mode and 2 show search results SEARCH mode both produce list of mealdto and render the same grid ui so one viewmodel and one fragment covers both without duplicating navigation or state handling code

    public enum Mode {CATEGORY, SEARCH}// which type of meals list were showing

    private final RecipeRepository repository;
    private final MutableLiveData<UiState<List<MealDto>>> state = new MutableLiveData<>();

    private Mode mode;
    private String argument;

    public MealsViewModel(@NonNull Application application) {
        super(application);
        this.repository = new RecipeRepository(application);
    }

    public LiveData<UiState<List<MealDto>>> getState() {
        return state;
    }

    public void start(Mode mode, String argument) {   // init from the fragment stores mode and argument then fires the load only on first call guards against re-fetching after rotation when data is already there
        this.mode = mode;
        this.argument = argument;
        if (state.getValue() == null) {
            load();
        }
    }

    public void load() {   // loads or retries it works for both modes routing happens based on the mode field
        if (!NetworkUtils.isOnline(getApplication())) {
            state.setValue(UiState.offline());
            return;
        }// always check offline first
        state.setValue(UiState.loading());

        RepositoryCallback<List<MealDto>> callback = new RepositoryCallback<List<MealDto>>() {   // build callback once reused for both branches below
            @Override
            public void onSuccess(List<MealDto> data) {
                if (data.isEmpty()) {
                    state.setValue(UiState.empty());
                } else {
                    state.setValue(UiState.success(data));
                }// empty is distinct from error cuz the server responded fine but had nothing to return
            }

            @Override
            public void onError(String message) {
                state.setValue(UiState.error(message));
            }
        };

        if (mode == Mode.SEARCH) {
            repository.searchMeals(argument, callback);
        } else {
            repository.getMealsByCategory(argument, callback);
        }
    }
}
