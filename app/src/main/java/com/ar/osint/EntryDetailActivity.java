package com.ar.osint;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.os.Build;
import android.graphics.Color;
import android.content.SharedPreferences;
import android.widget.*;

public class EntryDetailActivity extends BaseActivity {

    public static final String EXTRA_ENTRY_ID = "entry_id";

    private int            entryId = -1;
    private Entry          entry;
    private DatabaseHelper db;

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
        setContentView(R.layout.activity_entry_detail);

        db      = DatabaseHelper.getInstance(this);
        entryId = getIntent().getIntExtra(EXTRA_ENTRY_ID, -1);

        // Back
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        // Edit
        findViewById(R.id.btnEdit).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Intent i = new Intent(EntryDetailActivity.this, EditEntryActivity.class);
                i.putExtra(EditEntryActivity.EXTRA_ENTRY_ID, entryId);
                startActivity(i);
            }
        });
        // Favourite
        findViewById(R.id.btnFavourite).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { toggleFavourite(); }
        });
        // Delete
        findViewById(R.id.btnDelete).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { showDeleteDialog(); }
        });
		
		// Exit
		findViewById(R.id.btnExit).setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) { finish(); }
			});
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEntry();
    }

    // ===== LOAD & RENDER =====
    // ════════════════════════════════════
    private void loadEntry() {	
        if (entryId == -1) { finish(); return; }
        entry = db.getEntry(entryId);
		if (entry == null) { finish(); return; }

		// Clear all sections.
		int[] sectionIds = {
			R.id.identityRows, R.id.personalRows, R.id.contactRows,
			R.id.addressRows, R.id.familyRows, R.id.educationRows,
			R.id.employmentRows, R.id.financialRows, R.id.legalRows,
			R.id.digitalRows, R.id.assetsRows, R.id.technicalRows,
			R.id.intelRows, R.id.metaRows, R.id.filesSection
		};
		for (int id : sectionIds) {
			LinearLayout section = (LinearLayout) findViewById(id);
			if (section != null) section.removeAllViews();
		}
		
		// Avatar
		ImageView avatarImg = (ImageView) findViewById(R.id.detailAvatar);
		if (avatarImg != null) {
			if (has(entry.avatarPath)) {
				ImageUtils.setCircularImageFromPath(avatarImg, entry.avatarPath);
				avatarImg.setBackgroundResource(R.drawable.bg_avatar);
			} else {
				avatarImg.setImageResource(R.drawable.ic_avatar);
				avatarImg.setBackgroundResource(R.drawable.bg_splash_logo);
			}
		}
		
		if (avatarImg != null) {
			avatarImg.setOnClickListener(new View.OnClickListener() {
					public void onClick(View v) {
						if (!has(entry.avatarPath)) return;
						View dialogView = getLayoutInflater()
							.inflate(R.layout.image_preview_dialog, null);
						android.widget.ImageView img =
							(android.widget.ImageView) dialogView.findViewById(R.id.previewImage);
						try {
							android.graphics.Bitmap bmp =
								android.graphics.BitmapFactory.decodeFile(entry.avatarPath);
							if (bmp != null) img.setImageBitmap(bmp);
						} catch (Exception e) { e.printStackTrace(); }
						final AlertDialog dialog = new AlertDialog.Builder(EntryDetailActivity.this)
							.setView(dialogView).create();
						dialog.getWindow().setBackgroundDrawable(
							new android.graphics.drawable.ColorDrawable(
								android.graphics.Color.TRANSPARENT));
						dialog.show();
						dialogView.findViewById(R.id.btnClosePreview)
							.setOnClickListener(new View.OnClickListener() {
								public void onClick(View v) { dialog.dismiss(); }
							});
						View del = dialogView.findViewById(R.id.btnDeletePreview);
						if (del != null) del.setVisibility(View.GONE);
					}
				});
		}

        // ── Header: name, username, badges ──
        tv(R.id.detailName, entry.fullName);
        tv(R.id.detailUsername,
            has(entry.username) ? "@" + entry.username : "—");

        // Type badge
        TextView typeBadge = (TextView) findViewById(R.id.detailTypeBadge);
        if (typeBadge != null) {
            typeBadge.setText(entry.type != null ? entry.type.toUpperCase() : "NORMAL");
            if ("Target".equals(entry.type)) {
                typeBadge.setTextColor(0xFFef4444);
                typeBadge.setBackgroundResource(R.drawable.bg_filter_danger);
            } else {
                typeBadge.setTextColor(0xFF10b981);
                typeBadge.setBackgroundResource(R.drawable.bg_filter_success);
            }
        }
        // Risk badge ⚠
        TextView riskBadge = (TextView) findViewById(R.id.detailRiskBadge);
        if ("High".equals(entry.riskLevel)) {
			riskBadge.setText("⚠ HIGH RISK");
			riskBadge.setTextColor(0xFFef4444);
			riskBadge.setBackgroundResource(R.drawable.bg_filter_danger);
			riskBadge.setVisibility(View.VISIBLE);
		} else if ("Medium".equals(entry.riskLevel)) {
			riskBadge.setText("⚠ MED RISK");
			riskBadge.setTextColor(0xFFf59e0b);
			riskBadge.setBackgroundResource(R.drawable.bg_filter_warning);
			riskBadge.setVisibility(View.VISIBLE);
		} else if ("Low".equals(entry.riskLevel)) {
			riskBadge.setText("LOW RISK");
			riskBadge.setTextColor(0xFF10b981);
			riskBadge.setBackgroundResource(R.drawable.bg_filter_success);
			riskBadge.setVisibility(View.VISIBLE);
		} else if ("Unknown".equals(entry.riskLevel)) {
			riskBadge.setText("UNKNOWN RISK");
			riskBadge.setTextColor(0xFF8b949e);
			riskBadge.setBackgroundResource(R.drawable.bg_card);
			riskBadge.setVisibility(View.VISIBLE);
		} else {
			riskBadge.setVisibility(View.GONE);	
        }
		
        // Favourite star 
        updateFavStar();

        // ── Section 1: Identity ──
        LinearLayout identityRows = ll(R.id.identityRows);
        row(identityRows, "Gender",      entry.gender);
        row(identityRows, "Aliases",     entry.aliases);
        row(identityRows, "Profile ID",  entry.profileId);

        // ── Section 2: Personal & Physical ──
        LinearLayout personalRows = ll(R.id.personalRows);
        row(personalRows, "NID / Passport",  entry.nid);
        row(personalRows, "Date of Birth",   entry.dob);
        row(personalRows, "Age",             entry.age);
        row(personalRows, "Blood Group",     entry.bloodGroup);
        row(personalRows, "Nationality",     entry.nationality);
        row(personalRows, "Languages",       entry.languages);
        row(personalRows, "Height",          entry.height);
        row(personalRows, "Weight",          entry.weight);
        row(personalRows, "Hair",            entry.hairColor);
        row(personalRows, "Eye",             entry.eyeColor);
        row(personalRows, "Skin",            entry.skinTone);
        row(personalRows, "Marks / Tattoos", entry.marks);
        row(personalRows, "Marital Status",  entry.maritalStatus);
        row(personalRows, "Spouse",          entry.spouse);

        // ── Section 3: Contact ──
        LinearLayout contactRows = ll(R.id.contactRows);
        rowList(contactRows, "Phone",   entry.phones);
        rowList(contactRows, "Email",   entry.emails);
        // Socials — "Platform|URL" format
        if (entry.socials != null && !entry.socials.isEmpty()) {
            for (String s : entry.socials) {
                int sep = s.indexOf('|');
                String label = sep >= 0 ? s.substring(0, sep).trim() : "Social";
                String val   = sep >= 0 ? s.substring(sep + 1).trim() : s;
                if (label.isEmpty()) label = "Social";
                row(contactRows, label, val);
            }
        }

        // ── Section 4: Address ──
        LinearLayout addressRows = ll(R.id.addressRows);
        row(addressRows, "Country",           entry.country);
        row(addressRows, "City",              entry.city);
		row(addressRows, "Current Address",   entry.currentAddress);
        row(addressRows, "Permanent Address", entry.permanentAddress);
        row(addressRows, "Street",            entry.street);
        row(addressRows, "Zip Code",          entry.zipCode);    
        row(addressRows, "Coordinates",       entry.coordinates);
        row(addressRows, "Frequent Locations", entry.frequentLocations);

        // ── Section 5: Family ──
        LinearLayout familyRows = ll(R.id.familyRows);
        rowMulti(familyRows, "Family Data", entry.familyData);

        // ── Section 6: Education ──
        LinearLayout educationRows = ll(R.id.educationRows);
        row(educationRows, "Education Level", entry.educationLevel);
        row(educationRows, "Institution",     entry.institution);
        row(educationRows, "Inst. Type",      entry.institutionType);
        row(educationRows, "Passing Year",    entry.passingYear);
        row(educationRows, "Degree / Major",  entry.degree);
        row(educationRows, "Result / GPA",    entry.result);
        row(educationRows, "Certifications",  entry.certifications);

        // ── Section 7: Employment ──
        LinearLayout employmentRows = ll(R.id.employmentRows);
        row(employmentRows, "Status",           entry.employmentStatus);
        row(employmentRows, "Company",          entry.company);
        row(employmentRows, "Job Title",        entry.jobTitle);
        row(employmentRows, "Start Year",       entry.employmentStart);
        row(employmentRows, "Income",           entry.income);
        rowMulti(employmentRows, "Emp. History", entry.employmentHistory);
        row(employmentRows, "Business",         entry.businessOwnership);
        row(employmentRows, "Office Address",   entry.officeAddress);

        // ── Section 8: Financial ──
        LinearLayout financialRows = ll(R.id.financialRows);
        row(financialRows, "Bank Details",    entry.bankDetails);
        row(financialRows, "MFS Accounts",    entry.mfsAccounts);
        row(financialRows, "Income Source",   entry.incomeSource);
        row(financialRows, "TIN",             entry.tin);
        row(financialRows, "Financial Risk",  entry.financialRisk);
        row(financialRows, "Loan / Debt",     entry.loanInfo);
        rowMulti(financialRows, "Fin. Notes", entry.financialNotes);

        // ── Section 9: Legal ──
        LinearLayout legalRows = ll(R.id.legalRows);
        row(legalRows, "Legal Status",   entry.legalStatus);
        rowMulti(legalRows, "Criminal Record", entry.criminalRecord);
        rowMulti(legalRows, "Court Cases",     entry.courtCases);
        row(legalRows, "Immigration",    entry.immigrationRecord);
        rowMulti(legalRows, "Legal Notes", entry.legalNotes);

        // ── Section 10: Digital ──
        LinearLayout digitalRows = ll(R.id.digitalRows);
        row(digitalRows, "Primary Social",   entry.primarySocial);
        rowMulti(digitalRows, "All Profiles", entry.allSocialProfiles);
        row(digitalRows, "Usernames",        entry.platformUsernames);
        row(digitalRows, "Forum / Gaming",   entry.forumHandles);

        // ── Section 11: Assets ──
        LinearLayout assetsRows = ll(R.id.assetsRows);
        row(assetsRows, "Vehicles",    entry.vehicles);
        rowMulti(assetsRows, "Real Estate", entry.realEstate);
        row(assetsRows, "Insurance",   entry.insurance);

        // ── Section 12: Technical ──
        LinearLayout technicalRows = ll(R.id.technicalRows);
        row(technicalRows, "Primary Device", entry.primaryDevice);
        row(technicalRows, "IP Addresses",   entry.ipAddresses);
        row(technicalRows, "Device IDs",     entry.deviceIds);
        rowMulti(technicalRows, "Call Logs", entry.callLogs);

        // ── Section 13: Intelligence ──
        LinearLayout intelRows = ll(R.id.intelRows);
        row(intelRows, "Risk Level",    entry.riskLevel);
        rowMulti(intelRows, "Timeline", entry.timeline);
        rowMulti(intelRows, "Behavioral Obs.", entry.behavioralObs);
        rowMulti(intelRows, "Associates",      entry.associates);
        rowMulti(intelRows, "Intel Notes",     entry.intelNotes);

        // ── Meta ──
        LinearLayout metaRows = ll(R.id.metaRows);
        row(metaRows, "Created",  entry.createdAt);
        row(metaRows, "Entry ID", "#" + entry.id);

        // ── Section 14: Attached Files ──
		LinearLayout filesSection = ll(R.id.filesSection);
		View filesCard = findViewById(R.id.filesCard);
		if (filesSection != null) {
			filesSection.removeAllViews();
			java.util.List<String> files = db.getFilesForEntry(entry.id);
			if (files != null && !files.isEmpty()) {
				if (filesCard != null) filesCard.setVisibility(View.VISIBLE);
				for (final String path : files) {
					final String name = path.contains("/") ?
						path.substring(path.lastIndexOf("/") + 1) : path;
					String ext = name.contains(".") ?
						name.substring(name.lastIndexOf(".") + 1).toLowerCase() : "";
					final boolean isImage = ext.matches("jpg|jpeg|png|gif|webp|bmp");

					// File box
					LinearLayout box = new LinearLayout(this);
					box.setOrientation(LinearLayout.VERTICAL);
					box.setBackgroundResource(R.drawable.bg_card);
					box.setGravity(android.view.Gravity.CENTER);
					LinearLayout.LayoutParams bp =
						new LinearLayout.LayoutParams(dp(90), dp(90));
					bp.rightMargin = dp(8);
					box.setLayoutParams(bp);
					box.setPadding(dp(2), dp(2), dp(2), dp(2));

					android.widget.ImageView icon = new android.widget.ImageView(this);
					icon.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
					icon.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);

					if ("photo".equals(getFileTypeFromExt(ext))) {
						box.setBackgroundResource(0);
						icon.setLayoutParams(new LinearLayout.LayoutParams(
												 LinearLayout.LayoutParams.MATCH_PARENT,
												 LinearLayout.LayoutParams.MATCH_PARENT));
					} else {
						icon.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
					}
					// Background thumbnail load
					if ("photo".equals(getFileTypeFromExt(ext))) {
						icon.setImageResource(R.drawable.ic_image);
						icon.setColorFilter(0xFF38bdf8,
											android.graphics.PorterDuff.Mode.SRC_IN);
						final android.widget.ImageView finalIcon = icon;
						final String filePath = path;
						new Thread(new Runnable() {
								public void run() {
									try {
										android.graphics.BitmapFactory.Options opts =
											new android.graphics.BitmapFactory.Options();
										opts.inSampleSize = 2;
										final android.graphics.Bitmap bmp =
											android.graphics.BitmapFactory.decodeFile(filePath, opts);
										if (bmp != null) {
											runOnUiThread(new Runnable() {
													public void run() {
														finalIcon.clearColorFilter();
														finalIcon.setImageBitmap(bmp);
													}
												});
										}
									} catch (Exception e) { e.printStackTrace(); }
								}
							}).start();
					} else {
						setFileIcon(icon, path);
					}
					
					box.addView(icon);

					TextView nameTv = new TextView(this);
					nameTv.setText(name);
					nameTv.setTextColor(0xFF8b949e);
					nameTv.setTextSize(9);
					nameTv.setMaxLines(1);
					nameTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
					LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(
						LinearLayout.LayoutParams.MATCH_PARENT,
						LinearLayout.LayoutParams.WRAP_CONTENT);
					np.topMargin = dp(4);
					nameTv.setLayoutParams(np);
					box.addView(nameTv);

					// Click → open
					final String fileType = getFileTypeFromExt(ext);
					box.setOnClickListener(new View.OnClickListener() {
							public void onClick(View v) {
								if ("photo".equals(fileType)) {
									showImagePreview(path);
								} else if ("audio".equals(fileType)) {
									showAudioPlayer(path, name);
								} else if ("video".equals(fileType)) {
									showVideoPlayer(path, name);
								} else if ("text".equals(fileType) || "code".equals(fileType) || "markdown".equals(fileType)) {
									showTextViewer(path, name);
								} else {
									openFile(path);
								}
							}
						});

					// Long press → Open With only
					box.setOnLongClickListener(new View.OnLongClickListener() {
							public boolean onLongClick(View v) {
								showFileOptionsDialog(
									name, false, true, true, false,
									new OptionsCallback() {
										public void onPreview() {}
										public void onOpenWith() { openFile(path); }
										public void onDownload() { doSaveToDownloads(path, name); }
										public void onRemove() {}
									}
								);
								return true;
							}
						});

					filesSection.addView(box);
				}
			} else {
				if (filesCard != null) filesCard.setVisibility(View.GONE);
			}
		}
    }

    // ===== ROW BUILDERS =====
    // ════════════════════════════════════
    /** Single-line key-value row. Skips if value is empty. */
    private void row(LinearLayout parent, String label, String value) {
        if (parent == null) return;
        if (!has(value)) return; // skip empty rows

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT);
        rp.bottomMargin = dp(10);
        row.setLayoutParams(rp);

        TextView keyTv = new TextView(this);
        keyTv.setText(label);
        keyTv.setTextColor(0xFF8b949e);
        keyTv.setTextSize(12);
        LinearLayout.LayoutParams kp = new LinearLayout.LayoutParams(dp(110),
            LinearLayout.LayoutParams.WRAP_CONTENT);
        keyTv.setLayoutParams(kp);

        TextView valTv = new TextView(this);
        valTv.setText(value);
        valTv.setTextColor(0xFFe6edf3);
        valTv.setTextSize(13);
        valTv.setLayoutParams(new LinearLayout.LayoutParams(0,
            LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        row.addView(keyTv);
        row.addView(valTv);
        parent.addView(row);
    }

    /** Multi-line value row (textarea style). Skips if empty. */
    private void rowMulti(LinearLayout parent, String label, String value) {
        if (parent == null || !has(value)) return;

        // label
        TextView keyTv = new TextView(this);
        keyTv.setText(label);
        keyTv.setTextColor(0xFF8b949e);
        keyTv.setTextSize(12);
        LinearLayout.LayoutParams kp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT);
        kp.bottomMargin = dp(4);
        keyTv.setLayoutParams(kp);
        parent.addView(keyTv);

        // value
        TextView valTv = new TextView(this);
        valTv.setText(value);
        valTv.setTextColor(0xFFe6edf3);
        valTv.setTextSize(13);
        valTv.setLineSpacing(0, 1.4f);
        LinearLayout.LayoutParams vp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT);
        vp.bottomMargin = dp(12);
        valTv.setLayoutParams(vp);
        parent.addView(valTv);
    }

    /** List row — joins list items with newline. */
    private void rowList(LinearLayout parent, String label, java.util.List<String> list) {
        if (list == null || list.isEmpty()) return;
        row(parent, label, android.text.TextUtils.join("\n", list));
    }

    // ===== FAVOURITE =====
    // ════════════════════════════════════
    private void toggleFavourite() {
		if (entry == null) return;
		entry.isFavourite = !entry.isFavourite;
		android.content.ContentValues cv = new android.content.ContentValues();
		cv.put(DatabaseHelper.COL_IS_FAVOURITE, entry.isFavourite ? 1 : 0);
		db.getWritableDatabase().update(DatabaseHelper.TABLE_ENTRIES, cv,
										DatabaseHelper.COL_ID + "=?",
										new String[]{String.valueOf(entry.id)});
		updateFavStar();
		Toast.makeText(this,
					   entry.isFavourite ? "★ Added to favourites" : "☆Removed from favourites",
					   Toast.LENGTH_SHORT).show();
	}

    private void updateFavStar() {
        TextView star = (TextView) findViewById(R.id.btnFavourite);
        if (star == null || entry == null) return;
        star.setText(entry.isFavourite ? "★" : "☆");
        star.setTextColor(entry.isFavourite ? 0xFFf59e0b : 0xFF8b949e);
    }

    // ===== DELETE =====
    // ════════════════════════════════════
    private void showDeleteDialog() {
		if (entry == null) return;
		showConfirmDialog(
			"Delete Entry",
			"\"" + entry.getDisplayName() + "\" will be permanently deleted.",
			"Delete",
			0xFFef4444,
			new ConfirmCallback() {
				public void onConfirm() {
					FileManager fm = new FileManager(EntryDetailActivity.this);
					if (entry.avatarPath != null && !entry.avatarPath.isEmpty())
						fm.deleteAvatar(entry.avatarPath);
					fm.deleteEntryFiles(entry.id);
					db.deleteEntry(entryId);

					// Notification
					SharedPreferences prefs =
						getSharedPreferences("osint", MODE_PRIVATE);
					if (prefs.getBoolean("notif_delete", false)) {
						sendNotification(
							"Entry Deleted",
							"\"" + entry.getDisplayName() + "\" has been deleted.");
					}

					Toast.makeText(EntryDetailActivity.this,
								   "Entry deleted", Toast.LENGTH_SHORT).show();
					finish();
				}
			}
		);
	}
	
	private void openFile(String path) {
		try {
			java.io.File f = new java.io.File(path);
			android.net.Uri uri =
				androidx.core.content.FileProvider.getUriForFile(
                this, getPackageName() + ".provider", f);
			android.content.Intent intent =
				new android.content.Intent(android.content.Intent.ACTION_VIEW);
			String ext = path.contains(".") ?
				path.substring(path.lastIndexOf(".") + 1).toLowerCase() : "";
			String mime = "*/*";
			if (ext.matches("jpg|jpeg|png|gif|webp|bmp")) mime = "image/*";
			else if (ext.matches("mp4|mkv|avi|mov|3gp"))  mime = "video/*";
			else if (ext.matches("mp3|aac|wav|ogg|m4a"))  mime = "audio/*";
			else if (ext.equals("pdf"))                    mime = "application/pdf";
			intent.setDataAndType(uri, mime);
			intent.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
			startActivity(android.content.Intent.createChooser(intent, "Open with"));
		} catch (Exception e) {
			android.widget.Toast.makeText(this,
										  "Cannot open file", android.widget.Toast.LENGTH_SHORT).show();
		}
	}

    @Override
    public void onBackPressed() { finish(); }

    // ===== HELPERS =====
    // ════════════════════════════════════
    private boolean has(String s) { return s != null && !s.trim().isEmpty(); }
    private void tv(int id, String val) {
        TextView t = (TextView) findViewById(id);
        if (t != null) t.setText(has(val) ? val : "—");
    }
    private LinearLayout ll(int id) { return (LinearLayout) findViewById(id); }
}
