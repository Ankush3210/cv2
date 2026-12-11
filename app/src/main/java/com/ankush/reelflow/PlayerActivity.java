package com.ankush.reelflow;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.common.TrackSelectionParameters;
import androidx.media3.common.Tracks;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;

public class PlayerActivity extends AppCompatActivity {
    private ExoPlayer player;
    private PlayerView playerView;
    private List<VideoItem> videos = new ArrayList<>();
    private int currentIndex;
    private HistoryDb history;
    private float downX, downY, startBrightness;
    private int startVolume;
    private android.media.AudioManager audioManager;
    private final ActivityResultLauncher<String[]> subtitlePicker = registerForActivityResult(
        new ActivityResultContracts.OpenDocument(), uri -> {
            if (uri != null) attachSubtitle(uri);
        });

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        String folder = getIntent().getStringExtra("folder");
        videos = VideoRepository.load(this, folder);
        currentIndex = Math.max(0, Math.min(getIntent().getIntExtra("index", 0), videos.size()-1));
        history = new HistoryDb(this);
        audioManager = (android.media.AudioManager)getSystemService(AUDIO_SERVICE);
        buildPlayerUi();
        if (!videos.isEmpty()) playCurrent();
    }

    private void buildPlayerUi() {
        FrameLayout root = new FrameLayout(this);
        playerView = new PlayerView(this);
        playerView.setUseController(true);
        playerView.setControllerAutoShow(true);
        root.addView(playerView, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout dock = new LinearLayout(this);
        dock.setOrientation(LinearLayout.HORIZONTAL); dock.setGravity(Gravity.CENTER);
        dock.setPadding(dp(8), dp(6), dp(8), dp(6)); dock.setBackgroundResource(R.drawable.bg_glass_dock);
        MaterialButton audio = button(getString(R.string.audio_tracks), v -> showAudioTracks());
        MaterialButton subs = button(getString(R.string.subtitles), v -> showSubtitleMenu());
        MaterialButton speed = button(getString(R.string.speed_one), v -> showSpeed());
        MaterialButton next = button(getString(R.string.next), v -> playNext());
        dock.addView(audio); dock.addView(subs); dock.addView(speed); dock.addView(next);
        FrameLayout.LayoutParams dockLp = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        dockLp.setMargins(dp(12), 0, dp(12), dp(18)); root.addView(dock, dockLp);
        root.setOnTouchListener(this::handleGesture);
        setContentView(root);
    }

    private MaterialButton button(String text, View.OnClickListener click) {
        MaterialButton b = new MaterialButton(this); b.setText(text); b.setTextSize(10); b.setInsetTop(0); b.setInsetBottom(0);
        b.setOnClickListener(click); return b;
    }

    private void playCurrent() {
        if (player != null) player.release();
        player = new ExoPlayer.Builder(this).build();
        playerView.setPlayer(player);
        VideoItem item = videos.get(currentIndex);
        player.setMediaItem(MediaItem.fromUri(item.uri));
        long saved = history.position(item.uri.toString());
        player.prepare();
        if (saved > 0) player.seekTo(saved);
        player.play();
        player.addListener(new Player.Listener() {
            @Override public void onPlaybackStateChanged(int state) {
                if (state == Player.STATE_READY) history.save(item.uri.toString(), item.title, player.getCurrentPosition());
            }
        });
    }

    private void playNext() { if (currentIndex + 1 < videos.size()) { currentIndex++; playCurrent(); } else Toast.makeText(this, R.string.end_of_folder, Toast.LENGTH_SHORT).show(); }

    private void showAudioTracks() {
        if (player == null) return;
        List<String> labels = new ArrayList<>();
        List<Tracks.Group> groups = player.getCurrentTracks().getGroups();
        List<Integer> groupIndexes = new ArrayList<>();
        List<Integer> trackIndexes = new ArrayList<>();
        for (int g=0; g<groups.size(); g++) {
            Tracks.Group group = groups.get(g);
            if (group.getType() == C.TRACK_TYPE_AUDIO) {
                for (int t=0; t<group.length; t++) {
                    if (group.isTrackSupported(t)) {
                        String lang = group.getTrackFormat(t).language;
                        labels.add(getString(R.string.audio_track_label, (lang == null ? getString(R.string.audio) : lang), (t+1)));
                        groupIndexes.add(g);
                        trackIndexes.add(t);
                    }
                }
            }
        }
        if (labels.isEmpty()) { new AlertDialog.Builder(this).setMessage(R.string.no_audio_tracks).setPositiveButton(R.string.done, null).show(); return; }
        labels.add(0, getString(R.string.auto));
        new AlertDialog.Builder(this).setTitle(R.string.audio_tracks).setItems(labels.toArray(new String[0]), (d, which) -> {
            if (which == 0) player.setTrackSelectionParameters(player.getTrackSelectionParameters().buildUpon().clearOverrides().build());
            else {
                int g = groupIndexes.get(which-1);
                Tracks.Group group = groups.get(g);
                int track = trackIndexes.get(which-1);
                player.setTrackSelectionParameters(player.getTrackSelectionParameters().buildUpon()
                    .setOverrideForType(new androidx.media3.common.TrackSelectionOverride(group.getMediaTrackGroup(), track)).build());
            }
        }).show();
    }

    private void showSubtitleMenu() {
        new AlertDialog.Builder(this).setTitle(R.string.subtitles)
            .setItems(new String[]{getString(R.string.choose_subtitle), getString(R.string.subtitle_off)}, (d, which) -> {
                if (which == 0) subtitlePicker.launch(new String[]{"*/*"});
                else if (player != null) player.setMediaItem(MediaItem.fromUri(videos.get(currentIndex).uri));
            }).show();
    }

    private void attachSubtitle(Uri uri) {
        try {
            getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (Exception ignored) { }
        MediaItem.SubtitleConfiguration config = new MediaItem.SubtitleConfiguration.Builder(uri)
            .setMimeType(mimeFor(uri)).setLanguage("und").setSelectionFlags(C.SELECTION_FLAG_DEFAULT).build();
        MediaItem item = new MediaItem.Builder().setUri(videos.get(currentIndex).uri).setSubtitleConfigurations(java.util.Collections.singletonList(config)).build();
        player.setMediaItem(item); player.prepare(); player.play();
    }

    private String mimeFor(Uri uri) {
        String type = getContentResolver().getType(uri);
        if (type != null) return type;
        String s = uri.toString().toLowerCase();
        if (s.endsWith(".srt")) return "application/x-subrip";
        if (s.endsWith(".vtt")) return "text/vtt";
        if (s.endsWith(".ssa") || s.endsWith(".ass")) return "text/x-ssa";
        return "application/x-subrip";
    }

    private void showSpeed() {
        String[] speeds = getResources().getStringArray(R.array.playback_speed_labels);
        float[] values = {.5f,.75f,1f,1.25f,1.5f,2f};
        new AlertDialog.Builder(this).setTitle(R.string.playback_speed).setItems(speeds, (d, which) ->
            player.setPlaybackSpeed(values[which])).show();
    }

    private boolean handleGesture(View v, MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_DOWN) {
            downX=e.getX(); downY=e.getY();
            startBrightness = getWindow().getAttributes().screenBrightness;
            startVolume = audioManager.getStreamVolume(android.media.AudioManager.STREAM_MUSIC);
            return true;
        }
        if (e.getAction() == MotionEvent.ACTION_UP) {
            float dx=e.getX()-downX, dy=e.getY()-downY;
            if (Math.abs(dx) > dp(70) && Math.abs(dx) > Math.abs(dy)) {
                if (dx > 0) player.seekTo(Math.max(0, player.getCurrentPosition()-10000));
                else player.seekTo(player.getCurrentPosition()+10000);
            } else if (Math.abs(dy) > dp(45)) {
                if (downX < v.getWidth()/2f) {
                    WindowManager.LayoutParams lp=getWindow().getAttributes();
                    float base = lp.screenBrightness < 0 ? .5f : lp.screenBrightness;
                    lp.screenBrightness=Math.max(.05f, Math.min(1f, base - dy/v.getHeight()));
                    getWindow().setAttributes(lp);
                } else {
                    int max=audioManager.getStreamMaxVolume(android.media.AudioManager.STREAM_MUSIC);
                    int vol=Math.max(0, Math.min(max, startVolume-(int)(dy/v.getHeight()*max)));
                    audioManager.setStreamVolume(android.media.AudioManager.STREAM_MUSIC, vol, 0);
                }
            } else playerView.showController();
            return true;
        }
        return true;
    }

    private int dp(int n) { return (int)(n*getResources().getDisplayMetrics().density); }
    @Override protected void onPause() { super.onPause(); if (player != null && !videos.isEmpty()) history.save(videos.get(currentIndex).uri.toString(), videos.get(currentIndex).title, player.getCurrentPosition()); }
    @Override protected void onDestroy() { if (player != null) { player.release(); player=null; } if (history != null) history.close(); super.onDestroy(); }
}
