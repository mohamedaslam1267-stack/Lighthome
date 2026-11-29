package com.lite.tvhome;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.InputStream;

public class WelcomeActivity extends Activity {

    private static final int SHOW_MS = 2500;
    private static final int GOLD = 0xFFD8A028;
    private final Handler handler = new Handler();
    private boolean done = false;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        float d = getResources().getDisplayMetrics().density;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.BLACK);

        Bitmap bmp = null;
        try (InputStream in = getAssets().open("welcome.jpg")) {
            bmp = BitmapFactory.decodeStream(in);
        } catch (Exception ignored) { }

        if (bmp != null) {
            ImageView iv = new ImageView(this);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iv.setImageBitmap(bmp);
            root.addView(iv, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        } else {
            // fallback if image missing: Arabic text from system font
            TextView ar = new TextView(this);
            ar.setText("\u0645\u0627 \u0634\u0627\u0621 \u0627\u0644\u0644\u0647");
            ar.setTextColor(GOLD);
            ar.setTextSize(72);
            ar.setGravity(Gravity.CENTER);
            root.addView(ar, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        }

        TextView en = new TextView(this);
        en.setText("MASHA ALLAH");
        en.setTextColor(GOLD);
        en.setTextSize(24);
        en.setLetterSpacing(0.35f);
        en.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        en.setGravity(Gravity.CENTER);
        en.setPadding(0, 0, 0, (int) (56 * d));
        root.addView(en, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        setContentView(root);
        handler.postDelayed(this::go, SHOW_MS);
    }

    private void go() {
        if (done) return;
        done = true;
        startActivity(new Intent(this, MainActivity.class));
        finish();
        overridePendingTransition(0, 0);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent e) {
        go(); // any remote key skips the welcome screen
        return true;
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
