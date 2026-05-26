package com.foodis.recipies.ui.detail;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.foodis.recipies.R;
import com.foodis.recipies.data.model.Ingredient;
import com.foodis.recipies.data.model.MealDetailsDto;
import com.foodis.recipies.databinding.FragmentDetailBinding;
import com.foodis.recipies.databinding.ItemIngredientBinding;
import com.foodis.recipies.ui.planner.MultiDateDialog;
import com.foodis.recipies.utils.Constants;
import com.foodis.recipies.utils.SettingsUtils;
import com.foodis.recipies.utils.StateRenderer;
import com.foodis.recipies.utils.UiState;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public class DetailFragment extends Fragment {   // recipe detail screen it shows meal image name category and area chips instructions ingredients and three action buttons at the bottom 1 save or remove favourite the text and icon flip based on current saved state 2 add to plan opens multi date dialog to pick one or more dates 3 share fires ACTION_SEND with the recipe name and url two livedata streams feed the screen one for the recipe load state and one for the favourite toggle

    private FragmentDetailBinding binding;
    private DetailViewModel viewModel;
    private StateRenderer stateRenderer;

    public static DetailFragment newInstance(String mealId) {
        DetailFragment fragment = new DetailFragment();
        Bundle args = new Bundle();
        args.putString(Constants.ARG_MEAL_ID, mealId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        String mealId = requireArguments().getString(Constants.ARG_MEAL_ID);

        binding.toolbar.setNavigationOnClickListener(v ->
                requireActivity().getOnBackPressedDispatcher().onBackPressed());

        viewModel = new ViewModelProvider(this).get(DetailViewModel.class);
        stateRenderer = new StateRenderer(binding.stateView, binding.contentScroll);

        stateRenderer.setRetryListener(v -> viewModel.load());
        stateRenderer.setSettingsListener(v -> SettingsUtils.openWifiSettings(requireContext()));

        binding.buttonFavourite.setOnClickListener(v -> {   // capture weather it was favourited BEFORE toggling so we know which snackbar to show
            boolean wasFavorite = Boolean.TRUE.equals(viewModel.getFavorite().getValue());
            viewModel.toggleFavorite();
            int msg = wasFavorite ? R.string.removed_from_favourites : R.string.saved_to_favourites;
            Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_SHORT).show();
        });

        binding.buttonShare.setOnClickListener(v -> shareRecipe());

        binding.buttonAddToPlan.setOnClickListener(v -> showAddToPlanFlow());

        viewModel.getState().observe(getViewLifecycleOwner(), this::render);
        viewModel.getFavorite().observe(getViewLifecycleOwner(), this::renderFavorite);

        viewModel.start(mealId);
    }

    private void render(UiState<MealDetailsDto> state) {   // render the recipe load state revealing success also shows the action buttons
        switch (state.getStatus()) {
            case LOADING:
                stateRenderer.showLoading();
                break;
            case SUCCESS:
                bindMeal(state.getData());
                stateRenderer.showContent();
                break;
            case OFFLINE:
                stateRenderer.showOffline(getString(R.string.offline_body));
                break;
            case ERROR:
            case EMPTY:
                stateRenderer.showError(getString(R.string.error_detail));
                break;
        }
    }

    private void bindMeal(MealDetailsDto meal) {   // populate all views from the loaded meal object
        binding.textMealName.setText(meal.getStrMeal());
        Glide.with(this)
                .load(meal.getStrMealThumb())
                .placeholder(R.drawable.ic_placeholder_meal)
                .error(R.drawable.ic_placeholder_meal)
                .into(binding.imageMeal);

        bindChip(binding.chipCategory, meal.getStrCategory());
        bindChip(binding.chipArea, meal.getStrArea());

        binding.textInstructions.setText(
                meal.getStrInstructions() == null ? "" : meal.getStrInstructions().trim());

        // inflate one row per ingredient theres no recyclerview here cuz the count is always small max 20
        binding.ingredientsContainer.removeAllViews();
        List<Ingredient> ingredients = meal.getIngredients();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        for (Ingredient ingredient : ingredients) {
            ItemIngredientBinding row = ItemIngredientBinding.inflate(
                    inflater, binding.ingredientsContainer, false);
            row.textIngredientName.setText(ingredient.getName());
            row.textIngredientMeasure.setText(ingredient.getMeasure());
            binding.ingredientsContainer.addView(row.getRoot());
        }
    }

    private void bindChip(com.google.android.material.chip.Chip chip, String text) {
        if (TextUtils.isEmpty(text)) {
            chip.setVisibility(View.GONE);
        } else {
            chip.setVisibility(View.VISIBLE);
            chip.setText(text);
        }
    }

    private void renderFavorite(Boolean isFavorite) {   // flip the favourite button label and icon based on weather its currently saved
        if (Boolean.TRUE.equals(isFavorite)) {
            binding.buttonFavourite.setText(R.string.remove_from_favourites);
            binding.buttonFavourite.setIconResource(R.drawable.ic_favourite);// filled heart
        } else {
            binding.buttonFavourite.setText(R.string.save_to_favourites);
            binding.buttonFavourite.setIconResource(R.drawable.ic_favourite_border);// outline heart
        }
    }

    private void showAddToPlanFlow() {   // open the date and servings dialog passing null for initial date cuz the detail screen has no implicit current date and the user picks fresh from scratch
        if (viewModel.getCurrentMeal() == null) {
            return;
        }
        MultiDateDialog.show(this, null, (dates, servings) -> {
            viewModel.addToPlan(dates, servings);
            String msg = getResources().getQuantityString(
                    R.plurals.added_to_plan_count, dates.size(), dates.size());// plural snackbar "added to plan" for one date or "added to 3 dates" for more
            Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_SHORT).show();
        });
    }

    private void shareRecipe() {   // build and fire a share intent it uses strSource if the recipe has one and otherwise falls back to the themealdb recipe page url
        MealDetailsDto meal = viewModel.getCurrentMeal();
        if (meal == null) {
            return;
        }
        String url = !TextUtils.isEmpty(meal.getStrSource())
                ? meal.getStrSource()
                : Constants.MEAL_PAGE_URL + meal.getIdMeal();
        String text = "Check out this recipe: " + meal.getStrMeal()
                + "\n" + url
                + "\nSource: TheMealDB";

        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.setType("text/plain");
        sendIntent.putExtra(Intent.EXTRA_SUBJECT, meal.getStrMeal());
        sendIntent.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(sendIntent, getString(R.string.share_chooser_title)));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
