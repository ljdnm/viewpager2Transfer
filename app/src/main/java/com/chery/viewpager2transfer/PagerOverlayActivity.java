package com.chery.viewpager2transfer;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

//import com.chery.viewpager2transfer.PageItem;
//import com.example.overlay.databinding.ActivityViewpagerBinding;
import com.chery.viewpager2transfer.databinding.ActivityViewpagerBinding;

import java.util.Arrays;
import java.util.List;

public class PagerOverlayActivity extends AppCompatActivity {
    private ActivityViewpagerBinding vb;
    private PageOverlayView pageOverlayView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        vb = ActivityViewpagerBinding.inflate(getLayoutInflater());
        setContentView(vb.getRoot());

        pageOverlayView = new PageOverlayView(this);

        ViewPager2 viewpager = vb.viewpager;

        List<PageItem> pageItems = Arrays.asList(
                new PageItem("img_0", AppCompatResources.getDrawable(this, R.drawable.img_0)),
                new PageItem("img_1", AppCompatResources.getDrawable(this, R.drawable.img_1)),
                new PageItem("img_2", AppCompatResources.getDrawable(this, R.drawable.img_2)),
                new PageItem("img_3", AppCompatResources.getDrawable(this, R.drawable.img_3))
        );

        viewpager.setAdapter(new PageAdapter(pageItems));

        viewpager.setPageTransformer(new ViewPager2.PageTransformer() {
            @Override
            public void transformPage(View page, float position) {
                Log.d("ViewPagerActivity",
                        "setPageTransformer pos: " + position +
                                ", currentPos: " + viewpager.getCurrentItem());

                if (position < 0f) {
                    page.setTranslationX(0f);
                    page.setTranslationZ(0f);
                } else {
                    page.setTranslationX(page.getWidth() * -position);
                    page.setTranslationZ(-position);
                }
            }
        });

        viewpager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                pageOverlayView.layout(
                        viewpager.getLeft(),
                        viewpager.getTop(),
                        viewpager.getRight(),
                        viewpager.getBottom()
                );
                Log.d("ViewPagerActivity", "onPageSelected: " + position);
            }

            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                super.onPageScrolled(position, positionOffset, positionOffsetPixels);

                if (position != pageOverlayView.getCurrentPosition()) {
                    RecyclerView recyclerView = getRecyclerView(viewpager);
                    if (recyclerView != null) {
                        RecyclerView.ViewHolder holder = recyclerView.findViewHolderForAdapterPosition(position);
                        if (holder != null) {
                            holder.itemView.setDrawingCacheEnabled(true);
                            Bitmap bitmap = Bitmap.createBitmap(holder.itemView.getDrawingCache());
                            holder.itemView.setDrawingCacheEnabled(false);
                            pageOverlayView.setOverlay(bitmap);
                        }
                    }
                }
                pageOverlayView.setCurrentPosition(position);
                pageOverlayView.setCurrentPositionOffsetPx(positionOffsetPixels);

                Log.d("ViewPagerActivity",
                        "onPageScrolled: " + position +
                                ", positionOffsetPixels: " + positionOffsetPixels);
            }
        });

        viewpager.getOverlay().add(pageOverlayView);
    }

    private RecyclerView getRecyclerView(ViewPager2 viewPager2) {
        if (viewPager2.getChildCount() > 0) {
            return (RecyclerView) viewPager2.getChildAt(0);
        }
        return null;
    }
}