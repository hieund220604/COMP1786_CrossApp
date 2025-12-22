package com.example.comp1786_logbook_ex3_connectdatabaseapplication.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Switch;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.comp1786_logbook_ex3_connectdatabaseapplication.R;
import com.example.comp1786_logbook_ex3_connectdatabaseapplication.helper.ThemePreferenceManager;

public class SettingsFragment extends Fragment {
    private Switch switchDarkMode;
    private ThemePreferenceManager themeManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Khởi tạo ThemePreferenceManager
        themeManager = new ThemePreferenceManager(requireContext());

        // Lấy switch Dark Mode từ layout
        switchDarkMode = view.findViewById(R.id.switchDarkMode);

        // Thiết lập trạng thái ban đầu của switch
        switchDarkMode.setChecked(themeManager.isDarkMode());

        // Xử lý sự kiện thay đổi của switch
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            themeManager.setDarkMode(isChecked);
        });
    }
}
