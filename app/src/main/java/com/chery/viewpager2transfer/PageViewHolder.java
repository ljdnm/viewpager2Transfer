package com.chery.viewpager2transfer;

import androidx.recyclerview.widget.RecyclerView;

import com.chery.viewpager2transfer.databinding.ItemPageBinding;

class PageViewHolder extends RecyclerView.ViewHolder {
    private final ItemPageBinding vb;

    public PageViewHolder(ItemPageBinding vb) {
        super(vb.getRoot());
        this.vb = vb;
    }

    public ItemPageBinding getVb() {
        return vb;
    }
}
