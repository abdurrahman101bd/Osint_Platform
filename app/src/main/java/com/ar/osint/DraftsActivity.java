package com.ar.osint;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;
import android.os.Build;
import android.graphics.Color;
import android.content.SharedPreferences;

public class DraftsActivity extends BaseActivity {

    private TextView     draftCount;
    private LinearLayout draftsContainer;
    private View         emptyState;
    private EditText     searchInput;
    private DatabaseHelper db;

    private String currentTypeFilter = "all";
    private String currentRiskFilter = "all";

    private final int[]    typeFilterIds  = {R.id.filterAll, R.id.filterTarget, R.id.filterNormal};
    private final String[] typeFilterVals = {"all", "Target", "Normal", "Subject"};
    private final int[]    riskFilterIds  = {R.id.riskFilterAll, R.id.riskFilterUnknown, R.id.riskFilterLow, R.id.riskFilterMed, R.id.riskFilterHigh};
    private final String[] riskFilterVals = {"all", "Unknown", "Low", "Medium", "High"};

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
        setContentView(R.layout.activity_drafts);
        getWindow().setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);

        setupSidebarAndNav();
        setActivePage(R.id.navDrafts);

        db              = DatabaseHelper.getInstance(this);
        draftCount      = (TextView)     findViewById(R.id.draftCount);
        draftsContainer = (LinearLayout) findViewById(R.id.draftsContainer);
        emptyState      = findViewById(R.id.emptyState);
        searchInput     = (EditText)     findViewById(R.id.searchInput);

        // Bottom buttons
        View btnNew = findViewById(R.id.btnNewEntry);
        if (btnNew != null)
            btnNew.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { go(MainActivity.class); }
            });
        View btnRecords = findViewById(R.id.btnGoRecords);
        if (btnRecords != null)
            btnRecords.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { go(RecordsActivity.class); }
            });

        // Clear All
        View btnClear = findViewById(R.id.btnClearAll);
        if (btnClear != null)
            btnClear.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { showClearAllDialog(); }
            });

        // Search
        searchInput.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) { loadDrafts(); }
            public void afterTextChanged(Editable s) {}
        });

        setupTypeFilters();
        setupRiskFilters();
		updateRiskFilterStyle(0);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDrafts();
        if (searchInput != null) searchInput.setText("");
    }

    // ===== TYPE FILTERS =====
    // ════════════════════════════════════
    private void setupTypeFilters() {
        for (int i = 0; i < typeFilterIds.length; i++) {
            final String type = typeFilterVals[i];
            final int    idx  = i;
            View v = findViewById(typeFilterIds[i]);
            if (v == null) continue;
            v.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    currentTypeFilter = type;
                    updateTypeFilterStyle(idx);
                    loadDrafts();
                }
            });
        }
    }

    private void updateTypeFilterStyle(int activeIdx) {
        for (int i = 0; i < typeFilterIds.length; i++) {
            View v = findViewById(typeFilterIds[i]);
            if (!(v instanceof TextView)) continue;
            TextView tv = (TextView) v;
            if (i == activeIdx) {
                tv.setBackgroundResource(R.drawable.bg_btn_primary);
                tv.setTextColor(0xFF0b0e14);
            } else {
                switch (i) {
                    case 0: tv.setBackgroundResource(R.drawable.bg_btn_outline);
                            tv.setTextColor(0xFF38bdf8); break;
                    case 1: tv.setBackgroundResource(R.drawable.bg_filter_danger);
                            tv.setTextColor(0xFFef4444); break;
                    case 2: tv.setBackgroundResource(R.drawable.bg_filter_success);
                            tv.setTextColor(0xFF10b981); break;
                }
            }
        }
    }

    // ===== RISK FILTERS =====
    // ════════════════════════════════════
    private void setupRiskFilters() {
        for (int i = 0; i < riskFilterIds.length; i++) {
            final String risk = riskFilterVals[i];
            final int    idx  = i;
            View v = findViewById(riskFilterIds[i]);
            if (v == null) continue;
            v.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    currentRiskFilter = risk;
                    updateRiskFilterStyle(idx);
                    loadDrafts();
                }
            });
        }
    }

    private void updateRiskFilterStyle(int activeIdx) {
		for (int i = 0; i < riskFilterIds.length; i++) {
			View v = findViewById(riskFilterIds[i]);
			if (!(v instanceof TextView)) continue;
			TextView tv = (TextView) v;
			if (i == activeIdx) {
				tv.setBackgroundResource(R.drawable.bg_btn_primary);
				tv.setTextColor(0xFF0b0e14);
			} else {
				switch (i) {
					case 0: // All
						tv.setBackgroundResource(R.drawable.bg_btn_outline);
						tv.setTextColor(0xFF38bdf8); break;
					case 1: // Unknown
						tv.setBackgroundResource(R.drawable.bg_card);
						tv.setTextColor(0xFF8b949e); break;
					case 2: // Low
						tv.setBackgroundResource(R.drawable.bg_filter_success);
						tv.setTextColor(0xFF10b981); break;
					case 3: // Med
						tv.setBackgroundResource(R.drawable.bg_filter_warning);
						tv.setTextColor(0xFFf59e0b); break;
					case 4: // High
						tv.setBackgroundResource(R.drawable.bg_filter_danger);
						tv.setTextColor(0xFFef4444); break;
				}
			}
		}
	}

    // ===== LOAD DRAFTS =====
    // ════════════════════════════════════
    private void loadDrafts() {
        String query = searchInput.getText().toString().trim();

        List<Entry> drafts;
        if (query.isEmpty()) {
            drafts = db.getAllDrafts();
        } else {
            drafts = db.searchDrafts(query);
        }

        // Type filter (client-side)
        if (!"all".equals(currentTypeFilter)) {
            List<Entry> filtered = new ArrayList<Entry>();
            for (Entry e : drafts) {
                if (currentTypeFilter.equals(e.type)) filtered.add(e);
            }
            drafts = filtered;
        }

        // Risk filter (client-side)
        if (!"all".equals(currentRiskFilter)) {
            List<Entry> filtered = new ArrayList<Entry>();
            for (Entry e : drafts) {
                if (currentRiskFilter.equals(e.riskLevel)) filtered.add(e);
            }
            drafts = filtered;
        }

        // Clear old cards
        for (int i = draftsContainer.getChildCount() - 1; i >= 0; i--) {
            if (draftsContainer.getChildAt(i) != emptyState)
                draftsContainer.removeViewAt(i);
        }

        int count = drafts.size();
        draftCount.setText(count + " draft" + (count == 1 ? "" : "s"));

        if (drafts.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            return;
        }
        emptyState.setVisibility(View.GONE);

        for (Entry draft : drafts) {
            draftsContainer.addView(buildDraftCard(draft));
        }
    }

    // ===== BUILD CARD =====
    // ════════════════════════════════════
    private View buildDraftCard(final Entry entry) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_card);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        card.setLayoutParams(lp);

        // Row 1: Name + DRAFT badge
        android.widget.RelativeLayout row = new android.widget.RelativeLayout(this);
        row.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(36)));

        TextView nameView = new TextView(this);
        nameView.setText(entry.getDisplayName());
        nameView.setTextColor(0xFFe6edf3);
        nameView.setTextSize(14);
        nameView.setTypeface(null, android.graphics.Typeface.BOLD);
        android.widget.RelativeLayout.LayoutParams nlp =
            new android.widget.RelativeLayout.LayoutParams(
            android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT,
            android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT);
        nlp.addRule(android.widget.RelativeLayout.ALIGN_PARENT_LEFT);
        nlp.addRule(android.widget.RelativeLayout.CENTER_VERTICAL);
        nameView.setLayoutParams(nlp);

        TextView badge = new TextView(this);
        badge.setText("DRAFT");
        badge.setTextSize(10);
        badge.setTypeface(null, android.graphics.Typeface.BOLD);
        badge.setPadding(dp(8), dp(3), dp(8), dp(3));
        badge.setTextColor(0xFFf59e0b);
        badge.setBackgroundResource(R.drawable.bg_filter_warning);
        android.widget.RelativeLayout.LayoutParams blp =
            new android.widget.RelativeLayout.LayoutParams(
            android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT,
            android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT);
        blp.addRule(android.widget.RelativeLayout.ALIGN_PARENT_RIGHT);
        blp.addRule(android.widget.RelativeLayout.CENTER_VERTICAL);
        badge.setLayoutParams(blp);

        row.addView(nameView);
        row.addView(badge);
        card.addView(row);

        // Row 2: type + risk + date
        LinearLayout subRow = new LinearLayout(this);
        subRow.setOrientation(LinearLayout.HORIZONTAL);
        subRow.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT));

        String typeStr = entry.type != null ? entry.type : "Normal";
        String dateStr = entry.createdAt != null ? entry.createdAt : "";
        TextView sub = new TextView(this);
        sub.setText(typeStr + "  •  " + dateStr);
        sub.setTextColor(0xFF8b949e);
        sub.setTextSize(11);
        sub.setLayoutParams(new LinearLayout.LayoutParams(0,
            LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        subRow.addView(sub);

        // Risk chip
        if ("High".equals(entry.riskLevel) || "Medium".equals(entry.riskLevel)) {
            TextView risk = new TextView(this);
            risk.setText("⚠ " + entry.riskLevel);
            risk.setTextSize(9);
            risk.setTypeface(null, android.graphics.Typeface.BOLD);
            risk.setPadding(dp(6), dp(2), dp(6), dp(2));
            if ("High".equals(entry.riskLevel)) {
                risk.setTextColor(0xFFef4444);
                risk.setBackgroundResource(R.drawable.bg_filter_danger);
            } else {
                risk.setTextColor(0xFFf59e0b);
                risk.setBackgroundResource(R.drawable.bg_filter_warning);
            }
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
            rp.leftMargin = dp(6);
            risk.setLayoutParams(rp);
            subRow.addView(risk);
        }
        card.addView(subRow);

        // Button row: Edit + Delete
        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams brp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT);
        brp.topMargin = dp(10);
        btnRow.setLayoutParams(brp);

        android.widget.Button btnEdit = new android.widget.Button(this);
        btnEdit.setText("✎  Edit Draft");
        btnEdit.setTextColor(0xFF38bdf8);
        btnEdit.setTextSize(12);
        btnEdit.setBackgroundResource(R.drawable.bg_btn_outline);
        LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(0, dp(38), 1f);
        ep.rightMargin = dp(8);
        btnEdit.setLayoutParams(ep);
        btnEdit.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Intent i = new Intent(DraftsActivity.this, EditEntryActivity.class);
                i.putExtra(EditEntryActivity.EXTRA_ENTRY_ID, entry.id);
                startActivity(i);
            }
        });

        android.widget.Button btnDel = new android.widget.Button(this);
        btnDel.setText("✕  Delete");
        btnDel.setTextColor(0xFFef4444);
        btnDel.setTextSize(12);
        btnDel.setBackgroundResource(R.drawable.bg_filter_danger);
        btnDel.setLayoutParams(new LinearLayout.LayoutParams(0, dp(38), 1f));
        btnDel.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { showDeleteDialog(entry); }
        });

        btnRow.addView(btnEdit);
        btnRow.addView(btnDel);
        card.addView(btnRow);

        return card;
    }

    // ===== DIALOGS =====
    // ════════════════════════════════════
    private void showDeleteDialog(final Entry entry) {
		showConfirmDialog(
			"Delete Draft",
			"\"" + entry.getDisplayName() + "\" will be permanently deleted.",
			"Delete",
			0xFFef4444,
			new ConfirmCallback() {
				public void onConfirm() {
					final FileManager fm = new FileManager(DraftsActivity.this);
					if (entry.avatarPath != null && !entry.avatarPath.isEmpty())
						fm.deleteAvatar(entry.avatarPath);
					fm.deleteEntryFiles(entry.id);
					db.deleteEntry(entry.id);

					// Notification
					SharedPreferences prefs =
						getSharedPreferences("osint", MODE_PRIVATE);
					if (prefs.getBoolean("notif_delete", false)) {
						sendNotification(
							"Draft Deleted",
							"\"" + entry.getDisplayName() + "\" has been deleted.");
					}

					Toast.makeText(DraftsActivity.this,
								   "Draft deleted", Toast.LENGTH_SHORT).show();
					loadDrafts();
				}
			}
		);
	}

	private void showClearAllDialog() {
		final int count = db.countDrafts();
		if (count == 0) {
			Toast.makeText(this, "No drafts to clear", Toast.LENGTH_SHORT).show();
			return;
		}
		showConfirmDialog(
			"Clear All Drafts",
			count + " draft(s) will be permanently deleted.",
			"Clear All",
			0xFFef4444,
			new ConfirmCallback() {
				public void onConfirm() {
					final FileManager fm = new FileManager(DraftsActivity.this);
					List<Entry> drafts = db.getAllDrafts();
					for (Entry e : drafts) {
						if (e.avatarPath != null && !e.avatarPath.isEmpty())
							fm.deleteAvatar(e.avatarPath);
						fm.deleteEntryFiles(e.id);
						db.deleteEntry(e.id);
					}
					Toast.makeText(DraftsActivity.this,
								   "All drafts cleared", Toast.LENGTH_SHORT).show();
					loadDrafts();
				}
			}
		);
	}
}
