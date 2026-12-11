package com.ankush.reelflow;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import java.util.Map;

public class MainActivity extends AppCompatActivity {
    private LinearLayout list;
    private final ActivityResultLauncher<String> permission = registerForActivityResult(
        new ActivityResultContracts.RequestPermission(), granted -> {
            if (granted) renderFolders(); else Toast.makeText(this, R.string.permission_message, Toast.LENGTH_LONG).show();
        });

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        buildUi();
        if (hasPermission()) renderFolders(); else requestPermission();
    }

    private boolean hasPermission() {
        String p = Build.VERSION.SDK_INT >= 33 ? Manifest.permission.READ_MEDIA_VIDEO : Manifest.permission.READ_EXTERNAL_STORAGE;
        return ContextCompat.checkSelfPermission(this, p) == PackageManager.PERMISSION_GRANTED;
    }
    private void requestPermission() {
        String p = Build.VERSION.SDK_INT >= 33 ? Manifest.permission.READ_MEDIA_VIDEO : Manifest.permission.READ_EXTERNAL_STORAGE;
        permission.launch(p);
    }

    private void buildUi() {
        LinearLayout page = new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(24), dp(20), dp(16));
        page.setBackgroundColor(0xFF111116);
        TextView title = new TextView(this); title.setText(R.string.app_name); title.setTextSize(28); title.setTextColor(0xFFFFFFFF);
        TextView sub = new TextView(this); sub.setText(R.string.folders_title); sub.setTextSize(14); sub.setTextColor(0xFFB8B5C4);
        MaterialButton settings = new MaterialButton(this); settings.setText(R.string.settings);
        settings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        page.addView(title); page.addView(sub); page.addView(settings);
        list = new LinearLayout(this); list.setOrientation(LinearLayout.VERTICAL);
        android.widget.ScrollView scroll = new android.widget.ScrollView(this); scroll.addView(list);
        page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(page);
    }

    private void renderFolders() {
        list.removeAllViews();
        Map<String, Integer> folders = VideoRepository.folders(this);
        if (folders.isEmpty()) { addLabel(getString(R.string.empty_videos)); return; }
        for (Map.Entry<String, Integer> e : folders.entrySet()) {
            MaterialCardView card = new MaterialCardView(this);
            card.setRadius(dp(18)); card.setCardBackgroundColor(0xFF24232C);
            LinearLayout row = new LinearLayout(this); row.setPadding(dp(18), dp(16), dp(18), dp(16));
            row.setGravity(Gravity.CENTER_VERTICAL);
            TextView name = new TextView(this); name.setText(e.getKey()); name.setTextColor(0xFFFFFFFF); name.setTextSize(17);
            TextView count = new TextView(this); count.setText(getString(R.string.video_count, e.getValue())); count.setTextColor(0xFFB9B5C7);
            LinearLayout col = new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL); col.addView(name); col.addView(count);
            row.addView(col, new LinearLayout.LayoutParams(0, -2, 1));
            TextView arrow = new TextView(this); arrow.setText("›"); arrow.setTextSize(28); arrow.setTextColor(0xFFBDAAFF); row.addView(arrow);
            card.addView(row);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.bottomMargin = dp(12);
            list.addView(card, lp);
            card.setOnClickListener(v -> {
                Intent i = new Intent(this, FolderActivity.class); i.putExtra("folder", e.getKey()); startActivity(i);
            });
        }
    }
    private void addLabel(String s) { TextView t = new TextView(this); t.setText(s); t.setTextColor(0xFFFFFFFF); t.setPadding(0, dp(24), 0, dp(24)); list.addView(t); }
    private int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density); }
    @Override protected void onResume() { super.onResume(); if (list != null && hasPermission()) renderFolders(); }
}
