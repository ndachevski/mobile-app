package com.foodis.recipies.ui.browse;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.foodis.recipies.R;
import com.foodis.recipies.data.model.CategoryDto;
import com.foodis.recipies.databinding.ItemCategoryBinding;

public class CategoryAdapter extends ListAdapter<CategoryDto, CategoryAdapter.CategoryViewHolder> {   // recyclerview adapter for the category list on the browse screen it uses ListAdapter and DiffUtil so we can call submitList and let diffutil handle the diff animations and there are no manual notifyItemChanged calls needed

    public interface OnCategoryClickListener {
        void onCategoryClick(CategoryDto category);
    }// click contract the fragment implements this

    private final OnCategoryClickListener listener;

    public CategoryAdapter(OnCategoryClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    // tells diffutil how to compare two categories areItemsTheSame checks if its the same logical row by id and areContentsTheSame checks if anything visible actually changed
    private static final DiffUtil.ItemCallback<CategoryDto> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<CategoryDto>() {
                @Override
                public boolean areItemsTheSame(@NonNull CategoryDto a, @NonNull CategoryDto b) {
                    return a.getIdCategory() != null && a.getIdCategory().equals(b.getIdCategory());
                }

                @Override
                public boolean areContentsTheSame(@NonNull CategoryDto a, @NonNull CategoryDto b) {
                    return a.getStrCategory() != null && a.getStrCategory().equals(b.getStrCategory());
                }
            };

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {   // inflate item_category.xml and wrap it in a viewholder
        ItemCategoryBinding binding = ItemCategoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CategoryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        holder.bind(getItem(position));
    }// delegate to the viewholder bind method

    class CategoryViewHolder extends RecyclerView.ViewHolder {   // one row views and logic to populate them this is an inner class not static so it can access the outer adapter listener field

        private final ItemCategoryBinding binding;

        CategoryViewHolder(ItemCategoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;

            binding.getRoot().setOnClickListener(v -> {   // look up position inside the listener and not at construction time cuz the same viewholder gets recycled into different positions as user scrolls
                int pos = getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onCategoryClick(getItem(pos));
                }
            });
        }

        void bind(CategoryDto category) {   // load data into this row views
            binding.textCategoryName.setText(category.getStrCategory());
            Glide.with(binding.imageCategory.getContext())
                    .load(category.getStrCategoryThumb())
                    .placeholder(R.drawable.ic_placeholder_meal)
                    .error(R.drawable.ic_placeholder_meal)
                    .into(binding.imageCategory);// glide handles background download caching and cancellation when view is recycled
        }
    }
}
