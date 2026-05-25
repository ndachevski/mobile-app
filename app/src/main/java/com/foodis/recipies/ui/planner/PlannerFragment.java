package com.foodis.recipies.ui.planner;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.foodis.recipies.R;
import com.foodis.recipies.databinding.FragmentPlannerBinding;
import com.foodis.recipies.ui.MainActivity;
import com.foodis.recipies.utils.DateUtil;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.snackbar.Snackbar;

public class PlannerFragment extends Fragment {   // meal planner screen single day view over real calendar dates there are three ways to navigate dates the prev and next arrows for prev or next day and u can tap the date label to jump anywhere via MaterialDatePicker the plus fab opens the add meal flow with the currently viewed date carried along and the selected date lives in the viewmodel as midnight utc millis so it survives rotation

    private static final String DATE_PICKER_TAG = "planner_date_picker";// tag for the materialdatepicker

    private FragmentPlannerBinding binding;
    private PlannerViewModel viewModel;
    private PlannerAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentPlannerBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(PlannerViewModel.class);

        // recyclerview
        adapter = new PlannerAdapter(
                meal -> ((MainActivity) requireActivity()).openDetail(meal.getMealId()),// tap card re-opens the recipe in DetailFragment
                meal -> {   // tap remove icon deletes and confirms with snackbar
                    viewModel.removePlannedMeal(meal.getId());
                    Snackbar.make(binding.getRoot(),
                            R.string.removed_from_plan, Snackbar.LENGTH_SHORT).show();
                });
        binding.recyclerPlanner.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerPlanner.setAdapter(adapter);

        // date navigator
        binding.buttonPrevDay.setOnClickListener(v -> viewModel.previousDay());
        binding.buttonNextDay.setOnClickListener(v -> viewModel.nextDay());
        binding.layoutSelectedDate.setOnClickListener(v -> showDatePicker());// tap the date label to jump to any date via the full calendar picker

        // fab
        binding.fabAddMeal.setOnClickListener(v -> {
            Long date = viewModel.getSelectedDate().getValue();
            long millis = date == null ? DateUtil.todayUtcMillis() : date;
            ((MainActivity) requireActivity()).openAddMeal(millis);
        });

        // observers
        viewModel.getSelectedDate().observe(getViewLifecycleOwner(), this::renderSelectedDate);
        viewModel.getMealsForSelectedDate().observe(getViewLifecycleOwner(), meals -> {
            adapter.submitList(meals);
            updateEmptyStates();
        });
        viewModel.getHasAnyMeals().observe(getViewLifecycleOwner(), any -> updateEmptyStates());
    }

    private void renderSelectedDate(long millis) {   // update day name full date subtitle and the per day empty state message
        binding.textSelectedDay.setText(DateUtil.formatDayName(millis));
        binding.textSelectedDate.setText(DateUtil.formatLongDate(millis));
        binding.textEmptyDay.setText(getString(
                R.string.planner_empty_day, DateUtil.formatShortDate(millis)));
    }

    private void updateEmptyStates() {   // three cases planner totally empty shows big empty state plan has meals but not today shows smaller per day hint and normal shows the list
        boolean planHasMeals = Boolean.TRUE.equals(viewModel.getHasAnyMeals().getValue());
        boolean dateHasMeals = viewModel.getMealsForSelectedDate().getValue() != null
                && !viewModel.getMealsForSelectedDate().getValue().isEmpty();

        if (!planHasMeals) {
            binding.recyclerPlanner.setVisibility(View.GONE);
            binding.emptyStateDay.setVisibility(View.GONE);
            binding.emptyStateAll.setVisibility(View.VISIBLE);
        } else if (!dateHasMeals) {
            binding.recyclerPlanner.setVisibility(View.GONE);
            binding.emptyStateDay.setVisibility(View.VISIBLE);
            binding.emptyStateAll.setVisibility(View.GONE);
        } else {
            binding.recyclerPlanner.setVisibility(View.VISIBLE);
            binding.emptyStateDay.setVisibility(View.GONE);
            binding.emptyStateAll.setVisibility(View.GONE);
        }
    }

    private void showDatePicker() {   // open the full calendar picker so user can jump to any month and year the result comes back as midnight utc millis exactly what the viewmodel expects
        Long current = viewModel.getSelectedDate().getValue();
        long initialSelection = current != null ? current : DateUtil.todayUtcMillis();// default picker to current date so it doesnt open on jan 1 1970

        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.planner_pick_date_title)
                .setSelection(initialSelection)
                .build();

        picker.addOnPositiveButtonClickListener(viewModel::setSelectedDate);

        picker.show(getChildFragmentManager(), DATE_PICKER_TAG);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding.recyclerPlanner.setAdapter(null);
        binding = null;
    }
}
