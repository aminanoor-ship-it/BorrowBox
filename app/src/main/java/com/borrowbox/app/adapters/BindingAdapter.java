package com.borrowbox.app.adapters;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewbinding.ViewBinding;

import java.util.ArrayList;
import java.util.List;

/** What every list in the app shares: holding rows and creating their views. */
abstract class BindingAdapter<T, B extends ViewBinding>
        extends RecyclerView.Adapter<BindingAdapter.Holder<B>> {

    /** Matches the generated {@code inflate} method of a layout's binding class. */
    interface Inflater<B> {
        B inflate(LayoutInflater inflater, ViewGroup parent, boolean attach);
    }

    static final class Holder<B extends ViewBinding> extends RecyclerView.ViewHolder {
        final B binding;

        Holder(B binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    private final Inflater<B> inflater;
    private final List<T> rows = new ArrayList<>();

    BindingAdapter(Inflater<B> inflater) {
        this.inflater = inflater;
    }

    abstract void bind(B views, T row);

    @SuppressLint("NotifyDataSetChanged") // Lists are short and reloaded as a whole.
    public void setRows(List<T> newRows) {
        rows.clear();
        rows.addAll(newRows);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder<B> onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Holder<>(inflater.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder<B> holder, int position) {
        bind(holder.binding, rows.get(position));
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }
}
