/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  android.app.Activity
 *  android.app.Dialog
 *  android.content.Context
 *  android.content.Intent
 *  android.content.SharedPreferences
 *  android.content.res.ColorStateList
 *  android.graphics.Color
 *  android.graphics.Outline
 *  android.graphics.Typeface
 *  android.graphics.drawable.Drawable
 *  android.graphics.drawable.GradientDrawable
 *  android.media.MediaPlayer
 *  android.media.MediaPlayer$OnCompletionListener
 *  android.media.MediaPlayer$OnErrorListener
 *  android.media.MediaPlayer$OnPreparedListener
 *  android.net.Uri
 *  android.os.Build$VERSION
 *  android.os.Bundle
 *  android.os.Handler
 *  android.os.Looper
 *  android.provider.Settings
 *  android.util.DisplayMetrics
 *  android.util.TypedValue
 *  android.view.MotionEvent
 *  android.view.View
 *  android.view.View$OnClickListener
 *  android.view.View$OnTouchListener
 *  android.view.ViewGroup$LayoutParams
 *  android.view.ViewOutlineProvider
 *  android.view.WindowManager
 *  android.view.WindowManager$LayoutParams
 *  android.widget.AdapterView
 *  android.widget.AdapterView$OnItemClickListener
 *  android.widget.ArrayAdapter
 *  android.widget.Button
 *  android.widget.EditText
 *  android.widget.ImageButton
 *  android.widget.ImageView
 *  android.widget.ImageView$ScaleType
 *  android.widget.LinearLayout
 *  android.widget.LinearLayout$LayoutParams
 *  android.widget.ListAdapter
 *  android.widget.ListView
 *  android.widget.ScrollView
 *  android.widget.SeekBar
 *  android.widget.SeekBar$OnSeekBarChangeListener
 *  android.widget.TextView
 *  android.widget.Toast
 */
package com.max.suisheng;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import com.max.suisheng.Engine;
import com.max.suisheng.ImageLoader;
import com.max.suisheng.Lrc;
import com.max.suisheng.Netease;
import com.max.suisheng.Source;
import com.max.suisheng.Store;
import com.max.suisheng.Track;
import com.max.suisheng.Tx;
import java.util.ArrayList;
import java.util.List;

