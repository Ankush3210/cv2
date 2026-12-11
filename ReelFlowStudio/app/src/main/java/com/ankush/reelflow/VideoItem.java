package com.ankush.reelflow;

import android.net.Uri;

public class VideoItem {
    public final long id;
    public final String title;
    public final String folder;
    public final Uri uri;
    public final long duration;
    public final long size;

    public VideoItem(long id, String title, String folder, Uri uri, long duration, long size) {
        this.id = id; this.title = title; this.folder = folder;
        this.uri = uri; this.duration = duration; this.size = size;
    }
}
