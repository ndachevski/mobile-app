package com.foodis.recipies.ui.favourites;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.foodis.recipies.data.db.FavoriteRecipeEntity;
import com.foodis.recipies.data.repository.RecipeRepository;

import java.util.List;

public class FavouritesViewModel extends AndroidViewModel {   // the simplest viewmodel in the app no network and no uistate wrapper its just a pass through to the room livedata any insert or delete anywhere in the app automaticaly pushes an updated list to anyone observing this

    private final RecipeRepository repository;
    private final LiveData<List<FavoriteRecipeEntity>> favorites;

    public FavouritesViewModel(@NonNull Application application) {
        super(application);
        this.repository = new RecipeRepository(application);
        this.favorites = repository.getFavorites();// grab the reactive livedata once room handles updates from here on
    }

    public LiveData<List<FavoriteRecipeEntity>> getFavorites() {
        return favorites;
    }// live list of saved recipes updates whenever room changes

    public void removeFavorite(String mealId) {   // delete by id the repository sends it to the background executor then room pushes the updated list through the livedata above automatically
        repository.deleteFavoriteById(mealId);
    }
}
