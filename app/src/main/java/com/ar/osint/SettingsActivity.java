package com.ar.osint;

import android.animation.ObjectAnimator;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.widget.*;
import android.os.Build;
import android.graphics.Color;
import java.io.File;


public class SettingsActivity extends BaseActivity {

    private SharedPreferences prefs;
    private DatabaseHelper    db;
	private ExportManager exportManager;
	
	private static final int REQ_NOTIF_PERMISSION = 401;
	private static final int REQ_IMPORT_FILE    = 501;
	private static final int REQ_EXPORT_FOLDER = 504;

    // Toggle states
    private boolean stateLogin      = false;
    private boolean stateScreenshot = false;
    private boolean stateAutoBackup = false;
    private boolean stateNotifBackup = true;
	private boolean stateNotifAllow = false;
    private boolean stateNotifEntry  = false;
	private boolean stateNotifDelete   = false;
	private boolean stateNotifDownload = false;
	private boolean stateNotifClear    = false;
	private String  entryAlertFilter   = "all";
	private boolean stateNotifUpdate = false;
	

    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        getWindow().setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        );
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(Color.parseColor("#161b22"));
            getWindow().setNavigationBarColor(Color.TRANSPARENT);
        }
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        setupSidebarAndNav();
        setActivePage(R.id.navSettings);

        prefs = getSharedPreferences("osint", MODE_PRIVATE);
        db    = DatabaseHelper.getInstance(this);
		exportManager = new ExportManager(this);

        loadPrefs();
        setupToggles();
        setupSpinners();
        setupClickItems();
		setupEntryAlertChips();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDbStats();
    }

    // ===== LOAD SAVED PREFERENCES =====
    // ════════════════════════════════════
    private void loadPrefs() {
        stateLogin       = prefs.getBoolean("login_enabled",   false);
        stateScreenshot  = prefs.getBoolean("screenshot_prot", false);
        stateAutoBackup  = prefs.getBoolean("auto_backup",     false);
		stateNotifAllow  = prefs.getBoolean("notif_allow", false);
        stateNotifBackup = prefs.getBoolean("notif_backup",    true);
        stateNotifEntry  = prefs.getBoolean("notif_entry",     false);
		stateNotifDelete   = prefs.getBoolean("notif_delete",   false);
		stateNotifDownload = prefs.getBoolean("notif_download",  false);
		stateNotifClear    = prefs.getBoolean("notif_clear",     false);
		entryAlertFilter   = prefs.getString("entry_alert_filter", "all");
		stateNotifUpdate = prefs.getBoolean("notif_update", false);
    }

    // ===== DB STATS =====
    // ════════════════════════════════════
    private void loadDbStats() {
        TextView tvEntries    = (TextView) findViewById(R.id.dbStatEntries);
        if (tvEntries    != null) tvEntries.setText(String.valueOf(db.countAll()));      
    }

    // ===== TOGGLES =====
    // ════════════════════════════════════
    private void setupToggles() {
        
		setupToggle(R.id.toggleLogin, stateLogin, "login_enabled", new Runnable() {
				public void run() {
					stateLogin = !stateLogin;
					prefs.edit().putBoolean("login_enabled", stateLogin).apply();
					updateAutoLockSpinnerState();

					if (stateLogin) {
						String existingPin = prefs.getString("pin", "");
						if (existingPin.isEmpty()) {
							showPinSetupDialog();
						}
					}
				}
			});
			
		setupToggle(R.id.toggleScreenshot, stateScreenshot, "screenshot_prot", new Runnable() {
				public void run() {
					stateScreenshot = !stateScreenshot;
					prefs.edit().putBoolean("screenshot_prot", stateScreenshot).apply();
					applyScreenshotProtection(); // Apply immediately.
				}
			});
			
		setupToggle(R.id.toggleNotifAllow, stateNotifAllow, "notif_allow",
			new Runnable() {
				public void run() {
					if (android.os.Build.VERSION.SDK_INT >= 33) {
						if (checkSelfPermission("android.permission.POST_NOTIFICATIONS")
							!= android.content.pm.PackageManager.PERMISSION_GRANTED) {
							requestPermissions(
								new String[]{"android.permission.POST_NOTIFICATIONS"},
								REQ_NOTIF_PERMISSION);
						} else {
							// Already granted — toggle off 
							stateNotifAllow = false;
							prefs.edit().putBoolean("notif_allow", false).apply();
							disableAllNotifToggles();
							updateNotifSectionVisibility();
							android.content.Intent i = new android.content.Intent(
								android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
							i.setData(android.net.Uri.parse("package:" + getPackageName()));
							startActivity(i);
						}
					} else {
						stateNotifAllow = !stateNotifAllow;
						prefs.edit().putBoolean("notif_allow", stateNotifAllow).apply();
						if (stateNotifAllow) {
							enableAllNotifToggles();
						} else {
							disableAllNotifToggles(); 
						}
						updateNotifSectionVisibility();
					}
					FrameLayout toggle = (FrameLayout) findViewById(R.id.toggleNotifAllow);
					if (toggle != null)
						applyToggleState(toggle, prefs.getBoolean("notif_allow", false));
				}
			});

		setupToggle(R.id.toggleNotifDelete,   stateNotifDelete,   "notif_delete",   null);
		setupToggle(R.id.toggleNotifDownload, stateNotifDownload, "notif_download", null);
		setupToggle(R.id.toggleNotifClear,    stateNotifClear,    "notif_clear",    null);
		setupToggle(R.id.toggleNotifUpdate, stateNotifUpdate, "notif_update", null);

		// Entry alert toggle — filter row show/hide
		setupToggle(R.id.toggleNotifEntry, stateNotifEntry, "notif_entry", new Runnable() {
				public void run() {
					stateNotifEntry = !stateNotifEntry;
					prefs.edit().putBoolean("notif_entry", stateNotifEntry).apply();
					View row = findViewById(R.id.entryAlertFilterRow);
					if (row != null)
						row.setVisibility(stateNotifEntry ? View.VISIBLE : View.GONE);
				}
			});

		// Filter row initial state
		View alertRow = findViewById(R.id.entryAlertFilterRow);
		if (alertRow != null)
			alertRow.setVisibility(stateNotifEntry ? View.VISIBLE : View.GONE);
	
		updateNotifSectionVisibility();
    }
	
    private void setupToggle(int toggleId, final boolean initialState,
                             final String prefKey, final Runnable extraAction) {
        final FrameLayout toggle = (FrameLayout) findViewById(toggleId);
        if (toggle == null) return;

        // Set initial visual state
        applyToggleState(toggle, initialState);

        toggle.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (extraAction != null) {
                    // Caller handles state + pref
                    extraAction.run();
                    // Re-read pref to update visual
                    boolean newState = prefs.getBoolean(prefKey, initialState);
                    applyToggleState(toggle, newState);
                } else {
                    boolean current = "on".equals(toggle.getTag());
                    boolean next    = !current;
                    applyToggleState(toggle, next);
                    prefs.edit().putBoolean(prefKey, next).apply();
                }
            }
        });
    }

    private void applyToggleState(FrameLayout toggle, boolean on) {
        toggle.setTag(on ? "on" : "off");
        toggle.setBackgroundResource(on ? R.drawable.bg_toggle_on : R.drawable.bg_toggle_off);

        View thumb = toggle.findViewWithTag("thumb");
        if (thumb == null) {
            // find by position (only child)
            if (toggle.getChildCount() > 0) thumb = toggle.getChildAt(0);
        }
        if (thumb == null) return;

        float toX = on ? dp(20) : dp(3);
        ObjectAnimator anim = ObjectAnimator.ofFloat(thumb, "translationX", toX);
        anim.setDuration(180);
        anim.setInterpolator(new DecelerateInterpolator());
        anim.start();
    }
	
	private void enableAllNotifToggles() {
		String[] keys = {
			"notif_backup", "notif_delete", "notif_download",
			"notif_clear", "notif_entry", "notif_update"
		};
		SharedPreferences.Editor editor = prefs.edit();
		for (String key : keys) editor.putBoolean(key, true);
		editor.apply();

		int[] toggleIds = {
			R.id.toggleNotifDelete,
			R.id.toggleNotifDownload, R.id.toggleNotifClear,
			R.id.toggleNotifEntry, R.id.toggleNotifUpdate
		};
		for (int id : toggleIds) {
			FrameLayout t = (FrameLayout) findViewById(id);
			if (t != null) applyToggleState(t, true);
		}

		// Entry alert filter row show
		View alertRow = findViewById(R.id.entryAlertFilterRow);
		if (alertRow != null) alertRow.setVisibility(View.VISIBLE);
	}

	private void updateAutoLockSpinnerState() {
		Spinner spinner = (Spinner) findViewById(R.id.spinnerAutoLock);
		if (spinner == null) return;
		boolean loginEnabled = prefs.getBoolean("login_enabled", true);
		spinner.setEnabled(loginEnabled);
		spinner.setAlpha(loginEnabled ? 1.0f : 0.4f);
	}

    // ===== SPINNERS =====
    // ════════════════════════════════════
    private void setupSpinners() {
        // AutoLock spinner — set items
		final String[] lockVals = {"Off", "1 min", "5 min", "15 min", "30 min"};
		setSpinner(R.id.spinnerAutoLock, lockVals, 0);

		// Saved value restore
		Spinner autoLock = (Spinner) findViewById(R.id.spinnerAutoLock);
		if (autoLock != null) {
			String saved = prefs.getString("auto_lock", "Off");
			for (int i = 0; i < lockVals.length; i++) {
				if (lockVals[i].equals(saved)) {
					autoLock.setSelection(i);
					break;
				}
			}
			autoLock.setOnItemSelectedListener(
				new android.widget.AdapterView.OnItemSelectedListener() {
					public void onItemSelected(
                        android.widget.AdapterView<?> parent,
                        android.view.View view, int pos, long id) {
						prefs.edit().putString("auto_lock",
											   lockVals[pos]).apply();
					}
					public void onNothingSelected(
                        android.widget.AdapterView<?> parent) {}
				});
		}
        
		updateAutoLockSpinnerState();
    }

    private void setSpinner(int id, String[] items, int defaultIndex) {
        Spinner s = (Spinner) findViewById(id);
        if (s == null) return;
        ArrayAdapter<String> a = new ArrayAdapter<String>(
            this, R.layout.spinner_item, items);
        a.setDropDownViewResource(R.layout.spinner_dropdown_item);
        s.setAdapter(a);
        s.setSelection(defaultIndex);
    }

    // ===== CLICK ITEMS =====
    // ════════════════════════════════════
    private void setupClickItems() {
        click(R.id.itemChangePin,  new View.OnClickListener() {
            public void onClick(View v) { showChangePinDialog(); }
        });
        click(R.id.itemExport, new View.OnClickListener() {
				public void onClick(View v) { startExport(); }
			});
		click(R.id.itemImport, new View.OnClickListener() {
				public void onClick(View v) { startImport(); }
			});
        click(R.id.itemClearData, new View.OnClickListener() {
            public void onClick(View v) { showClearDialog(); }
        });
		click(R.id.itemResetSecurity, new View.OnClickListener() {
				public void onClick(View v) { showResetSecurityDialog(); }
			});
        click(R.id.itemResetApp, new View.OnClickListener() {
            public void onClick(View v) { showResetDialog(); }
        });
    }
	
	private void setupEntryAlertChips() {
		int[]    chipIds = {R.id.chipAlertAll, R.id.chipAlertHighRisk, R.id.chipAlertDraft};
		String[] vals    = {"all", "high_risk", "draft"};

		for (int i = 0; i < chipIds.length; i++) {
			final String val     = vals[i];
			final int[]  allChips = chipIds;
			View chip = findViewById(chipIds[i]);
			if (chip == null) continue;

			setChipActive(chipIds[i], val.equals(entryAlertFilter));

			chip.setOnClickListener(new View.OnClickListener() {
					public void onClick(View v) {
						entryAlertFilter = val;
						prefs.edit().putString("entry_alert_filter", val).apply();
						String[] vals2 = {"all", "high_risk", "draft"};
						for (int j = 0; j < allChips.length; j++)
							setChipActive(allChips[j], vals2[j].equals(val));
					}
				});
		}
	}

    private void setChipActive(int id, boolean active) {
        TextView chip = (TextView) findViewById(id);
        if (chip == null) return;
        chip.setBackgroundResource(active
            ? R.drawable.bg_chip_active
            : R.drawable.bg_chip_inactive);
        chip.setTextColor(active ? 0xFF38bdf8 : 0xFF8b949e);
    }
	
	private void disableAllNotifToggles() {
		// make all false
		String[] keys = {
			"notif_backup", "notif_delete", "notif_download",
			"notif_clear", "notif_entry", "notif_update"
		};
		SharedPreferences.Editor editor = prefs.edit();
		for (String key : keys) editor.putBoolean(key, false);
		editor.apply();

		// Toggle visual update
		int[] toggleIds = {
			R.id.toggleNotifDelete,
			R.id.toggleNotifDownload, R.id.toggleNotifClear,
			R.id.toggleNotifEntry, R.id.toggleNotifUpdate
		};
		for (int id : toggleIds) {
			FrameLayout t = (FrameLayout) findViewById(id);
			if (t != null) applyToggleState(t, false);
		}

		// Entry alert filter row hide
		View alertRow = findViewById(R.id.entryAlertFilterRow);
		if (alertRow != null) alertRow.setVisibility(View.GONE);
	}

	private void updateNotifSectionVisibility() {
		boolean allowed = prefs.getBoolean("notif_allow", false);
		int[] rowIds = {
			R.id.notifRowDelete,
			R.id.notifRowDownload, R.id.notifRowClear,
			R.id.notifRowEntry, R.id.notifDivider1,
			R.id.notifDivider2, R.id.notifDivider3,
			R.id.notifDivider4, R.id.notifDivider5,
			R.id.notifRowUpdate
		};
		for (int id : rowIds) {
			View v = findViewById(id);
			if (v != null) v.setVisibility(allowed ? View.VISIBLE : View.GONE);
		}
	}

    // ===== DIALOGS =====
	private void showPinSetupDialog() {
		LinearLayout container = new LinearLayout(this);
		container.setOrientation(LinearLayout.VERTICAL);
		container.setBackgroundColor(0xFF0f1318);
		container.setPadding(dp(24), dp(20), dp(24), dp(16));

		// Title
		TextView title = new TextView(this);
		title.setText("SET UP PIN");
		title.setTextColor(0xFFe6edf3);
		title.setTextSize(13);
		title.setTypeface(android.graphics.Typeface.MONOSPACE,
						  android.graphics.Typeface.BOLD);
		title.setLetterSpacing(0.15f);
		LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(
			LinearLayout.LayoutParams.MATCH_PARENT,
			LinearLayout.LayoutParams.WRAP_CONTENT);
		tlp.bottomMargin = dp(4);
		title.setLayoutParams(tlp);
		container.addView(title);

		// Subtitle
		TextView sub = new TextView(this);
		sub.setText("Create a 4-digit PIN to protect the app");
		sub.setTextColor(0xFF8b949e);
		sub.setTextSize(12);
		LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
			LinearLayout.LayoutParams.MATCH_PARENT,
			LinearLayout.LayoutParams.WRAP_CONTENT);
		slp.bottomMargin = dp(20);
		sub.setLayoutParams(slp);
		container.addView(sub);

		// PIN input
		final EditText input = new EditText(this);
		input.setHint("● ● ● ●");
		input.setHintTextColor(0xFF484f58);
		input.setTextColor(0xFF38bdf8);
		input.setTextSize(22);
		input.setGravity(android.view.Gravity.CENTER);
		input.setInputType(
			android.text.InputType.TYPE_CLASS_NUMBER |
			android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
		input.setFilters(new android.text.InputFilter[]{
							 new android.text.InputFilter.LengthFilter(4)});
		input.setBackgroundResource(R.drawable.bg_input);
		input.setPadding(dp(16), dp(14), dp(16), dp(14));
		input.setLetterSpacing(0.5f);
		LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
			LinearLayout.LayoutParams.MATCH_PARENT, dp(56));
		ilp.bottomMargin = dp(24);
		input.setLayoutParams(ilp);
		container.addView(input);

		// Buttons
		LinearLayout btnRow = new LinearLayout(this);
		btnRow.setOrientation(LinearLayout.HORIZONTAL);
		container.addView(btnRow);

		// Skip button
		TextView btnSkip = new TextView(this);
		btnSkip.setText("Skip");
		btnSkip.setTextColor(0xFF8b949e);
		btnSkip.setTextSize(13);
		btnSkip.setGravity(android.view.Gravity.CENTER);
		btnSkip.setBackgroundResource(R.drawable.bg_btn_outline);
		btnSkip.setPadding(dp(16), dp(12), dp(16), dp(12));
		LinearLayout.LayoutParams sklp =
			new LinearLayout.LayoutParams(0, dp(48), 1f);
		sklp.rightMargin = dp(8);
		btnSkip.setLayoutParams(sklp);
		btnRow.addView(btnSkip);

		// Save button
		TextView btnSave = new TextView(this);
		btnSave.setText("Set PIN");
		btnSave.setTextColor(0xFF0b0e14);
		btnSave.setTextSize(13);
		btnSave.setTypeface(null, android.graphics.Typeface.BOLD);
		btnSave.setGravity(android.view.Gravity.CENTER);
		btnSave.setBackgroundResource(R.drawable.bg_btn_primary);
		btnSave.setPadding(dp(16), dp(12), dp(16), dp(12));
		btnSave.setLayoutParams(
			new LinearLayout.LayoutParams(0, dp(48), 1.5f));
		btnRow.addView(btnSave);

		// Dialog
		final android.app.Dialog dialog = new android.app.Dialog(this);
		dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
		dialog.setContentView(container);
		dialog.setCancelable(false);
		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawableResource(
				android.R.color.transparent);
			dialog.getWindow().setLayout(
				(int)(getResources().getDisplayMetrics().widthPixels * 0.88f),
				android.view.WindowManager.LayoutParams.WRAP_CONTENT);
		}
		dialog.show();

		btnSkip.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					prefs.edit().putString("pin", "1234").apply();
					dialog.dismiss();
					Toast.makeText(SettingsActivity.this,
								   "Default PIN is 1234 — change it later in Settings",
								   Toast.LENGTH_LONG).show();
				}
			});
			
		btnSave.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					String pin = input.getText().toString().trim();
					if (pin.length() == 4) {
						prefs.edit().putString("pin", pin).apply();
						dialog.dismiss();
						Toast.makeText(SettingsActivity.this,
									   "✓ PIN set successfully", Toast.LENGTH_SHORT).show();
					} else {
						input.setError("Must be 4 digits");
						input.requestFocus();
					}
				}
			});
	}
	
    // ════════════════════════════════════
    private void showChangePinDialog() {
		// Custom view
		LinearLayout container = new LinearLayout(this);
		container.setOrientation(LinearLayout.VERTICAL);
		container.setBackgroundColor(0xFF0f1318);
		container.setPadding(dp(24), dp(20), dp(24), dp(8));

		// Title
		TextView title = new TextView(this);
		title.setText("CHANGE PIN");
		title.setTextColor(0xFFe6edf3);
		title.setTextSize(13);
		title.setTypeface(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD);
		title.setLetterSpacing(0.15f);
		title.setPadding(0, 0, 0, dp(4));
		container.addView(title);

		// Subtitle
		TextView sub = new TextView(this);
		sub.setText("Enter a new 4-digit PIN");
		sub.setTextColor(0xFF8b949e);
		sub.setTextSize(12);
		LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
			LinearLayout.LayoutParams.WRAP_CONTENT,
			LinearLayout.LayoutParams.WRAP_CONTENT);
		subLp.bottomMargin = dp(20);
		sub.setLayoutParams(subLp);
		container.addView(sub);

		// PIN input
		final EditText input = new EditText(this);
		input.setHint("● ● ● ●");
		input.setHintTextColor(0xFF484f58);
		input.setTextColor(0xFF38bdf8);
		input.setTextSize(22);
		input.setGravity(android.view.Gravity.CENTER);
		input.setInputType(
			android.text.InputType.TYPE_CLASS_NUMBER |
			android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
		input.setFilters(new android.text.InputFilter[]{
							 new android.text.InputFilter.LengthFilter(4)});
		input.setBackgroundResource(R.drawable.bg_input);
		input.setPadding(dp(16), dp(14), dp(16), dp(14));
		input.setLetterSpacing(0.5f);
		LinearLayout.LayoutParams inputLp = new LinearLayout.LayoutParams(
			LinearLayout.LayoutParams.MATCH_PARENT, dp(56));
		inputLp.bottomMargin = dp(24);
		input.setLayoutParams(inputLp);
		container.addView(input);

		// Buttons row
		LinearLayout btnRow = new LinearLayout(this);
		btnRow.setOrientation(LinearLayout.HORIZONTAL);
		container.addView(btnRow);

		// Cancel button
		TextView btnCancel = new TextView(this);
		btnCancel.setText("Cancel");
		btnCancel.setTextColor(0xFF8b949e);
		btnCancel.setTextSize(14);
		btnCancel.setGravity(android.view.Gravity.CENTER);
		btnCancel.setBackgroundResource(R.drawable.bg_btn_outline);
		btnCancel.setPadding(dp(16), dp(12), dp(16), dp(12));
		LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(0, dp(48), 1f);
		cancelLp.rightMargin = dp(8);
		btnCancel.setLayoutParams(cancelLp);
		btnRow.addView(btnCancel);

		// Save button
		TextView btnSave = new TextView(this);
		btnSave.setText("Save PIN");
		btnSave.setTextColor(0xFF0b0e14);
		btnSave.setTextSize(14);
		btnSave.setTypeface(null, android.graphics.Typeface.BOLD);
		btnSave.setGravity(android.view.Gravity.CENTER);
		btnSave.setBackgroundResource(R.drawable.bg_btn_primary);
		btnSave.setPadding(dp(16), dp(12), dp(16), dp(12));
		btnSave.setLayoutParams(new LinearLayout.LayoutParams(0, dp(48), 1.5f));
		btnRow.addView(btnSave);

		// Build dialog
		final android.app.Dialog dialog = new android.app.Dialog(this);
		dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
		dialog.setContentView(container);
		if (dialog.getWindow() != null) {
			dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
			dialog.getWindow().setLayout(
				(int)(getResources().getDisplayMetrics().widthPixels * 0.88f),
				android.view.WindowManager.LayoutParams.WRAP_CONTENT);
		}
		dialog.show();

		// Button actions
		btnCancel.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) { dialog.dismiss(); }
			});

		btnSave.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					String pin = input.getText().toString().trim();
					if (pin.length() == 4) {
						prefs.edit().putString("pin", pin).apply();
						dialog.dismiss();
						Toast.makeText(SettingsActivity.this,
									   "✓ PIN updated", Toast.LENGTH_SHORT).show();
					} else {
						input.setError("Must be 4 digits");
						input.requestFocus();
					}
				}
			});
	}


	private void showClearDialog() {
		android.view.View dialogView = getLayoutInflater()
			.inflate(R.layout.dialog_confirm, null);

		TextView tvTitle   = (TextView) dialogView.findViewById(R.id.dialogTitle);
		TextView tvMessage = (TextView) dialogView.findViewById(R.id.dialogMessage);
		TextView btnPos    = (TextView) dialogView.findViewById(R.id.dialogBtnPositive);
		TextView btnNeg    = (TextView) dialogView.findViewById(R.id.dialogBtnNegative);

		int total  = db.countAll();
		int drafts = db.countDrafts();

		tvTitle.setText("Clear All Data");
		tvTitle.setTextColor(0xFFef4444);
		tvMessage.setText(
			"This will permanently delete:\n\n" +
			"  •  " + total  + " entries\n" +
			"  •  " + drafts + " drafts\n" +
			"  •  All attached media\n\n" +
			"This action cannot be undone.");
		btnPos.setText("Delete All");
		btnPos.setTextColor(0xFFef4444);
		btnPos.setBackgroundResource(R.drawable.bg_filter_danger);
		btnNeg.setText("Cancel");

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
					db.clearAllData();
					dialog.dismiss();
					if (prefs.getBoolean("notif_clear", false)) {
						sendNotification("Data Cleared",
										 "All entries, drafts and media have been deleted.");
					}
					Toast.makeText(SettingsActivity.this,
								   "All data cleared", Toast.LENGTH_SHORT).show();
					loadDbStats();
				}
			});
	}
	
	private void showResetSecurityDialog() {
		android.view.View dialogView = getLayoutInflater()
			.inflate(R.layout.dialog_confirm, null);

		TextView tvTitle   = (TextView) dialogView.findViewById(R.id.dialogTitle);
		TextView tvMessage = (TextView) dialogView.findViewById(R.id.dialogMessage);
		TextView btnPos    = (TextView) dialogView.findViewById(R.id.dialogBtnPositive);
		TextView btnNeg    = (TextView) dialogView.findViewById(R.id.dialogBtnNegative);

		tvTitle.setText("Reset Security");
		tvTitle.setTextColor(0xFFef4444);
		tvMessage.setText(
			"This will reset all security settings:\n\n" +
			"  •  PIN will be reset to 1234\n" +
			"  •  Login toggle will be disabled\n" +
			"  •  Auto lock will be set to Off\n" +
			"  •  Screenshot protection will be disabled\n\n" +
			"Your data will not be affected.");
		btnPos.setText("Reset Security");
		btnPos.setTextColor(0xFFef4444);
		btnPos.setBackgroundResource(R.drawable.bg_filter_danger);
		btnNeg.setText("Cancel");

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
					prefs.edit()
						.putString("pin",            "1234")
						.putBoolean("login_enabled",   false)
						.putString("auto_lock",        "Off")
						.putBoolean("screenshot_prot", false)
						.apply();

					dialog.dismiss();

					// Toggle visuals update
					stateLogin      = false;
					stateScreenshot = false;
					FrameLayout tLogin = (FrameLayout) findViewById(R.id.toggleLogin);
					FrameLayout tShot  = (FrameLayout) findViewById(R.id.toggleScreenshot);
					if (tLogin != null) applyToggleState(tLogin, false);
					if (tShot  != null) applyToggleState(tShot,  false);
					updateAutoLockSpinnerState();
					applyScreenshotProtection();

					// Notification
					if (prefs.getBoolean("notif_allow", false)) {
						sendNotification(
							"Security Reset",
							"PIN reset to 1234. Login and screenshot protection disabled.");
					}

					Toast.makeText(SettingsActivity.this,
								   "Security reset — PIN is now 1234",
								   Toast.LENGTH_LONG).show();
				}
			});
	}

	private void showResetDialog() {
		android.view.View dialogView = getLayoutInflater()
			.inflate(R.layout.dialog_confirm, null);

		TextView tvTitle   = (TextView) dialogView.findViewById(R.id.dialogTitle);
		TextView tvMessage = (TextView) dialogView.findViewById(R.id.dialogMessage);
		TextView btnPos    = (TextView) dialogView.findViewById(R.id.dialogBtnPositive);
		TextView btnNeg    = (TextView) dialogView.findViewById(R.id.dialogBtnNegative);

		tvTitle.setText("Reset App");
		tvTitle.setTextColor(0xFFef4444);
		tvMessage.setText(
			"Factory reset will remove:\n\n" +
			"  •  All entries & drafts\n" +
			"  •  App settings & PIN\n" +
			"  •  All attached media\n\n" +
			"The app will be restored to its initial state. This cannot be undone.");
		btnPos.setText("Reset All");
		btnPos.setTextColor(0xFFef4444);
		btnPos.setBackgroundResource(R.drawable.bg_filter_danger);
		btnNeg.setText("Cancel");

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
					db.clearAllData();
					prefs.edit().clear().apply();
					dialog.dismiss();
					if (prefs.getBoolean("notif_clear", false)) {
						sendNotification("App Reset",
										 "All data and settings have been reset.");
					}
					Toast.makeText(SettingsActivity.this,
								   "App reset complete", Toast.LENGTH_SHORT).show();
					loadDbStats();
				}
			});
	}
	
	private void showImportModeDialog(final File zipFile) {
		android.view.View dialogView = getLayoutInflater()
			.inflate(R.layout.dialog_confirm, null);

		TextView tvTitle   = (TextView) dialogView.findViewById(R.id.dialogTitle);
		TextView tvMessage = (TextView) dialogView.findViewById(R.id.dialogMessage);
		TextView btnPos    = (TextView) dialogView.findViewById(R.id.dialogBtnPositive);
		TextView btnNeg    = (TextView) dialogView.findViewById(R.id.dialogBtnNegative);

		tvTitle.setText("Import Data");
		tvMessage.setText(
			"How would you like to import?\n\n" +
			"Merge — existing data will be kept, imported data will be added.\n\n" +
			"Update — all existing data will be replaced with imported data.");
		btnNeg.setText("Cancel");

		btnPos.setText("Merge");
		btnPos.setTextColor(0xFF38bdf8);
		btnPos.setBackgroundResource(R.drawable.bg_btn_outline);

		final android.app.AlertDialog.Builder builder =
			new android.app.AlertDialog.Builder(this);
		builder.setView(dialogView);
		final android.app.AlertDialog dialog = builder.create();
		if (dialog.getWindow() != null)
			dialog.getWindow().setBackgroundDrawable(
				new android.graphics.drawable.ColorDrawable(
					android.graphics.Color.TRANSPARENT));

		android.widget.LinearLayout btnRow =
			(android.widget.LinearLayout) btnPos.getParent();
		TextView btnUpdate = new TextView(this);
		btnUpdate.setText("Update");
		btnUpdate.setTextColor(0xFFef4444);
		btnUpdate.setTextSize(13);
		btnUpdate.setTypeface(null, android.graphics.Typeface.BOLD);
		btnUpdate.setGravity(android.view.Gravity.CENTER);
		btnUpdate.setBackgroundResource(R.drawable.bg_filter_danger);
		btnUpdate.setPadding(dp(12), dp(12), dp(12), dp(12));
		android.widget.LinearLayout.LayoutParams ulp =
			new android.widget.LinearLayout.LayoutParams(0, dp(42), 1f);
		ulp.leftMargin = dp(8);
		btnUpdate.setLayoutParams(ulp);
		btnRow.addView(btnUpdate);

		dialog.show();

		btnNeg.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) { dialog.dismiss(); }
			});

		btnPos.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					dialog.dismiss();
					doImport(zipFile, true); // merge
				}
			});

		btnUpdate.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					dialog.dismiss();
					showUpdateWarningDialog(zipFile);
				}
			});
	}

	private void showUpdateWarningDialog(final File zipFile) {
		android.view.View dialogView = getLayoutInflater()
			.inflate(R.layout.dialog_confirm, null);

		TextView tvTitle   = (TextView) dialogView.findViewById(R.id.dialogTitle);
		TextView tvMessage = (TextView) dialogView.findViewById(R.id.dialogMessage);
		TextView btnPos    = (TextView) dialogView.findViewById(R.id.dialogBtnPositive);
		TextView btnNeg    = (TextView) dialogView.findViewById(R.id.dialogBtnNegative);

		tvTitle.setText("Update Warning");
		tvTitle.setTextColor(0xFFef4444);
		tvMessage.setText(
			"All existing data will be permanently deleted:\n\n" +
			"  •  " + db.countAll()    + " entries\n" +
			"  •  " + db.countDrafts() + " drafts\n" +
			"  •  All attached media\n\n" +
			"This cannot be undone.");
		btnPos.setText("Update");
		btnPos.setTextColor(0xFFef4444);
		btnPos.setBackgroundResource(R.drawable.bg_filter_danger);
		btnNeg.setText("Cancel");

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
					doImport(zipFile, false); // replace
				}
			});
	}

	private void doImport(final File zipFile, final boolean merge) {
		showLoading();
		exportManager.importData(zipFile.getAbsolutePath(), merge,
			new ExportManager.ExportCallback() {
				public void onSuccess(final String msg) {
					runOnUiThread(new Runnable() {
							public void run() {
								hideLoading();
								Toast.makeText(SettingsActivity.this,
											   "Import complete!", Toast.LENGTH_SHORT).show();
								loadDbStats();
							}
						});
				}
				public void onError(final String msg) {
					runOnUiThread(new Runnable() {
							public void run() {
								hideLoading();
								Toast.makeText(SettingsActivity.this,
											   "Import failed: " + msg, Toast.LENGTH_LONG).show();
							}
						});
				}
			});
	}
	
	private void startExport() {
		android.content.Intent i = new android.content.Intent(
			android.content.Intent.ACTION_OPEN_DOCUMENT_TREE);
		startActivityForResult(i, REQ_EXPORT_FOLDER);
	}

	private void startImport() {
		openFilePicker();
			}

	private void openFilePicker() {
		android.content.Intent i = new android.content.Intent(
			android.content.Intent.ACTION_GET_CONTENT);
		i.setType("application/zip");
		startActivityForResult(
			android.content.Intent.createChooser(i, "Select backup file"),
			REQ_IMPORT_FILE);
	}
	

	@Override
	protected void onActivityResult(int req, int res, android.content.Intent data) {
    super.onActivityResult(req, res, data);

		// ── EXPORT ──
		if (req == REQ_EXPORT_FOLDER && res == RESULT_OK && data != null) {
			android.net.Uri treeUri = data.getData();
			if (treeUri == null) return;
			showLoading();
			exportManager.exportToUri(treeUri, new ExportManager.ExportCallback() {
					public void onSuccess(final String path) {
						runOnUiThread(new Runnable() {
								public void run() {
									hideLoading();
									Toast.makeText(SettingsActivity.this,
												   "Exported successfully!", Toast.LENGTH_LONG).show();
								}
							});
					}
					public void onError(final String msg) {
						runOnUiThread(new Runnable() {
								public void run() {
									hideLoading();
									Toast.makeText(SettingsActivity.this,
												   "Export failed: " + msg, Toast.LENGTH_LONG).show();
								}
							});
					}
				});
		}

		// ── IMPORT ──
		if (req == REQ_IMPORT_FILE && res == RESULT_OK && data != null) {
			android.net.Uri uri = data.getData();
			if (uri == null) return;

			try {
				final File tempFile = new File(getCacheDir(), "import_temp.zip");
				java.io.InputStream in =
					getContentResolver().openInputStream(uri);
				java.io.FileOutputStream out =
					new java.io.FileOutputStream(tempFile);
				byte[] buf = new byte[4096];
				int len;
				while ((len = in.read(buf)) > 0) out.write(buf, 0, len);
				in.close();
				out.close();

				// Import mode dialog
				showImportModeDialog(tempFile);

			} catch (Exception e) {
				Toast.makeText(this,
							   "Cannot read file: " + e.getMessage(),
							   Toast.LENGTH_LONG).show();
			}
		  }
		}
	
	@Override
	public void onRequestPermissionsResult(int req,
										   String[] permissions, int[] results) {
		boolean granted = results != null && results.length > 0
			&& results[0] == android.content.pm.PackageManager.PERMISSION_GRANTED;

		if (req == REQ_NOTIF_PERMISSION) {
			stateNotifAllow = granted;
			prefs.edit().putBoolean("notif_allow", granted).apply();
			if (granted) {
				enableAllNotifToggles();
			}else {
				disableAllNotifToggles();
			}
			updateNotifSectionVisibility();
			FrameLayout toggle = (FrameLayout) findViewById(R.id.toggleNotifAllow);
			if (toggle != null) applyToggleState(toggle, granted);
			if (!granted)
				Toast.makeText(this,
							   "Notification permission denied", Toast.LENGTH_SHORT).show();
		}
	}
	
    // ======HELPERS======
    // ════════════════════════════════════
    private void click(int id, View.OnClickListener l) {
        View v = findViewById(id);
        if (v != null) v.setOnClickListener(l);
    }
}
