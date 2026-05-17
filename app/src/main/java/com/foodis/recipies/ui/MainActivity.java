package com.foodis.recipies.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.foodis.recipies.R;
import com.foodis.recipies.databinding.ActivityMainBinding;
import com.foodis.recipies.ui.browse.BrowseFragment;
import com.foodis.recipies.ui.detail.DetailFragment;
import com.foodis.recipies.ui.favourites.FavouritesFragment;
import com.foodis.recipies.ui.meals.MealsFragment;
import com.foodis.recipies.ui.meals.MealsViewModel;
import com.foodis.recipies.ui.planner.AddMealFragment;
import com.foodis.recipies.ui.planner.AddMealMealsFragment;
import com.foodis.recipies.ui.planner.PlannerFragment;

public class MainActivity extends AppCompatActivity {   // the one and only activity the whole app runs inside this single host it has three jobs hosting the fragment container driving the bottom nav and exposing helper methods that fragments use to navigate forward

    private static final String ADD_MEAL_BACKSTACK = "add_meal_flow";// named backstack entry for the add meal flow popping this inclusive removes the whole flow AddMealFragment and any AddMealMealsFragment on top in one shot

    private ActivityMainBinding binding;// view binding gives typed access to views without findViewByid

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());// inflate layout and set as content view

        if (savedInstanceState == null) {
            switchRoot(new BrowseFragment());
        }// only add the fragment on first creation cuz after rotation the fragment manager restores it from savedInstanceState automatically

        binding.bottomNavigation.setOnItemSelectedListener(item -> {   // bottom nav taps swap between the top level tabs
            int id = item.getItemId();
            if (id == R.id.nav_browse) {
                switchRoot(new BrowseFragment());
                return true;
            } else if (id == R.id.nav_planner) {
                switchRoot(new PlannerFragment());
                return true;
            } else if (id == R.id.nav_favourites) {
                switchRoot(new FavouritesFragment());
                return true;
            }
            return false;
        });
    }

    private void switchRoot(Fragment fragment) {   // swap to a new root fragment and clear any screens already on the back stack tapping a tab should always land at the top of that tab and not drop u back into whatever u were looking at three screens deep before
        getSupportFragmentManager().popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.nav_host_container, fragment)
                .commit();
    }

    public void openMeals(MealsViewModel.Mode mode, String argument, String title) {
        navigateForward(MealsFragment.newInstance(mode, argument, title));
    }// push the meals screen it can be a category list or search results

    public void openDetail(String mealId) {
        navigateForward(DetailFragment.newInstance(mealId));
    }// push the recipe detail screen

    public void openAddMeal(long dateMillis) {   // push the add meal entry screen from the planner fab it uses a named backstack entry so the whole planning flow can be popped at once via popToPlanner
        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.nav_host_container, AddMealFragment.newInstance(dateMillis))
                .addToBackStack(ADD_MEAL_BACKSTACK)
                .commit();
    }

    public void openAddMealMeals(long dateMillis,
                                 com.foodis.recipies.ui.meals.MealsViewModel.Mode mode,
                                 String argument,
                                 String title) {
        navigateForward(AddMealMealsFragment.newInstance(dateMillis, mode, argument, title));
    }// second step in the add meal flow the meal grid screen

    public void popToPlanner() {   // pop the entire add meal flow off the backstack jumping straight back to the planner
        getSupportFragmentManager().popBackStack(
                ADD_MEAL_BACKSTACK, FragmentManager.POP_BACK_STACK_INCLUSIVE);
    }

    private void navigateForward(Fragment fragment) {   // push a fragment onto the back stack so the system back button pops back to previous screen
        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.nav_host_container, fragment)
                .addToBackStack(null)
                .commit();
    }
}
