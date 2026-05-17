package com.foodis.recipies.ui.browse;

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

public class BrowseViewModel extends AndroidViewModel {   // viewmodel for the browse screen it uses AndroidViewModel cuz we need application context to build the repository and to check network status and we cant store an activity reference here since it would leak across rotations it has one piece of state a livedata of uistate of list of categorydto that the fragment observes the categories are fetched once and cached across rotation

    private final RecipeRepository repository;

    private final MutableLiveData<UiState<List<CategoryDto>>> state = new MutableLiveData<>();// mutablelivedata internally and exposed as read only livedata to the fragment

    public BrowseViewModel(@NonNull Application application) {
        super(application);
        this.repository = new RecipeRepository(application);
    }

    public LiveData<UiState<List<CategoryDto>>> getState() {
        return state;
    }// read only handle for the fragment to observe

    public void loadCategoriesIfNeeded() {   // only fetch if we dont already have data or if the last attempt failed it also prevents re-fetching after rotation when the data is already there
        if (state.getValue() == null
                || state.getValue().getStatus() == UiState.Status.OFFLINE
                || state.getValue().getStatus() == UiState.Status.ERROR) {
            loadCategories();
        }
    }

    public void loadCategories() {   // fetch or retry the category list its also wired to the retry button
        if (!NetworkUtils.isOnline(getApplication())) {
            state.setValue(UiState.offline());
            return;
        }// offline check first skip the request entirely if we know it will fail

        state.setValue(UiState.loading());// show spinner

        repository.getCategories(new RepositoryCallback<List<CategoryDto>>() {
            @Override
            public void onSuccess(List<CategoryDto> data) {
                if (data.isEmpty()) {
                    state.setValue(UiState.empty());
                } else {
                    state.setValue(UiState.success(data));
                }// empty and success are different states cuz an empty result is not the same as an error
            }

            @Override
            public void onError(String message) {
                state.setValue(UiState.error(message));// server or network error both map to generic error message on this screen
            }
        });
    }
}
