package com.ar.osint;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.text.format.DateFormat;
import android.view.*;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.Button;
import android.widget.TextView;
import java.util.Date;
import android.os.Build;
import android.graphics.Color;
import android.view.animation.*;
import android.widget.*;
import android.animation.*;

public class LoginActivity extends Activity {

    private String pin = "";
    private int attempts = 0;
    private boolean locked = false;
	private View att1, att2, att3;
    private int countdownSec = 0;

    private View dot1, dot2, dot3, dot4;
    private TextView errorText, lastLoginText;
    private final Handler handler = new Handler();

	private View ringInner, ringOuter, logoBox, splashDivider;
    private TextView titleText, subText;

    private SharedPreferences prefs;

    private boolean animationStarted = false;
	private boolean isTimerJustFinished = false;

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
        setContentView(R.layout.activity_login);

        prefs = getSharedPreferences("osint", MODE_PRIVATE);

        if (!prefs.getBoolean("login_enabled", false)) {
			navigateAfterLogin();
			return;
		}

        dot1 = findViewById(R.id.dot1);
        dot2 = findViewById(R.id.dot2);
        dot3 = findViewById(R.id.dot3);
        dot4 = findViewById(R.id.dot4);
        errorText     = (TextView) findViewById(R.id.errorText);
        lastLoginText = (TextView) findViewById(R.id.lastLoginText);
		att1 = findViewById(R.id.att1);
		att2 = findViewById(R.id.att2);
		att3 = findViewById(R.id.att3);

        String last = prefs.getString("last_login", "Never");
        lastLoginText.setText("Last login: " + last);

        setupNumpad();

		// Initialize animation views
        ringInner = findViewById(R.id.ringInner);
        ringOuter = findViewById(R.id.ringOuter);
        logoBox = findViewById(R.id.logoBox);
		splashDivider = findViewById(R.id.splashDivider);
        titleText = findViewById(R.id.titleText);
        subText = findViewById(R.id.subText);