public class MainActivity
extends Activity {
    private static final int ACCENT = Color.parseColor((String)"#2563EB");
    private static final int INK = Color.parseColor((String)"#0F172A");
    private static final int MUTED = Color.parseColor((String)"#64748B");
    private static final int CARD = Color.parseColor((String)"#F1F5F9");
    private static final int ACCENT_LIGHT = Color.parseColor((String)"#DBEAFE");
    private ImageView ivCover;
    private TextView tvTitle;
    private TextView tvArtist;
    private TextView tvMeta;
    private TextView tvStatus;
    private TextView tvCur;
    private TextView tvDur;
    private TextView tvLyricNow;
    private TextView tvLyricNext;
    private TextView tvVip;
    private Dialog lrcDlg;
    private ScrollView lrcScroll;
    private LinearLayout lrcBox;
    private List<TextView> lrcViews = new ArrayList<TextView>();
    private int lrcIdxNow = -2;
    private TextView tvTaste;
    private SeekBar seekBar;
    private Button btnLike;
    private Button btnNext;
    private Button btnSkip;
    private Button btnSearch;
    private Button btnFloat;
    private ImageButton btnPause;
    private MediaPlayer player;
    private Store store;
    private Engine engine;
    private SharedPreferences sp;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private volatile Track current;
    private volatile boolean loading = false;
    private volatile Lrc lrc = null;
    private boolean userSeeking = false;
    private boolean paused = false;
    private boolean ready = false;
    private int lastLyricIdx = -2;
    private WindowManager wm;
    private View ovView;
    private TextView ov1;
    private TextView ov2;
    private WindowManager.LayoutParams ovParams;
    private boolean floatOn = false;
    private final Runnable tick = new Runnable(){

        @Override
        public void run() {
            try {
                if (MainActivity.this.player != null && MainActivity.this.ready) {
                    int n = MainActivity.this.player.getDuration();
                    int n2 = MainActivity.this.player.getCurrentPosition();
                    if (n > 0) {
                        MainActivity.this.seekBar.setMax(n);
                        if (!MainActivity.this.userSeeking) {
                            MainActivity.this.seekBar.setProgress(n2);
                        }
                        MainActivity.this.tvDur.setText((CharSequence)MainActivity.this.fmt(n));
                    }
                    MainActivity.this.tvCur.setText((CharSequence)MainActivity.this.fmt(n2));
                    MainActivity.this.updateLyric(n2);
                }
            }
            catch (Exception exception) {
                // empty catch block
            }
            MainActivity.this.ui.postDelayed(MainActivity.this.tick, 500L);
        }
    };

    private int dp(int n) {
        return (int)TypedValue.applyDimension((int)1, (float)n, (DisplayMetrics)this.getResources().getDisplayMetrics());
    }

    private GradientDrawable round(int n, int n2) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(n);
        gradientDrawable.setCornerRadius((float)this.dp(n2));
        return gradientDrawable;
    }

    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.sp = this.getSharedPreferences("suisheng", 0);
        this.store = new Store((Context)this);
        this.engine = new Engine(this.store);
        this.buildUi();
        this.applyTexts();
        this.boot();
        this.ui.post(this.tick);
    }

    private void buildUi() {
        ScrollView scrollView = new ScrollView((Context)this);
        scrollView.setBackgroundColor(-1);
        LinearLayout linearLayout = new LinearLayout((Context)this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(this.dp(20), this.dp(18), this.dp(20), this.dp(26));
        scrollView.addView((View)linearLayout);
        LinearLayout linearLayout2 = new LinearLayout((Context)this);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        TextView textView = new TextView((Context)this);
        textView.setText((CharSequence)"\u968f\u58f0");
        textView.setTextSize(20.0f);
        textView.setTextColor(ACCENT);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        linearLayout2.addView((View)textView, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, -2, 1.0f));
        this.btnSearch = this.chip("\u641c\u7d22");
        linearLayout2.addView((View)this.btnSearch);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, this.dp(34));
        layoutParams.leftMargin = this.dp(8);
        linearLayout.addView((View)linearLayout2);
        this.ivCover = new ImageView((Context)this);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(this.dp(210), this.dp(210));
        layoutParams2.topMargin = this.dp(22);
        layoutParams2.gravity = 1;
        this.ivCover.setLayoutParams((ViewGroup.LayoutParams)layoutParams2);
        this.ivCover.setScaleType(ImageView.ScaleType.CENTER_CROP);
        this.ivCover.setBackground((Drawable)this.round(CARD, 18));
        this.ivCover.setClipToOutline(true);
        this.ivCover.setOutlineProvider(new ViewOutlineProvider(){

            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), (float)MainActivity.this.dp(18));
            }
        });
        this.ivCover.setImageResource(17301540);
        linearLayout.addView((View)this.ivCover);
        this.tvTitle = new TextView((Context)this);
        this.tvTitle.setTextSize(22.0f);
        this.tvTitle.setTextColor(INK);
        this.tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
        this.tvTitle.setGravity(17);
        this.tvTitle.setPadding(0, this.dp(14), 0, 0);
        linearLayout.addView((View)this.tvTitle);
        this.tvArtist = new TextView((Context)this);
        this.tvArtist.setTextSize(15.0f);
        this.tvArtist.setTextColor(MUTED);
        this.tvArtist.setGravity(17);
        linearLayout.addView((View)this.tvArtist);
        this.tvVip = new TextView((Context)this);
        this.tvVip.setTextSize(12.0f);
        this.tvVip.setTextColor(-1);
        this.tvVip.setTypeface(Typeface.DEFAULT_BOLD);
        this.tvVip.setGravity(17);
        GradientDrawable vbg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{-28943, -8533667, -14390709});
        vbg.setCornerRadius((float)this.dp(14));
        this.tvVip.setBackground((Drawable)vbg);
        this.tvVip.setPadding(this.dp(12), this.dp(4), this.dp(12), this.dp(4));
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(-2, -2);
        vlp.topMargin = this.dp(6);
        vlp.gravity = 1;
        this.tvVip.setLayoutParams((ViewGroup.LayoutParams)vlp);
        this.tvVip.setVisibility(View.GONE);
        linearLayout.addView((View)this.tvVip);
        this.tvMeta = new TextView((Context)this);
        this.tvMeta.setTextSize(11.0f);
        this.tvMeta.setTextColor(Color.parseColor((String)"#94A3B8"));
        this.tvMeta.setGravity(17);
        this.tvMeta.setPadding(0, this.dp(4), 0, 0);
        linearLayout.addView((View)this.tvMeta);
        this.seekBar = new SeekBar((Context)this);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams3.topMargin = this.dp(12);
        this.seekBar.setLayoutParams((ViewGroup.LayoutParams)layoutParams3);
        this.seekBar.setProgressTintList(ColorStateList.valueOf((int)ACCENT));
        this.seekBar.setThumbTintList(ColorStateList.valueOf((int)ACCENT));
        linearLayout.addView((View)this.seekBar);
        LinearLayout linearLayout3 = new LinearLayout((Context)this);
        linearLayout3.setOrientation(0);
        this.tvCur = new TextView((Context)this);
        this.tvCur.setTextSize(11.0f);
        this.tvCur.setTextColor(MUTED);
        this.tvCur.setText((CharSequence)"0:00");
        this.tvDur = new TextView((Context)this);
        this.tvDur.setTextSize(11.0f);
        this.tvDur.setTextColor(MUTED);
        this.tvDur.setText((CharSequence)"0:00");
        linearLayout3.addView((View)this.tvCur, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout3.addView((View)this.tvDur);
        linearLayout.addView((View)linearLayout3);
        LinearLayout linearLayout4 = new LinearLayout((Context)this);
        linearLayout4.setOrientation(0);
        linearLayout4.setGravity(17);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams4.topMargin = this.dp(14);
        linearLayout4.setLayoutParams((ViewGroup.LayoutParams)layoutParams4);
        this.btnLike = this.ctrlBtn("\u559c\u6b22", ACCENT, -1);
        this.btnNext = this.ctrlBtn("\u4e0b\u4e00\u9996", ACCENT_LIGHT, ACCENT);
        this.btnSkip = this.ctrlBtn("\u5212\u8d70", CARD, MUTED);
        this.btnPause = new ImageButton((Context)this);
        this.btnPause.setBackground((Drawable)this.round(ACCENT, 23));
        this.btnPause.setImageResource(17301539);
        this.btnPause.setColorFilter(-1);
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(this.dp(46), this.dp(46));
        layoutParams5.setMargins(this.dp(4), 0, this.dp(4), 0);
        this.btnPause.setLayoutParams((ViewGroup.LayoutParams)layoutParams5);
        linearLayout4.addView((View)this.btnLike);
        linearLayout4.addView((View)this.btnPause);
        linearLayout4.addView((View)this.btnNext);
        linearLayout4.addView((View)this.btnSkip);
        linearLayout.addView((View)linearLayout4);
        this.tvLyricNow = new TextView((Context)this);
        this.tvLyricNow.setTextSize(17.0f);
        this.tvLyricNow.setTextColor(INK);
        this.tvLyricNow.setTypeface(Typeface.DEFAULT_BOLD);
        this.tvLyricNow.setGravity(17);
        this.tvLyricNow.setPadding(0, this.dp(22), 0, 0);
        this.tvLyricNow.setText((CharSequence)"\u2014");
        linearLayout.addView((View)this.tvLyricNow);
        this.tvLyricNext = new TextView((Context)this);
        this.tvLyricNext.setTextSize(13.0f);
        this.tvLyricNext.setTextColor(MUTED);
        this.tvLyricNext.setGravity(17);
        this.tvLyricNext.setPadding(0, this.dp(4), 0, 0);
        linearLayout.addView((View)this.tvLyricNext);
        this.tvLyricNow.setOnClickListener(new View.OnClickListener(){
            public void onClick(View view) { MainActivity.this.showLyricsDialog(); }
        });
        this.tvLyricNext.setOnClickListener(new View.OnClickListener(){
            public void onClick(View view) { MainActivity.this.showLyricsDialog(); }
        });
        this.btnFloat = this.chip("\u60ac\u6d6e\u8bcd");
        LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(-2, this.dp(34));
        layoutParams6.topMargin = this.dp(16);
        layoutParams6.gravity = 1;
        this.btnFloat.setLayoutParams((ViewGroup.LayoutParams)layoutParams6);
        linearLayout.addView((View)this.btnFloat);
        this.tvStatus = new TextView((Context)this);
        this.tvStatus.setTextSize(12.0f);
        this.tvStatus.setTextColor(ACCENT);
        this.tvStatus.setGravity(17);
        this.tvStatus.setPadding(0, this.dp(16), 0, 0);
        linearLayout.addView((View)this.tvStatus);
        this.tvTaste = new TextView((Context)this);
        this.tvTaste.setTextSize(11.0f);
        this.tvTaste.setTextColor(Color.parseColor((String)"#94A3B8"));
        this.tvTaste.setGravity(17);
        this.tvTaste.setPadding(0, this.dp(4), 0, 0);
        linearLayout.addView((View)this.tvTaste);
        this.setContentView((View)scrollView);
        this.seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){

            public void onProgressChanged(SeekBar seekBar, int n, boolean bl) {
                if (bl) {
                    MainActivity.this.tvCur.setText((CharSequence)MainActivity.this.fmt(n));
                }
            }

            public void onStartTrackingTouch(SeekBar seekBar) {
                MainActivity.this.userSeeking = true;
            }

            public void onStopTrackingTouch(SeekBar seekBar) {
                MainActivity.this.userSeeking = false;
                if (MainActivity.this.player != null && MainActivity.this.ready) {
                    try {
                        MainActivity.this.player.seekTo(seekBar.getProgress());
                    }
                    catch (Exception exception) {
                        // empty catch block
                    }
                }
            }
        });
        this.btnLike.setOnClickListener(new View.OnClickListener(){

            public void onClick(View view) {
                Track track = MainActivity.this.current;
                if (track == null) {
                    return;
                }
                MainActivity.this.store.like(track);
                MainActivity.this.tvStatus.setText((CharSequence)"\u8bb0\u4f4f\u4e86\uff0c\u4f1a\u591a\u63a8\u8fd9\u6837\u7684");
            }
        });
        this.btnSkip.setOnClickListener(new View.OnClickListener(){

            public void onClick(View view) {
                Track track = MainActivity.this.current;
                if (track != null) {
                    MainActivity.this.store.dislike(track);
                }
                MainActivity.this.next();
            }
        });
        this.btnNext.setOnClickListener(new View.OnClickListener(){

            public void onClick(View view) {
                MainActivity.this.next();
            }
        });
        this.btnPause.setOnClickListener(new View.OnClickListener(){

            public void onClick(View view) {
                if (MainActivity.this.player == null) {
                    return;
                }
                try {
                    if (MainActivity.this.player.isPlaying()) {
                        MainActivity.this.player.pause();
                        MainActivity.this.paused = true;
                        MainActivity.this.btnPause.setImageResource(17301540);
                        MainActivity.this.tvStatus.setText((CharSequence)"\u5df2\u6682\u505c");
                    } else {
                        MainActivity.this.player.start();
                        MainActivity.this.paused = false;
                        MainActivity.this.btnPause.setImageResource(17301539);
                        MainActivity.this.tvStatus.setText((CharSequence)"\u5728\u653e\u4e86");
                    }
                }
                catch (Exception exception) {
                    // empty catch block
                }
            }
        });
        this.btnSearch.setOnClickListener(new View.OnClickListener(){

            public void onClick(View view) {
                MainActivity.this.openSearch();
            }
        });
        this.btnFloat.setOnClickListener(new View.OnClickListener(){

            public void onClick(View view) {
                MainActivity.this.toggleFloat();
            }
        });
    }

    private Button chip(String string) {
        Button button = new Button((Context)this);
        button.setText((CharSequence)string);
        button.setTextSize(12.0f);
        button.setTextColor(ACCENT);
        button.setBackground((Drawable)this.round(ACCENT_LIGHT, 16));
        button.setPadding(this.dp(10), 0, this.dp(10), 0);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setLayoutParams((ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-2, this.dp(34)));
        return button;
    }

    private Button ctrlBtn(String string, int n, int n2) {
        Button button = new Button((Context)this);
        button.setText((CharSequence)string);
        button.setTextSize(13.0f);
        button.setTextColor(n2);
        button.setBackground((Drawable)this.round(n, 14));
        button.setAllCaps(false);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, this.dp(46), 1.0f);
        layoutParams.setMargins(this.dp(3), 0, this.dp(3), 0);
        button.setLayoutParams((ViewGroup.LayoutParams)layoutParams);
        return button;
    }

    private void applyTexts() {
        this.btnSearch.setText((CharSequence)"\u641c\u7d22");
        this.btnLike.setText((CharSequence)"\u559c\u6b22");
        this.btnSkip.setText((CharSequence)"\u5212\u8d70");
        this.btnNext.setText((CharSequence)"\u4e0b\u4e00\u9996");
        this.btnPause.setImageResource(this.paused ? 17301540 : 17301539);
        this.btnFloat.setText((CharSequence)(this.floatOn ? "\u60ac\u6d6e\u8bcd\u00b7\u5f00" : "\u60ac\u6d6e\u8bcd"));
    }

    private void boot() {
        this.tvStatus.setText((CharSequence)"\u6b63\u5728\u8f7d\u5165\u70ed\u699c\u2026");
        new Thread(new Runnable(){

            @Override
            public void run() {
                MainActivity.this.engine.loadCharts();
                MainActivity.this.ui.post(new Runnable(){

                    @Override
                    public void run() {
                        if (MainActivity.this.engine.pool.isEmpty()) {
                            MainActivity.this.tvStatus.setText((CharSequence)"\u70ed\u699c\u6ca1\u6293\u5230\uff0c\u68c0\u67e5\u7f51\u7edc\u540e\u91cd\u5f00");
                            return;
                        }
                        MainActivity.this.tvStatus.setText("\u5df2\u8f7d\u5165 " + MainActivity.this.engine.pool.size() + " \u9996");
                        MainActivity.this.next();
                    }
                });
            }
        }).start();
    }

    private void next() {
        if (this.loading) return;
        this.loading = true;
        this.tvStatus.setText((CharSequence)"挑歌中…");
        new Thread(new Runnable(){
            @Override public void run() {
                for (int i = 0; i < 12; i++) {
                    final Track track = MainActivity.this.engine.pick();
                    if (track == null) break;
                    final List<String> list = Source.resolveAll(track);
                    if (list.size() > 0) {
                        MainActivity.this.ui.post(new Runnable(){
                            @Override public void run() {
                                MainActivity.this.loading = false;
                                MainActivity.this.play(track, list);
                            }
                        });
                        return;
                    }
                    MainActivity.this.store.addRecent(track.key());
                }
                MainActivity.this.ui.post(new Runnable(){
                    @Override public void run() {
                        MainActivity.this.loading = false;
                        MainActivity.this.tvStatus.setText((CharSequence)"找不到能播的源，稍后再试");
                    }
                });
            }
        }).start();
    }
    private void startTrack(final Track track) {
        if (this.loading) {
            return;
        }
        this.loading = true;
        this.tvStatus.setText((CharSequence)"\u6b63\u5728\u8fde\u63a5\u2026");
        new Thread(new Runnable(){

            @Override
            public void run() {
                final List<String> list = Source.resolveAll(track);
                MainActivity.this.ui.post(new Runnable(){

                    @Override
                    public void run() {
                        MainActivity.this.loading = false;
                        if (list.size() > 0) {
                            MainActivity.this.play(track, list);
                        } else {
                            MainActivity.this.tvStatus.setText((CharSequence)"\u8fd9\u9996\u653e\u4e0d\u4e86\uff0c\u6362\u4e00\u9996");
                            MainActivity.this.next();
                        }
                    }
                });
            }
        }).start();
    }

    private void play(Track track, List<String> list) {
        this.play(track, list, 0);
    }

    private void play(final Track track, final List<String> list, final int n) {
        MediaPlayer mediaPlayer;
        if (n >= list.size()) {
            this.store.addRecent(track.key());
            this.tvStatus.setText((CharSequence)"\u6ca1\u6e90\u4e86\uff0c\u6362\u4e00\u9996");
            this.next();
            return;
        }
        if (n == 0) {
            this.current = track;
            this.store.addRecent(track.key());
            this.store.countPlay();
            this.tvTitle.setText((CharSequence)track.title);
            this.tvArtist.setText((CharSequence)track.artist);
            if (this.tvVip != null) {
                if (track.vip) {
                    this.tvVip.setVisibility(View.VISIBLE);
                    this.tvVip.setText((CharSequence)"✦ VIP 会员歌 · 整首免费 · 广告？没有 ✦");
                } else {
                    this.tvVip.setVisibility(View.GONE);
                }
            }
            this.tvMeta.setText((CharSequence)(track.source + " #" + track.rank + " \u00b7 " + "\u53e3\u5473\uff1a" + this.store.topArtists()));
            this.tvTaste.setText("\u5df2\u542c " + this.store.plays() + " \u9996");
            if (track.cover != null) {
                ImageLoader.load(track.cover, this.ivCover);
            } else {
                this.ivCover.setImageResource(17301540);
            }
            this.loadLyrics(track);
        }
        this.paused = false;
        this.btnPause.setImageResource(17301539);
        this.tvStatus.setText((CharSequence)"\u6b63\u5728\u8fde\u63a5\u2026");
        if (this.player != null) {
            try {
                this.player.release();
            }
            catch (Exception exception) {
                // empty catch block
            }
            this.player = null;
        }
        this.ready = false;
        this.player = mediaPlayer = new MediaPlayer();
        mediaPlayer.setAudioStreamType(3);
        try {
            mediaPlayer.setDataSource(list.get(n));
        }
        catch (Exception exception) {
            this.play(track, list, n + 1);
            return;
        }
        mediaPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener(){

            public void onPrepared(MediaPlayer mediaPlayer) {
                if (mediaPlayer != MainActivity.this.player) {
                    return;
                }
                mediaPlayer.start();
                MainActivity.this.ready = true;
                MainActivity.this.tvStatus.setText((CharSequence)"\u5728\u653e\u4e86");
            }
        });
        mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener(){

            public void onCompletion(MediaPlayer mediaPlayer) {
                MainActivity.this.store.complete(track);
                MainActivity.this.next();
            }
        });
        mediaPlayer.setOnErrorListener(new MediaPlayer.OnErrorListener(){

            public boolean onError(MediaPlayer mediaPlayer, int n3, int n2) {
                if (mediaPlayer != MainActivity.this.player) {
                    return true;
                }
                MainActivity.this.ready = false;
                MainActivity.this.play(track, list, n + 1);
                return true;
            }
        });
        mediaPlayer.prepareAsync();
        this.ui.postDelayed(new Runnable(){

            @Override
            public void run() {
                if (MainActivity.this.player == mediaPlayer && !MainActivity.this.ready) {
                    try {
                        mediaPlayer.release();
                    }
                    catch (Exception exception) {
                        // empty catch block
                    }
                    if (MainActivity.this.player == mediaPlayer) {
                        MainActivity.this.player = null;
                    }
                    MainActivity.this.play(track, list, n + 1);
                }
            }
        }, 15000L);
    }

    private void loadLyrics(final Track track) {
        this.lrc = null;
        this.lastLyricIdx = -2;
        this.tvLyricNow.setText((CharSequence)"\u2026");
        this.tvLyricNext.setText((CharSequence)"");
        if (track.nid == null || track.nid.length() == 0) {
            return;
        }
        final String string = track.nid;
        new Thread(new Runnable(){

            @Override
            public void run() {
                final Lrc lrc = Netease.fetchLyrics(string);
                MainActivity.this.ui.post(new Runnable(){

                    @Override
                    public void run() {
                        if (MainActivity.this.current == track) {
                            MainActivity.this.lrc = lrc;
                            MainActivity.this.lastLyricIdx = -2;
                        }
                    }
                });
            }
        }).start();
    }

    private void updateLyric(int n) {
        String string;
        Lrc lrc = this.lrc;
        if (lrc == null) {
            return;
        }
        int n2 = lrc.indexAt(n);
        if (n2 == this.lastLyricIdx) {
            return;
        }
        this.lastLyricIdx = n2;
        String string2 = n2 >= 0 && n2 < lrc.lines.length ? lrc.lines[n2].trim() : "";
        String string3 = string = n2 + 1 < lrc.lines.length ? lrc.lines[n2 + 1].trim() : "";
        if (string2.length() == 0) {
            string2 = "\u2026\u2026";
        }
        this.tvLyricNow.setText((CharSequence)string2);
        this.tvLyricNext.setText((CharSequence)string);
        if (this.floatOn) {
            if (this.ov1 != null) {
                this.ov1.setText((CharSequence)string2);
            }
            if (this.ov2 != null) {
                this.ov2.setText((CharSequence)string);
            }
        }
    }

    private String fmt(int n) {
        if (n < 0) {
            n = 0;
        }
        int n2 = n / 1000;
        return String.format("%d:%02d", n2 / 60, n2 % 60);
    }

    private void openSearch() {
        final Dialog dialog = new Dialog((Context)this);
        LinearLayout linearLayout = new LinearLayout((Context)this);
        linearLayout.setOrientation(1);
        linearLayout.setBackgroundColor(-1);
        linearLayout.setPadding(this.dp(18), this.dp(16), this.dp(18), this.dp(12));
        TextView textView = new TextView((Context)this);
        textView.setText((CharSequence)"\u641c\u7d22");
        textView.setTextSize(18.0f);
        textView.setTextColor(INK);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        linearLayout.addView((View)textView);
        final EditText editText = new EditText((Context)this);
        editText.setHint((CharSequence)"\u6b4c\u540d / \u6b4c\u624b");
        editText.setSingleLine(true);
        editText.setTextColor(INK);
        linearLayout.addView((View)editText);
        Button button = new Button((Context)this);
        button.setText((CharSequence)"\u641c\u7d22");
        button.setBackground((Drawable)this.round(ACCENT, 12));
        button.setTextColor(-1);
        linearLayout.addView((View)button);
        Button button2 = new Button((Context)this);
        button2.setText((CharSequence)"\u6b4c\u624b");
        button2.setBackground((Drawable)this.round(ACCENT_LIGHT, 12));
        button2.setTextColor(ACCENT);
        linearLayout.addView((View)button2);
        ListView listView = new ListView((Context)this);
        listView.setLayoutParams((ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, this.dp(360)));
        linearLayout.addView((View)listView);
        final ArrayAdapter arrayAdapter = new ArrayAdapter((Context)this, 17367043){
            @Override
            public View getView(int position, View convertView, android.view.ViewGroup parent) {
                View v = super.getView(position, convertView, parent);
                TextView tv = (TextView)v.findViewById(android.R.id.text1);
                String sv = (String)this.getItem(position);
                if (sv != null && sv.startsWith("\ud83d\udc51")) {
                    tv.setTextColor(Color.parseColor("#E60050"));
                    tv.setTypeface(Typeface.DEFAULT_BOLD);
                } else {
                    tv.setTextColor(INK);
                    tv.setTypeface(Typeface.DEFAULT);
                }
                return v;
            }
        };
        listView.setAdapter((ListAdapter)arrayAdapter);
        final ArrayList arrayList = new ArrayList();
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener(){

            public void onItemClick(AdapterView<?> adapterView, View view, int n, long l) {
                if (n < 0 || n >= arrayList.size()) {
                    return;
                }
                Object e = arrayList.get(n);
                if (e instanceof Track) {
                    dialog.dismiss();
                    MainActivity.this.startTrack((Track)e);
                } else if (e instanceof String) {
                    final String string = (String)e;
                    arrayAdapter.clear();
                    arrayAdapter.add((Object)"\u6b63\u5728\u627eta\u7684\u4f5c\u54c1\u2026");
                    arrayAdapter.notifyDataSetChanged();
                    arrayList.clear();
                    new Thread(new Runnable(){

                        @Override
                        public void run() {
                            final List<Track> list = Netease.searchSongs(string);
                            MainActivity.this.ui.post(new Runnable(){

                                @Override
                                public void run() {
                                    arrayAdapter.clear();
                                    arrayList.clear();
                                    for (Track track : list) {
                                        String vpre = track.vip ? "\ud83d\udc51VIP " : "";
                                        String vsuf = track.vip ? " \u00b7 \u4f1a\u5458\u514d\u8d39\u542c" : "";
                                        arrayAdapter.add((Object)(vpre + track.title + " \u2014 " + track.artist + vsuf));
                                        arrayList.add(track);
                                    }
                                    if (list.isEmpty()) {
                                        arrayAdapter.add((Object)"\u6ca1\u6709\u4f5c\u54c1");
                                    }
                                    arrayAdapter.notifyDataSetChanged();
                                }
                            });
                        }
                    }).start();
                }
            }
        });
        button.setOnClickListener(new View.OnClickListener(){

            public void onClick(View view) {
                final String string = editText.getText().toString().trim();
                if (string.length() == 0) {
                    return;
                }
                arrayAdapter.clear();
                arrayAdapter.add((Object)"\u641c\u7d22\u4e2d\u2026");
                arrayAdapter.notifyDataSetChanged();
                arrayList.clear();
                new Thread(new Runnable(){

                    @Override
                    public void run() {
                        final List<Track> list = Netease.searchSongs(string);
                        MainActivity.this.ui.post(new Runnable(){

                            @Override
                            public void run() {
                                arrayAdapter.clear();
                                arrayList.clear();
                                for (Track track : list) {
                                    String vpre = track.vip ? "\ud83d\udc51VIP " : "";
                                        String vsuf = track.vip ? " \u00b7 \u4f1a\u5458\u514d\u8d39\u542c" : "";
                                        arrayAdapter.add((Object)(vpre + track.title + " \u2014 " + track.artist + vsuf));
                                    arrayList.add(track);
                                }
                                if (arrayAdapter.getCount() == 0) {
                                    arrayAdapter.add((Object)"\u6ca1\u6709\u7ed3\u679c");
                                }
                                arrayAdapter.notifyDataSetChanged();
                            }
                        });
                    }
                }).start();
            }
        });
        button2.setOnClickListener(new View.OnClickListener(){

            public void onClick(View view) {
                final String string = editText.getText().toString().trim();
                if (string.length() == 0) {
                    return;
                }
                arrayAdapter.clear();
                arrayAdapter.add((Object)"\u641c\u7d22\u4e2d\u2026");
                arrayAdapter.notifyDataSetChanged();
                arrayList.clear();
                new Thread(new Runnable(){

                    @Override
                    public void run() {
                        final List<String> list = Netease.searchArtists(string);
                        MainActivity.this.ui.post(new Runnable(){

                            @Override
                            public void run() {
                                arrayAdapter.clear();
                                arrayList.clear();
                                for (String string : list) {
                                    arrayAdapter.add((Object)("\u6b4c\u624b \u25b8 " + string));
                                    arrayList.add(string);
                                }
                                if (arrayAdapter.getCount() == 0) {
                                    arrayAdapter.add((Object)"\u6ca1\u6709\u6b4c\u624b");
                                }
                                arrayAdapter.notifyDataSetChanged();
                            }
                        });
                    }
                }).start();
            }
        });
        dialog.setContentView((View)linearLayout);
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setLayout(-1, -2);
        }
    }

    private void showLyricsDialog() {
        if (this.lrc == null || this.lrc.times == null || this.lrc.times.length == 0) {
            Toast.makeText((Context)this, (CharSequence)"这首没有歌词", 0).show();
            return;
        }
        if (this.lrcDlg != null && this.lrcDlg.isShowing()) { this.lrcDlg.dismiss(); this.lrcDlg = null; return; }
        this.lrcDlg = new Dialog((Context)this);
        LinearLayout box = new LinearLayout((Context)this);
        box.setOrientation(1);
        box.setBackgroundColor(-1);
        box.setPadding(this.dp(16), this.dp(14), this.dp(16), this.dp(10));
        TextView head = new TextView((Context)this);
        head.setText((CharSequence)"歌词 · 点一行跳过去");
        head.setTextColor(ACCENT);
        head.setTextSize(15.0f);
        head.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView((View)head);
        this.lrcScroll = new ScrollView((Context)this);
        this.lrcBox = new LinearLayout((Context)this);
        this.lrcBox.setOrientation(1);
        this.lrcScroll.addView((View)this.lrcBox);
        this.lrcViews = new ArrayList<TextView>();
        for (int i = 0; i < this.lrc.times.length; ++i) {
            final int idx = i;
            TextView line = new TextView((Context)this);
            line.setText((CharSequence)this.lrc.lines[i]);
            line.setTextSize(15.0f);
            line.setTextColor(INK);
            line.setPadding(this.dp(6), this.dp(9), this.dp(6), this.dp(9));
            line.setOnClickListener(new View.OnClickListener(){
                public void onClick(View view) {
                    if (MainActivity.this.player != null && MainActivity.this.ready) {
                        try { MainActivity.this.player.seekTo((int)MainActivity.this.lrc.times[idx]); } catch (Exception e) { }
                    }
                    MainActivity.this.lastLyricIdx = -2;
                    MainActivity.this.tvLyricNow.setText((CharSequence)MainActivity.this.lrc.lines[idx]);
                    MainActivity.this.tvLyricNext.setText((CharSequence)(idx + 1 < MainActivity.this.lrc.lines.length ? MainActivity.this.lrc.lines[idx + 1] : ""));
                    MainActivity.this.lrcIdxNow = idx;
                    for (int k = 0; k < MainActivity.this.lrcViews.size(); ++k) {
                        MainActivity.this.lrcViews.get(k).setTextColor(k == idx ? ACCENT : INK);
                        MainActivity.this.lrcViews.get(k).setTypeface(k == idx ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
                    }
                }
            });
            this.lrcBox.addView((View)line);
            this.lrcViews.add(line);
        }
        box.addView((View)this.lrcScroll, (ViewGroup.LayoutParams)new LinearLayout.LayoutParams(-1, this.dp(430)));
        this.lrcDlg.setContentView((View)box);
        this.lrcDlg.setOnDismissListener(new android.content.DialogInterface.OnDismissListener(){
            public void onDismiss(android.content.DialogInterface dialogInterface) {
                MainActivity.this.lrcDlg = null;
                MainActivity.this.lrcViews = new ArrayList<TextView>();
            }
        });
        this.lrcDlg.show();
        int cur = this.lrc.indexAt(this.player != null && this.ready ? this.player.getCurrentPosition() : 0);
        this.lrcIdxNow = cur;
        if (cur >= 0 && cur < this.lrcViews.size()) {
            final int cidx = cur;
            this.lrcViews.get(cidx).setTextColor(ACCENT);
            this.lrcViews.get(cidx).setTypeface(Typeface.DEFAULT_BOLD);
            this.lrcScroll.post(new Runnable(){
                public void run() { MainActivity.this.lrcScroll.smoothScrollTo(0, MainActivity.this.lrcViews.get(cidx).getTop()); }
            });
        }
    }
    private void toggleFloat() {
        if (this.floatOn) {
            this.removeOverlay();
            this.floatOn = false;
            this.btnFloat.setText((CharSequence)"\u60ac\u6d6e\u8bcd");
            return;
        }
        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays((Context)this)) {
            Toast.makeText((Context)this, (CharSequence)"\u8bf7\u5148\u7ed9\u300c\u663e\u793a\u5728\u5176\u4ed6\u5e94\u7528\u4e0a\u5c42\u300d\u6743\u9650", (int)1).show();
            try {
                this.startActivity(new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION", Uri.parse((String)("package:" + this.getPackageName()))));
            }
            catch (Exception exception) {
                // empty catch block
            }
            return;
        }
        this.addOverlay();
        this.floatOn = true;
        this.btnFloat.setText((CharSequence)"\u60ac\u6d6e\u8bcd\u00b7\u5f00");
    }

    private void addOverlay() {
        this.wm = (WindowManager)this.getSystemService("window");
        LinearLayout linearLayout = new LinearLayout((Context)this);
        linearLayout.setOrientation(1);
        linearLayout.setBackground((Drawable)this.round(Color.parseColor((String)"#CC1E293B"), 14));
        linearLayout.setPadding(this.dp(14), this.dp(10), this.dp(14), this.dp(10));
        this.ov1 = new TextView((Context)this);
        this.ov1.setTextSize(15.0f);
        this.ov1.setTextColor(-1);
        this.ov1.setTypeface(Typeface.DEFAULT_BOLD);
        this.ov2 = new TextView((Context)this);
        this.ov2.setTextSize(12.0f);
        this.ov2.setTextColor(Color.parseColor((String)"#CBD5E1"));
        linearLayout.addView((View)this.ov1);
        linearLayout.addView((View)this.ov2);
        this.ov1.setText(this.tvLyricNow.getText());
        this.ov2.setText(this.tvLyricNext.getText());
        this.ovView = linearLayout;
        int n = Build.VERSION.SDK_INT >= 26 ? 2038 : 2002;
        this.ovParams = new WindowManager.LayoutParams(-2, -2, n, 520, -3);
        this.ovParams.gravity = 0x800033;
        this.ovParams.x = this.dp(24);
        this.ovParams.y = this.dp(240);
        linearLayout.setOnTouchListener(new View.OnTouchListener(){
            float dx;
            float dy;

            public boolean onTouch(View view, MotionEvent motionEvent) {
                switch (motionEvent.getAction()) {
                    case 0: {
                        this.dx = motionEvent.getRawX() - (float)MainActivity.this.ovParams.x;
                        this.dy = motionEvent.getRawY() - (float)MainActivity.this.ovParams.y;
                        return true;
                    }
                    case 2: {
                        MainActivity.this.ovParams.x = (int)(motionEvent.getRawX() - this.dx);
                        MainActivity.this.ovParams.y = (int)(motionEvent.getRawY() - this.dy);
                        if (MainActivity.this.wm != null && MainActivity.this.ovView != null) {
                            MainActivity.this.wm.updateViewLayout(MainActivity.this.ovView, (ViewGroup.LayoutParams)MainActivity.this.ovParams);
                        }
                        return true;
                    }
                }
                return true;
            }
        });
        try {
            this.wm.addView((View)linearLayout, (ViewGroup.LayoutParams)this.ovParams);
        }
        catch (Exception exception) {
            this.ovView = null;
        }
    }

    private void removeOverlay() {
        try {
            if (this.wm != null && this.ovView != null) {
                this.wm.removeView(this.ovView);
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
        this.ovView = null;
        this.ov1 = null;
        this.ov2 = null;
    }

    protected void onDestroy() {
        super.onDestroy();
        if (this.player != null) {
            try {
                this.player.release();
            }
            catch (Exception exception) {
                // empty catch block
            }
            this.player = null;
        }
        if (this.floatOn) {
            this.removeOverlay();
        }
    }
}
