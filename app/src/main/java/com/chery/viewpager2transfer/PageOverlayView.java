package com.chery.viewpager2transfer;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;

public class PageOverlayView extends View {
    private Bitmap overlay;
    private int currentPosition = -1;
    private int currentPositionOffsetPx = 0;

    public PageOverlayView(Context context) {
        super(context);
    }

    public void setOverlay(Bitmap overlay) {
        if (this.overlay != null && this.overlay != overlay) {
            this.overlay.recycle();
        }
        this.overlay = overlay;
    }

    public int getCurrentPosition() {
        return currentPosition;
    }

    public void setCurrentPosition(int currentPosition) {
        this.currentPosition = currentPosition;
    }

    public int getCurrentPositionOffsetPx() {
        return currentPositionOffsetPx;
    }

    public void setCurrentPositionOffsetPx(int currentPositionOffsetPx) {
        this.currentPositionOffsetPx = currentPositionOffsetPx;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (overlay == null) {
            return;
        }

        // 手动实现 clip 效果
        int saveCount = canvas.save();
        try {
            canvas.clipRect(getLeft(), getTop(),
                    getWidth() - currentPositionOffsetPx, getBottom());
            canvas.drawBitmap(overlay, 0f, 0f, null);
        } finally {
            canvas.restoreToCount(saveCount);
        }
    }
}