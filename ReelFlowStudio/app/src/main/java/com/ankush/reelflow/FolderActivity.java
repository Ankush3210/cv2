package com.ankush.reelflow;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;
import java.util.List;

public class FolderActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        String folder = getIntent().getStringExtra("folder");
        LinearLayout page = new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL); page.setPadding(dp(18), dp(24), dp(18), dp(16)); page.setBackgroundColor(0xFF111116);
        TextView title = new TextView(this); title.setText(folder); title.setTextSize(24); title.setTextColor(0xFFFFFFFF); page.addView(title);
        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        LinearLayout items = new LinearLayout(this); items.setOrientation(LinearLayout.VERTICAL); scroll.addView(items);
        List<VideoItem> videos = VideoRepository.load(this, folder);
        if (videos.isEmpty()) { TextView empty = new TextView(this); empty.setText(R.string.no_folder_videos); empty.setTextColor(0xFFFFFFFF); items.addView(empty); }
        for (int n=0; n<videos.size(); n++) {
            VideoItem item = videos.get(n);
            MaterialCardView card = new MaterialCardView(this); card.setRadius(dp(16)); card.setCardBackgroundColor(0xFF26242F);
            LinearLayout row = new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL); row.setPadding(dp(16), dp(15), dp(16), dp(15));
            TextView icon = new TextView(this); icon.setText("▶"); icon.setTextColor(0xFFBDAAFF); icon.setTextSize(20); row.addView(icon);
            TextView name = new TextView(this); name.setText(item.title); name.setTextColor(0xFFFFFFFF); name.setTextSize(15); name.setPadding(dp(14), 0, 0, 0);
            row.addView(name, new LinearLayout.LayoutParams(0, -2, 1)); card.addView(row);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.bottomMargin = dp(10); items.addView(card, lp);
            final int index = n;
            card.setOnClickListener(v -> {
                Intent i = new Intent(this, PlayerActivity.class);
                i.putExtra("folder", folder); i.putExtra("index", index); startActivity(i);
            });
        }
        page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1)); setContentView(page);
    }
    private int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density); }
}
