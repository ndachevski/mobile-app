package com.foodis.recipies.data.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface PlannedMealDao {   // the dao for the planned meals table it has three operations insert delete by row id and a reactive query sorted by date then by insertion order within each date we delete by row id and not meal id cuz the same meal can be planned on multiple dates

    @Insert
    void insert(PlannedMealEntity meal);// insert a planned meal room fills in the auto generated id

    @Query("DELETE FROM planned_meals WHERE id = :id")
    void deleteById(long id);// delete a specific planned meal occurence by its row id

    @Query("SELECT * FROM planned_meals ORDER BY dateMillis ASC, id ASC")
    LiveData<List<PlannedMealEntity>> getAllPlannedMeals();// reactive list for the planner screen sorted by date then insertion order
}
