package com.chery.viewpager2transfer;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import java.util.List;

public class SideSlideActivity extends AppCompatActivity {
    private ViewPager2 viewPager2;
    private PageOverlayView pageOverlayView;

    // 测试数据
    public static List<Integer> dataList=List.of( R.mipmap.jtbz_zrsg_alphelia,
            R.mipmap.jtbz_zrsg_crimsono,
            R.mipmap.jtbz_zrsg_equinoxis,
            R.mipmap.jtbz_zrsg_harmonia,
            R.mipmap.jtbz_zrsg_thalassa,
            R.mipmap.jtbz_zrsg_zephyria);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS | WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        transparentNavBar(getWindow());
        setContentView(R.layout.activity_side_slide);


        // 初始化ViewPager2
        viewPager2 = findViewById(R.id.viewPager2);
        
        // 1. 设置适配器
        viewPager2.setAdapter(new SidePagerAdapter(dataList));

        viewPager2.setOverScrollMode(View.OVER_SCROLL_NEVER);

        viewPager2.setOffscreenPageLimit(3);
        
        // 4. 可选：禁用过度滚动（避免边缘空白）
        viewPager2.setOverScrollMode(View.OVER_SCROLL_NEVER);




        pageOverlayView = new PageOverlayView(this);
        viewPager2.setPageTransformer(new ViewPager2.PageTransformer() {
            @Override
            public void transformPage(View page, float position) {
                Log.d("ViewPagerActivity",
                        "setPageTransformer pos: " + position +
                                ", currentPos: " + viewPager2.getCurrentItem());

                if (position < 0f) {
                    page.setTranslationX(0f);
                    page.setTranslationZ(0f);
                } else {
                    page.setTranslationX(page.getWidth() * -position);
                    page.setTranslationZ(-position);
                }
            }
        });

        viewPager2.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                pageOverlayView.layout(
                        viewPager2.getLeft(),
                        viewPager2.getTop(),
                        viewPager2.getRight(),
                        viewPager2.getBottom()
                );
                Log.d("ViewPagerActivity", "onPageSelected: " + position);
            }

            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
                super.onPageScrolled(position, positionOffset, positionOffsetPixels);

                if (position != pageOverlayView.getCurrentPosition()) {
                    RecyclerView recyclerView = getRecyclerView(viewPager2);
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

        viewPager2.getOverlay().add(pageOverlayView);
    }


    private RecyclerView getRecyclerView(ViewPager2 viewPager2) {
        if (viewPager2.getChildCount() > 0) {
            return (RecyclerView) viewPager2.getChildAt(0);
        }
        return null;
    }



    public static void transparentNavBar(@NonNull final Window window) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.JELLY_BEAN) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.setNavigationBarContrastEnforced(false);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.setNavigationBarColor(Color.TRANSPARENT);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            if ((window.getAttributes().flags & WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION) == 0) {
                window.addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
            }
        }
        View decorView = window.getDecorView();
        int vis = decorView.getSystemUiVisibility();
        int option = View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_STABLE;
        decorView.setSystemUiVisibility(vis | option);
    }
    // ViewPager2的适配器（基于RecyclerView.Adapter）
    public static class SidePagerAdapter extends RecyclerView.Adapter<SidePagerAdapter.ViewHolder> {
        private final List<Integer> data;

        // 构造函数
        public SidePagerAdapter(List<Integer> data) {
            this.data = data;
        }

        // ViewHolder内部类
        public static class ViewHolder extends RecyclerView.ViewHolder {
            public final ImageView ivContent;

            public ViewHolder(View itemView) {
                super(itemView);
                ivContent = itemView.findViewById(R.id.iv_content);
            }
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            // 加载Item布局
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_pager, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            // 绑定数据
            holder.ivContent.setImageResource(data.get(position));
        }

        @Override
        public int getItemCount() {
            return data.size();
        }
    }

}