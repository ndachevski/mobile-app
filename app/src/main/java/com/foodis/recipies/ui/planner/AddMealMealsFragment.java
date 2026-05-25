package com.foodis.recipies.ui.planner;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.foodis.recipies.R;
import com.foodis.recipies.data.model.MealDto;
import com.foodis.recipies.data.repository.RecipeRepository;
import com.foodis.recipies.databinding.FragmentAddMealMealsBinding;
import com.foodis.recipies.ui.MainActivity;
import com.foodis.recipies.ui.meals.MealAdapter;
import com.foodis.recipies.ui.meals.MealsViewModel;
import com.foodis.recipies.utils.Constants;
import com.foodis.recipies.utils.DateUtil;
import com.foodis.recipies.utils.SettingsUtils;
import com.foodis.recipies.utils.StateRenderer;
import com.foodis.recipies.utils.UiState;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public class AddMealMealsFragment extends Fragment {   // second step of the add meal flow from the planner fab same meal grid as MealsFragment but tapping a meal opens the multi date dialog with the planner current date pre selected on confirm it saves one row per date and pops the whole add meal flow off the backstack it reuses MealsViewModel for the data and each fragment gets its own instance so theres no state leakage with the regular browse meals flow

    private FragmentAddMealMealsBinding binding;
    private MealsViewModel viewModel;
    private MealAdapter adapter;
    private StateRenderer stateRenderer;

    private long dateMillis;
    private RecipeRepository repository;// direct repo handle only used here for the one shot addtoplan writes

    public static AddMealMealsFragment newInstance(long dateMillis,
                                                   MealsViewModel.Mode mode,
                                                   String argument,
                                                   String title) {
        AddMealMealsFragment fragment = new AddMealMealsFragment();
        Bundle args = new Bundle();
        args.putLong(Constants.ARG_DATE_MILLIS, dateMillis);
        args.putString(Constants.ARG_MODE, mode.name());
        args.putString(Constants.ARG_CATEGORY, argument);
        args.putString(Constants.ARG_TITLE, title);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAddMealMealsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Bundle args = requireArguments();
        dateMillis = args.getLong(Constants.ARG_DATE_MILLIS, DateUtil.todayUtcMillis());
        MealsViewModel.Mode mode = MealsViewModel.Mode.valueOf(args.getString(Constants.ARG_MODE));
        String argument = args.getString(Constants.ARG_CATEGORY);
        String title = args.getString(Constants.ARG_TITLE);

        binding.toolbar.setTitle(title);
        binding.toolbar.setNavigationOnClickListener(v ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed());

        repository = new RecipeRepository(requireContext());

        viewModel = new ViewModelProvider(this).get(MealsViewModel.class);
        stateRenderer = new StateRenderer(binding.stateView, binding.recyclerMeals);

        adapter = new MealAdapter(this::showAddToPlanDialog);
        binding.recyclerMeals.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.recyclerMeals.setHasFixedSize(true);
        binding.recyclerMeals.setAdapter(adapter);

        stateRenderer.setRetryListener(v -> viewModel.load());
        stateRenderer.setSettingsListener(v -> SettingsUtils.openWifiSettings(requireContext()));

        viewModel.getState().observe(getViewLifecycleOwner(), this::render);
        viewModel.start(mode, argument);
    }

    private void showAddToPlanDialog(MealDto meal) {   // open the multi date dialog with the planner date pre selected on confirm save one row per chosen date then pop back to the planner
        MultiDateDialog.show(this, dateMillis, (dates, servings) -> {
            for (Long date : dates) {
                repository.insertPlannedMeal(
                        meal.getIdMeal(),
                        meal.getStrMeal(),
                        meal.getStrMealThumb(),
                        date,
                        servings);
            }
            // anchor snackbar to activity root so it survives the backstack pop that follows
            String msg = getResources().getQuantityString(
                    R.plurals.added_to_plan_count, dates.size(), dates.size());
            Snackbar.make(
                    requireActivity().findViewById(android.R.id.content),
                    msg, Snackbar.LENGTH_SHORT).show();
            ((MainActivity) requireActivity()).popToPlanner();
        });
    }

    private void render(UiState<List<MealDto>> state) {   // standard uistate switch
        switch (state.getStatus()) {
            case LOADING:
                stateRenderer.showLoading();
                break;
            case SUCCESS:
                adapter.submitList(state.getData());
                stateRenderer.showContent();
                break;
            case EMPTY:
                stateRenderer.showEmpty(getString(R.string.empty_results));
                break;
            case OFFLINE:
                stateRenderer.showOffline(getString(R.string.offline_body));
                break;
            case ERROR:
                stateRenderer.showError(getString(R.string.error_generic));
                break;
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding.recyclerMeals.setAdapter(null);
        binding = null;
    }
}
