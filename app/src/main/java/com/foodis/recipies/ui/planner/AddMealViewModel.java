package com.foodis.recipies.ui.planner;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.foodis.recipies.data.model.CategoryDto;
import com.foodis.recipies.data.repository.RecipeRepository;
import com.foodis.recipies.data.repository.RepositoryCallback;
import com.foodis.recipies.utils.NetworkUtils;
import com.foodis.recipies.utils.UiState;

import java.util.List;

public class AddMealViewModel extends AndroidViewModel {   // viewmodel for AddMealFragment the category browser inside the planning flow its almost identical to BrowseViewModel it fetches categories and exposes uistate its seperate from BrowseViewModel so the two flows have independent state and retry history without ever interfering with each other

    private final RecipeRepository repository;
    private final MutableLiveData<UiState<List<CategoryDto>>> state = new MutableLiveData<>();

    public AddMealViewModel(@NonNull Application application) {
        super(application);
        this.repository = new RecipeRepository(application);
    }

    public LiveData<UiState<List<CategoryDto>>> getState() {
        return state;
    }

    public void loadCategoriesIfNeeded() {   // fetch categories only if we dont already have them or the last attempt failed lets us come back to this screen via the back stack without re-requesting
        if (state.getValue() == null
                || state.getValue().getStatus() == UiState.Status.OFFLINE
                || state.getValue().getStatus() == UiState.Status.ERROR) {
            loadCategories();
        }
    }

    public void loadCategories() {   // fetch or retry the category list
        if (!NetworkUtils.isOnline(getApplication())) {
            state.setValue(UiState.offline());
            return;
        }
        state.setValue(UiState.loading());
        repository.getCategories(new RepositoryCallback<List<CategoryDto>>() {
            @Override
            public void onSuccess(List<CategoryDto> data) {
                if (data.isEmpty()) {
                    state.setValue(UiState.empty());
                } else {
                    state.setValue(UiState.success(data));
                }
            }

            @Override
            public void onError(String message) {
                state.setValue(UiState.error(message));
            }
        });
    }
}
