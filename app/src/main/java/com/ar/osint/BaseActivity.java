package com.ar.osint;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.ColorFilter;
import android.graphics.PorterDuff;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.TranslateAnimation;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class BaseActivity extends Activity {

    protected boolean sidebarOpen = false;
    protected View sidebarPanel, sidebarOverlay;
	
	protected void applyScreenshotProtection() {
		SharedPreferences prefs = getSharedPreferences("osint", MODE_PRIVATE);
		boolean protect = prefs.getBoolean("screenshot_prot", false);
		if (protect) {
			getWindow().setFlags(
				WindowManager.LayoutParams.FLAG_SECURE,
				WindowManager.LayoutParams.FLAG_SECURE);
		} else {
			getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
		}
	}

    protected void setupSidebarAndNav() {
        sidebarPanel   = findViewById(R.id.sidebarPanel);
        sidebarOverlay = findViewById(R.id.sidebarOverlay);

        View hamburger = findViewById(R.id.hamburgerBtn);
        if (hamburger != null) {
            hamburger.setOnClickListener(new View.OnClickListener() {
					public void onClick(View v) {
						if (sidebarOpen) closeSidebar();
						else openSidebar();
					}
				});
        }

        if (sidebarOverlay != null) {
            sidebarOverlay.setOnClickListener(new View.OnClickListener() {
					public void onClick(View v) { closeSidebar(); }
				});
        }

        setupNavItems();
    }

    private void setupNavItems() {
        clickNav(R.id.navNewEntry,  MainActivity.class);
        clickNav(R.id.navDashboard, DashboardActivity.class);
        clickNav(R.id.navRecords,   RecordsActivity.class);
        clickNav(R.id.navDrafts,    DraftsActivity.class);
        clickNav(R.id.navMedia,     MediaActivity.class);
        clickNav(R.id.navSettings,  SettingsActivity.class);

        View navLogout = findViewById(R.id.navLogout);
        if (navLogout != null) {
            navLogout.setOnClickListener(new View.OnClickListener() {
					public void onClick(View v) {
						closeSidebar();
						handleLogout();
					}
				});
        }
    }

    private void handleLogout() {
        SharedPreferences prefs = getSharedPreferences("osint", MODE_PRIVATE);
        boolean loginEnabled = prefs.getBoolean("login_enabled", true);
        if (loginEnabled) {
            Intent i = new Intent(this, LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        } else {
            Intent i = new Intent(Intent.ACTION_MAIN);
            i.addCategory(Intent.CATEGORY_HOME);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        }
    }

    private void clickNav(int navId, final Class target) {
        View nav = findViewById(navId);
        if (nav == null) return;
        nav.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					closeSidebar();
					if (!BaseActivity.this.getClass().equals(target)) {
						if (target.equals(MainActivity.class)) {
							Intent intent = new Intent(BaseActivity.this, MainActivity.class);
							intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
							startActivity(intent);
						} else {
							go(target);
						}
					}
				}
			});
    }

    // ── Active page highlight ─────────────────────────────
    protected void setActivePage(int navId) {
        int[] navIds = {
            R.id.navNewEntry, R.id.navDashboard, R.id.navRecords,
            R.id.navDrafts,   R.id.navMedia,     R.id.navSettings
        };

        for (int id : navIds) {
            View nav = findViewById(id);
            if (nav == null || !(nav instanceof LinearLayout)) continue;

            boolean isActive = (id == navId);
            nav.setBackgroundResource(
                isActive ? R.drawable.bg_nav_active : R.drawable.bg_nav_item
            );

            LinearLayout ll = (LinearLayout) nav;
            for (int i = 0; i < ll.getChildCount(); i++) {
                View child = ll.getChildAt(i);

                // TextView color
                if (child instanceof TextView) {
                    ((TextView) child).setTextColor(
                        isActive ? 0xFF38bdf8 : 0xFF8b949e
                    );
                }

                // ImageView icon tint
                if (child instanceof ImageView) {
                    ImageView img = (ImageView) child;
                    if (isActive) {
                        img.setColorFilter(0xFF38bdf8, PorterDuff.Mode.SRC_IN);
                    } else {
                        img.setColorFilter(0xFF8b949e, PorterDuff.Mode.SRC_IN);
                    }
                }
            }
        }
    }

    // ── Sidebar open/close ────────────────────────────────
    protected void openSidebar() {
        sidebarOpen = true;
        sidebarOverlay.setVisibility(View.VISIBLE);
        TranslateAnimation anim = new TranslateAnimation(-dp(260), 0, 0, 0);
        anim.setDuration(250);
        anim.setFillAfter(true);
        sidebarPanel.startAnimation(anim);
        sidebarPanel.setTranslationX(0);
    }

    protected void closeSidebar() {
        sidebarOpen = false;
        TranslateAnimation anim = new TranslateAnimation(0, -dp(260), 0, 0);
        anim.setDuration(220);
        anim.setFillAfter(true);
        sidebarPanel.startAnimation(anim);
        sidebarPanel.setTranslationX(-dp(260));
        sidebarOverlay.setVisibility(View.GONE);
    }

    @Override
    public void onBackPressed() {
        if (sidebarOpen) {
            closeSidebar();
            return;
        }
        if (this instanceof MainActivity) {
            Intent i = new Intent(Intent.ACTION_MAIN);
            i.addCategory(Intent.CATEGORY_HOME);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } else {
            finish();
        }
    }

    protected void go(Class target) {
        startActivity(new Intent(this, target));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    protected int dp(int dp) {
        return (int)(dp * getResources().getDisplayMetrics().density);
    }
	
	public interface ConfirmCallback {
		void onConfirm();
	}

	protected void showConfirmDialog(
        String title, String message,
        String positiveText, int positiveColor,
        final ConfirmCallback callback) {

		android.view.LayoutInflater inflater = getLayoutInflater();
		android.view.View dialogView =
			inflater.inflate(R.layout.dialog_confirm, null);

		TextView tvTitle   = (TextView) dialogView.findViewById(R.id.dialogTitle);
		TextView tvMessage = (TextView) dialogView.findViewById(R.id.dialogMessage);
		TextView btnPos    = (TextView) dialogView.findViewById(R.id.dialogBtnPositive);
		TextView btnNeg    = (TextView) dialogView.findViewById(R.id.dialogBtnNegative);

		tvTitle.setText(title);
		tvMessage.setText(message);
		btnPos.setText(positiveText);
		btnPos.setTextColor(positiveColor);
		btnPos.setBackgroundResource(positiveColor == 0xFFef4444
									 ? R.drawable.bg_filter_danger : R.drawable.bg_btn_primary);

		android.app.AlertDialog.Builder builder =
			new android.app.AlertDialog.Builder(this);
		builder.setView(dialogView);
		final android.app.AlertDialog dialog = builder.create();
		if (dialog.getWindow() != null)
			dialog.getWindow().setBackgroundDrawable(
				new android.graphics.drawable.ColorDrawable(
					android.graphics.Color.TRANSPARENT));
		dialog.show();

		btnNeg.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) { dialog.dismiss(); }
			});
		btnPos.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					dialog.dismiss();
					if (callback != null) callback.onConfirm();
				}
			});
	}
	
	public interface OptionsCallback {
		void onPreview();
		void onOpenWith();
		void onDownload();
		void onRemove();
	}

	protected void showFileOptionsDialog(
        String fileName,
        boolean showPreview,
        boolean showOpenWith,
        boolean showDownload,
        boolean showRemove,
        final OptionsCallback callback) {

		android.view.LayoutInflater inflater = getLayoutInflater();
		android.view.View dialogView =
			inflater.inflate(R.layout.dialog_options, null);

		TextView tvTitle    = (TextView) dialogView.findViewById(R.id.dialogOptionsTitle);
		TextView btnPreview  = (TextView) dialogView.findViewById(R.id.btnOptionPreview);
		TextView btnOpenWith = (TextView) dialogView.findViewById(R.id.btnOptionOpenWith);
		TextView btnDownload = (TextView) dialogView.findViewById(R.id.btnOptionDownload);
		TextView btnRemove   = (TextView) dialogView.findViewById(R.id.btnOptionRemove);
		TextView btnCancel   = (TextView) dialogView.findViewById(R.id.btnOptionCancel);

		tvTitle.setText(fileName);
		btnPreview.setVisibility(showPreview   ? View.VISIBLE : View.GONE);
		btnOpenWith.setVisibility(showOpenWith ? View.VISIBLE : View.GONE);
		btnDownload.setVisibility(showDownload ? View.VISIBLE : View.GONE);
		btnRemove.setVisibility(showRemove     ? View.VISIBLE : View.GONE);

		android.app.AlertDialog.Builder builder =
			new android.app.AlertDialog.Builder(this);
		builder.setView(dialogView);
		final android.app.AlertDialog dialog = builder.create();
		if (dialog.getWindow() != null)
			dialog.getWindow().setBackgroundDrawable(
				new android.graphics.drawable.ColorDrawable(
					android.graphics.Color.TRANSPARENT));
		dialog.show();

		btnPreview.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					dialog.dismiss();
					if (callback != null) callback.onPreview();
				}
			});		
		btnOpenWith.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					dialog.dismiss();
					if (callback != null) callback.onOpenWith();
				}
			});
		btnDownload.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					dialog.dismiss();
					if (callback != null) callback.onDownload();
				}
			});
		btnRemove.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					dialog.dismiss();
					if (callback != null) callback.onRemove();
				}
			});
		btnCancel.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) { dialog.dismiss(); }
			});
	}
	
	protected void setFileIcon(ImageView iconView, String path) {
		String ext = path.contains(".") ?
			path.substring(path.lastIndexOf(".") + 1).toLowerCase() : "";
		String type = getFileTypeFromExt(ext);
		
		iconView.setImageResource(getFileIcon(type));
		iconView.setColorFilter(getFileIconColor(type),
								android.graphics.PorterDuff.Mode.SRC_IN);
	}

	protected String getFileTypeFromExt(String ext) {
		if (ext.matches("jpg|jpeg|png|gif|bmp|webp|heic|ico|tiff|tif")) return "photo";
		if (ext.matches("svg")) return "svg";
		if (ext.matches("mp4|3gp|avi|mkv|mov|wmv|webm|flv|m4v"))            return "video";
		if (ext.matches("mp3|wav|aac|ogg|m4a|flac|opus|wma|amr"))           return "audio";
		if (ext.equals("pdf"))                                                return "pdf";
		if (ext.matches("doc|docx|rtf|odt|pages"))                          return "document";
		if (ext.matches("xls|xlsx|xlsm|xlsb|xltx|ods|xlw|csv"))            return "spreadsheet";
		if (ext.matches("txt|log|md|markdown"))                              return "text";
		if (ext.matches("py|js|html|htm|php|css|java|kt|xml|json|sh|ts|c|cpp|h|rb|go|rs|sql"))
			return "code";
		if (ext.matches("zip|rar|7z|tar|gz|bz2|xz|tgz"))                   return "archive";
		if (ext.matches("apk|aab"))                                          return "apk";
		return "doc";
	}

	protected int getFileIcon(String type) {
		switch (type) {
			case "photo":       return R.drawable.ic_image;
			case "svg":         return R.drawable.ic_svg;
			case "video":       return R.drawable.ic_video;
			case "audio":       return R.drawable.ic_music;
			case "pdf":         return R.drawable.ic_pdf;
			case "document":    return R.drawable.ic_file_word;
			case "spreadsheet": return R.drawable.ic_spreadsheet;
			case "text":        return R.drawable.ic_file_text;
			case "code":        return R.drawable.ic_code;
			case "archive":     return R.drawable.ic_archive;
			case "apk":         return R.drawable.ic_android;
			default:            return R.drawable.ic_documents;
		}
	}

	protected int getFileIconColor(String type) {
		switch (type) {
			case "photo":       return 0xFF38bdf8; // Blue
			case "svg":         return 0xFF38bdf8; // Blue
			case "video":       return 0xFFa78bfa; // Purple
			case "audio":       return 0xFF22c55e; // Green
			case "pdf":         return 0xFFef4444; // Red
			case "document":    return 0xFF60a5fa; // Light blue
			case "spreadsheet": return 0xFF0f9d58; // Google green
			case "text":        return 0xFF8b949e; // Gray
			case "code":        return 0xFF569cd6; // Code blue
			case "archive":     return 0xFFf59e0b; // Orange
			case "apk":         return 0xFF10b981; // Teal
			default:            return 0xFF8b949e; // Gray
		}
	}
	
	// Auto lock
	private android.os.Handler autoLockHandler = new android.os.Handler();
	private Runnable autoLockRunnable = new Runnable() {
		public void run() {
			SharedPreferences prefs = getSharedPreferences("osint", MODE_PRIVATE);
			boolean loginEnabled = prefs.getBoolean("login_enabled", true);
			if (!loginEnabled) return;
			android.content.Intent i = new android.content.Intent(
				BaseActivity.this, LoginActivity.class);
			i.setFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK |
					   android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
			startActivity(i);
		}
	};

	private long getAutoLockMillis() {
		SharedPreferences prefs = getSharedPreferences("osint", MODE_PRIVATE);
		String val = prefs.getString("auto_lock", "Off");
		if ("1 min".equals(val))  return 60 * 1000L;
		if ("5 min".equals(val))  return 5 * 60 * 1000L;
		if ("15 min".equals(val)) return 15 * 60 * 1000L;
		if ("30 min".equals(val)) return 30 * 60 * 1000L;
		return 0; // Off
	}

	private void resetAutoLockTimer() {
		autoLockHandler.removeCallbacks(autoLockRunnable);
		SharedPreferences prefs = getSharedPreferences("osint", MODE_PRIVATE);
		boolean loginEnabled = prefs.getBoolean("login_enabled", true);
		if (!loginEnabled) return; // If login is disabled, the timer will not start.
		long millis = getAutoLockMillis();
		if (millis > 0) autoLockHandler.postDelayed(autoLockRunnable, millis);
	}
	
	protected void sendNotification(String title, String message) {
		SharedPreferences prefs = getSharedPreferences("osint", MODE_PRIVATE);
		boolean allowed = prefs.getBoolean("notif_allow", false);
		if (!allowed) return;

		android.app.NotificationManager nm =
			(android.app.NotificationManager) getSystemService(NOTIFICATION_SERVICE);

		if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
			android.app.NotificationChannel channel =
				new android.app.NotificationChannel(
                "osint_channel", "OSINT Alerts",
                android.app.NotificationManager.IMPORTANCE_DEFAULT);
			nm.createNotificationChannel(channel);
		}

		androidx.core.app.NotificationCompat.Builder builder =
			new androidx.core.app.NotificationCompat.Builder(this, "osint_channel")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true);

		nm.notify((int) System.currentTimeMillis(), builder.build());
	}
	
	protected void doSaveToDownloads(String storedPath, String fileName) {
		try {
			java.io.File src = new java.io.File(storedPath);
			if (!src.exists()) {
				Toast.makeText(this, "File not found", Toast.LENGTH_SHORT).show();
				return;
			}
			java.io.File downloads = android.os.Environment
				.getExternalStoragePublicDirectory(
                android.os.Environment.DIRECTORY_DOWNLOADS);
			if (!downloads.exists()) downloads.mkdirs();

			java.io.File dest = new java.io.File(downloads, fileName);
			int count = 1;
			while (dest.exists()) {
				String name = fileName.contains(".")
					? fileName.substring(0, fileName.lastIndexOf('.'))
					+ "_" + count
					+ fileName.substring(fileName.lastIndexOf('.'))
					: fileName + "_" + count;
				dest = new java.io.File(downloads, name);
				count++;
			}
			java.io.FileInputStream  in  = new java.io.FileInputStream(src);
			java.io.FileOutputStream out = new java.io.FileOutputStream(dest);
			byte[] buf = new byte[4096];
			int len;
			while ((len = in.read(buf)) > 0) out.write(buf, 0, len);
			in.close();
			out.close();

			sendBroadcast(new android.content.Intent(
							  android.content.Intent.ACTION_MEDIA_SCANNER_SCAN_FILE,
							  android.net.Uri.fromFile(dest)));

			Toast.makeText(this, "Saved: " + dest.getName(),
						   Toast.LENGTH_SHORT).show();

			// Notification
			SharedPreferences prefs =
				getSharedPreferences("osint", MODE_PRIVATE);
			if (prefs.getBoolean("notif_download", false)) {
				sendNotification(
					"File Downloaded",
					"\"" + dest.getName() + "\" saved to Downloads.");
			}

		} catch (Exception e) {
			Toast.makeText(this, "Save failed: " + e.getMessage(),
						   Toast.LENGTH_SHORT).show();
		}
	}
	
	protected void sendEntryNotification(Entry entry, boolean isUpdate) {
		SharedPreferences prefs = getSharedPreferences("osint", MODE_PRIVATE);

		if (isUpdate) {
			if (!prefs.getBoolean("notif_update", false)) return;
			sendNotification(
				"Entry Updated",
				"\"" + entry.getDisplayName() + "\" has been updated.");
			return;
		}

		if (!prefs.getBoolean("notif_entry", false)) return;
		String filter = prefs.getString("entry_alert_filter", "all");
		if ("high_risk".equals(filter) && !"High".equals(entry.riskLevel)) return;
		if ("draft".equals(filter) && !entry.isDraft) return;

		String title = entry.isDraft ? "Draft Saved" : "New Entry Added";
		String msg   = "\"" + entry.getDisplayName() + "\" has been "
			+ (entry.isDraft ? "saved as draft." : "added.");
		sendNotification(title, msg);
	}
	
	private View loadingOverlay;
	
	protected void showLoading() {
		if (loadingOverlay != null) {
			loadingOverlay.setVisibility(View.VISIBLE);
			return;
		}

		android.widget.FrameLayout overlay = new android.widget.FrameLayout(this);
		overlay.setBackgroundColor(0xCC0b0e14);
		overlay.setClickable(true);

		// Center container
		android.widget.LinearLayout center = new android.widget.LinearLayout(this);
		center.setOrientation(android.widget.LinearLayout.VERTICAL);
		center.setGravity(android.view.Gravity.CENTER);
		android.widget.FrameLayout.LayoutParams clp =
			new android.widget.FrameLayout.LayoutParams(
            android.widget.FrameLayout.LayoutParams.WRAP_CONTENT,
            android.widget.FrameLayout.LayoutParams.WRAP_CONTENT);
		clp.gravity = android.view.Gravity.CENTER;
		center.setLayoutParams(clp);
		center.setPadding(dp(40), dp(32), dp(40), dp(32));
		center.setBackgroundResource(R.drawable.bg_card);

		// Spinner
		android.widget.ProgressBar spinner = new android.widget.ProgressBar(this);
		android.widget.LinearLayout.LayoutParams slp =
			new android.widget.LinearLayout.LayoutParams(dp(48), dp(48));
		slp.gravity = android.view.Gravity.CENTER_HORIZONTAL;
		spinner.setLayoutParams(slp);
		if (android.os.Build.VERSION.SDK_INT >= 21) {
			spinner.getIndeterminateDrawable()
				.setColorFilter(0xFF38bdf8,
								android.graphics.PorterDuff.Mode.SRC_IN);
		}
		center.addView(spinner);
		overlay.addView(center);

		android.view.ViewGroup root = (android.view.ViewGroup)
			getWindow().getDecorView().getRootView();
		android.widget.FrameLayout.LayoutParams lp =
			new android.widget.FrameLayout.LayoutParams(
            android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
            android.widget.FrameLayout.LayoutParams.MATCH_PARENT);
		root.addView(overlay, lp);

		loadingOverlay = overlay;
	}

	protected void hideLoading() {
		if (loadingOverlay != null) {
			loadingOverlay.setVisibility(View.GONE);
		}
	}

	@Override
	public void onUserInteraction() {
		super.onUserInteraction();
		resetAutoLockTimer();
	}

	@Override
	protected void onResume() {
		super.onResume();
		applyScreenshotProtection();
		resetAutoLockTimer();
	}

	@Override
	protected void onPause() {
		super.onPause();
		autoLockHandler.removeCallbacks(autoLockRunnable);
	}
	
	private android.media.MediaPlayer audioPlayer;
	private android.os.Handler audioHandler = new android.os.Handler();
	private Runnable audioUpdater;

	protected void showAudioPlayer(final String path, final String name) {
		android.widget.LinearLayout container = new android.widget.LinearLayout(this);
		container.setOrientation(android.widget.LinearLayout.VERTICAL);
		container.setBackgroundResource(R.drawable.bg_card);

		// Top bar: title + close button
		android.widget.RelativeLayout topBar = new android.widget.RelativeLayout(this);
		topBar.setPadding(dp(14), dp(12), dp(14), dp(12));

		android.widget.TextView tvTitle = new android.widget.TextView(this);
		tvTitle.setText(name);
		tvTitle.setTextColor(0xFFe6edf3);
		tvTitle.setTextSize(12);
		tvTitle.setMaxLines(1);
		tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
		tvTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
		android.widget.RelativeLayout.LayoutParams titleLp =
			new android.widget.RelativeLayout.LayoutParams(
            android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT,
            android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT);
		titleLp.addRule(android.widget.RelativeLayout.ALIGN_PARENT_LEFT);
		titleLp.addRule(android.widget.RelativeLayout.CENTER_VERTICAL);
		titleLp.rightMargin = dp(40);
		tvTitle.setLayoutParams(titleLp);
		topBar.addView(tvTitle);

		final android.widget.TextView btnClose = new android.widget.TextView(this);
		btnClose.setText("✕");
		btnClose.setTextColor(0xFF8b949e);
		btnClose.setTextSize(16);
		btnClose.setGravity(android.view.Gravity.CENTER);
		android.widget.RelativeLayout.LayoutParams closeLp =
			new android.widget.RelativeLayout.LayoutParams(dp(32), dp(32));
		closeLp.addRule(android.widget.RelativeLayout.ALIGN_PARENT_RIGHT);
		closeLp.addRule(android.widget.RelativeLayout.CENTER_VERTICAL);
		btnClose.setLayoutParams(closeLp);
		topBar.addView(btnClose);
		container.addView(topBar);

		// Music icon area
		android.widget.LinearLayout iconArea = new android.widget.LinearLayout(this);
		iconArea.setGravity(android.view.Gravity.CENTER);
		android.widget.LinearLayout.LayoutParams ialp =
			new android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT, dp(100));
		iconArea.setLayoutParams(ialp);
		android.widget.ImageView musicIcon = new android.widget.ImageView(this);
		musicIcon.setImageResource(R.drawable.ic_music);
		musicIcon.setColorFilter(0xFF38bdf8, android.graphics.PorterDuff.Mode.SRC_IN);
		musicIcon.setLayoutParams(new android.widget.LinearLayout.LayoutParams(dp(56), dp(56)));
		iconArea.addView(musicIcon);
		container.addView(iconArea);

		// SeekBar
		final android.widget.SeekBar seekBar = new android.widget.SeekBar(this);
		if (android.os.Build.VERSION.SDK_INT >= 21) {
			seekBar.getProgressDrawable().setColorFilter(
				0xFF38bdf8, android.graphics.PorterDuff.Mode.SRC_IN);
			seekBar.getThumb().setColorFilter(
				0xFF38bdf8, android.graphics.PorterDuff.Mode.SRC_IN);
		}
		android.widget.LinearLayout.LayoutParams slp =
			new android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
            android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
		slp.leftMargin   = dp(14);
		slp.rightMargin  = dp(14);
		slp.bottomMargin = dp(6);
		seekBar.setLayoutParams(slp);
		container.addView(seekBar);

		// Time label
		final android.widget.TextView tvTime = new android.widget.TextView(this);
		tvTime.setText("00:00 / 00:00");
		tvTime.setTextColor(0xFF8b949e);
		tvTime.setTextSize(12);
		tvTime.setGravity(android.view.Gravity.CENTER);
		tvTime.setTypeface(android.graphics.Typeface.MONOSPACE);
		android.widget.LinearLayout.LayoutParams timelp =
			new android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
            android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
		timelp.bottomMargin = dp(16);
		tvTime.setLayoutParams(timelp);
		container.addView(tvTime);

		// Play/Pause button
		android.widget.LinearLayout btnRow = new android.widget.LinearLayout(this);
		btnRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
		btnRow.setGravity(android.view.Gravity.CENTER);
		android.widget.LinearLayout.LayoutParams rowLp =
			new android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
            android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
		rowLp.bottomMargin = dp(16);
		btnRow.setLayoutParams(rowLp);

		final android.widget.ImageView btnPlayPause = new android.widget.ImageView(this);
		btnPlayPause.setImageResource(R.drawable.ic_play);
		btnPlayPause.setColorFilter(0xFF38bdf8, android.graphics.PorterDuff.Mode.SRC_IN);
		btnPlayPause.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);
		btnPlayPause.setBackgroundResource(R.drawable.bg_btn_outline);
		btnPlayPause.setPadding(dp(12), dp(10), dp(12), dp(10));
		btnPlayPause.setLayoutParams(new android.widget.LinearLayout.LayoutParams(dp(52), dp(42)));
		btnRow.addView(btnPlayPause);
		container.addView(btnRow);

		// Dialog
		android.app.AlertDialog.Builder builder =
			new android.app.AlertDialog.Builder(this);
		builder.setView(container);
		builder.setCancelable(false);
		final android.app.AlertDialog dialog = builder.create();
		if (dialog.getWindow() != null)
			dialog.getWindow().setBackgroundDrawable(
				new android.graphics.drawable.ColorDrawable(
					android.graphics.Color.TRANSPARENT));
		dialog.show();

		// MediaPlayer setup
		try {
			audioPlayer = new android.media.MediaPlayer();
			audioPlayer.setDataSource(path);
			audioPlayer.setOnPreparedListener(
				new android.media.MediaPlayer.OnPreparedListener() {
					public void onPrepared(android.media.MediaPlayer mp) {
						seekBar.setMax(mp.getDuration());
						mp.start();
						btnPlayPause.setImageResource(R.drawable.ic_pause);

						audioUpdater = new Runnable() {
							public void run() {
								if (audioPlayer != null) {
									int cur = audioPlayer.getCurrentPosition();
									int dur = audioPlayer.getDuration();
									seekBar.setProgress(cur);
									tvTime.setText(fmtTime(cur) + " / " + fmtTime(dur));
									audioHandler.postDelayed(this, 500);
								}
							}
						};
						audioHandler.post(audioUpdater);
					}
				});
			audioPlayer.setOnCompletionListener(
				new android.media.MediaPlayer.OnCompletionListener() {
					public void onCompletion(android.media.MediaPlayer mp) {
						btnPlayPause.setImageResource(R.drawable.ic_play);
						seekBar.setProgress(0);
					}
				});
			audioPlayer.prepareAsync();
		} catch (Exception e) {
			android.widget.Toast.makeText(this,
										  "Cannot play: " + e.getMessage(),
										  android.widget.Toast.LENGTH_SHORT).show();
			dialog.dismiss();
			return;
		}

		// SeekBar listener
		seekBar.setOnSeekBarChangeListener(
			new android.widget.SeekBar.OnSeekBarChangeListener() {
				public void onProgressChanged(android.widget.SeekBar sb,
											  int progress, boolean fromUser) {
					if (fromUser && audioPlayer != null)
						audioPlayer.seekTo(progress);
				}
				public void onStartTrackingTouch(android.widget.SeekBar sb) {}
				public void onStopTrackingTouch(android.widget.SeekBar sb) {}
			});

		// Play/Pause
		btnPlayPause.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					if (audioPlayer == null) return;
					if (audioPlayer.isPlaying()) {
						audioPlayer.pause();
						btnPlayPause.setImageResource(R.drawable.ic_play);
					} else {
						audioPlayer.start();
						btnPlayPause.setImageResource(R.drawable.ic_pause);
					}
				}
			});

		// Close
		btnClose.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					stopAudio();
					dialog.dismiss();
				}
			});
	}

	protected void stopAudio() {
		if (audioUpdater != null) {
			audioHandler.removeCallbacks(audioUpdater);
			audioUpdater = null;
		}
		if (audioPlayer != null) {
			audioPlayer.stop();
			audioPlayer.release();
			audioPlayer = null;
		}
	}

	private String fmtTime(int ms) {
		int s = ms / 1000;
		int m = s / 60;
		s = s % 60;
		return String.format("%02d:%02d", m, s);
	}
	
	protected void showVideoPlayer(final String path, final String name) {
		// Full dialog layout
		android.widget.LinearLayout container = new android.widget.LinearLayout(this);
		container.setOrientation(android.widget.LinearLayout.VERTICAL);
		container.setBackgroundResource(R.drawable.bg_card);

		// Top bar: title + close button
		android.widget.RelativeLayout topBar = new android.widget.RelativeLayout(this);
		topBar.setPadding(dp(14), dp(12), dp(14), dp(12));

		android.widget.TextView tvTitle = new android.widget.TextView(this);
		tvTitle.setText(name);
		tvTitle.setTextColor(0xFFe6edf3);
		tvTitle.setTextSize(12);
		tvTitle.setMaxLines(1);
		tvTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
		android.widget.RelativeLayout.LayoutParams titleLp =
			new android.widget.RelativeLayout.LayoutParams(
            android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT,
            android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT);
		titleLp.addRule(android.widget.RelativeLayout.ALIGN_PARENT_LEFT);
		titleLp.addRule(android.widget.RelativeLayout.CENTER_VERTICAL);
		titleLp.rightMargin = dp(40);
		tvTitle.setLayoutParams(titleLp);
		topBar.addView(tvTitle);

		android.widget.TextView btnClose = new android.widget.TextView(this);
		btnClose.setText("✕");
		btnClose.setTextColor(0xFF8b949e);
		btnClose.setTextSize(16);
		btnClose.setGravity(android.view.Gravity.CENTER);
		android.widget.RelativeLayout.LayoutParams closeLp =
			new android.widget.RelativeLayout.LayoutParams(dp(32), dp(32));
		closeLp.addRule(android.widget.RelativeLayout.ALIGN_PARENT_RIGHT);
		closeLp.addRule(android.widget.RelativeLayout.CENTER_VERTICAL);
		btnClose.setLayoutParams(closeLp);
		topBar.addView(btnClose);

		container.addView(topBar);

		// VideoView
		android.widget.FrameLayout videoFrame = new android.widget.FrameLayout(this);
		android.widget.LinearLayout.LayoutParams flp =
			new android.widget.LinearLayout.LayoutParams(
			android.widget.LinearLayout.LayoutParams.MATCH_PARENT, dp(220));
		videoFrame.setBackgroundColor(0xFF000000);
		videoFrame.setLayoutParams(flp);

		final android.widget.VideoView videoView = new android.widget.VideoView(this);
		android.widget.FrameLayout.LayoutParams vlp =
			new android.widget.FrameLayout.LayoutParams(
			android.widget.FrameLayout.LayoutParams.WRAP_CONTENT,
			android.widget.FrameLayout.LayoutParams.MATCH_PARENT);
		vlp.gravity = android.view.Gravity.CENTER;
		videoView.setLayoutParams(vlp);

		videoFrame.addView(videoView);
		container.addView(videoFrame);

		// SeekBar
		final android.widget.SeekBar seekBar = new android.widget.SeekBar(this);
		if (android.os.Build.VERSION.SDK_INT >= 21) {
			seekBar.getProgressDrawable().setColorFilter(
				0xFFa78bfa, android.graphics.PorterDuff.Mode.SRC_IN);
			seekBar.getThumb().setColorFilter(
				0xFFa78bfa, android.graphics.PorterDuff.Mode.SRC_IN);
		}
		android.widget.LinearLayout.LayoutParams slp =
			new android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
            android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
		slp.topMargin    = dp(10);
		slp.leftMargin   = dp(14);
		slp.rightMargin  = dp(14);
		slp.bottomMargin = dp(6);
		seekBar.setLayoutParams(slp);
		container.addView(seekBar);

		// Time label
		final android.widget.TextView tvTime = new android.widget.TextView(this);
		tvTime.setText("00:00 / 00:00");
		tvTime.setTextColor(0xFF8b949e);
		tvTime.setTextSize(11);
		tvTime.setGravity(android.view.Gravity.CENTER);
		tvTime.setTypeface(android.graphics.Typeface.MONOSPACE);
		android.widget.LinearLayout.LayoutParams timelp =
			new android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
            android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
		timelp.bottomMargin = dp(10);
		tvTime.setLayoutParams(timelp);
		container.addView(tvTime);

		// Play/Pause buttons row
		android.widget.LinearLayout btnRow = new android.widget.LinearLayout(this);
		btnRow.setOrientation(android.widget.LinearLayout.HORIZONTAL);
		btnRow.setGravity(android.view.Gravity.CENTER);
		android.widget.LinearLayout.LayoutParams rowLp =
			new android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
            android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
		rowLp.bottomMargin = dp(16);
		btnRow.setLayoutParams(rowLp);

		final android.widget.ImageView btnPlayPause = new android.widget.ImageView(this);
		btnPlayPause.setImageResource(R.drawable.ic_play);
		btnPlayPause.setColorFilter(0xFFa78bfa, android.graphics.PorterDuff.Mode.SRC_IN);
		btnPlayPause.setScaleType(android.widget.ImageView.ScaleType.CENTER_INSIDE);
		btnPlayPause.setBackgroundResource(R.drawable.bg_btn_outline);
		btnPlayPause.setPadding(dp(12), dp(10), dp(12), dp(10));
		android.widget.LinearLayout.LayoutParams plp =
			new android.widget.LinearLayout.LayoutParams(dp(52), dp(42));
		btnPlayPause.setLayoutParams(plp);
		btnRow.addView(btnPlayPause);
		container.addView(btnRow);

		// Dialog
		android.app.AlertDialog.Builder builder =
			new android.app.AlertDialog.Builder(this);
		builder.setView(container);
		builder.setCancelable(false);
		final android.app.AlertDialog dialog = builder.create();
		if (dialog.getWindow() != null)
			dialog.getWindow().setBackgroundDrawable(
				new android.graphics.drawable.ColorDrawable(
					android.graphics.Color.TRANSPARENT));
		dialog.show();

		// Video setup
		final android.os.Handler videoHandler = new android.os.Handler();
		final Runnable[] videoUpdater = {null};

		videoView.setVideoPath(path);
		videoView.setOnPreparedListener(
			new android.media.MediaPlayer.OnPreparedListener() {
				public void onPrepared(android.media.MediaPlayer mp) {
					seekBar.setMax(videoView.getDuration());
					videoView.start();
					btnPlayPause.setImageResource(R.drawable.ic_pause);

					videoUpdater[0] = new Runnable() {
						public void run() {
							if (videoView.isPlaying()) {
								int cur = videoView.getCurrentPosition();
								int dur = videoView.getDuration();
								seekBar.setProgress(cur);
								tvTime.setText(fmtTime(cur) + " / " + fmtTime(dur));
							}
							videoHandler.postDelayed(this, 500);
						}
					};
					videoHandler.post(videoUpdater[0]);
				}
			});

		videoView.setOnCompletionListener(
			new android.media.MediaPlayer.OnCompletionListener() {
				public void onCompletion(android.media.MediaPlayer mp) {
					btnPlayPause.setImageResource(R.drawable.ic_play);
					seekBar.setProgress(0);
					tvTime.setText("00:00 / " + fmtTime(videoView.getDuration()));
				}
			});

		// SeekBar
		seekBar.setOnSeekBarChangeListener(
			new android.widget.SeekBar.OnSeekBarChangeListener() {
				public void onProgressChanged(android.widget.SeekBar sb,
											  int progress, boolean fromUser) {
					if (fromUser) videoView.seekTo(progress);
				}
				public void onStartTrackingTouch(android.widget.SeekBar sb) {}
				public void onStopTrackingTouch(android.widget.SeekBar sb) {}
			});

		// Play/Pause
		btnPlayPause.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					if (videoView.isPlaying()) {
						videoView.pause();
						btnPlayPause.setImageResource(R.drawable.ic_play);
					} else {
						videoView.start();
						btnPlayPause.setImageResource(R.drawable.ic_pause);
					}
				}
			});

		// Close
		btnClose.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					if (videoUpdater[0] != null)
						videoHandler.removeCallbacks(videoUpdater[0]);
					videoView.stopPlayback();
					dialog.dismiss();
				}
			});
	}
	
	protected void showImagePreview(final String path) {
		android.view.View dialogView = getLayoutInflater()
			.inflate(R.layout.image_preview_dialog, null);
		android.widget.ImageView img =
			(android.widget.ImageView) dialogView.findViewById(R.id.previewImage);
		try {
			if (path.startsWith("content://")) {
				img.setImageURI(android.net.Uri.parse(path));
			} else {
				android.graphics.Bitmap bmp =
					android.graphics.BitmapFactory.decodeFile(path);
				if (bmp != null) img.setImageBitmap(bmp);
			}
		} catch (Exception e) { e.printStackTrace(); }

		final android.app.AlertDialog dialog =
			new android.app.AlertDialog.Builder(this)
            .setView(dialogView).create();
		if (dialog.getWindow() != null)
			dialog.getWindow().setBackgroundDrawable(
				new android.graphics.drawable.ColorDrawable(
					android.graphics.Color.TRANSPARENT));
		dialog.show();

		dialogView.findViewById(R.id.btnClosePreview)
			.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) { dialog.dismiss(); }
			});
		android.view.View del = dialogView.findViewById(R.id.btnDeletePreview);
		if (del != null) del.setVisibility(android.view.View.GONE);
	}
	
	protected void showTextViewer(final String path, final String name) {
		String content = "";
		try {
			java.io.BufferedReader br = new java.io.BufferedReader(
				new java.io.FileReader(path));
			StringBuilder sb = new StringBuilder();
			String line;
			while ((line = br.readLine()) != null) {
				sb.append(line).append("\n");
			}
			br.close();
			content = sb.toString();
		} catch (Exception e) {
			content = "Cannot read file: " + e.getMessage();
		}

		final String finalContent = content;

		// Layout
		android.widget.LinearLayout container = new android.widget.LinearLayout(this);
		container.setOrientation(android.widget.LinearLayout.VERTICAL);
		container.setBackgroundResource(R.drawable.bg_card);

		// Top bar
		android.widget.RelativeLayout topBar = new android.widget.RelativeLayout(this);
		topBar.setPadding(dp(14), dp(12), dp(14), dp(12));
		topBar.setBackgroundColor(0xFF161b22);

		android.widget.TextView tvTitle = new android.widget.TextView(this);
		tvTitle.setText(name);
		tvTitle.setTextColor(0xFFe6edf3);
		tvTitle.setTextSize(12);
		tvTitle.setMaxLines(1);
		tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
		tvTitle.setEllipsize(android.text.TextUtils.TruncateAt.END);
		android.widget.RelativeLayout.LayoutParams titleLp =
			new android.widget.RelativeLayout.LayoutParams(
            android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT,
            android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT);
		titleLp.addRule(android.widget.RelativeLayout.ALIGN_PARENT_LEFT);
		titleLp.addRule(android.widget.RelativeLayout.CENTER_VERTICAL);
		titleLp.rightMargin = dp(40);
		tvTitle.setLayoutParams(titleLp);
		topBar.addView(tvTitle);

		android.widget.TextView btnClose = new android.widget.TextView(this);
		btnClose.setText("✕");
		btnClose.setTextColor(0xFF8b949e);
		btnClose.setTextSize(16);
		btnClose.setGravity(android.view.Gravity.CENTER);
		android.widget.RelativeLayout.LayoutParams closeLp =
			new android.widget.RelativeLayout.LayoutParams(dp(32), dp(32));
		closeLp.addRule(android.widget.RelativeLayout.ALIGN_PARENT_RIGHT);
		closeLp.addRule(android.widget.RelativeLayout.CENTER_VERTICAL);
		btnClose.setLayoutParams(closeLp);
		topBar.addView(btnClose);
		container.addView(topBar);

		// ScrollView + TextView
		android.widget.ScrollView scrollView = new android.widget.ScrollView(this);
		android.widget.LinearLayout.LayoutParams svlp =
			new android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT, dp(400));
		scrollView.setLayoutParams(svlp);

		android.widget.TextView tvContent = new android.widget.TextView(this);
		tvContent.setText(finalContent.isEmpty() ? "(Empty file)" : finalContent);
		tvContent.setTextColor(0xFFe6edf3);
		tvContent.setTextSize(12);
		tvContent.setLineSpacing(dp(2), 1f);
		tvContent.setPadding(dp(14), dp(12), dp(14), dp(12));
		tvContent.setTypeface(android.graphics.Typeface.MONOSPACE);
		tvContent.setTextIsSelectable(true);
		scrollView.addView(tvContent);
		container.addView(scrollView);

		// Bottom: Open With button
		android.widget.TextView btnOpenWith = new android.widget.TextView(this);
		btnOpenWith.setText("Open With");
		btnOpenWith.setTextColor(0xFF38bdf8);
		btnOpenWith.setTextSize(13);
		btnOpenWith.setGravity(android.view.Gravity.CENTER);
		btnOpenWith.setBackgroundResource(R.drawable.bg_btn_outline);
		btnOpenWith.setPadding(dp(14), dp(12), dp(14), dp(12));
		android.widget.LinearLayout.LayoutParams owlp =
			new android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT, dp(44));
		owlp.leftMargin   = dp(14);
		owlp.rightMargin  = dp(14);
		owlp.topMargin    = dp(10);
		owlp.bottomMargin = dp(14);
		btnOpenWith.setLayoutParams(owlp);
		container.addView(btnOpenWith);

		// Dialog
		android.app.AlertDialog.Builder builder =
			new android.app.AlertDialog.Builder(this);
		builder.setView(container);
		builder.setCancelable(false);
		final android.app.AlertDialog dialog = builder.create();
		if (dialog.getWindow() != null)
			dialog.getWindow().setBackgroundDrawable(
				new android.graphics.drawable.ColorDrawable(
					android.graphics.Color.TRANSPARENT));
		dialog.show();

		btnClose.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) { dialog.dismiss(); }
			});

		btnOpenWith.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					dialog.dismiss();
					try {
						java.io.File f = new java.io.File(path);
						android.net.Uri uri =
							androidx.core.content.FileProvider.getUriForFile(
							BaseActivity.this,
							getPackageName() + ".provider", f);
						android.content.Intent intent =
							new android.content.Intent(
							android.content.Intent.ACTION_VIEW);
						intent.setDataAndType(uri, "text/plain");
						intent.addFlags(
							android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
						startActivity(android.content.Intent.createChooser(
										  intent, "Open with"));
					} catch (Exception e) {
						android.widget.Toast.makeText(BaseActivity.this,
													  "Cannot open file", android.widget.Toast.LENGTH_SHORT).show();
					}
				}
			});
	}
	
	
	
	
}

