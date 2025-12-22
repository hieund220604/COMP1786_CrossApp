package com.example.comp1786_logbook_ex2_viewimagesapplication;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.viewpager2.widget.ViewPager2;

// Simple carousel-style page transformer
public class CarouselPageTransformer implements ViewPager2.PageTransformer {
    private static final float MIN_SCALE = 0.85f;
    private static final float MIN_ALPHA = 0.7f;
    private static final float MAX_ROTATION = 25f; // degrees around Y-axis

    @Override
    public void transformPage(@NonNull View page, float position) {
        // position: centered page = 0
        float absPos = Math.abs(position);

        if (absPos >= 1) {
            // off-screen
            page.setAlpha(MIN_ALPHA);
            page.setScaleX(MIN_SCALE);
            page.setScaleY(MIN_SCALE);
            page.setRotationY(position < 0 ? MAX_ROTATION : -MAX_ROTATION);
            page.setTranslationX(0f);
        } else {
            // interpolate visible page
            float scale = MIN_SCALE + (1f - MIN_SCALE) * (1f - absPos);
            page.setScaleX(scale);
            page.setScaleY(scale);

            float alpha = MIN_ALPHA + (1f - MIN_ALPHA) * (1f - absPos);
            page.setAlpha(alpha);

            float rotation = -position * MAX_ROTATION;
            page.setRotationY(rotation);

            float translationX = position * page.getWidth() * 0.2f;
            page.setTranslationX(translationX);
        }

        page.setPivotY(page.getHeight() * 0.5f);
        page.setPivotX(page.getWidth() * 0.5f);
    }
}
