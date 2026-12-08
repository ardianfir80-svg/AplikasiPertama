package com.calanda.mediaplayer;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.audiofx.Equalizer;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private static final int PICK_MEDIA = 101;
    private final int bg = Color.rgb(10, 14, 27);
    private final int panel = Color.rgb(24, 31, 50);
    private final int accent = Color.rgb(128, 106, 255);
    private final int cyan = Color.rgb(78, 222, 194);
    private ExoPlayer player;
    private PlayerView playerView;
    private LinearLayout playlistBox, equalizerBox;
    private TextView nowPlaying, emptyState, playButton;
    private Spinner presetSpinner;
    private Equalizer equalizer;
    private short bandCount;
    private boolean userSeeking;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        getWindow().getDecorView().setSystemUiVisibility(0);
        player = new ExoPlayer.Builder(this).build();
        buildUi();
        player.addListener(new Player.Listener() {
            @Override public void onIsPlayingChanged(boolean isPlaying) {
                if (playButton != null) playButton.setText(isPlaying ? "PAUSE" : "PLAY");
            }
            @Override public void onMediaItemTransition(@Nullable MediaItem item, int reason) {
                updateNowPlaying();
                refreshPlaylist();
            }
        });
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(bg);

        LinearLayout header = new LinearLayout(this);
        header.setPadding(dp(18), dp(18), dp(18), dp(12));
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(label("CALANDA", 12, cyan, true), new LinearLayout.LayoutParams(0, -2, 1));
        header.addView(label("MEDIA PLAYER", 12, Color.WHITE, true));
        root.addView(header);

        TextView title = label("Musik dan video\ndalam satu pemutar.", 27, Color.WHITE, true);
        title.setPadding(dp(20), dp(8), dp(20), dp(4));
        root.addView(title);
        TextView subtitle = label("Putar file lokal, atur suara, dan nikmati koleksi media kamu.", 13, 0xFFADB7D0, false);
        subtitle.setPadding(dp(20), 0, dp(20), dp(14));
        root.addView(subtitle);

        playerView = new PlayerView(this);
        playerView.setPlayer(player);
        playerView.setUseController(true);
        playerView.setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING);
        playerView.setBackgroundColor(Color.BLACK);
        LinearLayout.LayoutParams videoParams = new LinearLayout.LayoutParams(-1, dp(205));
        videoParams.setMargins(dp(14), dp(6), dp(14), dp(10));
        root.addView(playerView, videoParams);

        LinearLayout controls = card();
        controls.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams controlParams = new LinearLayout.LayoutParams(-1, -2);
        controlParams.setMargins(dp(14), dp(2), dp(14), dp(10));
        root.addView(controls, controlParams);

        nowPlaying = label("Belum ada media dipilih", 14, Color.WHITE, true);
        controls.addView(nowPlaying);
        LinearLayout buttons = new LinearLayout(this);
        buttons.setGravity(Gravity.CENTER);
        buttons.setPadding(0, dp(10), 0, 0);
        addControl(buttons, "⏮", v -> player.seekToPreviousMediaItem());
        playButton = label("PLAY", 12, Color.WHITE, true);
        playButton.setGravity(Gravity.CENTER);
        playButton.setBackground(shape(accent, 40));
        LinearLayout.LayoutParams playParams = new LinearLayout.LayoutParams(dp(88), dp(42));
        playParams.setMargins(dp(8), 0, dp(8), 0);
        buttons.addView(playButton, playParams);
        playButton.setOnClickListener(v -> {
            if (player.isPlaying()) player.pause();
            else if (player.getMediaItemCount() > 0) player.play();
            else pickMedia();
        });
        addControl(buttons, "⏭", v -> player.seekToNextMediaItem());
        controls.addView(buttons);

        Button add = button("+ TAMBAH MUSIK / VIDEO");
        LinearLayout.LayoutParams addParams = new LinearLayout.LayoutParams(-1, dp(48));
        addParams.topMargin = dp(10);
        controls.addView(add, addParams);
        add.setOnClickListener(v -> pickMedia());

        LinearLayout eqCard = card();
        LinearLayout.LayoutParams eqParams = new LinearLayout.LayoutParams(-1, -2);
        eqParams.setMargins(dp(14), dp(0), dp(14), dp(10));
        root.addView(eqCard, eqParams);
        TextView eqTitle = label("EQUALIZER", 13, cyan, true);
        eqCard.addView(eqTitle);
        presetSpinner = new Spinner(this);
        eqCard.addView(presetSpinner);
        equalizerBox = new LinearLayout(this);
        equalizerBox.setOrientation(LinearLayout.VERTICAL);
        eqCard.addView(equalizerBox);
        setupEqualizer();

        LinearLayout listCard = card();
        LinearLayout.LayoutParams listParams = new LinearLayout.LayoutParams(-1, 0, 1);
        listParams.setMargins(dp(14), 0, dp(14), dp(14));
        root.addView(listCard, listParams);
        TextView listTitle = label("DAFTAR PUTAR", 13, cyan, true);
        listCard.addView(listTitle);
        emptyState = label("Belum ada file. Tekan tombol Tambah untuk memilih musik atau video dari penyimpanan.", 12, 0xFFADB7D0, false);
        emptyState.setPadding(0, dp(12), 0, dp(12));
        listCard.addView(emptyState);
        playlistBox = new LinearLayout(this);
        playlistBox.setOrientation(LinearLayout.VERTICAL);
        listCard.addView(playlistBox);

        setContentView(root);
    }

    private void setupEqualizer() {
        try {
            equalizer = new Equalizer(0, player.getAudioSessionId());
            equalizer.setEnabled(true);
            bandCount = equalizer.getNumberOfBands();
            short presetCount = equalizer.getNumberOfPresets();
            List<String> presets = new ArrayList<>();
            presets.add("Manual");
            for (short i = 0; i < presetCount; i++) presets.add(equalizer.getPresetName(i));
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, presets);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            presetSpinner.setAdapter(adapter);
            presetSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override public void onNothingSelected(AdapterView<?> parent) { }
                @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    if (position > 0 && equalizer != null) {
                        try { equalizer.usePreset((short)(position - 1)); buildBandControls(); }
                        catch (Exception ignored) { }
                    }
                }
            });
            buildBandControls();
        } catch (Exception e) {
            equalizerBox.addView(label("Equalizer tidak didukung perangkat ini.", 12, 0xFFADB7D0, false));
        }
    }

    private void buildBandControls() {
        equalizerBox.removeAllViews();
        if (equalizer == null) return;
        for (short i = 0; i < bandCount; i++) {
            final short band = i;
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            TextView frequency = label((equalizer.getCenterFreq(i) / 1000f) + " kHz", 11, Color.WHITE, false);
            row.addView(frequency, new LinearLayout.LayoutParams(dp(65), -2));
            SeekBar seek = new SeekBar(this);
            short[] range = equalizer.getBandLevelRange();
            seek.setMax(range[1] - range[0]);
            seek.setProgress(equalizer.getBandLevel(i) - range[0]);
            row.addView(seek, new LinearLayout.LayoutParams(0, dp(38), 1));
            equalizerBox.addView(row);
            seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                    if (fromUser) try { equalizer.setBandLevel(band, (short)(progress + equalizer.getBandLevelRange()[0])); } catch (Exception ignored) { }
                }
                @Override public void onStartTrackingTouch(SeekBar bar) { }
                @Override public void onStopTrackingTouch(SeekBar bar) { presetSpinner.setSelection(0); }
            });
        }
    }

    private void pickMedia() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"audio/*", "video/*"});
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        startActivityForResult(intent, PICK_MEDIA);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != PICK_MEDIA || resultCode != RESULT_OK || data == null) return;
        List<Uri> selected = new ArrayList<>();
        if (data.getClipData() != null) {
            for (int i = 0; i < data.getClipData().getItemCount(); i++)
                selected.add(data.getClipData().getItemAt(i).getUri());
        } else if (data.getData() != null) selected.add(data.getData());
        for (Uri uri : selected) {
            try { getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION); }
            catch (Exception ignored) { }
            player.addMediaItem(MediaItem.fromUri(uri));
        }
        if (player.getMediaItemCount() > 0) {
            int start = player.getMediaItemCount() - selected.size();
            player.seekTo(start, 0);
            player.prepare();
            player.play();
            updateNowPlaying();
            refreshPlaylist();
        }
    }

    private void refreshPlaylist() {
        if (playlistBox == null) return;
        playlistBox.removeAllViews();
        int count = player.getMediaItemCount();
        emptyState.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
        for (int i = 0; i < count; i++) {
            final int index = i;
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(7), dp(7), dp(7), dp(7));
            row.setBackground(shape(i == player.getCurrentMediaItemIndex() ? 0xFF313D60 : 0xFF1A243B, 12));
            TextView item = label((i + 1) + ". " + shortName(player.getMediaItemAt(i).localConfiguration.uri), 12, Color.WHITE, false);
            row.addView(item, new LinearLayout.LayoutParams(0, -2, 1));
            TextView play = label("PUTAR", 10, cyan, true);
            row.addView(play);
            row.setOnClickListener(v -> { player.seekTo(index, 0); player.prepare(); player.play(); updateNowPlaying(); refreshPlaylist(); });
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
            rp.topMargin = dp(5);
            playlistBox.addView(row, rp);
        }
    }

    private String shortName(Uri uri) {
        String path = uri == null ? "Media" : uri.getLastPathSegment();
        if (path == null) path = "Media";
        return path.length() > 42 ? path.substring(path.length() - 42) : path;
    }

    private void updateNowPlaying() {
        if (nowPlaying == null || player.getCurrentMediaItemIndex() < 0) return;
        Uri uri = player.getCurrentMediaItem().localConfiguration.uri;
        nowPlaying.setText("SEDANG DIPUTAR\n" + shortName(uri));
    }

    private void addControl(LinearLayout parent, String name, View.OnClickListener click) {
        TextView b = label(name, 22, Color.WHITE, true);
        b.setGravity(Gravity.CENTER);
        parent.addView(b, new LinearLayout.LayoutParams(dp(54), dp(42)));
        b.setOnClickListener(click);
    }

    private Button button(String s) {
        Button b = new Button(this);
        b.setText(s); b.setTextColor(Color.WHITE); b.setTextSize(12);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD); b.setAllCaps(false);
        b.setBackground(shape(accent, 14));
        return b;
    }

    private LinearLayout card() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(15), dp(14), dp(15), dp(14)); l.setBackground(shape(panel, 18));
        return l;
    }

    private TextView label(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }

    private int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density + 0.5f); }

    @Override protected void onDestroy() {
        if (equalizer != null) { try { equalizer.release(); } catch (Exception ignored) { } }
        if (player != null) player.release();
        super.onDestroy();
    }
}
