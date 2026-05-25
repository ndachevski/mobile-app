package com.foodis.recipies.ui.planner;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.foodis.recipies.R;
import com.foodis.recipies.data.db.PlannedMealEntity;
import com.foodis.recipies.databinding.ItemPlannerMealBinding;

public class PlannerAdapter extends ListAdapter<PlannedMealEntity, PlannerAdapter.MealViewHolder> {   // recyclerview adapter for the planner screen it shows meals for a single day the fragment filters down to the selected day before submitting here so this adapter doesnt need to know about dates at all two interactions tap the card to open recipe and tap remove icon to delete

    public interface OnPlannedMealClickListener {
        void onClick(PlannedMealEntity meal);
    }

    public interface OnPlannedMealRemoveListener {
        void onRemove(PlannedMealEntity meal);
    }

    private final OnPlannedMealClickListener clickListener;
    private final OnPlannedMealRemoveListener removeListener;

    public PlannerAdapter(OnPlannedMealClickListener clickListener,
                          OnPlannedMealRemoveListener removeListener) {
        super(DIFF_CALLBACK);
        this.clickListener = clickListener;
        this.removeListener = removeListener;
    }

    // compare by row id primary key then by name and servings for content changes
    private static final DiffUtil.ItemCallback<PlannedMealEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<PlannedMealEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull PlannedMealEntity a, @NonNull PlannedMealEntity b) {
                    return a.getId() == b.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull PlannedMealEntity a, @NonNull PlannedMealEntity b) {
                    return a.getServings() == b.getServings()
                            && a.getMealName() != null
                            && a.getMealName().equals(b.getMealName());
                }
            };

    @NonNull
    @Override
    public MealViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPlannerMealBinding binding = ItemPlannerMealBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new MealViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MealViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class MealViewHolder extends RecyclerView.ViewHolder {   // one planned meal card thumbnail name servings count remove button
        private final ItemPlannerMealBinding binding;

        MealViewHolder(ItemPlannerMealBinding binding) {
            super(binding.getRoot());
            this.binding = binding;

            binding.getRoot().setOnClickListener(v -> {   // tap card re-opens recipe
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    clickListener.onClick(getItem(pos));
                }
            });

            binding.buttonRemovePlanned.setOnClickListener(v -> {   // tap remove deletes this planned meal
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    removeListener.onRemove(getItem(pos));
                }
            });
        }

        void bind(PlannedMealEntity meal) {
            binding.textPlannedMealName.setText(meal.getMealName());

            // plurals "1 serving" vs "3 servings" android picks the right form for the locale
            binding.textPlannedMealServings.setText(
                    binding.getRoot().getResources().getQuantityString(
                            R.plurals.servings_count,
                            meal.getServings(),
                            meal.getServings()));

            Glide.with(binding.imagePlannedMeal.getContext())
                    .load(meal.getMealImageUrl())
                    .placeholder(R.drawable.ic_placeholder_meal)
                    .error(R.drawable.ic_placeholder_meal)
                    .into(binding.imagePlannedMeal);
        }
    }
}
