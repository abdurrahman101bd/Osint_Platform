package com.ar.osint;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.AnimationSet;
import android.view.animation.ScaleAnimation;
import android.view.animation.TranslateAnimation;
import android.widget.TextView;
import android.os.Build;
import android.graphics.Color;

public class SplashActivity extends Activity {

    private final Handler handler = new Handler();

    private final String[] loadingMsgs = {
		"INITIALIZING...",
		"LOADING MODULES...",
		"SECURING CONNECTION...",
		"VERIFYING INTEGRITY...", 
		"READY."
	};

	private final int[] progressSteps = { 15, 40, 70, 90, 100 };
    private int msgIndex = 0;

    private View progressFill;
    private TextView loadingText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        getWindow().setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        );
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
			getWindow().setStatusBarColor(Color.parseColor("#0b0e14"));
			getWindow().setNavigationBarColor(Color.TRANSPARENT);
        }
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // null-safe: Whatever is available will be animated.
        loadingText  = (TextView) findViewById(R.id.loadingText);
        progressFill = findViewById(R.id.progressFill);

        final View logoBox       = findViewById(R.id.logoBox);
        final View ringInner     = findViewById(R.id.ringInner);
        final View ringOuter     = findViewById(R.id.ringOuter);
        final View appName       = findViewById(R.id.appName);
        final View appSub        = findViewById(R.id.appSub);
        final View splashDivider = findViewById(R.id.splashDivider);
        final View tagline       = findViewById(R.id.tagline);
        final View loaderWrap    = findViewById(R.id.loaderWrap);
        final View versionText   = findViewById(R.id.versionText);

        // ── Logo pop-in: delay 400ms ──────────────────────
        handler.postDelayed(new Runnable() {
				public void run() {
					if (logoBox != null) {
						AnimationSet anim = new AnimationSet(true);
						ScaleAnimation scale = new ScaleAnimation(
							0.5f, 1f, 0.5f, 1f,
							Animation.RELATIVE_TO_SELF, 0.5f,
							Animation.RELATIVE_TO_SELF, 0.5f);
						scale.setDuration(500);
						AlphaAnimation fade = new AlphaAnimation(0f, 1f);
						fade.setDuration(500);
						anim.addAnimation(scale);
						anim.addAnimation(fade);
						anim.setFillAfter(true);
						logoBox.startAnimation(anim);
						logoBox.setAlpha(1f);
					}
					fadeIn(ringInner, 600, 200);
					fadeIn(ringOuter, 600, 400);
				}
			}, 400);

        // ── App name: delay 800ms ─────────────────────────
        handler.postDelayed(new Runnable() {
				public void run() { slideUp(appName, 500); }
			}, 800);

        // ── Sub title: delay 950ms ────────────────────────
        handler.postDelayed(new Runnable() {
				public void run() { slideUp(appSub, 500); }
			}, 950);

        // ── Divider: delay 1100ms ─────────────────────────
        handler.postDelayed(new Runnable() {
				public void run() { fadeIn(splashDivider, 500, 0); }
			}, 1100);

        // ── Tagline: delay 1200ms ─────────────────────────
        handler.postDelayed(new Runnable() {
				public void run() { slideUp(tagline, 500); }
			}, 1200);

        // ── Loader + version: delay 1300ms ───────────────
        handler.postDelayed(new Runnable() {
				public void run() {
					fadeIn(loaderWrap, 500, 0);
					fadeIn(versionText, 500, 0);
					startLoadingCycle();
				}
			}, 1300);

        // ── Ring pulse: delay 1200ms ──────────────────────
        handler.postDelayed(new Runnable() {
				public void run() {
					startRingPulse(ringInner, 2500);
					startRingPulse(ringOuter, 2500);
				}
			}, 1200);
    }

    // ── Loading text + progress cycle ────────────────────
    private void startLoadingCycle() {
        handler.postDelayed(new Runnable() {
				public void run() {
					if (msgIndex < loadingMsgs.length) {
						if (loadingText != null) {
							loadingText.setText(loadingMsgs[msgIndex]);
						}
						animateProgress(progressSteps[msgIndex]);
						msgIndex++;

						if (msgIndex < loadingMsgs.length) {
							handler.postDelayed(this, 550);
						} else {
							handler.postDelayed(new Runnable() {
									public void run() {
										startActivity(new Intent(
														  SplashActivity.this, LoginActivity.class));
										finish();
									}
								}, 500);
						}
					}
				}
			}, 0);
    }

    // ── Progress bar width animate ────────────────────────
    private void animateProgress(final int percent) {
        if (progressFill == null) return;
        progressFill.post(new Runnable() {
				public void run() {
					if (progressFill.getParent() == null) return;
					final View parent = (View) progressFill.getParent();
					int targetWidth = (int) (parent.getWidth() * percent / 100f);
					android.view.ViewGroup.LayoutParams params =
						progressFill.getLayoutParams();
					params.width = targetWidth;
					progressFill.setLayoutParams(params);
				}
			});
    }

    // ── Ring pulse loop ───────────────────────────────────
    private void startRingPulse(final View ring, final long duration) {
        if (ring == null) return;
        ScaleAnimation pulse = new ScaleAnimation(
            1f, 1.08f, 1f, 1.08f,
            Animation.RELATIVE_TO_SELF, 0.5f,
            Animation.RELATIVE_TO_SELF, 0.5f);
        pulse.setDuration(duration / 2);
        pulse.setRepeatCount(Animation.INFINITE);
        pulse.setRepeatMode(Animation.REVERSE);
        ring.setAlpha(1f);
        ring.startAnimation(pulse);
    }

    // ── Fade in helper ────────────────────────────────────
    private void fadeIn(final View v, final long duration, final long startDelay) {
        if (v == null) return;
        handler.postDelayed(new Runnable() {
				public void run() {
					AlphaAnimation anim = new AlphaAnimation(0f, 1f);
					anim.setDuration(duration);
					anim.setFillAfter(true);
					v.setAlpha(1f);
					v.startAnimation(anim);
				}
			}, startDelay);
    }

    // ── Slide up + fade helper ────────────────────────────
    private void slideUp(final View v, final long duration) {
        if (v == null) return;
        AnimationSet anim = new AnimationSet(true);
        TranslateAnimation slide = new TranslateAnimation(0, 0, 30, 0);
        slide.setDuration(duration);
        AlphaAnimation fade = new AlphaAnimation(0f, 1f);
        fade.setDuration(duration);
        anim.addAnimation(slide);
        anim.addAnimation(fade);
        anim.setFillAfter(true);
        v.setAlpha(1f);
        v.startAnimation(anim);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}

