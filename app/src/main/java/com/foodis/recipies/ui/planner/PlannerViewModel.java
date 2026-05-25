package com.foodis.recipies.ui.planner;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.foodis.recipies.data.db.PlannedMealEntity;
import com.foodis.recipies.data.repository.RecipeRepository;
import com.foodis.recipies.utils.DateUtil;

import java.util.ArrayList;
import java.util.List;

public class PlannerViewModel extends AndroidViewModel {   // viewmodel for the planner screen it has three pieces of livedata state selectedDateMillis is which calendar date the user is viewing it defaults to today mealsForSelectedDate is derived its only the meals matching the selected date and hasAnyMeals is also derived its whether the planner is completely empty across all dates both derived values use MediatorLiveData so they recompute whenever either input changes

    private final RecipeRepository repository;

    private final MutableLiveData<Long> selectedDateMillis =
            new MutableLiveData<>(DateUtil.todayUtcMillis());// midnight utc millis of the calendar date currently shown on screen

    private final LiveData<List<PlannedMealEntity>> allMeals;// full room backed list sorted by date then insertion order

    private final MediatorLiveData<List<PlannedMealEntity>> mealsForSelectedDate = new MediatorLiveData<>();// filtered down to just the meals matching the selected date

    private final MediatorLiveData<Boolean> hasAnyMeals = new MediatorLiveData<>();// true if anything is planned on any date drives the big empty state

    public PlannerViewModel(@NonNull Application application) {
        super(application);
        this.repository = new RecipeRepository(application);
        this.allMeals = repository.getPlannedMeals();

        // re-filter whenever either input changes room pushes new list or user changes date
        mealsForSelectedDate.addSource(allMeals, meals -> recomputeFilteredList());
        mealsForSelectedDate.addSource(selectedDateMillis, date -> recomputeFilteredList());

        // hasAnyMeals only depends on the full list
        hasAnyMeals.addSource(allMeals, meals ->
                hasAnyMeals.setValue(meals != null && !meals.isEmpty()));
    }

    // public livedata accessors used by the fragment

    public LiveData<Long> getSelectedDate() {
        return selectedDateMillis;
    }

    public LiveData<List<PlannedMealEntity>> getMealsForSelectedDate() {
        return mealsForSelectedDate;
    }

    public LiveData<Boolean> getHasAnyMeals() {
        return hasAnyMeals;
    }

    // date navigation

    public void setSelectedDate(long millis) {   // jump directly to a date from the MaterialDatePicker normalise to midnight utc defensively cuz the picker should return midnight already but just in case
        long normalised = DateUtil.atMidnightUtc(millis);
        Long current = selectedDateMillis.getValue();
        if (current == null || current != normalised) {
            selectedDateMillis.setValue(normalised);
        }
    }

    public void nextDay() {   // move one day forward no boundary cuz calendar dates are unbounded
        Long current = selectedDateMillis.getValue();
        long base = current == null ? DateUtil.todayUtcMillis() : current;
        selectedDateMillis.setValue(DateUtil.plusDays(base, 1));
    }

    public void previousDay() {   // move one day backward
        Long current = selectedDateMillis.getValue();
        long base = current == null ? DateUtil.todayUtcMillis() : current;
        selectedDateMillis.setValue(DateUtil.plusDays(base, -1));
    }

    // mutations

    public void removePlannedMeal(long id) {   // delete a planned meal occurence by its row id
        repository.deletePlannedMealById(id);
    }

    // private helpers

    private void recomputeFilteredList() {   // filter allMeals to just the meals matching the selected date called via mediatorlivedata whenever either allMeals or selectedDateMillis changes
        Long date = selectedDateMillis.getValue();
        List<PlannedMealEntity> source = allMeals.getValue();
        if (date == null || source == null) {
            mealsForSelectedDate.setValue(new ArrayList<>());
            return;
        }
        List<PlannedMealEntity> filtered = new ArrayList<>();
        for (PlannedMealEntity meal : source) {
            if (meal.getDateMillis() == date) {
                filtered.add(meal);
            }
        }
        mealsForSelectedDate.setValue(filtered);
    }
}
