package com.borrowbox.app.adapters;

import com.borrowbox.app.databinding.ItemCompactBinding;
import com.borrowbox.app.models.Item;
import com.borrowbox.app.utils.ImageLoader;
import com.borrowbox.app.utils.StatusLabels;

import java.util.function.Consumer;

/** Small cards for the sideways "Recently added" list on Home. */
public class CompactItemAdapter extends BindingAdapter<Item, ItemCompactBinding> {

    private final Consumer<Item> onOpen;

    public CompactItemAdapter(Consumer<Item> onOpen) {
        super(ItemCompactBinding::inflate);
        this.onOpen = onOpen;
    }

    @Override
    void bind(ItemCompactBinding views, Item item) {
        views.name.setText(item.name);
        views.owner.setText(item.ownerName);
        StatusLabels.show(views.status, item.availability);
        ImageLoader.showItem(views.image, item.imagePath, item.category);
        views.getRoot().setOnClickListener(v -> onOpen.accept(item));
    }
}
