package com.borrowbox.app.adapters;

import com.borrowbox.app.databinding.ItemCategoryBinding;
import com.borrowbox.app.utils.Categories;

import java.util.function.Consumer;

/** Category shortcuts on Home. */
public class CategoryAdapter extends BindingAdapter<String, ItemCategoryBinding> {

    private final Consumer<String> onOpen;

    public CategoryAdapter(Consumer<String> onOpen) {
        super(ItemCategoryBinding::inflate);
        this.onOpen = onOpen;
        setRows(Categories.ALL);
    }

    @Override
    void bind(ItemCategoryBinding views, String category) {
        views.icon.setImageResource(Categories.icon(category));
        views.label.setText(Categories.label(category));
        views.getRoot().setOnClickListener(v -> onOpen.accept(category));
    }
}
