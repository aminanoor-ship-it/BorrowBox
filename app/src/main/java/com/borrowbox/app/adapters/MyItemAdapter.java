package com.borrowbox.app.adapters;

import android.content.Context;

import com.borrowbox.app.R;
import com.borrowbox.app.databinding.ItemMyItemBinding;
import com.borrowbox.app.models.Item;
import com.borrowbox.app.utils.Categories;
import com.borrowbox.app.utils.ImageLoader;
import com.borrowbox.app.utils.StatusLabels;

/** The signed-in member's own items, with edit and delete. */
public class MyItemAdapter extends BindingAdapter<Item, ItemMyItemBinding> {

    public interface Listener {
        void onOpen(Item item);

        void onEdit(Item item);

        void onDelete(Item item);
    }

    private final Listener listener;

    public MyItemAdapter(Listener listener) {
        super(ItemMyItemBinding::inflate);
        this.listener = listener;
    }

    @Override
    void bind(ItemMyItemBinding views, Item item) {
        Context context = views.getRoot().getContext();
        views.name.setText(item.name);
        views.category.setText(context.getString(R.string.my_item_line,
                context.getString(Categories.label(item.category)),
                context.getResources().getQuantityString(
                        R.plurals.days, item.preferredDays, item.preferredDays)));
        StatusLabels.show(views.status, item.availability);
        ImageLoader.showItem(views.image, item.imagePath, item.category);
        views.getRoot().setOnClickListener(v -> listener.onOpen(item));
        views.editButton.setOnClickListener(v -> listener.onEdit(item));
        views.deleteButton.setOnClickListener(v -> listener.onDelete(item));
    }
}
