package com.borrowbox.app.adapters;

import com.borrowbox.app.R;
import com.borrowbox.app.databinding.ItemCardBinding;
import com.borrowbox.app.models.Item;
import com.borrowbox.app.utils.Categories;
import com.borrowbox.app.utils.ImageLoader;
import com.borrowbox.app.utils.StatusLabels;

import java.util.function.Consumer;

/** Full item cards, used on Browse and under "Available items" on Home. */
public class ItemAdapter extends BindingAdapter<Item, ItemCardBinding> {

    private final Consumer<Item> onOpen;

    public ItemAdapter(Consumer<Item> onOpen) {
        super(ItemCardBinding::inflate);
        this.onOpen = onOpen;
    }

    @Override
    void bind(ItemCardBinding views, Item item) {
        views.name.setText(item.name);
        views.category.setText(Categories.label(item.category));
        views.description.setText(item.description);
        views.owner.setText(views.getRoot().getContext()
                .getString(R.string.owner_line, item.ownerName));
        StatusLabels.show(views.status, item.availability);
        ImageLoader.showItem(views.image, item.imagePath, item.category);
        views.getRoot().setOnClickListener(v -> onOpen.accept(item));
        views.detailsButton.setOnClickListener(v -> onOpen.accept(item));
    }
}
