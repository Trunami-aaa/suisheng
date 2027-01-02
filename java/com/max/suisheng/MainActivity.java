package com.max.suisheng;

import android.app.Activity;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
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
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class MainActivity extends Activity {
    private static final int ACCENT = 0xFF2563EB;
    private static final int INK = 0xFF0F172A;
    private static final int MUTED = 0xFF64748B;
    private static final int CARD = 0xFFF1F5F9;
    private static final int ACCENT_LIGHT = 0xFFDBEAFE;
    private static final int VIP_PINK = 0xFFE60050;
    private static final String GH_URL = "https://github.com/Trunami-aaa/suisheng";

    private static final int MODE_ORDER = 0;
    private static final int MODE_SHUFFLE = 1;
    private static final int MODE_ONE = 2;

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
    private TextView tvTaste;
    private SeekBar seekBar;
    private Button btnLike;
    private Button btnNext;
    private Button btnSkip;
    private Button btnSearch;
    private Button btnFloat;
    private Button btnMode;
    private ImageButton btnPause;

    private View pagePlayer;
    private View pageLiked;
    private View pageMine;
    private TextView navListen;
    private TextView navLike;
    private TextView navMine;
    private TextView tvLikedHead;
    private LinearLayout likedBox;
    private TextView tvMineTime;
    private TextView tvMineCount;
    private LinearLayout mineSrcBox;

    private FrameLayout drawer;
    private View drawerScrim;
    private LinearLayout drawerPanel;
    private TextView tvDrawerTime;
    private boolean drawerOpen = false;

    private MediaPlayer player;
    private Store store;
    private Engine engine;
    private SharedPreferences sp;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final Random rnd = new Random();
    private volatile Track current;
    private volatile boolean loading = false;
    private volatile Lrc lrc = null;
    private boolean userSeeking = false;
    private boolean paused = false;
    private boolean ready = false;
    private int lastLyricIdx = -2;
    private int lrcIdxNow = -2;

    private List<Track> queue = new ArrayList<Track>();
    private int queueIdx = -1;
    private int playMode = MODE_ORDER;
    private int failStreak = 0;
    private long listenAcc = 0;
    private int searchToken = 0;

    private Dialog lrcDlg;
    private ScrollView lrcScroll;
    private LinearLayout lrcBox;
    private List<TextView> lrcViews = new ArrayList<TextView>();
    private TextView stylePreview;

    private WindowManager wm;
    private View ovView;
    private TextView ov1;
    private TextView ov2;
    private WindowManager.LayoutParams ovParams;
    private boolean floatOn = false;
    private Runnable ovLongPress;

    private final Runnable tick = new Runnable() {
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
                        MainActivity.this.tvDur.setText(MainActivity.this.fmt(n));
                    }
                    MainActivity.this.tvCur.setText(MainActivity.this.fmt(n2));
                    MainActivity.this.updateLyric(n2);
                    if (MainActivity.this.player.isPlaying()) {
                        MainActivity.this.listenAcc += 500;
                        if (MainActivity.this.listenAcc >= 5000) {
                            MainActivity.this.flushListen();
                            MainActivity.this.refreshMine();
                        }
                    }
                }
            } catch (Exception exception) { }
            MainActivity.this.ui.postDelayed(MainActivity.this.tick, 500L);
        }
    };

    private int dp(int n) {
        return (int) TypedValue.applyDimension(1, (float) n, this.getResources().getDisplayMetrics());
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius((float) this.dp(radius));
        return g;
    }

    @Override
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.sp = this.getSharedPreferences("suisheng", 0);
        this.store = new Store(this);
        this.engine = new Engine(this.store);
        this.buildUi();
        this.applyTexts();
        this.boot();
        this.ui.post(this.tick);
    }

    // ================= UI =================

    private void buildUi() {
        FrameLayout root = new FrameLayout(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setBackgroundColor(0xFFFFFFFF);
        FrameLayout pages = new FrameLayout(this);
        this.pagePlayer = this.buildPlayerPage();
        this.pageLiked = this.buildLikedPage();
        this.pageMine = this.buildMinePage();
        pages.addView(this.pagePlayer);
        pages.addView(this.pageLiked);
        pages.addView(this.pageMine);
        this.pageLiked.setVisibility(View.GONE);
        this.pageMine.setVisibility(View.GONE);
        col.addView(pages, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        col.addView(this.buildNav());
        root.addView(col, new FrameLayout.LayoutParams(-1, -1));
        this.buildDrawer(root);
        this.setContentView(root);
    }

    private View buildPlayerPage() {
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(0xFFFFFFFF);
        LinearLayout L = new LinearLayout(this);
        L.setOrientation(LinearLayout.VERTICAL);
        L.setPadding(this.dp(20), this.dp(16), this.dp(20), this.dp(22));
        sv.addView(L);

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView brand = new TextView(this);
        brand.setText("随声");
        brand.setTextSize(20.0f);
        brand.setTextColor(ACCENT);
        brand.setTypeface(Typeface.DEFAULT_BOLD);
        brand.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) { MainActivity.this.openDrawer(); }
        });
        top.addView(brand, new LinearLayout.LayoutParams(0, -2, 1.0f));

        this.btnSearch = this.chip("搜索");
        top.addView(this.btnSearch);
        L.addView(top);

        this.ivCover = new ImageView(this);
        LinearLayout.LayoutParams coverLp = new LinearLayout.LayoutParams(this.dp(210), this.dp(210));
        coverLp.topMargin = this.dp(20);
        coverLp.gravity = 17;
        this.ivCover.setLayoutParams(coverLp);
        this.ivCover.setScaleType(ImageView.ScaleType.CENTER_CROP);
        this.ivCover.setBackground(this.round(CARD, 18));
        this.ivCover.setClipToOutline(true);
        this.ivCover.setOutlineProvider(new ViewOutlineProvider() {
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), (float) MainActivity.this.dp(18));
            }
        });
        this.ivCover.setImageResource(17301540);
        L.addView(this.ivCover);

        this.tvTitle = new TextView(this);
        this.tvTitle.setTextSize(22.0f);
        this.tvTitle.setTextColor(INK);
        this.tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
        this.tvTitle.setGravity(17);
        this.tvTitle.setPadding(0, this.dp(14), 0, 0);
        L.addView(this.tvTitle);

        this.tvArtist = new TextView(this);
        this.tvArtist.setTextSize(15.0f);
        this.tvArtist.setTextColor(MUTED);
        this.tvArtist.setGravity(17);
        L.addView(this.tvArtist);

        this.tvVip = new TextView(this);
        this.tvVip.setTextSize(12.0f);
        this.tvVip.setTextColor(0xFFFFFFFF);
        this.tvVip.setTypeface(Typeface.DEFAULT_BOLD);
        this.tvVip.setGravity(17);
        GradientDrawable vbg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{-28943, -8533667, -14390709});
        vbg.setCornerRadius((float) this.dp(14));
        this.tvVip.setBackground(vbg);
        this.tvVip.setPadding(this.dp(12), this.dp(4), this.dp(12), this.dp(4));
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(-2, -2);
        vlp.topMargin = this.dp(6);
        vlp.gravity = 17;
        this.tvVip.setLayoutParams(vlp);
        this.tvVip.setVisibility(View.GONE);
        L.addView(this.tvVip);

        this.tvMeta = new TextView(this);
        this.tvMeta.setTextSize(11.0f);
        this.tvMeta.setTextColor(0xFF94A3B8);
        this.tvMeta.setGravity(17);
        this.tvMeta.setPadding(0, this.dp(4), 0, 0);
        L.addView(this.tvMeta);

        this.seekBar = new SeekBar(this);
        LinearLayout.LayoutParams sblp = new LinearLayout.LayoutParams(-1, -2);
        sblp.topMargin = this.dp(12);
        this.seekBar.setLayoutParams(sblp);
        this.seekBar.setProgressTintList(ColorStateList.valueOf(ACCENT));
        this.seekBar.setThumbTintList(ColorStateList.valueOf(ACCENT));
        L.addView(this.seekBar);

        LinearLayout timeRow = new LinearLayout(this);
        timeRow.setOrientation(LinearLayout.HORIZONTAL);
        this.tvCur = new TextView(this);
        this.tvCur.setTextSize(11.0f);
        this.tvCur.setTextColor(MUTED);
        this.tvCur.setText("0:00");
        this.tvDur = new TextView(this);
        this.tvDur.setTextSize(11.0f);
        this.tvDur.setTextColor(MUTED);
        this.tvDur.setText("0:00");
        timeRow.addView(this.tvCur, new LinearLayout.LayoutParams(0, -2, 1.0f));
        timeRow.addView(this.tvDur);
        L.addView(timeRow);

        LinearLayout ctrl = new LinearLayout(this);
        ctrl.setOrientation(LinearLayout.HORIZONTAL);
        ctrl.setGravity(17);
        LinearLayout.LayoutParams ctrlLp = new LinearLayout.LayoutParams(-1, -2);
        ctrlLp.topMargin = this.dp(14);
        ctrl.setLayoutParams(ctrlLp);
        this.btnLike = this.ctrlBtn("喜欢", ACCENT, 0xFFFFFFFF);
        this.btnNext = this.ctrlBtn("下一首", ACCENT_LIGHT, ACCENT);
        this.btnSkip = this.ctrlBtn("划走", CARD, MUTED);
        this.btnPause = new ImageButton(this);
        this.btnPause.setBackground(this.round(ACCENT, 23));
        this.btnPause.setImageResource(17301539);
        this.btnPause.setColorFilter(0xFFFFFFFF);
        LinearLayout.LayoutParams pauseLp = new LinearLayout.LayoutParams(this.dp(46), this.dp(46));
        pauseLp.setMargins(this.dp(4), 0, this.dp(4), 0);
        this.btnPause.setLayoutParams(pauseLp);
        ctrl.addView(this.btnLike);
        ctrl.addView(this.btnPause);
        ctrl.addView(this.btnNext);
        ctrl.addView(this.btnSkip);
        L.addView(ctrl);

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        row2.setGravity(17);
        LinearLayout.LayoutParams r2lp = new LinearLayout.LayoutParams(-1, -2);
        r2lp.topMargin = this.dp(10);
        row2.setLayoutParams(r2lp);
        this.btnMode = this.chip("▶ 顺序播放");
        row2.addView(this.btnMode);
        this.btnFloat = this.chip("悬浮词");
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(-2, this.dp(34));
        flp.leftMargin = this.dp(8);
        row2.addView(this.btnFloat, flp);
        L.addView(row2);

        FrameLayout lw = new FrameLayout(this);
        LinearLayout.LayoutParams lwlp = new LinearLayout.LayoutParams(-1, this.dp(96));
        lwlp.topMargin = this.dp(18);
        lw.setLayoutParams(lwlp);
        lw.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) { MainActivity.this.showLyricsDialog(); }
        });
        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setGravity(17);
        lw.addView(inner, new FrameLayout.LayoutParams(-1, -1));
        this.tvLyricNow = new TextView(this);
        this.tvLyricNow.setTextSize(18.0f);
        this.tvLyricNow.setTextColor(INK);
        this.tvLyricNow.setTypeface(Typeface.DEFAULT_BOLD);
        this.tvLyricNow.setGravity(17);
        this.tvLyricNow.setText("—");
        this.tvLyricNow.setSingleLine(true);
        this.tvLyricNow.setEllipsize(android.text.TextUtils.TruncateAt.END);
        inner.addView(this.tvLyricNow);
        this.tvLyricNext = new TextView(this);
        this.tvLyricNext.setTextSize(13.0f);
        this.tvLyricNext.setTextColor(MUTED);
        this.tvLyricNext.setGravity(17);
        this.tvLyricNext.setSingleLine(true);
        this.tvLyricNext.setEllipsize(android.text.TextUtils.TruncateAt.END);
        inner.addView(this.tvLyricNext);
        L.addView(lw);

        this.tvStatus = new TextView(this);
        this.tvStatus.setTextSize(12.0f);
        this.tvStatus.setTextColor(ACCENT);
        this.tvStatus.setGravity(17);
        this.tvStatus.setPadding(0, this.dp(14), 0, 0);
        L.addView(this.tvStatus);

        this.tvTaste = new TextView(this);
        this.tvTaste.setTextSize(11.0f);
        this.tvTaste.setTextColor(0xFF94A3B8);
        this.tvTaste.setGravity(17);
        this.tvTaste.setPadding(0, this.dp(4), 0, 0);
        L.addView(this.tvTaste);

        this.seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar sb, int n, boolean bl) {
                if (bl) MainActivity.this.tvCur.setText(MainActivity.this.fmt(n));
            }
            public void onStartTrackingTouch(SeekBar sb) { MainActivity.this.userSeeking = true; }
            public void onStopTrackingTouch(SeekBar sb) {
                MainActivity.this.userSeeking = false;
                if (MainActivity.this.player != null && MainActivity.this.ready) {
                    try { MainActivity.this.player.seekTo(sb.getProgress()); } catch (Exception e) { }
                }
            }
        });

        this.btnLike.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                Track track = MainActivity.this.current;
                if (track == null) return;
                boolean now = MainActivity.this.store.toggleLiked(track);
                MainActivity.this.store.like(track);
                MainActivity.this.updateLikeBtn();
                MainActivity.this.refreshLiked();
                MainActivity.this.tvStatus.setText(now
                        ? Tx.s("已收进喜欢 · 已听 " + MainActivity.this.store.plays() + " 首", "已经要你了…")
                        : Tx.s("已从喜欢里拿走", "不要了…"));
            }
        });
        this.btnSkip.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                Track track = MainActivity.this.current;
                if (track != null) MainActivity.this.store.dislike(track);
                MainActivity.this.next();
            }
        });
        this.btnNext.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) { MainActivity.this.next(); }
        });
        this.btnPause.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                if (MainActivity.this.player == null) return;
                try {
                    if (MainActivity.this.player.isPlaying()) {
                        MainActivity.this.player.pause();
                        MainActivity.this.paused = true;
                        MainActivity.this.btnPause.setImageResource(17301540);
                        MainActivity.this.tvStatus.setText(Tx.s("已暂停", "嗯…停在里面了…"));
                    } else {
                        MainActivity.this.player.start();
                        MainActivity.this.paused = false;
                        MainActivity.this.btnPause.setImageResource(17301539);
                        MainActivity.this.tvStatus.setText(Tx.s("在放了", "好爽～继续…"));
                    }
                } catch (Exception e) { }
            }
        });
        this.btnSearch.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) { MainActivity.this.openSearch(); }
        });
        this.btnFloat.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) { MainActivity.this.toggleFloat(); }
        });
        this.btnMode.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                MainActivity.this.playMode = (MainActivity.this.playMode + 1) % 3;
                MainActivity.this.updateModeLabel();
                MainActivity.this.tvStatus.setText(MainActivity.this.modeName());
            }
        });
        return sv;
    }

    private View buildLikedPage() {
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(0xFFFFFFFF);
        LinearLayout L = new LinearLayout(this);
        L.setOrientation(LinearLayout.VERTICAL);
        L.setPadding(this.dp(20), this.dp(18), this.dp(20), this.dp(24));
        sv.addView(L);

        this.tvLikedHead = new TextView(this);
        this.tvLikedHead.setTextSize(19.0f);
        this.tvLikedHead.setTextColor(ACCENT);
        this.tvLikedHead.setTypeface(Typeface.DEFAULT_BOLD);
        this.tvLikedHead.setText("喜欢的歌");
        L.addView(this.tvLikedHead);

        LinearLayout modes = new LinearLayout(this);
        modes.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(-1, -2);
        mlp.topMargin = this.dp(12);
        modes.setLayoutParams(mlp);
        Button b1 = this.ctrlBtn("顺序播放", ACCENT, 0xFFFFFFFF);
        Button b2 = this.ctrlBtn("随机播放", ACCENT_LIGHT, ACCENT);
        Button b3 = this.ctrlBtn("单曲循环", CARD, INK);
        b1.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { MainActivity.this.playLiked(MODE_ORDER); }
        });
        b2.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { MainActivity.this.playLiked(MODE_SHUFFLE); }
        });
        b3.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { MainActivity.this.playLiked(MODE_ONE); }
        });
        modes.addView(b1);
        modes.addView(b2);
        modes.addView(b3);
        L.addView(modes);

        this.likedBox = new LinearLayout(this);
        this.likedBox.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lbLp = new LinearLayout.LayoutParams(-1, -2);
        lbLp.topMargin = this.dp(10);
        L.addView(this.likedBox, lbLp);
        return sv;
    }

    private View buildMinePage() {
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(0xFFFFFFFF);
        LinearLayout L = new LinearLayout(this);
        L.setOrientation(LinearLayout.VERTICAL);
        L.setPadding(this.dp(20), this.dp(18), this.dp(20), this.dp(24));
        sv.addView(L);

        TextView head = new TextView(this);
        head.setText("我的");
        head.setTextSize(19.0f);
        head.setTextColor(ACCENT);
        head.setTypeface(Typeface.DEFAULT_BOLD);
        L.addView(head);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(this.round(CARD, 16));
        card.setPadding(this.dp(16), this.dp(14), this.dp(16), this.dp(14));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-1, -2);
        clp.topMargin = this.dp(12);
        L.addView(card, clp);
        TextView lbl = new TextView(this);
        lbl.setText("累计听歌时长");
        lbl.setTextSize(12.0f);
        lbl.setTextColor(MUTED);
        card.addView(lbl);
        this.tvMineTime = new TextView(this);
        this.tvMineTime.setTextSize(28.0f);
        this.tvMineTime.setTextColor(INK);
        this.tvMineTime.setTypeface(Typeface.DEFAULT_BOLD);
        this.tvMineTime.setText("0 分");
        card.addView(this.tvMineTime);
        this.tvMineCount = new TextView(this);
        this.tvMineCount.setTextSize(12.0f);
        this.tvMineCount.setTextColor(MUTED);
        this.tvMineCount.setText("已听 0 首");
        card.addView(this.tvMineCount);

        TextView sHead = new TextView(this);
        sHead.setText("音源（可多选，按顺序尝试）");
        sHead.setTextSize(14.0f);
        sHead.setTextColor(INK);
        sHead.setTypeface(Typeface.DEFAULT_BOLD);
        sHead.setPadding(0, this.dp(18), 0, this.dp(4));
        L.addView(sHead);

        this.mineSrcBox = new LinearLayout(this);
        this.mineSrcBox.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < Source.ALL.length; i++) {
            final String nm = Source.ALL[i];
            CheckBox cb = new CheckBox(this);
            cb.setText(nm);
            cb.setTextSize(14.0f);
            cb.setTextColor(INK);
            cb.setChecked(this.store.srcOn(nm));
            cb.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
                public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                    MainActivity.this.store.setSrcOn(nm, isChecked);
                }
            });
            this.mineSrcBox.addView(cb);
        }
        L.addView(this.mineSrcBox);

        Button styleBtn = new Button(this);
        styleBtn.setText("悬浮词外观（颜色 / 透明度）");
        styleBtn.setAllCaps(false);
        styleBtn.setTextSize(14.0f);
        styleBtn.setTextColor(ACCENT);
        styleBtn.setBackground(this.round(ACCENT_LIGHT, 14));
        LinearLayout.LayoutParams sblp = new LinearLayout.LayoutParams(-1, this.dp(46));
        sblp.topMargin = this.dp(18);
        styleBtn.setLayoutParams(sblp);
        styleBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { MainActivity.this.openFloatStyle(); }
        });
        L.addView(styleBtn);

        Button spBtn = new Button(this);
        spBtn.setText("★ 赞助我们");
        spBtn.setAllCaps(false);
        spBtn.setTextSize(14.0f);
        spBtn.setTextColor(0xFFFFFFFF);
        spBtn.setBackground(this.round(ACCENT, 14));
        LinearLayout.LayoutParams splp = new LinearLayout.LayoutParams(-1, this.dp(46));
        splp.topMargin = this.dp(10);
        spBtn.setLayoutParams(splp);
        spBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { MainActivity.this.showSponsor(); }
        });
        L.addView(spBtn);

        Button ghBtn = new Button(this);
        ghBtn.setText("GitHub 仓库");
        ghBtn.setAllCaps(false);
        ghBtn.setTextSize(14.0f);
        ghBtn.setTextColor(INK);
        ghBtn.setBackground(this.round(CARD, 14));
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(-1, this.dp(46));
        glp.topMargin = this.dp(10);
        ghBtn.setLayoutParams(glp);
        ghBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { MainActivity.this.openLink(GH_URL); }
        });
        L.addView(ghBtn);

        TextView foot = new TextView(this);
        foot.setText("随声 · 原作者 max（GitHub @Trunami-aaa）\nMade by神威 ·蔓荫贤者 ★");
        foot.setTextSize(11.0f);
        foot.setTextColor(0xFF94A3B8);
        foot.setGravity(17);
        foot.setPadding(0, this.dp(22), 0, 0);
        L.addView(foot);
        return sv;
    }

    private View buildNav() {
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackgroundColor(0xFFF8FAFC);
        nav.setPadding(0, this.dp(6), 0, this.dp(6));
        this.navListen = this.navItem("听", 0);
        this.navLike = this.navItem("喜欢", 1);
        this.navMine = this.navItem("我的", 2);
        nav.addView(this.navListen, new LinearLayout.LayoutParams(0, this.dp(44), 1.0f));
        nav.addView(this.navLike, new LinearLayout.LayoutParams(0, this.dp(44), 1.0f));
        nav.addView(this.navMine, new LinearLayout.LayoutParams(0, this.dp(44), 1.0f));
        return nav;
    }

    private TextView navItem(String text, final int idx) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(14.0f);
        t.setGravity(17);
        t.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { MainActivity.this.showPage(idx); }
        });
        return t;
    }

    private void showPage(int idx) {
        if (this.pagePlayer == null) return;
        this.pagePlayer.setVisibility(idx == 0 ? View.VISIBLE : View.GONE);
        this.pageLiked.setVisibility(idx == 1 ? View.VISIBLE : View.GONE);
        this.pageMine.setVisibility(idx == 2 ? View.VISIBLE : View.GONE);
        this.paintNav(this.navListen, idx == 0);
        this.paintNav(this.navLike, idx == 1);
        this.paintNav(this.navMine, idx == 2);
        if (idx == 1) this.refreshLiked();
        if (idx == 2) this.refreshMine();
    }

    private void paintNav(TextView t, boolean on) {
        t.setTextColor(on ? ACCENT : MUTED);
        t.setTypeface(on ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
    }

    private void buildDrawer(FrameLayout root) {
        this.drawer = new FrameLayout(this);
        this.drawer.setVisibility(View.GONE);
        this.drawerScrim = new View(this);
        this.drawerScrim.setBackgroundColor(0x8C000000);
        this.drawerScrim.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { MainActivity.this.closeDrawer(); }
        });
        this.drawer.addView(this.drawerScrim, new FrameLayout.LayoutParams(-1, -1));

        this.drawerPanel = new LinearLayout(this);
        this.drawerPanel.setOrientation(LinearLayout.VERTICAL);
        this.drawerPanel.setBackgroundColor(0xFFFFFFFF);
        this.drawerPanel.setPadding(this.dp(22), this.dp(46), this.dp(22), this.dp(20));
        int w = (int) (this.getResources().getDisplayMetrics().widthPixels * 0.78f);
        FrameLayout.LayoutParams plp = new FrameLayout.LayoutParams(w, -1);
        plp.gravity = Gravity.LEFT;
        this.drawerPanel.setLayoutParams(plp);

        TextView h = new TextView(this);
        h.setText("随声");
        h.setTextSize(30.0f);
        h.setTextColor(ACCENT);
        h.setTypeface(Typeface.DEFAULT_BOLD);
        this.drawerPanel.addView(h);
        TextView sub = new TextView(this);
        sub.setText("原作者 max · GitHub @Trunami-aaa");
        sub.setTextSize(12.0f);
        sub.setTextColor(MUTED);
        sub.setPadding(0, this.dp(4), 0, 0);
        this.drawerPanel.addView(sub);

        View dv = new View(this);
        dv.setBackgroundColor(0xFFE2E8F0);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-1, this.dp(1));
        dlp.topMargin = this.dp(18);
        dlp.bottomMargin = this.dp(8);
        this.drawerPanel.addView(dv, dlp);

        this.drawerPanel.addView(this.drawerItem("★ 赞助我们", new View.OnClickListener() {
            public void onClick(View v) { MainActivity.this.showSponsor(); }
        }));
        this.drawerPanel.addView(this.drawerItem("⌂ GitHub 仓库", new View.OnClickListener() {
            public void onClick(View v) { MainActivity.this.openLink(GH_URL); }
        }));
        this.drawerPanel.addView(this.drawerItem("♫ 音源与设置", new View.OnClickListener() {
            public void onClick(View v) {
                MainActivity.this.closeDrawer();
                MainActivity.this.showPage(2);
            }
        }));
        this.tvDrawerTime = this.drawerItem("⏱ 听歌时长", new View.OnClickListener() {
            public void onClick(View v) {
                MainActivity.this.closeDrawer();
                MainActivity.this.showPage(2);
            }
        });
        this.drawerPanel.addView(this.tvDrawerTime);

        TextView foot = new TextView(this);
        foot.setText("Made by神威 ·蔓荫贤者 ★");
        foot.setTextSize(11.0f);
        foot.setTextColor(0xFF94A3B8);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(-2, -2);
        flp.topMargin = this.dp(24);
        this.drawerPanel.addView(foot, flp);

        this.drawerPanel.setTranslationX((float) (-w));
        this.drawer.addView(this.drawerPanel);
        root.addView(this.drawer, new FrameLayout.LayoutParams(-1, -1));
    }

    private TextView drawerItem(String text, View.OnClickListener l) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(15.0f);
        t.setTextColor(INK);
        t.setPadding(this.dp(4), this.dp(15), this.dp(4), this.dp(15));
        t.setOnClickListener(l);
        return t;
    }

    private void openDrawer() {
        this.refreshMine();
        this.drawer.setVisibility(View.VISIBLE);
        int w = this.drawerPanel.getLayoutParams().width;
        this.drawerPanel.setTranslationX((float) (-w));
        this.drawerScrim.setAlpha(0.0f);
        this.drawerPanel.animate().translationX(0.0f).setDuration(220L).start();
        this.drawerScrim.animate().alpha(1.0f).setDuration(220L).start();
        this.drawerOpen = true;
    }

    private void closeDrawer() {
        if (!this.drawerOpen) return;
        int w = this.drawerPanel.getLayoutParams().width;
        this.drawerPanel.animate().translationX((float) (-w)).setDuration(180L).withEndAction(new Runnable() {
            public void run() { MainActivity.this.drawer.setVisibility(View.GONE); }
        }).start();
        this.drawerScrim.animate().alpha(0.0f).setDuration(180L).start();
        this.drawerOpen = false;
    }

    @Override
    public void onBackPressed() {
        if (this.drawerOpen) { this.closeDrawer(); return; }
        if (this.pageLiked != null && this.pageLiked.getVisibility() == View.VISIBLE) { this.showPage(0); return; }
        if (this.pageMine != null && this.pageMine.getVisibility() == View.VISIBLE) { this.showPage(0); return; }
        super.onBackPressed();
    }

    private Button chip(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(12.0f);
        b.setTextColor(ACCENT);
        b.setBackground(this.round(ACCENT_LIGHT, 16));
        b.setAllCaps(false);
        b.setPadding(this.dp(10), 0, this.dp(10), 0);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setLayoutParams(new LinearLayout.LayoutParams(-2, this.dp(34)));
        return b;
    }

    private Button ctrlBtn(String text, int bg, int fg) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(13.0f);
        b.setTextColor(fg);
        b.setBackground(this.round(bg, 14));
        b.setAllCaps(false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, this.dp(46), 1.0f);
        lp.setMargins(this.dp(3), 0, this.dp(3), 0);
        b.setLayoutParams(lp);
        return b;
    }

    private void applyTexts() {
        this.btnSearch.setText(Tx.s("搜索", "找骚的"));
        this.btnSkip.setText(Tx.s("划走", "不要了"));
        this.btnNext.setText(Tx.s("下一首", "换一根"));
        this.btnPause.setImageResource(this.paused ? 17301540 : 17301539);
        this.btnFloat.setText(this.floatOn ? Tx.s("悬浮词·开", "贴身上·开") : Tx.s("悬浮词", "贴身上"));
        this.updateLikeBtn();
        this.updateModeLabel();
    }

    private void updateLikeBtn() {
        {
            Track t = this.current;
            boolean liked = t != null && this.store != null && this.store.isLiked(t);
            this.btnLike.setText(Tx.s(liked ? "已喜欢 ♥" : "喜欢", liked ? "已经要你了♥" : "想要了"));
        }
    }

    private String modeName() {
        if (this.playMode == MODE_SHUFFLE) return Tx.s("播放：随机", "乱着来");
        if (this.playMode == MODE_ONE) return Tx.s("播放：单曲循环", "一直同一根");
        return Tx.s("播放：顺序", "顺着来");
    }

    private void updateModeLabel() {
        this.btnMode.setText("▶ " + this.modeName().replace("播放：", ""));
    }

    // ================= 播放 =================

    private void boot() {
        this.tvStatus.setText(Tx.s("正在载入热榜…", "正在暖身子…嗯…"));
        new Thread(new Runnable() {
            @Override
            public void run() {
                MainActivity.this.engine.loadCharts();
                MainActivity.this.ui.post(new Runnable() {
                    @Override
                    public void run() {
                        if (MainActivity.this.engine.pool.isEmpty()) {
                            MainActivity.this.tvStatus.setText(Tx.s("热榜没抓到，检查网络后重开", "找不到人…检查网络再进来"));
                            return;
                        }
                        MainActivity.this.tvStatus.setText(Tx.s("已载入 " + MainActivity.this.engine.pool.size() + " 首", "今晚 " + MainActivity.this.engine.pool.size() + " 首都暖好了"));
                        MainActivity.this.next();
                    }
                });
            }
        }).start();
    }

    private void next() {
        if (this.loading) return;
        if (this.queue != null && !this.queue.isEmpty()) {
            if (this.playMode == MODE_SHUFFLE) {
                this.queueIdx = this.rnd.nextInt(this.queue.size());
            } else {
                this.queueIdx = (this.queueIdx + 1) % this.queue.size();
            }
            if (this.queueIdx < 0) this.queueIdx = 0;
            this.startTrack(this.queue.get(this.queueIdx));
            return;
        }
        this.loading = true;
        this.tvStatus.setText(Tx.s("挑歌中…", "正在挑一根能喂饱我的…"));
        new Thread(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < 12; i++) {
                    final Track track = MainActivity.this.engine.pick();
                    if (track == null) break;
                    final List<Stream> list = Source.resolveAll(track, MainActivity.this.store.enabledSources());
                    if (list.size() > 0) {
                        MainActivity.this.ui.post(new Runnable() {
                            @Override
                            public void run() {
                                MainActivity.this.loading = false;
                                MainActivity.this.play(track, list, 0);
                            }
                        });
                        return;
                    }
                    MainActivity.this.store.addRecent(track.key());
                }
                MainActivity.this.ui.post(new Runnable() {
                    @Override
                    public void run() {
                        MainActivity.this.loading = false;
                        MainActivity.this.tvStatus.setText(Tx.s("找不到能播的源，稍后再试", "没一个能进来的…"));
                    }
                });
            }
        }).start();
    }

    private void startTrack(final Track track) {
        if (this.loading) return;
        if (this.store.enabledSources().isEmpty()) {
            this.tvStatus.setText("没勾音源 · 去「我的」里勾上");
            return;
        }
        this.loading = true;
        this.tvStatus.setText(Tx.s("正在连接…", "进来了…慢一点…嗯啊"));
        new Thread(new Runnable() {
            @Override
            public void run() {
                final List<Stream> list = Source.resolveAll(track, MainActivity.this.store.enabledSources());
                MainActivity.this.ui.post(new Runnable() {
                    @Override
                    public void run() {
                        MainActivity.this.loading = false;
                        if (list.size() > 0) {
                            MainActivity.this.play(track, list, 0);
                        } else {
                            MainActivity.this.tvStatus.setText(Tx.s("这首放不了，换一首", "这个进不来，换一根…"));
                            MainActivity.this.afterFail();
                        }
                    }
                });
            }
        }).start();
    }

    private void afterFail() {
        this.failStreak++;
        if (this.queue != null && !this.queue.isEmpty()) {
            if (this.failStreak <= this.queue.size()) {
                this.next();
            } else {
                this.failStreak = 0;
                this.queue = new ArrayList<Track>();
                this.queueIdx = -1;
                this.tvStatus.setText("喜欢的歌都放不出来，检查网络");
            }
            return;
        }
        if (this.failStreak <= 12) {
            this.next();
        } else {
            this.failStreak = 0;
            this.tvStatus.setText(Tx.s("找不到能播的源，稍后再试", "没一个能进来的…"));
        }
    }

    private void showMeta(Track track) {
        this.tvMeta.setText(track.source + " #" + track.rank + " · " + Tx.s("音源：", "从这儿进来的：") + track.srcTag()
                + " · " + Tx.s("口味：", "想要：") + this.store.topArtists());
    }

    private void play(final Track track, final List<Stream> list, final int n) {
        if (n >= list.size()) {
            this.store.addRecent(track.key());
            this.tvStatus.setText(Tx.s("没源了，换一首", "这个进不来，换一根…"));
            this.afterFail();
            return;
        }
        if (n == 0) {
            this.current = track;
            this.store.addRecent(track.key());
            this.store.countPlay();
            this.tvTitle.setText(track.title);
            this.tvArtist.setText(track.artist);
            if (this.tvVip != null) {
                if (track.vip) {
                    this.tvVip.setVisibility(View.VISIBLE);
                    this.tvVip.setText(Tx.s("✦ VIP 会员歌 · 整首免费 · 广告？没有 ✦", "✦ 会员的…也照样免费塞进来…嗯啊～ ✦"));
                } else {
                    this.tvVip.setVisibility(View.GONE);
                }
            }
            this.showMeta(track);
            this.tvTaste.setText(Tx.s("已听 " + this.store.plays() + " 首", "已被操 " + this.store.plays() + " 次"));
            if (track.cover != null) {
                ImageLoader.load(track.cover, this.ivCover);
            } else {
                this.ivCover.setImageResource(17301540);
            }
            this.loadLyrics(track);
            this.updateLikeBtn();
        }
        final Stream st = list.get(n);
        this.tvStatus.setText(Tx.s("正在连接…", "进来了…慢一点…嗯啊"));
        this.paused = false;
        this.btnPause.setImageResource(17301539);
        if (this.player != null) {
            try { this.player.release(); } catch (Exception e) { }
            this.player = null;
        }
        this.ready = false;
        final MediaPlayer mp = new MediaPlayer();
        this.player = mp;
        mp.setAudioStreamType(3);
        try {
            if (st.headers.isEmpty()) {
                mp.setDataSource(st.url);
            } else {
                mp.setDataSource(MainActivity.this, Uri.parse(st.url), st.headers);
            }
        } catch (Exception e) {
            this.play(track, list, n + 1);
            return;
        }
        mp.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            public void onPrepared(MediaPlayer m) {
                if (m != MainActivity.this.player) return;
                m.start();
                MainActivity.this.ready = true;
                MainActivity.this.failStreak = 0;
                track.usedSrc = st.src;
                MainActivity.this.showMeta(track);
                MainActivity.this.tvStatus.setText(Tx.s("在放了 · 音源：" + st.src, "塞进来了…音源：" + st.src));
            }
        });
        mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            public void onCompletion(MediaPlayer m) {
                MainActivity.this.store.complete(track);
                if (MainActivity.this.playMode == MODE_ONE && MainActivity.this.queue != null && !MainActivity.this.queue.isEmpty()) {
                    try { m.seekTo(0); m.start(); } catch (Exception e) { MainActivity.this.next(); }
                } else {
                    MainActivity.this.next();
                }
            }
        });
        mp.setOnErrorListener(new MediaPlayer.OnErrorListener() {
            public boolean onError(MediaPlayer m, int what, int extra) {
                if (m != MainActivity.this.player) return true;
                MainActivity.this.ready = false;
                MainActivity.this.play(track, list, n + 1);
                return true;
            }
        });
        mp.prepareAsync();
        this.ui.postDelayed(new Runnable() {
            public void run() {
                if (MainActivity.this.player == mp && !MainActivity.this.ready) {
                    try { mp.release(); } catch (Exception e) { }
                    if (MainActivity.this.player == mp) MainActivity.this.player = null;
                    MainActivity.this.play(track, list, n + 1);
                }
            }
        }, 15000L);
    }

    private void playLiked(int mode) {
        List<Track> list = this.store.likedList();
        if (list.isEmpty()) {
            Toast.makeText(this, "还没有喜欢的歌", Toast.LENGTH_SHORT).show();
            return;
        }
        this.queue = new ArrayList<Track>(list);
        this.playMode = mode;
        int idx = 0;
        if (mode == MODE_SHUFFLE) {
            idx = this.rnd.nextInt(list.size());
        } else if (mode == MODE_ONE && this.current != null) {
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).key().equals(this.current.key())) { idx = i; break; }
            }
        }
        this.queueIdx = idx;
        this.updateModeLabel();
        this.startTrack(this.queue.get(idx));
    }

    private void refreshLiked() {
        if (this.likedBox == null) return;
        this.likedBox.removeAllViews();
        final List<Track> list = this.store.likedList();
        this.tvLikedHead.setText(Tx.s("喜欢的歌 · " + list.size() + " 首", "藏起来的 · " + list.size() + " 根"));
        if (list.isEmpty()) {
            TextView hint = new TextView(this);
            hint.setText(Tx.s("还没有喜欢的歌。在「听」里点「喜欢」就收进来。", "还没有…点一下喜欢我就进来"));
            hint.setTextSize(13.0f);
            hint.setTextColor(MUTED);
            hint.setPadding(0, this.dp(20), 0, 0);
            this.likedBox.addView(hint);
            return;
        }
        for (int i = 0; i < list.size(); i++) {
            final int idx = i;
            final Track tr = list.get(i);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(this.dp(4), this.dp(12), this.dp(4), this.dp(12));
            TextView tv = new TextView(this);
            String pre = tr.vip ? "👑VIP " : "";
            tv.setText(pre + tr.title + " — " + tr.artist + "\n· 音源：" + tr.srcTag());
            tv.setTextSize(14.0f);
            tv.setTextColor(tr.vip ? VIP_PINK : INK);
            tv.setTypeface(tr.vip ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            View.OnClickListener oc = new View.OnClickListener() {
                public void onClick(View v) {
                    MainActivity.this.queue = new ArrayList<Track>(list);
                    MainActivity.this.queueIdx = idx;
                    MainActivity.this.updateModeLabel();
                    MainActivity.this.startTrack(tr);
                    MainActivity.this.showPage(0);
                }
            };
            tv.setOnClickListener(oc);
            row.setOnClickListener(oc);
            row.addView(tv, new LinearLayout.LayoutParams(0, -2, 1.0f));
            TextView del = new TextView(this);
            del.setText("✕");
            del.setTextSize(16.0f);
            del.setTextColor(MUTED);
            del.setPadding(this.dp(12), this.dp(6), this.dp(6), this.dp(6));
            del.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    MainActivity.this.store.removeLiked(tr);
                    MainActivity.this.refreshLiked();
                    MainActivity.this.updateLikeBtn();
                }
            });
            row.addView(del);
            this.likedBox.addView(row);
            View line = new View(this);
            line.setBackgroundColor(0xFFE2E8F0);
            this.likedBox.addView(line, new LinearLayout.LayoutParams(-1, this.dp(1)));
        }
    }

    private void refreshMine() {
        if (this.tvMineTime == null) return;
        long ms = this.store.listenMs() + this.listenAcc;
        long sec = ms / 1000L;
        long h = sec / 3600L;
        long m = (sec % 3600L) / 60L;
        long s = sec % 60L;
        String txt;
        if (h > 0) {
            txt = h + " 小时 " + m + " 分";
        } else {
            txt = m + " 分 " + s + " 秒";
        }
        this.tvMineTime.setText(txt);
        this.tvMineCount.setText("已听 " + this.store.plays() + " 首 · 喜欢 " + this.store.likedList().size() + " 首");
        if (this.tvDrawerTime != null) this.tvDrawerTime.setText("⏱ 听歌时长 · " + txt);
        if (this.mineSrcBox != null) {
            for (int i = 0; i < this.mineSrcBox.getChildCount() && i < Source.ALL.length; i++) {
                View v = this.mineSrcBox.getChildAt(i);
                if (v instanceof CheckBox) ((CheckBox) v).setChecked(this.store.srcOn(Source.ALL[i]));
            }
        }
    }

    private void flushListen() {
        if (this.listenAcc > 0) {
            this.store.addListenMs(this.listenAcc);
            this.listenAcc = 0;
        }
    }

    // ================= 歌词 =================

    private void loadLyrics(final Track track) {
        this.lrc = null;
        this.lastLyricIdx = -2;
        this.tvLyricNow.setText("…");
        this.tvLyricNext.setText("");
        if (track.nid == null || track.nid.length() == 0) return;
        final String nid = track.nid;
        new Thread(new Runnable() {
            @Override
            public void run() {
                final Lrc l = Netease.fetchLyrics(nid);
                MainActivity.this.ui.post(new Runnable() {
                    @Override
                    public void run() {
                        if (MainActivity.this.current == track) {
                            MainActivity.this.lrc = l;
                            MainActivity.this.lastLyricIdx = -2;
                        }
                    }
                });
            }
        }).start();
    }

    private void setLyricLine(String now, String next, boolean anim) {
        if (now == null || now.length() == 0) now = "…………";
        this.tvLyricNow.setText(now);
        this.tvLyricNext.setText(next == null ? "" : next);
        if (this.ov1 != null) this.ov1.setText(now);
        if (this.ov2 != null) this.ov2.setText(next == null ? "" : next);
        if (anim) {
            this.tvLyricNow.setAlpha(0.0f);
            this.tvLyricNow.setTranslationY((float) this.dp(14));
            this.tvLyricNow.animate().alpha(1.0f).translationY(0.0f).setDuration(260L).start();
            this.tvLyricNext.setAlpha(0.0f);
            this.tvLyricNext.setTranslationY((float) this.dp(10));
            this.tvLyricNext.animate().alpha(1.0f).translationY(0.0f).setDuration(300L).start();
        }
    }

    private void updateLyric(int n) {
        Lrc l = this.lrc;
        if (l == null) return;
        int idx = l.indexAt(n);
        if (idx == this.lastLyricIdx) return;
        this.lastLyricIdx = idx;
        String now = idx >= 0 && idx < l.lines.length ? l.lines[idx].trim() : "";
        String next = idx + 1 < l.lines.length ? l.lines[idx + 1].trim() : "";
        this.setLyricLine(now, next, true);
        if (this.lrcDlg != null && this.lrcDlg.isShowing()) {
            this.highlightLine(idx, true);
        }
    }

    private void showLyricsDialog() {
        if (this.lrc == null || this.lrc.times == null || this.lrc.times.length == 0) {
            Toast.makeText(this, Tx.s("这首没有歌词", "这首歌…没词…嗯"), Toast.LENGTH_SHORT).show();
            return;
        }
        if (this.lrcDlg != null && this.lrcDlg.isShowing()) { this.lrcDlg.dismiss(); return; }
        this.lrcDlg = new Dialog(this);
        this.lrcDlg.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        final Dialog dlg = this.lrcDlg;
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xFF0B1220, 0xFF1E293B});
        box.setBackground(bg);
        box.setPadding(this.dp(18), this.dp(22), this.dp(18), this.dp(8));

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView ttl = new TextView(this);
        String nm = this.current != null ? this.current.title + " · " : "";
        ttl.setText(Tx.s(nm + "歌词 · 点一行跳过去", nm + "词…点哪儿塞哪儿"));
        ttl.setTextColor(0xFFE2E8F0);
        ttl.setTextSize(15.0f);
        ttl.setTypeface(Typeface.DEFAULT_BOLD);
        head.addView(ttl, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView close = new TextView(this);
        close.setText("✕");
        close.setTextColor(0xFF94A3B8);
        close.setTextSize(18.0f);
        close.setPadding(this.dp(12), this.dp(2), this.dp(2), this.dp(2));
        close.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { dlg.dismiss(); }
        });
        head.addView(close);
        box.addView(head);

        this.lrcScroll = new ScrollView(this);
        this.lrcBox = new LinearLayout(this);
        this.lrcBox.setOrientation(LinearLayout.VERTICAL);
        this.lrcScroll.addView(this.lrcBox);
        this.lrcViews = new ArrayList<TextView>();
        int sh = this.getResources().getDisplayMetrics().heightPixels;
        View topPad = new View(this);
        this.lrcBox.addView(topPad, new LinearLayout.LayoutParams(-1, (int) (sh * 0.32f)));
        for (int i = 0; i < this.lrc.times.length; i++) {
            final int idx = i;
            TextView line = new TextView(this);
            line.setText(this.lrc.lines[i]);
            line.setTextSize(15.0f);
            line.setTextColor(0xFF64748B);
            line.setGravity(17);
            line.setPadding(this.dp(10), this.dp(11), this.dp(10), this.dp(11));
            line.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (MainActivity.this.player != null && MainActivity.this.ready) {
                        try { MainActivity.this.player.seekTo((int) MainActivity.this.lrc.times[idx]); } catch (Exception e) { }
                    }
                    MainActivity.this.lastLyricIdx = idx;
                    MainActivity.this.highlightLine(idx, true);
                }
            });
            this.lrcBox.addView(line);
            this.lrcViews.add(line);
        }
        View botPad = new View(this);
        this.lrcBox.addView(botPad, new LinearLayout.LayoutParams(-1, (int) (sh * 0.4f)));
        box.addView(this.lrcScroll, new LinearLayout.LayoutParams(-1, 0, 1.0f));

        this.lrcDlg.setContentView(box);
        this.lrcDlg.setOnDismissListener(new DialogInterface.OnDismissListener() {
            public void onDismiss(DialogInterface di) {
                MainActivity.this.lrcDlg = null;
                MainActivity.this.lrcViews = new ArrayList<TextView>();
                MainActivity.this.lrcScroll = null;
                MainActivity.this.lrcBox = null;
            }
        });
        this.lrcDlg.show();
        if (this.lrcDlg.getWindow() != null) {
            this.lrcDlg.getWindow().setLayout(-1, -1);
            this.lrcDlg.getWindow().setBackgroundDrawable(new ColorDrawable(0xFF0B1220));
        }
        int cur = this.lrc.indexAt(this.player != null && this.ready ? this.player.getCurrentPosition() : 0);
        this.highlightLine(cur, true);
    }

    private void highlightLine(final int idx, final boolean scroll) {
        this.lrcIdxNow = idx;
        for (int k = 0; k < this.lrcViews.size(); k++) {
            TextView v = this.lrcViews.get(k);
            boolean cur = k == idx;
            boolean next = k == idx + 1;
            v.setTextColor(cur ? 0xFFFFFFFF : (next ? 0xFFCBD5E1 : 0xFF64748B));
            v.setTextSize(cur ? 19.0f : 15.0f);
            v.setTypeface(cur ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            if (cur) {
                v.setShadowLayer(12.0f, 0.0f, 0.0f, 0xFF60A5FA);
                v.animate().alpha(1.0f).setDuration(180L).start();
            } else {
                v.setShadowLayer(0.0f, 0.0f, 0.0f, 0);
            }
        }
        if (scroll && this.lrcScroll != null && idx >= 0 && idx < this.lrcViews.size()) {
            final TextView tv = this.lrcViews.get(idx);
            this.lrcScroll.post(new Runnable() {
                public void run() {
                    if (MainActivity.this.lrcScroll == null) return;
                    int y = tv.getTop() - MainActivity.this.lrcScroll.getHeight() / 2 + tv.getHeight() / 2;
                    if (y < 0) y = 0;
                    MainActivity.this.lrcScroll.smoothScrollTo(0, y);
                }
            });
        }
    }

    private String fmt(int n) {
        if (n < 0) n = 0;
        int s = n / 1000;
        return String.format("%d:%02d", s / 60, s % 60);
    }

    // ================= 搜索 =================

    private void openSearch() {
        final Dialog dialog = new Dialog(this);
        LinearLayout L = new LinearLayout(this);
        L.setOrientation(LinearLayout.VERTICAL);
        L.setBackgroundColor(0xFFFFFFFF);
        L.setPadding(this.dp(18), this.dp(16), this.dp(18), this.dp(12));

        TextView head = new TextView(this);
        head.setText(Tx.s("搜索", "想被谁填满…"));
        head.setTextSize(18.0f);
        head.setTextColor(INK);
        head.setTypeface(Typeface.DEFAULT_BOLD);
        L.addView(head);

        LinearLayout srcRow = new LinearLayout(this);
        srcRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams srLp = new LinearLayout.LayoutParams(-1, -2);
        srLp.topMargin = this.dp(6);
        srcRow.setLayoutParams(srLp);
        for (int i = 0; i < Source.ALL.length; i++) {
            final String nm = Source.ALL[i];
            final Button b = this.chip((this.store.srcOn(nm) ? "✓ " : "") + nm);
            b.setTextSize(11.0f);
            if (!this.store.srcOn(nm)) {
                b.setTextColor(MUTED);
                b.setBackground(this.round(CARD, 16));
            }
            b.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    boolean now = !MainActivity.this.store.srcOn(nm);
                    MainActivity.this.store.setSrcOn(nm, now);
                    b.setText((now ? "✓ " : "") + nm);
                    b.setTextColor(now ? ACCENT : MUTED);
                    b.setBackground(MainActivity.this.round(now ? ACCENT_LIGHT : CARD, 16));
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, this.dp(30));
            lp.rightMargin = this.dp(6);
            srcRow.addView(b, lp);
        }
        L.addView(srcRow);

        final EditText edit = new EditText(this);
        edit.setHint(Tx.s("歌名 / 歌手", "想要谁的声音…"));
        edit.setSingleLine(true);
        edit.setTextColor(INK);
        L.addView(edit);

        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        Button btnGo = new Button(this);
        btnGo.setText(Tx.s("搜索", "找"));
        btnGo.setAllCaps(false);
        btnGo.setTextColor(0xFFFFFFFF);
        btnGo.setBackground(this.round(ACCENT, 12));
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(0, -2, 1.0f);
        glp.rightMargin = this.dp(6);
        btns.addView(btnGo, glp);
        Button btnArtist = new Button(this);
        btnArtist.setText(Tx.s("歌手", "找歌手"));
        btnArtist.setAllCaps(false);
        btnArtist.setTextColor(ACCENT);
        btnArtist.setBackground(this.round(ACCENT_LIGHT, 12));
        btns.addView(btnArtist, new LinearLayout.LayoutParams(0, -2, 1.0f));
        L.addView(btns);

        ListView lv = new ListView(this);
        lv.setLayoutParams(new LinearLayout.LayoutParams(-1, this.dp(360)));
        L.addView(lv);

        final ArrayList<Object> objs = new ArrayList<Object>();
        final ArrayList<String> labels = new ArrayList<String>();
        final ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, labels) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View v = super.getView(position, convertView, parent);
                TextView tv = (TextView) v.findViewById(android.R.id.text1);
                String sv = labels.get(position);
                if (sv != null && sv.startsWith("👑")) {
                    tv.setTextColor(VIP_PINK);
                    tv.setTypeface(Typeface.DEFAULT_BOLD);
                } else if (sv != null && (sv.startsWith("歌手") || sv.startsWith("♪") || sv.startsWith("搜索") || sv.startsWith("没"))) {
                    tv.setTextColor(ACCENT);
                    tv.setTypeface(Typeface.DEFAULT);
                } else {
                    tv.setTextColor(INK);
                    tv.setTypeface(Typeface.DEFAULT);
                }
                return v;
            }
        };
        lv.setAdapter(adapter);

        final Runnable fillSongs = new Runnable() {
            public void run() {
                // placeholder replaced by closures below
            }
        };

        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> av, View view, int pos, long id) {
                if (pos < 0 || pos >= objs.size()) return;
                Object o = objs.get(pos);
                if (o instanceof Track) {
                    MainActivity.this.searchToken++;
                    dialog.dismiss();
                    MainActivity.this.queue = new ArrayList<Track>();
                    MainActivity.this.queueIdx = -1;
                    MainActivity.this.startTrack((Track) o);
                } else if (o instanceof String) {
                    final String artist = (String) o;
                    labels.clear();
                    labels.add(Tx.s("正在翻ta的作品…", "正在翻她的…"));
                    objs.clear();
                    adapter.notifyDataSetChanged();
                    final int token = ++MainActivity.this.searchToken;
                    new Thread(new Runnable() {
                        public void run() {
                            final List<Track> list = Netease.searchSongs(artist);
                            MainActivity.this.ui.post(new Runnable() {
                                public void run() {
                                    if (token != MainActivity.this.searchToken) return;
                                    labels.clear();
                                    objs.clear();
                                    for (int i = 0; i < list.size(); i++) {
                                        Track t = list.get(i);
                                        String pre = t.vip ? "👑VIP " : "";
                                        String suf = t.vip ? " · 会员免费听" : "";
                                        labels.add(pre + t.title + " — " + t.artist + suf);
                                        objs.add(t);
                                    }
                                    if (list.isEmpty()) labels.add(Tx.s("没有作品", "她什么都没有"));
                                    adapter.notifyDataSetChanged();
                                    MainActivity.this.tagSources(objs, labels, adapter, token);
                                }
                            });
                        }
                    }).start();
                }
            }
        });

        btnGo.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                final String q = edit.getText().toString().trim();
                if (q.length() == 0) return;
                labels.clear();
                labels.add(Tx.s("搜索中…", "正在翻…"));
                objs.clear();
                adapter.notifyDataSetChanged();
                final int token = ++MainActivity.this.searchToken;
                new Thread(new Runnable() {
                    public void run() {
                        final List<Track> list = Netease.searchSongs(q);
                        MainActivity.this.ui.post(new Runnable() {
                            public void run() {
                                if (token != MainActivity.this.searchToken) return;
                                labels.clear();
                                objs.clear();
                                for (int i = 0; i < list.size(); i++) {
                                    Track t = list.get(i);
                                    String pre = t.vip ? "👑VIP " : "";
                                    String suf = t.vip ? " · 会员免费听" : "";
                                    labels.add(pre + t.title + " — " + t.artist + suf);
                                    objs.add(t);
                                }
                                if (list.isEmpty()) labels.add(Tx.s("没有结果", "什么都没有…嗯"));
                                adapter.notifyDataSetChanged();
                                MainActivity.this.tagSources(objs, labels, adapter, token);
                            }
                        });
                    }
                }).start();
            }
        });

        btnArtist.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                final String q = edit.getText().toString().trim();
                if (q.length() == 0) return;
                labels.clear();
                labels.add(Tx.s("搜索中…", "正在翻…"));
                objs.clear();
                adapter.notifyDataSetChanged();
                final int token = ++MainActivity.this.searchToken;
                new Thread(new Runnable() {
                    public void run() {
                        final List<String> list = Netease.searchArtists(q);
                        MainActivity.this.ui.post(new Runnable() {
                            public void run() {
                                if (token != MainActivity.this.searchToken) return;
                                labels.clear();
                                objs.clear();
                                for (int i = 0; i < list.size(); i++) {
                                    labels.add("歌手 ▸ " + list.get(i));
                                    objs.add(list.get(i));
                                }
                                if (labels.isEmpty()) labels.add(Tx.s("没有歌手", "找不到"));
                                adapter.notifyDataSetChanged();
                            }
                        });
                    }
                }).start();
            }
        });

        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            public void onDismiss(DialogInterface di) { MainActivity.this.searchToken++; }
        });
        dialog.setContentView(L);
        dialog.show();
        if (dialog.getWindow() != null) dialog.getWindow().setLayout(-1, -2);
    }

    private void tagSources(final ArrayList<Object> objs, final ArrayList<String> labels,
                            final ArrayAdapter<String> adapter, final int token) {
        new Thread(new Runnable() {
            public void run() {
                int limit = Math.min(objs.size(), 10);
                for (int i = 0; i < limit; i++) {
                    if (token != MainActivity.this.searchToken) return;
                    final int idx = i;
                    Object o = objs.get(idx);
                    if (!(o instanceof Track)) continue;
                    Track t = (Track) o;
                    Stream s = Source.findFirst(t, MainActivity.this.store.enabledSources());
                    final String tag = s != null ? (" ✓" + s.src) : " ✗无源";
                    MainActivity.this.ui.post(new Runnable() {
                        public void run() {
                            if (token != MainActivity.this.searchToken) return;
                            if (idx < labels.size()) {
                                labels.set(idx, labels.get(idx) + tag);
                                adapter.notifyDataSetChanged();
                            }
                        }
                    });
                }
            }
        }).start();
    }

    // ================= 悬浮词 =================

    private void toggleFloat() {
        if (this.floatOn) {
            this.removeOverlay();
            this.floatOn = false;
            this.applyTexts();
            return;
        }
        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
            Toast.makeText(this, Tx.s("请先给「显示在其他应用上层」权限", "先让我贴在你身上…"), Toast.LENGTH_LONG).show();
            try {
                this.startActivity(new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION", Uri.parse("package:" + this.getPackageName())));
            } catch (Exception e) { }
            return;
        }
        this.addOverlay();
        this.floatOn = this.ovView != null;
        this.applyTexts();
    }

    private void addOverlay() {
        this.wm = (WindowManager) this.getSystemService("window");
        LinearLayout v = new LinearLayout(this);
        v.setOrientation(LinearLayout.VERTICAL);
        v.setPadding(this.dp(14), this.dp(10), this.dp(14), this.dp(10));
        this.ov1 = new TextView(this);
        this.ov1.setTextSize(15.0f);
        this.ov1.setTypeface(Typeface.DEFAULT_BOLD);
        this.ov2 = new TextView(this);
        this.ov2.setTextSize(12.0f);
        v.addView(this.ov1);
        v.addView(this.ov2);
        this.ov1.setText(this.tvLyricNow.getText());
        this.ov2.setText(this.tvLyricNext.getText());
        this.ovView = v;
        this.applyOverlayStyle();
        int type = Build.VERSION.SDK_INT >= 26 ? 2038 : 2002;
        this.ovParams = new WindowManager.LayoutParams(-2, -2, type, 520, -3);
        this.ovParams.gravity = Gravity.LEFT | Gravity.TOP;
        this.ovParams.x = this.dp(24);
        this.ovParams.y = this.dp(240);

        this.ovLongPress = new Runnable() {
            public void run() { MainActivity.this.floatMenu(); }
        };
        v.setOnTouchListener(new View.OnTouchListener() {
            float dx;
            float dy;
            float downX;
            float downY;
            boolean dragging;

            public boolean onTouch(View view, MotionEvent ev) {
                switch (ev.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        this.downX = ev.getRawX();
                        this.downY = ev.getRawY();
                        this.dragging = false;
                        this.dx = ev.getRawX() - (float) MainActivity.this.ovParams.x;
                        this.dy = ev.getRawY() - (float) MainActivity.this.ovParams.y;
                        MainActivity.this.ui.postDelayed(MainActivity.this.ovLongPress, 550L);
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        if (Math.abs(ev.getRawX() - this.downX) > MainActivity.this.dp(8)
                                || Math.abs(ev.getRawY() - this.downY) > MainActivity.this.dp(8)) {
                            this.dragging = true;
                        }
                        if (this.dragging) {
                            MainActivity.this.ui.removeCallbacks(MainActivity.this.ovLongPress);
                            MainActivity.this.ovParams.x = (int) (ev.getRawX() - this.dx);
                            MainActivity.this.ovParams.y = (int) (ev.getRawY() - this.dy);
                            if (MainActivity.this.wm != null && MainActivity.this.ovView != null) {
                                MainActivity.this.wm.updateViewLayout(MainActivity.this.ovView, MainActivity.this.ovParams);
                            }
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        MainActivity.this.ui.removeCallbacks(MainActivity.this.ovLongPress);
                        return true;
                }
                return true;
            }
        });
        try {
            this.wm.addView(v, this.ovParams);
        } catch (Exception e) {
            this.ovView = null;
        }
    }

    private void applyOverlayStyle() {
        int bg = this.store.ovBg();
        int a = this.store.ovAlpha();
        int bgc = Color.argb(a, Color.red(bg), Color.green(bg), Color.blue(bg));
        int fg = this.store.ovFg();
        if (this.ovView != null) {
            this.ovView.setBackground(this.round(bgc, 14));
        }
        if (this.ov1 != null) this.ov1.setTextColor(fg);
        if (this.ov2 != null) this.ov2.setTextColor(Color.argb(190, Color.red(fg), Color.green(fg), Color.blue(fg)));
        if (this.stylePreview != null) {
            this.stylePreview.setBackground(this.round(bgc, 12));
            this.stylePreview.setTextColor(fg);
        }
    }

    private void floatMenu() {
        final Dialog d = new Dialog(this);
        LinearLayout L = new LinearLayout(this);
        L.setOrientation(LinearLayout.VERTICAL);
        L.setBackgroundColor(0xFFFFFFFF);
        L.setPadding(this.dp(18), this.dp(14), this.dp(18), this.dp(10));
        TextView t = new TextView(this);
        t.setText("悬浮词");
        t.setTextSize(16.0f);
        t.setTextColor(INK);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        L.addView(t);
        Button b1 = new Button(this);
        b1.setText("改外观（文字 / 背景 / 透明度）");
        b1.setAllCaps(false);
        b1.setTextColor(ACCENT);
        b1.setBackground(this.round(ACCENT_LIGHT, 12));
        b1.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                d.dismiss();
                MainActivity.this.openFloatStyle();
            }
        });
        L.addView(b1);
        Button b2 = new Button(this);
        b2.setText("关闭悬浮词");
        b2.setAllCaps(false);
        b2.setTextColor(0xFFFFFFFF);
        b2.setBackground(this.round(ACCENT, 12));
        b2.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                d.dismiss();
                MainActivity.this.removeOverlay();
                MainActivity.this.floatOn = false;
                MainActivity.this.applyTexts();
            }
        });
        L.addView(b2);
        Button b3 = new Button(this);
        b3.setText("取消");
        b3.setAllCaps(false);
        b3.setTextColor(MUTED);
        b3.setBackground(this.round(CARD, 12));
        b3.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { d.dismiss(); }
        });
        L.addView(b3);
        d.setContentView(L);
        d.show();
        if (d.getWindow() != null) d.getWindow().setLayout(-1, -2);
    }

    private void paintSwatch(View v, int color, boolean fg) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(color);
        int cur = fg ? this.store.ovFg() : this.store.ovBg();
        if (cur == color) {
            g.setStroke(this.dp(3), ACCENT);
        } else {
            g.setStroke(this.dp(1), 0xFFCBD5E1);
        }
        v.setBackground(g);
    }

    private View swatchGrid(final int[] pal, final boolean fg) {
        final List<View> views = new ArrayList<View>();
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < pal.length; i += 4) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int k = i; k < Math.min(i + 4, pal.length); k++) {
                final int c = pal[k];
                View v = new View(this);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(this.dp(34), this.dp(34));
                lp.setMargins(this.dp(6), this.dp(6), this.dp(6), this.dp(6));
                v.setLayoutParams(lp);
                views.add(v);
                this.paintSwatch(v, c, fg);
                v.setOnClickListener(new View.OnClickListener() {
                    public void onClick(View x) {
                        if (fg) MainActivity.this.store.setOvFg(c);
                        else MainActivity.this.store.setOvBg(c);
                        MainActivity.this.applyOverlayStyle();
                        for (int j = 0; j < views.size(); j++) {
                            MainActivity.this.paintSwatch(views.get(j), pal[j], fg);
                        }
                    }
                });
                row.addView(v);
            }
            box.addView(row);
        }
        return box;
    }

    private void openFloatStyle() {
        final int[] fgPal = { 0xFFFFFFFF, 0xFF0F172A, 0xFFFDE047, 0xFFF472B6, 0xFF22D3EE, 0xFF4ADE80, 0xFFFB923C, 0xFFA78BFA };
        final int[] bgPal = { 0xFF1E293B, 0xFF000000, 0xFF1D4ED8, 0xFF7C3AED, 0xFFDB2777, 0xFF15803D, 0xFFF1F5F9, 0xFF92400E };
        final Dialog d = new Dialog(this);
        LinearLayout L = new LinearLayout(this);
        L.setOrientation(LinearLayout.VERTICAL);
        L.setBackgroundColor(0xFFFFFFFF);
        L.setPadding(this.dp(18), this.dp(14), this.dp(18), this.dp(10));

        TextView head = new TextView(this);
        head.setText("悬浮词外观");
        head.setTextSize(17.0f);
        head.setTextColor(INK);
        head.setTypeface(Typeface.DEFAULT_BOLD);
        L.addView(head);

        this.stylePreview = new TextView(this);
        this.stylePreview.setText("歌词预览 · 浮在屏幕上");
        this.stylePreview.setTextSize(14.0f);
        this.stylePreview.setGravity(17);
        this.stylePreview.setPadding(this.dp(12), this.dp(10), this.dp(12), this.dp(10));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(-1, -2);
        plp.topMargin = this.dp(10);
        L.addView(this.stylePreview, plp);

        TextView l1 = new TextView(this);
        l1.setText("文字颜色（点一下）");
        l1.setTextSize(12.0f);
        l1.setTextColor(MUTED);
        l1.setPadding(0, this.dp(12), 0, 0);
        L.addView(l1);
        L.addView(this.swatchGrid(fgPal, true));

        TextView l2 = new TextView(this);
        l2.setText("背景颜色（点一下）");
        l2.setTextSize(12.0f);
        l2.setTextColor(MUTED);
        l2.setPadding(0, this.dp(8), 0, 0);
        L.addView(l2);
        L.addView(this.swatchGrid(bgPal, false));

        final TextView l3 = new TextView(this);
        int pct = this.store.ovAlpha() * 100 / 255;
        l3.setText("不透明度 " + pct + "%");
        l3.setTextSize(12.0f);
        l3.setTextColor(MUTED);
        l3.setPadding(0, this.dp(12), 0, 0);
        L.addView(l3);

        SeekBar sb = new SeekBar(this);
        sb.setMax(80);
        int p0 = pct - 20;
        if (p0 < 0) p0 = 0;
        if (p0 > 80) p0 = 80;
        sb.setProgress(p0);
        sb.setProgressTintList(ColorStateList.valueOf(ACCENT));
        sb.setThumbTintList(ColorStateList.valueOf(ACCENT));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                int pc = 20 + p;
                MainActivity.this.store.setOvAlpha(pc * 255 / 100);
                l3.setText("不透明度 " + pc + "%");
                MainActivity.this.applyOverlayStyle();
            }
            public void onStartTrackingTouch(SeekBar s) { }
            public void onStopTrackingTouch(SeekBar s) { }
        });
        L.addView(sb);

        Button ok = new Button(this);
        ok.setText("完成");
        ok.setAllCaps(false);
        ok.setTextColor(0xFFFFFFFF);
        ok.setBackground(this.round(ACCENT, 12));
        ok.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                MainActivity.this.stylePreview = null;
                d.dismiss();
            }
        });
        L.addView(ok);
        d.setOnDismissListener(new DialogInterface.OnDismissListener() {
            public void onDismiss(DialogInterface di) { MainActivity.this.stylePreview = null; }
        });
        this.applyOverlayStyle();
        d.setContentView(L);
        d.show();
        if (d.getWindow() != null) d.getWindow().setLayout(-1, -2);
    }

    private void removeOverlay() {
        try {
            if (this.wm != null && this.ovView != null) this.wm.removeView(this.ovView);
        } catch (Exception e) { }
        this.ovView = null;
        this.ov1 = null;
        this.ov2 = null;
    }

    // ================= 赞助 / 链接 =================

    private void showSponsor() {
        Dialog d = new Dialog(this);
        LinearLayout L = new LinearLayout(this);
        L.setOrientation(LinearLayout.VERTICAL);
        L.setBackgroundColor(0xFFFFFFFF);
        L.setPadding(this.dp(18), this.dp(16), this.dp(18), this.dp(12));
        TextView t = new TextView(this);
        t.setText("★ 赞助随声");
        t.setTextSize(18.0f);
        t.setTextColor(ACCENT);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setGravity(17);
        L.addView(t);
        TextView s = new TextView(this);
        s.setText("微信扫码，请作者喝一瓶水，感谢支持 🌿");
        s.setTextSize(12.0f);
        s.setTextColor(MUTED);
        s.setGravity(17);
        s.setPadding(0, this.dp(4), 0, this.dp(8));
        L.addView(s);
        ImageView iv = new ImageView(this);
        int id = this.getResources().getIdentifier("sponsor", "drawable", this.getPackageName());
        if (id != 0) iv.setImageResource(id);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(this.dp(230), this.dp(230));
        ilp.gravity = 17;
        L.addView(iv, ilp);
        Button ok = new Button(this);
        ok.setText("关闭");
        ok.setAllCaps(false);
        ok.setTextColor(ACCENT);
        ok.setBackground(this.round(ACCENT_LIGHT, 12));
        ok.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                // dialog is captured below via final array
            }
        });
        L.addView(ok);
        final Dialog dlg = d;
        ok.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { dlg.dismiss(); }
        });
        d.setContentView(L);
        d.show();
        if (d.getWindow() != null) d.getWindow().setLayout(-1, -2);
    }

    private void openLink(String url) {
        try {
            this.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            Toast.makeText(this, url, Toast.LENGTH_LONG).show();
        }
    }

    // ================= 生命周期 =================

    @Override
    protected void onPause() {
        super.onPause();
        this.flushListen();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        this.flushListen();
        this.ui.removeCallbacks(this.tick);
        if (this.player != null) {
            try { this.player.release(); } catch (Exception e) { }
            this.player = null;
        }
        if (this.floatOn) this.removeOverlay();
    }
}