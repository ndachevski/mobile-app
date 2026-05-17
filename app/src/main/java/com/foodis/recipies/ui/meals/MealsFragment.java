package com.foodis.recipies.ui.meals;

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
import com.foodis.recipies.databinding.FragmentMealsBinding;
import com.foodis.recipies.ui.MainActivity;
import com.foodis.recipies.utils.Constants;
import com.foodis.recipies.utils.SettingsUtils;
import com.foodis.recipies.utils.StateRenderer;
import com.foodis.recipies.utils.UiState;

import java.util.List;

public class MealsFragment extends Fragment {   // meals list screen it shows either meals in a given category or search results the mode argument and title come in through bundle args the standard way to pass params to a fragment cuz the system recreates fragments using the default constructor and args are preserved automatically

    private FragmentMealsBinding binding;
    private MealsViewModel viewModel;
    private MealAdapter adapter;
    private StateRenderer stateRenderer;

    public static MealsFragment newInstance(MealsViewModel.Mode mode, String argument, String title) {   // factory method creates fragment with the right args already attached we use constants for keys so a typo fails at compile time and not silently at runtime
        MealsFragment fragment = new MealsFragment();
        Bundle args = new Bundle();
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
        binding = FragmentMealsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Bundle args = requireArguments();// requireArguments throws if args are missing safe here cuz newInstance is the only public way to create this fragment
        MealsViewModel.Mode mode = MealsViewModel.Mode.valueOf(args.getString(Constants.ARG_MODE));
        String argument = args.getString(Constants.ARG_CATEGORY);
        String title = args.getString(Constants.ARG_TITLE);

        binding.toolbar.setTitle(title);
        binding.toolbar.setNavigationOnClickListener(v ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed());// toolbar back arrow pops the backstack

        viewModel = new ViewModelProvider(this).get(MealsViewModel.class);
        stateRenderer = new StateRenderer(binding.stateView, binding.recyclerMeals);

        adapter = new MealAdapter(meal ->
                ((MainActivity) requireActivity()).openDetail(meal.getIdMeal()));// 2 column grid feels more cookbook like than a tall single column
        binding.recyclerMeals.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.recyclerMeals.setHasFixedSize(true);
        binding.recyclerMeals.setAdapter(adapter);

        stateRenderer.setRetryListener(v -> viewModel.load());
        stateRenderer.setSettingsListener(v -> SettingsUtils.openWifiSettings(requireContext()));

        viewModel.getState().observe(getViewLifecycleOwner(), this::render);
        viewModel.start(mode, argument);
    }

    private void render(UiState<List<MealDto>> state) {   // one case per uistate status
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
