package com.foodis.recipies.ui.meals;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.foodis.recipies.R;
import com.foodis.recipies.data.model.MealDto;
import com.foodis.recipies.databinding.ItemMealBinding;

public class MealAdapter extends ListAdapter<MealDto, MealAdapter.MealViewHolder> {   // recyclerview adapter for the meals grid for both category view and search results it uses listadapter and diffutil and is bound against MealDto and the item_meal.xml layout

    public interface OnMealClickListener {
        void onMealClick(MealDto meal);
    }

    private final OnMealClickListener listener;

    public MealAdapter(OnMealClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    // compare by id first then by name for content changes
    private static final DiffUtil.ItemCallback<MealDto> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<MealDto>() {
                @Override
                public boolean areItemsTheSame(@NonNull MealDto a, @NonNull MealDto b) {
                    return a.getIdMeal() != null && a.getIdMeal().equals(b.getIdMeal());
                }

                @Override
                public boolean areContentsTheSame(@NonNull MealDto a, @NonNull MealDto b) {
                    return a.getStrMeal() != null && a.getStrMeal().equals(b.getStrMeal());
                }
            };

    @NonNull
    @Override
    public MealViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMealBinding binding = ItemMealBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new MealViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MealViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class MealViewHolder extends RecyclerView.ViewHolder {   // one meal cell viewholder pattern

        private final ItemMealBinding binding;

        MealViewHolder(ItemMealBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            binding.getRoot().setOnClickListener(v -> {
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onMealClick(getItem(pos));
                }
            });
        }

        void bind(MealDto meal) {
            binding.textMealName.setText(meal.getStrMeal());
            Glide.with(binding.imageMeal.getContext())
                    .load(meal.getStrMealThumb())
                    .placeholder(R.drawable.ic_placeholder_meal)
                    .error(R.drawable.ic_placeholder_meal)
                    .into(binding.imageMeal);// same glide pattern as CategoryAdapter async cached and recyclerview safe
        }
    }
}
