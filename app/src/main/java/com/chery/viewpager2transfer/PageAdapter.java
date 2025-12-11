package com.chery.viewpager2transfer;

import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.recyclerview.widget.RecyclerView;
//import com.chery.viewpager2transfer.databinding.ItemPageBinding;
import com.chery.viewpager2transfer.databinding.ItemPageBinding;

import java.util.List;

public class PageAdapter extends RecyclerView.Adapter<PageViewHolder> {
    private final List<PageItem> items;

    public PageAdapter(List<PageItem> items) {
        this.items = items;
    }

    @Override
    public PageViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        ItemPageBinding binding = ItemPageBinding.inflate(inflater, parent, false);
        return new PageViewHolder(binding);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    @Override
    public void onBindViewHolder(PageViewHolder holder, int position) {
        PageItem item = items.get(position);
        holder.getVb().img.setImageDrawable(item.getDrawable());
        holder.getVb().id.setText(item.getId());
    }
}