        // Start animations
        startLogoAnimation();
        startCardAndButtonAnimations();
    }

	private void startLogoAnimation() {
        handler.postDelayed(new Runnable() {
				@Override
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

        // Text animations
        handler.postDelayed(new Runnable() {
				@Override
				public void run() {
					slideUp(titleText, 500);
				}
			}, 800);

        handler.postDelayed(new Runnable() {
				@Override
				public void run() {
					slideUp(subText, 500);
				}
			}, 950);

        // Start ring pulse animation
        handler.postDelayed(new Runnable() {
				@Override
				public void run() {
					startRingPulse(ringInner, 2500);
					startRingPulse(ringOuter, 2500);
				}
			}, 1200);
			
		handler.postDelayed(new Runnable() {
				public void run() {
					if (splashDivider != null) {
						fadeIn(splashDivider, 500, 0);
					}
				}
			}, 1100);
    }

	private void startCardAndButtonAnimations() {
		handler.postDelayed(new Runnable() {
				@Override
				public void run() {
					if (!animationStarted) {
						animationStarted = true;
						animateCardEntry();     
						animateNumpadButtons();  
						animatePinDots();       
						animateLastLogin();    
					}
				}
			}, 200);
	}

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

    private void fadeIn(final View v, final long duration, final long startDelay) {
        if (v == null) return;
        handler.postDelayed(new Runnable() {
				@Override
				public void run() {
					AlphaAnimation anim = new AlphaAnimation(0f, 1f);
					anim.setDuration(duration);
					anim.setFillAfter(true);
					v.setAlpha(1f);
					v.startAnimation(anim);
				}
			}, startDelay);
    }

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

	
	private void animateCardEntry() {
		View card = findViewById(R.id.pinCard); 
		if (card != null) {
			card.setAlpha(0f);
			card.setTranslationY(80f);
			card.animate()
				.alpha(1f)
				.translationY(0f)
				.setDuration(700)
				.setInterpolator(new OvershootInterpolator())
				.start();
		}
	}
	

	private void animateNumpadButtons() {
		int[] buttonIds = {
			R.id.btn1, R.id.btn2, R.id.btn3,
			R.id.btn4, R.id.btn5, R.id.btn6,
			R.id.btn7, R.id.btn8, R.id.btn9,
			R.id.btn0, R.id.btnClear, R.id.btnDel
		};

		for (int i = 0; i < buttonIds.length; i++) {
			final Button btn = findViewById(buttonIds[i]);
			if (btn != null) {
				btn.setAlpha(0f);
				btn.setScaleX(0.7f);
				btn.setScaleY(0.7f);

				final int delay = i * 50; 
				btn.animate()
					.alpha(1f)
					.scaleX(1f)
					.scaleY(1f)
					.setDuration(300)
					.setStartDelay(delay)
					.setInterpolator(new OvershootInterpolator())
					.start();
			}
		}
	}

	private void animatePinDots() {
		View[] dots = {dot1, dot2, dot3, dot4};
		for (int i = 0; i < dots.length; i++) {
			if (dots[i] != null) {
				dots[i].setAlpha(0f);
				dots[i].setScaleX(0f);
				dots[i].setScaleY(0f);

				dots[i].animate()
					.alpha(1f)
					.scaleX(1f)
					.scaleY(1f)
					.setDuration(300)
					.setStartDelay(i * 80)
					.setInterpolator(new BounceInterpolator())
					.start();
			}
		}
	}
	
	private void navigateAfterLogin() {
		String target = getIntent().getStringExtra("shortcut_target");
		if ("records".equals(target)) {
			go(RecordsActivity.class);
		} else {
			go(MainActivity.class);
		}
	}

	private void animateLastLogin() {
        TextView lastLogin = findViewById(R.id.lastLoginText);
        if (lastLogin != null) {
            lastLogin.setAlpha(0f);
            lastLogin.setTranslationY(20f);
            lastLogin.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(500)
                .setStartDelay(500) 
                .start();
        }
    }

    private void setupNumpad() {
        int[] ids     = {R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
			R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9};
        String[] digits = {"0","1","2","3","4","5","6","7","8","9"};

        for (int i = 0; i < ids.length; i++) {
            final String d = digits[i];
            ((Button) findViewById(ids[i])).setOnClickListener(new View.OnClickListener() {
					public void onClick(View v) { addDigit(d); }
				});
        }

        ((Button) findViewById(R.id.btnDel)).setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					if (locked) return;
					if (pin.length() > 0) {
						pin = pin.substring(0, pin.length() - 1);
						updateDots(0);
						updateAttemptDots();
						errorText.setVisibility(View.VISIBLE);
					}
				}
			});

        ((Button) findViewById(R.id.btnClear)).setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					if (locked) return;
					pin = "";
					updateDots(0);
					updateAttemptDots();
					errorText.setVisibility(View.VISIBLE);
				}
			});
    }

    private void addDigit(String d) {
		if (locked || pin.length() >= 4) return;
		if (isTimerJustFinished) {
			errorText.setVisibility(View.GONE);
			errorText.setText("");
		}

		pin += d;
		animateDotPop(pin.length() - 1);
		updateDots(0);
		updateAttemptDots();

		if (pin.length() == 4) {
			checkPin(); 
		}
	}

    private void animateDotPop(final int index) {
        final View[] dots = {dot1, dot2, dot3, dot4};
        if (index < dots.length && dots[index] != null) {
            dots[index].animate()
                .scaleX(1.3f)
                .scaleY(1.3f)
                .setDuration(100)
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        dots[index].animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(100)
                            .start();
                    }
                })
                .start();
        }
    }

    // state: 0=normal, 1=success, 2=error
    private void updateDots(int state) {
        View[] dots = {dot1, dot2, dot3, dot4};
        for (int i = 0; i < 4; i++) {
            if (state == 1) {
                dots[i].setBackgroundResource(R.drawable.dot_success);
            } else if (state == 2) {
                dots[i].setBackgroundResource(R.drawable.dot_error);
            } else {
                dots[i].setBackgroundResource(
                    i < pin.length() ? R.drawable.dot_filled : R.drawable.dot_empty
                );
            }
        }
    }

	private void updateAttemptDots() {
		View[] atts = {att1, att2, att3};
		for (int i = 0; i < 3; i++) {
			if (atts[i] == null) continue;
			atts[i].setBackgroundResource(
				i < attempts ? R.drawable.dot_error : R.drawable.dot_attempt_empty
			);
		}
	}

    private void checkPin() {
		String saved = prefs.getString("pin", "1234");

		if (pin.equals(saved)) {
			updateDots(1);

			String now = DateFormat.format("dd MMM yyyy, hh:mm a", new Date()).toString();
			prefs.edit().putString("last_login", now).apply();

			final LinearLayout pinCard = findViewById(R.id.pinCard);
			final TextView lastLogin = findViewById(R.id.lastLoginText);
			if (pinCard != null) {
				pinCard.animate()
					.alpha(0f)
					.scaleX(0.8f)
					.scaleY(0.8f)
					.setDuration(300)
					.withEndAction(new Runnable() {
						@Override
						public void run() {
							pinCard.setVisibility(View.GONE);
						}
					})
					.start();
				pinCard.setEnabled(false);
			}

			if (lastLogin != null) {
				lastLogin.animate()
					.alpha(0f)
					.setDuration(300)
					.start();
			}

			disableNumpadButtons(true);
			handler.postDelayed(new Runnable() {
					public void run() {
						navigateAfterLogin();
					}
				}, 300);

		} else {
			updateDots(2);
			attempts++;
			updateAttemptDots();

			if (attempts >= 3) {
				locked = true;
				errorText.setVisibility(View.VISIBLE);
				errorText.setText("Too many attempts. Please wait...");
				startCountdown(10);
			} else {
				int left = 3 - attempts;
				errorText.setText("Wrong PIN — " + left + " attempt" + (left == 1 ? "" : "s") + " left");
				errorText.setVisibility(View.VISIBLE);

				View dotsRow = findViewById(R.id.pinDotsRow);
				if (dotsRow != null) shake(dotsRow);

				handler.postDelayed(new Runnable() {
						public void run() {
							if (!locked) {
								pin = "";
								updateDots(0);
							}
						}
					}, 1000);
			}
		}
	}

    private void startCountdown(final int seconds) {
		countdownSec = seconds;

		errorText.setVisibility(View.GONE);
		errorText.setText("");
		
		final LinearLayout pinCard = findViewById(R.id.pinCard);
		final LinearLayout timerCard = findViewById(R.id.timerCard);
		final TextView lastLogin = findViewById(R.id.lastLoginText);
		final TextView timerCountdown = findViewById(R.id.timerCountdown);
		final TextView timerMessage = findViewById(R.id.timerMessage);
		
		AnimatorSet animatorSet = new AnimatorSet();

		if (pinCard != null) {
			pinCard.animate()
				.alpha(0f)
				.scaleX(0.8f)
				.scaleY(0.8f)
				.withEndAction(new Runnable() {
					@Override
					public void run() {
						pinCard.setVisibility(View.GONE);
					}
				})
				.start();
			pinCard.setEnabled(false);
		}

		if (lastLogin != null) {
			lastLogin.animate()
				.alpha(0f)
				.scaleX(0.8f)
				.scaleY(0.8f)
				.start();
		}

		if (timerCard != null) {
			timerCard.setVisibility(View.VISIBLE);
			timerCard.setAlpha(0f);
			timerCard.setScaleX(0.8f);
			timerCard.setScaleY(0.8f);
			
			handler.postDelayed(new Runnable() {
					@Override
					public void run() {
						timerCard.animate()
							.alpha(1f)
							.scaleX(1f)
							.scaleY(1f)
							.setInterpolator(new OvershootInterpolator())
							.start();
					}
				}, 0);
		}

		disableNumpadButtons(true);
		errorText.setVisibility(View.GONE);

		handler.postDelayed(new Runnable() {
				public void run() {
					pin = "";
					updateDots(0);
				}
			}, 0);

		handler.post(new Runnable() {
				public void run() {
					if (countdownSec > 0) {
						if (timerCountdown != null) {
							timerCountdown.setText(countdownSec + "s");
						}
						countdownSec--;
						handler.postDelayed(this, 1000);
					} else {
						if (pinCard != null) {
							pinCard.setVisibility(View.VISIBLE);
							pinCard.setScaleX(0.8f);
							pinCard.setScaleY(0.8f);
							pinCard.animate()
								.alpha(1f)
								.scaleX(1f)
								.scaleY(1f)
								.setInterpolator(new OvershootInterpolator())
								.start();
							pinCard.setEnabled(true);
						}

						if (lastLogin != null) {
							lastLogin.animate()
								.alpha(1f)
								.scaleX(1f)
								.scaleY(1f)
								.setInterpolator(new OvershootInterpolator())
								.start();
						}

						if (timerCard != null) {
							timerCard.animate()
								.alpha(0f)
								.scaleX(0.8f)
								.scaleY(0.8f)
								.withEndAction(new Runnable() {
									@Override
									public void run() {
										timerCard.setVisibility(View.GONE);
									}
								})
								.start();
						}

						disableNumpadButtons(false);
						
						locked = false;
						attempts = 0;
						pin = "";

						updateDots(0);
						updateAttemptDots();

						errorText.setVisibility(View.GONE);
						errorText.setText("");  

						pin = "";
						updateDots(0);
						
						isTimerJustFinished = true;
						handler.postDelayed(new Runnable() {
								@Override
								public void run() {
									isTimerJustFinished = false;
								}
							}, 500);
					}
				}
			});
	}

	private void disableNumpadButtons(boolean disable) {
		int[] buttonIds = {
			R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
			R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9,
			R.id.btnClear, R.id.btnDel
		};

		for (int id : buttonIds) {
			Button btn = findViewById(id);
			if (btn != null) {
				btn.setEnabled(!disable);
				if (disable) {
					btn.setAlpha(0.5f);
				} else {
					btn.setAlpha(1f);
				}
			}
		}
	}
	
	

    private void shake(View v) {
        TranslateAnimation anim = new TranslateAnimation(0, 12, 0, 0);
        anim.setDuration(60);
        anim.setRepeatCount(5);
        anim.setRepeatMode(Animation.REVERSE);
        v.startAnimation(anim);
    }

    private void go(Class target) {
        startActivity(new Intent(this, target));
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
