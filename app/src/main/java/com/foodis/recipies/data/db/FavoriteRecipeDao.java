package com.foodis.recipies.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface FavoriteRecipeDao {   // the dao for the favourites table room generates all the actual sql at build time based on the annotations and we just declare what we want so room provides the implementation for us

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(FavoriteRecipeEntity recipe);// insert a favourite IGNORE means if a row with the same mealId already exists it just does nothing instead of crashing and thats what prevents duplicate saves

    @Delete
    void delete(FavoriteRecipeEntity recipe);// delete by entity its not actaully called anywhere in the app right now but the brief asked for @Delete in the dao so its kept here

    @Query("DELETE FROM favorite_recipes WHERE mealId = :mealId")
    void deleteById(String mealId);// delete by id its easier when u only have the id and not the full entity object

    @Query("SELECT * FROM favorite_recipes ORDER BY mealName ASC")
    LiveData<List<FavoriteRecipeEntity>> getAllFavorites();// room runs this on a background thread and it also re-runs it automatically whenever the table changes so fragments just observe and get updates for free

    @Query("SELECT COUNT(*) FROM favorite_recipes WHERE mealId = :mealId")
    int countById(String mealId);// synchronous check it returns 1 if the meal is saved or 0 if not and it must be called from a background thread
}
