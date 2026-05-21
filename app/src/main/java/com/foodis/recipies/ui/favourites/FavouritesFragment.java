package com.foodis.recipies.ui.favourites;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.foodis.recipies.databinding.FragmentFavouritesBinding;
import com.foodis.recipies.ui.MainActivity;
import com.google.android.material.snackbar.Snackbar;
import com.foodis.recipies.R;

public class FavouritesFragment extends Fragment {   // favourites screen second bottom nav tab it shows saved recipes from room tap a row to open and tap the remove icon to delete theres no staterenderer needed here cuz room serves data straight off disk and there are no loading error offline states to handle it never fails in a way the user can retry

    private FragmentFavouritesBinding binding;
    private FavouritesViewModel viewModel;
    private FavoriteAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFavouritesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(FavouritesViewModel.class);

        adapter = new FavoriteAdapter(new FavoriteAdapter.OnFavoriteListener() {   // adapter handles both "open this recipe" and "remove this recipe"
            @Override
            public void onFavoriteClick(com.foodis.recipies.data.db.FavoriteRecipeEntity favorite) {
                ((MainActivity) requireActivity()).openDetail(favorite.getMealId());// re-fetch full details by id the detail screen shows offline state if no connection
            }

            @Override
            public void onRemoveClick(com.foodis.recipies.data.db.FavoriteRecipeEntity favorite) {
                viewModel.removeFavorite(favorite.getMealId());// delete through viewmodel then repository then executor
                Snackbar.make(binding.getRoot(), R.string.removed_from_favourites,
                        Snackbar.LENGTH_SHORT).show();
            }
        });
        binding.recyclerFavourites.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerFavourites.setHasFixedSize(true);
        binding.recyclerFavourites.setAdapter(adapter);

        viewModel.getFavorites().observe(getViewLifecycleOwner(), favorites -> {   // observe the room livedata and toggle between list and empty state on every change
            adapter.submitList(favorites);
            boolean empty = favorites == null || favorites.isEmpty();
            binding.emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.recyclerFavourites.setVisibility(empty ? View.GONE : View.VISIBLE);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding.recyclerFavourites.setAdapter(null);
        binding = null;
    }
}
