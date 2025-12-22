package com.example.comp1786_logbook_ex2_viewimagesapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

public class MainActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private ImageButton btnBackward;
    private ImageButton btnForward;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        viewPager = findViewById(R.id.viewPager);
        btnBackward = findViewById(R.id.btnBackward);
        btnForward = findViewById(R.id.btnForward);

        final int[] images = new int[] {
                R.drawable.image1,
                R.drawable.image2,
                R.drawable.image3,
                R.drawable.image4,
                R.drawable.image5,
                R.drawable.image6,
                R.drawable.image7,
                R.drawable.image8,
                R.drawable.image9
        };

        // Adapter that handles image sizing and reflections
        int cardWidthPx = getResources().getDimensionPixelSize(R.dimen.card_width);
        ImagePagerAdapter adapter = new ImagePagerAdapter(images, cardWidthPx);
        viewPager.setAdapter(adapter);

        // Keep a few pages offscreen for smoothness
        viewPager.setOffscreenPageLimit(3);

        // Allow adjacent pages to peek
        int peek = getResources().getDimensionPixelSize(R.dimen.pager_peek);
        viewPager.setPadding(peek, 0, peek, 0);
        RecyclerView rv = (RecyclerView) viewPager.getChildAt(0);
        if (rv != null) {
            rv.setClipToPadding(false);
            rv.setClipChildren(false);
            rv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        }

        // 3D coverflow effect
        viewPager.setPageTransformer(new CoverFlowPageTransformer());

        // Bring nav buttons above pager
        btnBackward.bringToFront();
        btnForward.bringToFront();

        viewPager.setOnTouchListener((v, event) -> {
            // let button touches pass through to the buttons
            if (isPointInView(btnBackward, (int) event.getRawX(), (int) event.getRawY()) ||
                isPointInView(btnForward, (int) event.getRawX(), (int) event.getRawY())) {
                return false;
            }
            return false;
        });

        // Keep buttons enabled for circular navigation; visual state only
        final Runnable updateNavButtons = new Runnable() {
            @Override
            public void run() {
                btnBackward.setEnabled(true);
                btnForward.setEnabled(true);
                btnBackward.setAlpha(1f);
                btnForward.setAlpha(1f);
            }
        };

        updateNavButtons.run();

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                updateNavButtons.run();
            }
        });

        // Circular navigation using modulo arithmetic
        btnBackward.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int currentItem = viewPager.getCurrentItem();
                int count = (adapter != null) ? adapter.getItemCount() : 0;
                if (count == 0) return;
                int newIndex = (currentItem - 1 + count) % count;
                viewPager.setCurrentItem(newIndex, true);
            }
        });

        btnForward.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int currentItem = viewPager.getCurrentItem();
                int count = (adapter != null) ? adapter.getItemCount() : 0;
                if (count == 0) return;
                int newIndex = (currentItem + 1) % count;
                viewPager.setCurrentItem(newIndex, true);
            }
        });
    }

    private boolean isPointInView(View view, int x, int y) {
        int[] loc = new int[2];
        view.getLocationOnScreen(loc);
        int left = loc[0];
        int top = loc[1];
        int right = left + view.getWidth();
        int bottom = top + view.getHeight();
        return x >= left && x <= right && y >= top && y <= bottom;
    }
}
