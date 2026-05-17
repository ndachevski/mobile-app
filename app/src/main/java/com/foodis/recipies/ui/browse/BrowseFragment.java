package com.foodis.recipies.ui.browse;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.foodis.recipies.R;
import com.foodis.recipies.databinding.FragmentBrowseBinding;
import com.foodis.recipies.ui.MainActivity;
import com.foodis.recipies.ui.meals.MealsViewModel;
import com.foodis.recipies.utils.SettingsUtils;
import com.foodis.recipies.utils.StateRenderer;
import com.foodis.recipies.utils.UiState;

public class BrowseFragment extends Fragment {   // the browse screen the home tab it shows a search bar at the top and a scrollable list of meal categories below this fragment is deliberately thin it just inflates wires clicks observes viewmodel and renders there is no network or database code in here

    private FragmentBrowseBinding binding;
    private BrowseViewModel viewModel;
    private CategoryAdapter adapter;
    private StateRenderer stateRenderer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentBrowseBinding.inflate(inflater, container, false);// inflate via view binding
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(BrowseViewModel.class);// scoped to this fragment so it survives rotation

        stateRenderer = new StateRenderer(binding.stateView, binding.recyclerCategories);// staterenderer owns the loading error offline empty overlay and the content view it reveals on success is the category recyclerview

        // recyclerview setup
        adapter = new CategoryAdapter(category ->
                ((MainActivity) requireActivity()).openMeals(
                        MealsViewModel.Mode.CATEGORY,
                        category.getStrCategory(),
                        category.getStrCategory()));// tap a category opens the meals screen in category mode
        binding.recyclerCategories.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerCategories.setHasFixedSize(true);// small perf hint cuz rows dont change height
        binding.recyclerCategories.setAdapter(adapter);

        stateRenderer.setRetryListener(v -> viewModel.loadCategories());// retry re-requests categories
        stateRenderer.setSettingsListener(v -> SettingsUtils.openWifiSettings(requireContext()));// settings takes user to wifi settings

        // search bar two ways to submit either button tap or pressing the search action key on the keyboard
        binding.searchButton.setOnClickListener(v -> submitSearch());
        binding.searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                submitSearch();
                return true;
            }
            return false;
        });

        viewModel.getState().observe(getViewLifecycleOwner(), this::render);// getViewLifecycleOwner not "this" cuz the observer is removed when the view is destroyed and that prevents leaks and duplicate callbacks after rotation

        viewModel.loadCategoriesIfNeeded();// kick off the initial load or retry if previous attempt failed
    }

    private void submitSearch() {   // validate the search field and navigate to meals screen in search mode the error shows inline under the field via TextInputLayout setError
        String query = binding.searchEditText.getText() == null
                ? "" : binding.searchEditText.getText().toString().trim();
        if (TextUtils.isEmpty(query)) {
            binding.searchInputLayout.setError(getString(R.string.search_hint));
            return;
        }
        binding.searchInputLayout.setError(null);
        hideKeyboard();
        ((MainActivity) requireActivity()).openMeals(MealsViewModel.Mode.SEARCH, query, query);
    }

    private void hideKeyboard() {   // programmatically dismiss the soft keyboard
        InputMethodManager imm = (InputMethodManager)
                requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(binding.searchEditText.getWindowToken(), 0);
        }
    }

    private void render(UiState<java.util.List<com.foodis.recipies.data.model.CategoryDto>> state) {   // turn the current uistate into pixels one case per status
        switch (state.getStatus()) {
            case LOADING:
                stateRenderer.showLoading();
                break;
            case SUCCESS:
                adapter.submitList(state.getData());// submitList and diffutil figures out which rows changed and animates the diff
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
        binding.recyclerCategories.setAdapter(null);
        binding = null;
    }// null out adapter and binding so we dont leak views
}
