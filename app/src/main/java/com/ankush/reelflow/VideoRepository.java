package com.ankush.reelflow;

import android.content.Context;
import android.database.Cursor;
import android.provider.MediaStore;
import android.net.Uri;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class VideoRepository {
    private static final String[] PROJECTION = {
        MediaStore.Video.Media._ID, MediaStore.Video.Media.DISPLAY_NAME,
        MediaStore.Video.Media.BUCKET_DISPLAY_NAME, MediaStore.Video.Media.DURATION,
        MediaStore.Video.Media.SIZE
    };

    public static List<VideoItem> load(Context context, String folder) {
        List<VideoItem> items = new ArrayList<>();
        String selection = folder == null ? null : MediaStore.Video.Media.BUCKET_DISPLAY_NAME + "=?";
        String[] args = folder == null ? null : new String[]{folder};
        try (Cursor c = context.getContentResolver().query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI, PROJECTION, selection, args,
                MediaStore.Video.Media.DATE_ADDED + " DESC")) {
            if (c != null) while (c.moveToNext()) {
                long id = c.getLong(0);
                String name = c.getString(1);
                String bucket = c.getString(2);
                long duration = c.getLong(3);
                long size = c.getLong(4);
                Uri uri = Uri.withAppendedPath(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, String.valueOf(id));
                items.add(new VideoItem(id, name == null ? context.getString(R.string.video) : name,
                        bucket == null ? context.getString(R.string.unknown_folder) : bucket,
                        uri, duration, size));
            }
        } catch (SecurityException ignored) { }
        return items;
    }

    public static Map<String, Integer> folders(Context context) {
        Map<String, Integer> result = new LinkedHashMap<>();
        for (VideoItem item : load(context, null)) {
            result.put(item.folder, result.getOrDefault(item.folder, 0) + 1);
        }
        return result;
    }
}
