package com.chery.viewpager2transfer;

import android.graphics.drawable.Drawable;

class PageItem {
    private final String id;
    private final Drawable drawable;

    public PageItem(String id, Drawable drawable) {
        this.id = id;
        this.drawable = drawable;
    }

    public String getId() {
        return id;
    }

    public Drawable getDrawable() {
        return drawable;
    }
}