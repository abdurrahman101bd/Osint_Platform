package com.ar.osint;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.graphics.Color;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import android.content.SharedPreferences;

public class OutsideActivity extends BaseActivity {

    private static final int REQ_PICK             = 201;
    private static final int REQ_WRITE_PERMISSION = 301;

    private String pendingDownloadPath;
    private String pendingDownloadName;

    private LinearLayout filesContainer;
    private LinearLayout emptyState;

    private DatabaseHelper db;
    private FileManager    fileManager;

    private String currentFilter = "all";

    // {path, name, type}
    private List<String[]> allFiles = new ArrayList<String[]>();

    private static final int[] FILTER_IDS = {
		R.id.filterAll, R.id.filterPhotos, R.id.filterVideos,
		R.id.filterAudio, R.id.filterPdf, R.id.filterDocs,
		R.id.filterSpreadsheet, R.id.filterText,
		R.id.filterCode, R.id.filterArchive, R.id.filterApk
	};
	private static final String[] FILTER_TYPES = {
		"all", "photo", "video", "audio", "pdf",
		"document", "spreadsheet", "text", "code", "archive", "apk"
	};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        getWindow().setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(Color.parseColor("#161b22"));
            getWindow().setNavigationBarColor(Color.TRANSPARENT);
        }
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_outside);

        db          = DatabaseHelper.getInstance(this);
        fileManager = new FileManager(this);

        filesContainer = (LinearLayout) findViewById(R.id.filesContainer);
        emptyState     = (LinearLayout) findViewById(R.id.emptyState);

        // Back button
        View btnBack = findViewById(R.id.btnBack);
        if (btnBack != null)
            btnBack.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { finish(); }
            });

        // Upload button
        View btnUpload = findViewById(R.id.btnUpload);
        if (btnUpload != null)
            btnUpload.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { openFilePicker(); }
            });

        // Type card clicks
        clickCard(R.id.cardPhotos,      "photo",       1);
		clickCard(R.id.cardVideos,      "video",       2);
		clickCard(R.id.cardAudio,       "audio",       3);
		clickCard(R.id.cardPdf,         "pdf",         4);
		clickCard(R.id.cardDocs,        "document",    5);
		clickCard(R.id.cardSpreadsheet, "spreadsheet", 6);
		clickCard(R.id.cardText,        "text",        7);
		clickCard(R.id.cardCode,        "code",        8);
		clickCard(R.id.cardArchive,     "archive",     9);
		clickCard(R.id.cardApk,         "apk",         10);

        setupFilters();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFiles();
    }

    // ===== LOAD =====
    // ════════════════════════════════════
    private void loadFiles() {
		showLoading();
		new Thread(new Runnable() {
				public void run() {
					allFiles.clear();
					List<String> paths = db.getFilesForEntry(0);
					for (String path : paths) {
						String name = extractName(path);
						String type = db.detectFileTypePublic(name);
						allFiles.add(new String[]{path, name, type});
					}
					runOnUiThread(new Runnable() {
							public void run() {
								updateCounts();
								renderFiles();
								hideLoading();
							}
						});
				}
			}).start();
	}

    private void updateCounts() {
		int photos = 0, videos = 0, audios = 0, pdfs = 0,
			docs = 0, sheets = 0, texts = 0,
			codes = 0, archives = 0, apks = 0;

		for (String[] f : allFiles) {
			switch (f[2]) {
				case "photo":       photos++;   break;
				case "video":       videos++;   break;
				case "audio":       audios++;   break;
				case "pdf":         pdfs++;     break;
				case "document":    docs++;     break;
				case "spreadsheet": sheets++;   break;
				case "text":        texts++;    break;
				case "code":        codes++;    break;
				case "archive":     archives++; break;
				case "apk":         apks++;     break;
			}
		}
		int total = photos + videos + audios + pdfs +
			docs + sheets + texts + codes + archives + apks;

		setText(R.id.countPhotos,      photos   + " files");
		setText(R.id.countVideos,      videos   + " files");
		setText(R.id.countAudio,       audios   + " files");
		setText(R.id.countPdf,         pdfs     + " files");
		setText(R.id.countDocs,        docs     + " files");
		setText(R.id.countSpreadsheet, sheets   + " files");
		setText(R.id.countText,        texts    + " files");
		setText(R.id.countCode,        codes    + " files");
		setText(R.id.countArchive,     archives + " files");
		setText(R.id.countApk,         apks     + " files");
		setText(R.id.totalCount,       total    + " files");

		updateBar(R.id.barPhotos,      photos,   total);
		updateBar(R.id.barVideos,      videos,   total);
		updateBar(R.id.barAudio,       audios,   total);
		updateBar(R.id.barPdf,         pdfs,     total);
		updateBar(R.id.barDocs,        docs,     total);
		updateBar(R.id.barSpreadsheet, sheets,   total);
		updateBar(R.id.barText,        texts,    total);
		updateBar(R.id.barCode,        codes,    total);
		updateBar(R.id.barArchive,     archives, total);
		updateBar(R.id.barApk,         apks,     total);
	}

    private void renderFiles() {
        if (filesContainer == null) return;
        filesContainer.removeAllViews();

        List<String[]> filtered = new ArrayList<String[]>();
        for (String[] f : allFiles) {
            if ("all".equals(currentFilter) || currentFilter.equals(f[2]))
                filtered.add(f);
        }

        setText(R.id.filesCount, filtered.size() + " files");

        if (filtered.isEmpty()) {
            if (emptyState != null) {
                emptyState.setVisibility(View.VISIBLE);
                filesContainer.addView(emptyState);
            }
            return;
        }
        if (emptyState != null) emptyState.setVisibility(View.GONE);

        // 3-column grid
        int col = 0;
        LinearLayout currentRow = null;
        for (final String[] file : filtered) {
            if (col % 3 == 0) {
                currentRow = new LinearLayout(this);
                currentRow.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
                rowLp.bottomMargin = dp(6);
                currentRow.setLayoutParams(rowLp);
                filesContainer.addView(currentRow);
            }
            currentRow.addView(buildFileBox(file));
            col++;
        }
        // Fill empty cells
        if (col % 3 != 0 && currentRow != null) {
            int remaining = 3 - (col % 3);
            for (int i = 0; i < remaining; i++) {
                View spacer = new View(this);
                LinearLayout.LayoutParams sp =
                    new LinearLayout.LayoutParams(0, dp(110), 1f);
                sp.leftMargin  = dp(3);
                sp.rightMargin = dp(3);
                spacer.setLayoutParams(sp);
                currentRow.addView(spacer);
            }
        }
    }

    // ===== FILE BOX =====
    // ════════════════════════════════════
    private View buildFileBox(final String[] file) {
		final boolean isPhoto = "photo".equals(file[2]) || "avatar".equals(file[2]);

		final LinearLayout box = new LinearLayout(this);
		box.setOrientation(LinearLayout.VERTICAL);
		box.setGravity(android.view.Gravity.CENTER);
		LinearLayout.LayoutParams bp =
			new LinearLayout.LayoutParams(0, dp(110), 1f);
		bp.leftMargin  = dp(2);
		bp.rightMargin = dp(2);
		box.setLayoutParams(bp);

		if (isPhoto) {
			// Photo — no background, no padding
			box.setBackgroundResource(0);
			box.setPadding(0, 0, 0, 0);
		} else {
			box.setBackgroundResource(R.drawable.bg_card);
			box.setPadding(dp(4), dp(6), dp(4), dp(6));
		}

		// Icon / Thumbnail
		final ImageView iconView = new ImageView(this);

		if (isPhoto) {
			// Full box size — CENTER_CROP
			iconView.setLayoutParams(new LinearLayout.LayoutParams(
										 LinearLayout.LayoutParams.MATCH_PARENT,
										 LinearLayout.LayoutParams.MATCH_PARENT));
			iconView.setScaleType(ImageView.ScaleType.CENTER_CROP);

			// Placeholder
			iconView.setImageResource(
				"avatar".equals(file[2]) ? R.drawable.ic_avatar : R.drawable.ic_image);
			iconView.setColorFilter(
				"avatar".equals(file[2]) ? 0xFFf59e0b : 0xFF38bdf8,
				android.graphics.PorterDuff.Mode.SRC_IN);

			// Background thread thumbnail
			final String filePath = file[0];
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
											iconView.clearColorFilter();
											iconView.setImageBitmap(bmp);
										}
									});
							}
						} catch (Exception e) { e.printStackTrace(); }
					}
				}).start();
		} else {
			LinearLayout.LayoutParams iconLp =
				new LinearLayout.LayoutParams(dp(52), dp(52));
			iconLp.bottomMargin = dp(4);
			iconView.setLayoutParams(iconLp);
			iconView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
			setFileIcon(iconView, file[0]);
		}
		box.addView(iconView);

		// File name — photo হলে hide
		TextView nameTv = new TextView(this);
		nameTv.setText(file[1]);
		nameTv.setTextColor(0xFFe6edf3);
		nameTv.setTextSize(9);
		nameTv.setMaxLines(1);
		nameTv.setGravity(android.view.Gravity.CENTER);
		nameTv.setEllipsize(android.text.TextUtils.TruncateAt.END);
		if (isPhoto) nameTv.setVisibility(View.GONE);
		box.addView(nameTv);
		
		// Click → open
		box.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					if ("audio".equals(file[2])) {
						showAudioPlayer(file[0], file[1]);
					} else if ("video".equals(file[2])) {
						showVideoPlayer(file[0], file[1]);
					} else if ("photo".equals(file[2]) || "avatar".equals(file[2])) {
						showImagePreview(file[0]);
					} else if ("text".equals(file[2]) || "code".equals(file[2]) ||
							   "markdown".equals(file[2])) {
						showTextViewer(file[0], file[1]);
					} else {
						openFile(file[0]);
					}
				}
			});

        // Long press → Download + Remove
        box.setOnLongClickListener(new View.OnLongClickListener() {
				public boolean onLongClick(View v) {
					showFileOptionsDialog(
						file[1], false, true, true, true,
						new OptionsCallback() {
							public void onPreview() {}
							public void onOpenWith() { openFile(file[0]); }
							public void onDownload() { saveToDownloads(file[0], file[1]); }
							public void onRemove() {
								showConfirmDialog(
									"Remove File",
									"\"" + file[1] + "\" will be permanently deleted.",
									"Delete",
									0xFFef4444,
									new ConfirmCallback() {
										public void onConfirm() {
											if (fileManager.isAppFile(file[0]))
												fileManager.deleteFile(file[0]);
											db.deleteFileByPath(file[0]);
											SharedPreferences prefs =
												getSharedPreferences("osint", MODE_PRIVATE);
											if (prefs.getBoolean("notif_delete", false)) {
												sendNotification(
													"File Deleted",
													"\"" + file[1] + "\" has been deleted.");
											}
											loadFiles();
										}
									}
								);
							}
						}
					);
					return true;
				}
			});

        return box;
    }

    // ===== FILTERS =====
    // ════════════════════════════════════
    private void setupFilters() {
        for (int i = 0; i < FILTER_IDS.length; i++) {
            final String type = FILTER_TYPES[i];
            final int    idx  = i;
            View v = findViewById(FILTER_IDS[i]);
            if (v == null) continue;
            v.setOnClickListener(new View.OnClickListener() {
                public void onClick(View vv) {
                    currentFilter = type;
                    highlightFilter(idx);
                    renderFiles();
                }
            });
        }
        highlightFilter(0);
    }

    private void clickCard(int cardId, final String type, final int filterIdx) {
        View v = findViewById(cardId);
        if (v == null) return;
        v.setOnClickListener(new View.OnClickListener() {
            public void onClick(View vv) {
                currentFilter = type;
                highlightFilter(filterIdx);
                renderFiles();
            }
        });
    }

    private void highlightFilter(int activeIdx) {
        for (int i = 0; i < FILTER_IDS.length; i++) {
            View v = findViewById(FILTER_IDS[i]);
            if (v == null) continue;
            if (i == activeIdx) {
                v.setBackgroundResource(R.drawable.bg_btn_primary);
                if (v instanceof TextView)
                    ((TextView) v).setTextColor(0xFF0b0e14);
            } else {
                v.setBackgroundResource(R.drawable.bg_btn_outline);
                if (v instanceof TextView)
                    ((TextView) v).setTextColor(0xFF38bdf8);
            }
        }
    }

    // ===== PROGRESS BAR =====
    // ════════════════════════════════════
    private void updateBar(final int barId, final int count, final int total) {
        final View bar = findViewById(barId);
        if (bar == null) return;
        bar.post(new Runnable() {
            public void run() {
                View parent = (View) bar.getParent();
                if (parent == null) return;
                int pw = parent.getWidth();
                float pct = (total == 0) ? 0f : (float) count / total;
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    (int)(pw * pct), FrameLayout.LayoutParams.MATCH_PARENT);
                bar.setLayoutParams(lp);
            }
        });
    }

    // ===== FILE PICKER =====
    // ════════════════════════════════════
    private void openFilePicker() {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.setType("*/*");
        i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        startActivityForResult(Intent.createChooser(i, "Select Files"), REQ_PICK);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (res != RESULT_OK || data == null || req != REQ_PICK) return;

        List<String> paths = new ArrayList<String>();
        if (data.getClipData() != null) {
            int count = data.getClipData().getItemCount();
            for (int i = 0; i < count; i++) {
                Uri uri = data.getClipData().getItemAt(i).getUri();
                String saved = fileManager.saveManualFile(uri);
                if (!saved.isEmpty()) paths.add(saved);
            }
        } else if (data.getData() != null) {
            String saved = fileManager.saveManualFile(data.getData());
            if (!saved.isEmpty()) paths.add(saved);
        }

        if (!paths.isEmpty()) {
			List<String> existing = db.getFilesForEntry(0);
			List<String> allPaths = new ArrayList<String>(existing);
			allPaths.addAll(paths);
			db.saveFiles(0, allPaths);
			Toast.makeText(this, paths.size() + " file(s) added",
						   Toast.LENGTH_SHORT).show();
			loadFiles();
		} else {
			Toast.makeText(this, "Failed to save files", Toast.LENGTH_SHORT).show();
		}
    }

    // ===== DOWNLOAD =====
    // ════════════════════════════════════
    private void saveToDownloads(String storedPath, String fileName) {
        if (android.os.Build.VERSION.SDK_INT >= 23) {
            if (checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                pendingDownloadPath = storedPath;
                pendingDownloadName = fileName;
                requestPermissions(
                    new String[]{android.Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    REQ_WRITE_PERMISSION);
                return;
            }
        }
        doSaveToDownloads(storedPath, fileName);
    }

    @Override
    public void onRequestPermissionsResult(int req,
            String[] permissions, int[] results) {
        if (req == REQ_WRITE_PERMISSION) {
            if (results.length > 0
                    && results[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                if (pendingDownloadPath != null)
                    doSaveToDownloads(pendingDownloadPath, pendingDownloadName);
            } else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();
            }
            pendingDownloadPath = null;
            pendingDownloadName = null;
        }
    }
   
    // ===== OPEN FILE =====
    // ════════════════════════════════════
    private void openFile(String storedPath) {
        try {
            Uri uri;
            File f = new File(storedPath);
            if (f.exists()) {
                uri = androidx.core.content.FileProvider.getUriForFile(
                    this, getPackageName() + ".provider", f);
            } else {
                uri = Uri.parse(storedPath);
            }
            String name = extractName(storedPath);
            String mime = getMimeType(name);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, mime);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Open with"));
        } catch (Exception e) {
            Toast.makeText(this, "Cannot open file", Toast.LENGTH_SHORT).show();
        }
    }

    private String getMimeType(String name) {
        String ext = name.contains(".") ?
            name.substring(name.lastIndexOf(".") + 1).toLowerCase() : "";
        if (ext.matches("jpg|jpeg|png|gif|webp|bmp")) return "image/*";
        if (ext.matches("mp4|mkv|avi|mov|3gp"))       return "video/*";
        if (ext.matches("mp3|aac|wav|ogg|m4a"))        return "audio/*";
        if (ext.equals("pdf"))                          return "application/pdf";
        return "*/*";
    }

    // ===== HELPERS =====
    // ════════════════════════════════════
    private String extractName(String stored) {
        if (stored == null) return "file";
        if (stored.contains("||")) return stored.substring(stored.indexOf("||") + 2);
        if (stored.contains("/"))  return stored.substring(stored.lastIndexOf('/') + 1);
        return stored;
    }

    private void setText(int id, String val) {
        TextView tv = (TextView) findViewById(id);
        if (tv != null) tv.setText(val);
    }

    @Override
    public void onBackPressed() { finish(); }
	
	@Override
	protected void onDestroy() {
		super.onDestroy();
		stopAudio();
	}
}
