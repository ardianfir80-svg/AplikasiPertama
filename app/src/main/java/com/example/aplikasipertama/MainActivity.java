package com.example.aplikasipertama;

import android.Manifest;
import android.app.Activity;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.audiofx.BassBoost;
import android.media.audiofx.Equalizer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int REQUEST_MEDIA = 410;
    private static final int BG = Color.rgb(8, 12, 27);
    private static final int PANEL = Color.rgb(19, 27, 49);
    private static final int PANEL2 = Color.rgb(27, 37, 65);
    private static final int BLUE = Color.rgb(40, 164, 255);
    private static final int PURPLE = Color.rgb(145, 100, 255);
    private static final int WHITE = Color.WHITE;
    private static final int MUTED = Color.rgb(159, 174, 202);

    private LinearLayout root, content, nav;
    private PlayerView playerView;
    private ExoPlayer player;
    private Equalizer equalizer;
    private BassBoost bassBoost;
    private TextView nowPlaying, status;
    private final List<MediaEntry> audioItems = new ArrayList<>();
    private final List<MediaEntry> videoItems = new ArrayList<>();
    private String currentTab = "MUSIC";
    private int activeAudioIndex = -1;

    private static class MediaEntry {
        final String title;
        final String subtitle;
        final Uri uri;
        final long duration;
        MediaEntry(String title, String subtitle, Uri uri, long duration) {
            this.title = title; this.subtitle = subtitle; this.uri = uri; this.duration = duration;
        }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        player = new ExoPlayer.Builder(this).build();
        playerView = new PlayerView(this);
        playerView.setPlayer(player);
        playerView.setShowSubtitleButton(false);
        player.addListener(new Player.Listener() {
            @Override public void onPlaybackStateChanged(int playbackState) {
                if (playbackState == Player.STATE_READY) attachAudioEffects();
                if (playbackState == Player.STATE_ENDED) updateStatus("Playback selesai");
            }
            @Override public void onIsPlayingChanged(boolean isPlaying) {
                updateStatus(isPlaying ? "Sedang diputar" : "Dijeda");
            }
        });
        buildShell();
        if (hasMediaPermission()) scanMedia();
        else requestMediaPermission();
    }

    private void buildShell() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(18), dp(18), dp(18), dp(16));

        TextView brand = label("WAVE  /  PLAYER PRO", 12, BLUE, true);
        brand.setLetterSpacing(.16f);
        root.addView(brand);
        TextView title = label("Music & Video Player", 25, WHITE, true);
        LinearLayout.LayoutParams tp = lp(-1, -2); tp.topMargin = dp(7);
        root.addView(title, tp);
        TextView subtitle = label("Your offline library. Your sound.", 13, MUTED, false);
        root.addView(subtitle);

        nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setPadding(dp(4), dp(4), dp(4), dp(4));
        nav.setBackground(round(PANEL, 16));
        LinearLayout.LayoutParams np = lp(-1, dp(48)); np.topMargin = dp(18);
        root.addView(nav, np);
        addTab("MUSIC"); addTab("VIDEO"); addTab("EQUALIZER");

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams cp = lp(-1, 0); cp.weight = 1; cp.topMargin = dp(14);
        root.addView(content, cp);
        setContentView(root);
        showTab("MUSIC");
    }

    private void addTab(String name) {
        Button b = new Button(this);
        b.setText(name); b.setTextSize(11); b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setTextColor(WHITE); b.setBackgroundColor(Color.TRANSPARENT);
        b.setPadding(0, 0, 0, 0);
        LinearLayout.LayoutParams p = lp(0, -1); p.weight = 1;
        nav.addView(b, p);
        b.setOnClickListener(v -> showTab(name));
    }

    private void showTab(String tab) {
        currentTab = tab;
        content.removeAllViews();
        for (int i = 0; i < nav.getChildCount(); i++) {
            Button b = (Button) nav.getChildAt(i);
            boolean selected = b.getText().toString().equals(tab);
            b.setBackground(round(selected ? PANEL2 : Color.TRANSPARENT, 12));
            b.setTextColor(selected ? BLUE : MUTED);
        }
        if ("EQUALIZER".equals(tab)) { showEqualizer(); return; }
        if ("VIDEO".equals(tab)) {
            content.addView(playerView, lp(-1, dp(220)));
            addNowPlayingCard();
            addLibraryHeader("VIDEO LIBRARY", videoItems.size());
            addMediaList(videoItems, false);
        } else {
            addNowPlayingCard();
            addLibraryHeader("MUSIC LIBRARY", audioItems.size());
            addMediaList(audioItems, true);
        }
    }

    private void addNowPlayingCard() {
        LinearLayout card = card();
        LinearLayout.LayoutParams p = lp(-1, -2); p.bottomMargin = dp(14);
        content.addView(card, p);
        nowPlaying = label("Nothing playing yet", 16, WHITE, true);
        card.addView(nowPlaying);
        status = label("Choose a track from your device", 12, MUTED, false);
        LinearLayout.LayoutParams sp = lp(-1, -2); sp.topMargin = dp(5);
        card.addView(status, sp);
        LinearLayout controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams c = lp(-1, dp(48)); c.topMargin = dp(12);
        card.addView(controls, c);
        Button play = button("PLAY / PAUSE", BLUE);
        Button stop = button("STOP", PURPLE);
        LinearLayout.LayoutParams bp = lp(0, -1); bp.weight = 1; bp.rightMargin = dp(6);
        controls.addView(play, bp);
        LinearLayout.LayoutParams bs = lp(0, -1); bs.weight = 1; bs.leftMargin = dp(6);
        controls.addView(stop, bs);
        play.setOnClickListener(v -> {
            if (player.isPlaying()) player.pause();
            else if (player.getCurrentMediaItem() != null) player.play();
            else Toast.makeText(this, "Pilih file media terlebih dahulu", Toast.LENGTH_SHORT).show();
        });
        stop.setOnClickListener(v -> { player.stop(); releaseAudioEffects(); updateStatus("Dihentikan"); });
    }

    private void addLibraryHeader(String heading, int count) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView h = label(heading, 12, BLUE, true);
        row.addView(h, new LinearLayout.LayoutParams(0, -2, 1));
        row.addView(label(count + " FILE", 11, MUTED, true));
        LinearLayout.LayoutParams p = lp(-1, -2); p.bottomMargin = dp(8);
        content.addView(row, p);
    }

    private void addMediaList(List<MediaEntry> items, boolean audio) {
        ScrollView scroll = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        content.addView(scroll, lp(-1, 0, 1));
        if (items.isEmpty()) {
            TextView empty = label(hasMediaPermission()
                    ? "Belum ada file ditemukan di perangkat."
                    : "Izinkan akses media untuk memuat koleksi lokal.", 13, MUTED, false);
            empty.setPadding(dp(8), dp(24), dp(8), dp(24));
            list.addView(empty);
            return;
        }
        for (int i = 0; i < items.size(); i++) {
            final int index = i;
            MediaEntry item = items.get(i);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(dp(14), dp(12), dp(14), dp(12));
            row.setBackground(round(PANEL, 14));
            LinearLayout.LayoutParams rp = lp(-1, -2); rp.bottomMargin = dp(8);
            list.addView(row, rp);
            row.addView(label(item.title, 14, WHITE, true));
            TextView meta = label(item.subtitle + (item.duration > 0 ? "  •  " + time(item.duration) : ""), 11, MUTED, false);
            LinearLayout.LayoutParams mp = lp(-1, -2); mp.topMargin = dp(4);
            row.addView(meta, mp);
            row.setOnClickListener(v -> playItem(item, audio, index));
        }
    }

    private void playItem(MediaEntry item, boolean audio, int index) {
        try {
            releaseAudioEffects();
            player.setMediaItem(MediaItem.fromUri(item.uri));
            player.prepare();
            player.play();
            if (audio) activeAudioIndex = index;
            if (nowPlaying != null) nowPlaying.setText(item.title);
            updateStatus(audio ? "Memutar audio" : "Memutar video");
        } catch (Exception e) {
            Toast.makeText(this, "Tidak dapat memutar file ini: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void showEqualizer() {
        LinearLayout card = card();
        content.addView(card, lp(-1, -2));
        card.addView(label("SOUND LAB", 12, BLUE, true));
        TextView heading = label("Equalizer", 23, WHITE, true);
        LinearLayout.LayoutParams hp = lp(-1, -2); hp.topMargin = dp(5);
        card.addView(heading, hp);
        TextView note = label("Efek memakai audio engine Android. Jumlah band mengikuti dukungan perangkat.", 12, MUTED, false);
        LinearLayout.LayoutParams nt = lp(-1, -2); nt.topMargin = dp(5);
        card.addView(note, nt);

        Button refresh = button("AKTIFKAN / MUAT ULANG EQUALIZER", BLUE);
        LinearLayout.LayoutParams rr = lp(-1, dp(48)); rr.topMargin = dp(14);
        card.addView(refresh, rr);
        refresh.setOnClickListener(v -> attachAudioEffects());

        LinearLayout effectStatus = card();
        LinearLayout.LayoutParams es = lp(-1, -2); es.topMargin = dp(12);
        content.addView(effectStatus, es);
        effectStatus.addView(label("STATUS EFEK AUDIO", 11, PURPLE, true));
        TextView effectInfo = label("Pilih dan putar lagu dahulu. Equalizer terhubung ke sesi audio pemutar.", 12, MUTED, false);
        LinearLayout.LayoutParams ei = lp(-1, -2); ei.topMargin = dp(8);
        effectStatus.addView(effectInfo, ei);
        if (equalizer != null) {
            try {
                effectInfo.setText("Equalizer aktif • " + equalizer.getNumberOfBands() + " band tersedia pada perangkat ini.");
            } catch (Exception ignored) {}
        }

        ScrollView scroll = new ScrollView(this);
        LinearLayout bands = new LinearLayout(this);
        bands.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(bands);
        LinearLayout.LayoutParams bp = lp(-1, 0); bp.weight = 1; bp.topMargin = dp(12);
        content.addView(scroll, bp);
        if (equalizer == null) {
            TextView unavailable = label("Equalizer belum terhubung. Putar audio, lalu tekan tombol muat ulang. Beberapa perangkat atau output audio mungkin tidak menyediakan efek.", 13, MUTED, false);
            unavailable.setPadding(dp(8), dp(16), dp(8), dp(16));
            bands.addView(unavailable);
            return;
        }
        try {
            short[] range = equalizer.getBandLevelRange();
            int min = range[0], max = range[1];
            short count = equalizer.getNumberOfBands();
            for (short band = 0; band < count; band++) {
                final short b = band;
                int freq = equalizer.getCenterFreq(b) / 1000;
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.VERTICAL);
                row.setPadding(dp(14), dp(10), dp(14), dp(10));
                row.setBackground(round(PANEL, 12));
                LinearLayout.LayoutParams rp = lp(-1, -2); rp.bottomMargin = dp(7);
                bands.addView(row, rp);
                row.addView(label(freq + " Hz", 12, WHITE, true));
                SeekBar seek = new SeekBar(this);
                seek.setMax(max - min);
                seek.setProgress(equalizer.get bandLevel(b) - min);
                row.addView(seek, lp(-1, dp(34)));
                seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                    @Override public void onProgressChanged(SeekBar s, int value, boolean user) {
                        if (user && equalizer != null) {
                            try { equalizer.setBandLevel(b, (short) (value + min)); }
                            catch (Exception ignored) {}
                        }
                    }
                    @Override public void onStartTrackingTouch(SeekBar s) {}
                    @Override public void onStopTrackingTouch(SeekBar s) {}
                });
            }
            addPresets(bands);
        } catch (Exception e) {
            bands.addView(label("Tidak dapat membaca band equalizer perangkat ini.", 13, MUTED, false));
        }
    }

    private void addPresets(LinearLayout parent) {
        TextView title = label("PRESET", 11, BLUE, true);
        LinearLayout.LayoutParams tp = lp(-1, -2); tp.topMargin = dp(10);
        parent.addView(title, tp);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rp = lp(-1, dp(48)); rp.topMargin = dp(8);
        parent.addView(row, rp);
        String[] presets = {"FLAT", "POP", "ROCK", "JAZZ", "CLASSICAL"};
        for (String name : presets) {
            Button b = button(name, PURPLE);
            b.setTextSize(9);
            LinearLayout.LayoutParams p = lp(0, -1); p.weight = 1; p.rightMargin = dp(4);
            row.addView(b, p);
            b.setOnClickListener(v -> applyPreset(name));
        }
    }

    private void applyPreset(String name) {
        if (equalizer == null) {
            Toast.makeText(this, "Putar audio untuk menghubungkan equalizer", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            short count = equalizer.getNumberOfBands();
            short preset = -1;
            for (short i = 0; i < equalizer.getNumberOfPresets(); i++) {
                if (name.equalsIgnoreCase(equalizer.getPresetName(i).toString())) { preset = i; break; }
            }
            if (preset >= 0) equalizer.usePreset(preset);
            else {
                short[] range = equalizer.getBandLevelRange();
                for (short i = 0; i < count; i++) {
                    int level = 0;
                    if ("POP".equals(name)) level = (i < count / 3) ? 500 : (i > count * 2 / 3 ? 400 : -100);
                    if ("ROCK".equals(name)) level = (i < 2 || i > count - 3) ? 600 : -200;
                    if ("JAZZ".equals(name)) level = (i == 0 || i == count - 1) ? 400 : 100;
                    if ("CLASSICAL".equals(name)) level = (i < 2 || i > count - 3) ? 300 : 0;
                    level = Math.max(range[0], Math.min(range[1], level));
                    equalizer.setBandLevel(i, (short) level);
                }
            }
            showTab("EQUALIZER");
            Toast.makeText(this, name + " preset diterapkan", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Preset tidak didukung output audio ini", Toast.LENGTH_SHORT).show();
        }
    }

    private void attachAudioEffects() {
        releaseAudioEffects();
        if (player == null || player.getAudioSessionId() <= 0) {
            Toast.makeText(this, "Putar lagu terlebih dahulu agar sesi audio tersedia", Toast.LENGTH_SHORT).show();
            if ("EQUALIZER".equals(currentTab)) showTab("EQUALIZER");
            return;
        }
        try {
            int session = player.getAudioSessionId();
            equalizer = new Equalizer(0, session);
            equalizer.setEnabled(true);
            try {
                bassBoost = new BassBoost(0, session);
                bassBoost.setEnabled(true);
            } catch (Exception ignored) { bassBoost = null; }
            Toast.makeText(this, "Efek audio terhubung", Toast.LENGTH_SHORT).show();
            if ("EQUALIZER".equals(currentTab)) showTab("EQUALIZER");
        } catch (Exception e) {
            releaseAudioEffects();
            Toast.makeText(this, "Equalizer tidak didukung oleh perangkat/output ini", Toast.LENGTH_LONG).show();
            if ("EQUALIZER".equals(currentTab)) showTab("EQUALIZER");
        }
    }

    private void releaseAudioEffects() {
        try { if (equalizer != null) { equalizer.release(); equalizer = null; } } catch (Exception ignored) {}
        try { if (bassBoost != null) { bassBoost.release(); bassBoost = null; } } catch (Exception ignored) {}
    }

    private void scanMedia() {
        audioItems.clear(); videoItems.clear();
        Uri audioUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        String[] audioCols = {MediaStore.Audio.Media._ID, MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST, MediaStore.Audio.Media.DURATION};
        try (Cursor c = getContentResolver().query(audioUri, audioCols,
                MediaStore.Audio.Media.IS_MUSIC + "!=0", null, MediaStore.Audio.Media.DATE_ADDED + " DESC")) {
            if (c != null) while (c.moveToNext()) {
                long id = c.getLong(0);
                String title = safe(c.getString(1), "Unknown track");
                String artist = safe(c.getString(2), "Unknown artist");
                long duration = c.getLong(3);
                Uri uri = ContentUris.withAppendedId(audioUri, id);
                audioItems.add(new MediaEntry(title, artist, uri, duration));
            }
        } catch (Exception ignored) {}
        Uri videoUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
        String[] videoCols = {MediaStore.Video.Media._ID, MediaStore.Video.Media.TITLE,
                MediaStore.Video.Media.DURATION};
        try (Cursor c = getContentResolver().query(videoUri, videoCols, null, null,
                MediaStore.Video.Media.DATE_ADDED + " DESC")) {
            if (c != null) while (c.moveToNext()) {
                long id = c.getLong(0);
                String title = safe(c.getString(1), "Unknown video");
                long duration = c.getLong(2);
                Uri uri = ContentUris.withAppendedId(videoUri, id);
                videoItems.add(new MediaEntry(title, "Video file", uri, duration));
            }
        } catch (Exception ignored) {}
        if (content != null) showTab(currentTab);
        Toast.makeText(this, audioItems.size() + " audio • " + videoItems.size() + " video ditemukan", Toast.LENGTH_SHORT).show();
    }

    private boolean hasMediaPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_AUDIO) == PackageManager.PERMISSION_GRANTED
                    && ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_VIDEO) == PackageManager.PERMISSION_GRANTED;
        }
        return ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestMediaPermission() {
        String[] permissions = Build.VERSION.SDK_INT >= 33
                ? new String[]{Manifest.permission.READ_MEDIA_AUDIO, Manifest.permission.READ_MEDIA_VIDEO}
                : new String[]{Manifest.permission.READ_EXTERNAL_STORAGE};
        ActivityCompat.requestPermissions(this, permissions, REQUEST_MEDIA);
    }

    @Override public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == REQUEST_MEDIA) {
            if (hasMediaPermission()) scanMedia();
            else Toast.makeText(this, "Izin media diperlukan untuk membaca file lokal", Toast.LENGTH_LONG).show();
        }
    }

    private void updateStatus(String value) { if (status != null) status.setText(value); }
    private String safe(String value, String fallback) { return value == null || value.trim().isEmpty() ? fallback : value; }
    private String time(long ms) { return String.format(Locale.getDefault(), "%d:%02d", ms / 60000, (ms / 1000) % 60); }
    private int dp(int value) { return (int)(value * getResources().getDisplayMetrics().density + .5f); }

    private LinearLayout card() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(15), dp(15), dp(15), dp(15));
        box.setBackground(round(PANEL, 17));
        return box;
    }
    private TextView label(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private Button button(String text, int color) {
        Button b = new Button(this); b.setText(text); b.setTextSize(11); b.setAllCaps(false);
        b.setTextColor(WHITE); b.setTypeface(Typeface.DEFAULT, Typeface.BOLD); b.setBackground(round(color, 13));
        return b;
    }
    private GradientDrawable round(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private LinearLayout.LayoutParams lp(int w, int h) { return new LinearLayout.LayoutParams(w, h); }
    private LinearLayout.LayoutParams lp(int w, int h, float weight) { return new LinearLayout.LayoutParams(w, h, weight); }

    @Override protected void onDestroy() {
        releaseAudioEffects();
        if (player != null) { player.release(); player = null; }
        super.onDestroy();
    }
}
