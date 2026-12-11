package com.ankush.reelflow;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class SettingsActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout page = new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL); page.setPadding(dp(22), dp(28), dp(22), dp(20)); page.setBackgroundColor(0xFF111116);
        TextView title = new TextView(this); title.setText(R.string.settings); title.setTextSize(26); title.setTextColor(0xFFFFFFFF); page.addView(title);
        MaterialButton theme = new MaterialButton(this); theme.setText(R.string.theme); page.addView(theme);
        theme.setOnClickListener(v -> new MaterialAlertDialogBuilder(this).setTitle(R.string.theme)
            .setItems(new String[]{getString(R.string.theme_system),getString(R.string.theme_light),getString(R.string.theme_dark)}, (d,w) -> {
                int mode = w==0 ? AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM : (w==1 ? AppCompatDelegate.MODE_NIGHT_NO : AppCompatDelegate.MODE_NIGHT_YES);
                AppCompatDelegate.setDefaultNightMode(mode);
            }).show());
        setContentView(page);
    }
    private int dp(int n) { return (int)(n*getResources().getDisplayMetrics().density); }
}
