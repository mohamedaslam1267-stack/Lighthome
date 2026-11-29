package com.lite.tvhome;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextClock;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends Activity {

    private LinearLayout grid;
    private TextView net;
    private float d;
    private int screenW;

    private int dp(int v) { return (int) (v * d + 0.5f); }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        d = getResources().getDisplayMetrics().density;
        screenW = getResources().getDisplayMetrics().widthPixels;

        FrameLayout root = new FrameLayout(this);
        // Static wallpaper: deep blue -> near black (no image, no animation)
        root.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFF1E2A4A, 0xFF0A0A12}));

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(48), dp(20), dp(48), dp(4));

        header.addView(makePill("\u2699  Settings", new Intent(Settings.ACTION_SETTINGS)));
        header.addView(makePill("Wi-Fi", new Intent(Settings.ACTION_WIFI_SETTINGS)));

        View fill = new View(this);
        header.addView(fill, new LinearLayout.LayoutParams(0, 0, 1f));

        net = new TextView(this);
        net.setTextSize(16);
        net.setPadding(0, 0, dp(24), 0);
        header.addView(net);

        TextClock clock = new TextClock(this);
        clock.setFormat12Hour("h:mm a");
        clock.setFormat24Hour("HH:mm");
        clock.setTextColor(Color.WHITE);
        clock.setTextSize(30);
        clock.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        header.addView(clock);
        page.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        sv.setClipChildren(false);
        sv.setClipToPadding(false);
        sv.setPadding(0, dp(8), 0, dp(24));
        grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        grid.setClipChildren(false);
        grid.setPadding(dp(36), 0, dp(36), 0);
        sv.addView(grid);
        page.addView(sv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        root.addView(page, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);
    }

    @Override
    protected void onStart() {
        super.onStart();
        loadApps();
        refreshNet();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshNet();
    }

    private void refreshNet() {
        String text = "\u25CF  No network";
        int color = 0xFFFF6B6B;
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo ni = cm.getActiveNetworkInfo();
            if (ni != null && ni.isConnected()) {
                color = 0xFF5AD07A;
                if (ni.getType() == ConnectivityManager.TYPE_WIFI) text = "\u25CF  Wi-Fi";
                else if (ni.getType() == ConnectivityManager.TYPE_ETHERNET) text = "\u25CF  Ethernet";
                else text = "\u25CF  Online";
            }
        } catch (Exception e) {
            net.setText("");
            return;
        }
        net.setText(text);
        net.setTextColor(color);
    }

    private void loadApps() {
        grid.removeAllViews();
        final PackageManager pm = getPackageManager();
        List<ResolveInfo> all = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        seen.add(getPackageName());
        String[] cats = {Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER};
        for (String c : cats) {
            Intent i = new Intent(Intent.ACTION_MAIN).addCategory(c);
            for (ResolveInfo ri : pm.queryIntentActivities(i, 0)) {
                if (seen.add(ri.activityInfo.packageName)) all.add(ri);
            }
        }
        Collections.sort(all, (a, b2) -> a.loadLabel(pm).toString()
                .compareToIgnoreCase(b2.loadLabel(pm).toString()));

        int cols = Math.max(3, Math.round(screenW / (float) dp(240)));
        int tileW = (screenW - dp(72)) / cols;

        LinearLayout row = null;
        View first = null;
        int n = all.size();
        for (int idx = 0; idx < n; idx++) {
            if (idx % cols == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setClipChildren(false);
                grid.addView(row);
            }
            ResolveInfo ri = all.get(idx);
            Intent launch = new Intent(Intent.ACTION_MAIN)
                    .setClassName(ri.activityInfo.packageName, ri.activityInfo.name)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            View t = makeTile(tileW, ri.activityInfo.loadBanner(pm), ri.loadIcon(pm),
                    ri.loadLabel(pm).toString(), launch, ri.activityInfo.packageName);
            row.addView(t);
            if (first == null) first = t;
        }
        if (first != null) first.requestFocus();
    }

    private View makeTile(int tileW, Drawable banner, Drawable icon, String label,
                          final Intent launch, final String pkg) {
        int cardW = tileW - dp(24);
        int cardH = cardW * 9 / 16;

        LinearLayout tile = new LinearLayout(this);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setLayoutParams(new LinearLayout.LayoutParams(tileW, ViewGroup.LayoutParams.WRAP_CONTENT));
        tile.setPadding(dp(12), dp(12), dp(12), dp(8));
        tile.setFocusable(true);
        tile.setClickable(true);

        final FrameLayout card = new FrameLayout(this);
        card.setBackground(rounded(0xFF2C2C2E, 16));
        card.setClipToOutline(true);
        card.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View v, Outline o) {
                o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), 16 * d);
            }
        });

        if (banner != null) {
            ImageView iv = new ImageView(this);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            iv.setImageDrawable(banner);
            card.addView(iv, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } else if (icon != null) {
            ImageView iv = new ImageView(this);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iv.setImageDrawable(icon);
            int s = cardH * 60 / 100;
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(s, s, Gravity.CENTER);
            card.addView(iv, lp);
        } else {
            TextView g = new TextView(this);
            g.setText("\u2699");
            g.setTextColor(Color.WHITE);
            g.setTextSize(36);
            g.setGravity(Gravity.CENTER);
            card.addView(g, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        tile.addView(card, new LinearLayout.LayoutParams(cardW, cardH));

        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(0xFFE5E5EA);
        tv.setTextSize(14);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(0, dp(8), 0, 0);
        tile.addView(tv, new LinearLayout.LayoutParams(cardW, ViewGroup.LayoutParams.WRAP_CONTENT));

        final GradientDrawable ring = new GradientDrawable();
        ring.setColor(Color.TRANSPARENT);
        ring.setStroke(dp(5), Color.WHITE);
        ring.setCornerRadius(dp(16));

        tile.setOnFocusChangeListener((v, has) -> {
            // instant (no animation): white ring + slight enlarge
            card.setForeground(has ? ring : null);
            v.setScaleX(has ? 1.07f : 1f);
            v.setScaleY(has ? 1.07f : 1f);
            v.setTranslationZ(has ? 8 : 0);
        });
        tile.setOnClickListener(v -> {
            try { startActivity(launch); } catch (Exception ignored) { }
        });
        if (pkg != null) {
            tile.setOnLongClickListener(v -> {
                try {
                    startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.parse("package:" + pkg)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                } catch (Exception ignored) { }
                return true;
            });
        }
        return tile;
    }

    private View makePill(String text, final Intent intent) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(Color.WHITE);
        t.setTextSize(16);
        t.setPadding(dp(18), dp(10), dp(18), dp(10));
        t.setFocusable(true);
        t.setClickable(true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, dp(14), 0);
        t.setLayoutParams(lp);
        t.setBackground(rounded(0x22FFFFFF, 22));
        final GradientDrawable on = rounded(0x66FFFFFF, 22);
        final GradientDrawable off = rounded(0x22FFFFFF, 22);
        t.setOnFocusChangeListener((v, has) -> v.setBackground(has ? on : off));
        t.setOnClickListener(v -> {
            try {
                startActivity(new Intent(intent).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            } catch (Exception e) {
                try {
                    startActivity(new Intent(Settings.ACTION_SETTINGS)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                } catch (Exception ignored) { }
            }
        });
        return t;
    }

    private GradientDrawable rounded(int color, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        return g;
    }

    @Override
    public void onBackPressed() { /* stay on home */ }
}
