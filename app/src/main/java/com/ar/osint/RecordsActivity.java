package com.ar.osint;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import android.os.Build;
import android.graphics.Color;

public class RecordsActivity extends BaseActivity {

    private EditText     searchInput;
    private TextView     recordCount;
    private LinearLayout recordsContainer;
    private View         emptyState;
    private Spinner      sortSpinner;

    private String currentTypeFilter = "all";
    private String currentRiskFilter = "all";
    private String currentSort       = "newest";

    private DatabaseHelper db;

    // Filter tab ID arrays
    private final int[] typeFilterIds = {
        R.id.filterAll, R.id.filterTarget, R.id.filterNormal
    };
    private final String[] typeFilterVals = {"all", "Target", "Normal"};

    private final int[]    riskFilterIds  = {
		R.id.riskFilterAll, R.id.riskFilterUnknown, R.id.riskFilterLow, R.id.riskFilterMed, R.id.riskFilterHigh
    };
	private final String[] riskFilterVals = { "all", "Unknown", "Low", "Medium", "High"};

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
        setContentView(R.layout.activity_records);
        getWindow().setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);

        setupSidebarAndNav();
        setActivePage(R.id.navRecords);

        db               = DatabaseHelper.getInstance(this);
        searchInput      = (EditText)     findViewById(R.id.searchInput);
        recordCount      = (TextView)     findViewById(R.id.recordCount);
        recordsContainer = (LinearLayout) findViewById(R.id.recordsContainer);
        emptyState       = findViewById(R.id.emptyState);
        sortSpinner      = (Spinner)      findViewById(R.id.sortSpinner);

        // Bottom buttons
        View btnNew = findViewById(R.id.btnNewEntry);
        if (btnNew != null)
            btnNew.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { go(MainActivity.class); }
            });
        View btnDrafts = findViewById(R.id.btnGoDrafts);
        if (btnDrafts != null)
            btnDrafts.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) { go(DraftsActivity.class); }
            });

        setupSortSpinner();
        setupTypeFilters();
        setupRiskFilters();

        searchInput.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                loadRecords();
            }
            public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecords();
    }

    // ===== SORT SPINNER =====
    // ════════════════════════════════════
    private void setupSortSpinner() {
        String[] sortOptions = {"Newest First", "Oldest First", "Name A–Z", "Risk Level"};
        final String[] sortVals = {"newest", "oldest", "name", "risk"};
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
			this, R.layout.spinner_item, sortOptions);
		adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
		sortSpinner.setAdapter(adapter);
        sortSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                currentSort = sortVals[pos];
                loadRecords();
            }
            public void onNothingSelected(AdapterView<?> p) {}
        });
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
                    loadRecords();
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
                    case 0:
                        tv.setBackgroundResource(R.drawable.bg_btn_outline);
                        tv.setTextColor(0xFF38bdf8); break;
                    case 1:
                        tv.setBackgroundResource(R.drawable.bg_filter_danger);
                        tv.setTextColor(0xFFef4444); break;
                    case 2:
                        tv.setBackgroundResource(R.drawable.bg_filter_success);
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
                    loadRecords();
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
					case 0:
						tv.setBackgroundResource(R.drawable.bg_btn_outline);
						tv.setTextColor(0xFF38bdf8); break;
					case 1: // Unknown
						tv.setBackgroundResource(R.drawable.bg_card);
						tv.setTextColor(0xFF8b949e); break;
					case 2: // Low
						tv.setBackgroundResource(R.drawable.bg_filter_success);
						tv.setTextColor(0xFF10b981); break;
					case 3: // Medium
						tv.setBackgroundResource(R.drawable.bg_filter_warning);
						tv.setTextColor(0xFFf59e0b); break;
					case 4: // High
						tv.setBackgroundResource(R.drawable.bg_filter_danger);
						tv.setTextColor(0xFFef4444); break;
				}
			}
		}
	}

    // ===== LOAD RECORDS =====
    // ════════════════════════════════════
    private void loadRecords() {
        String query = searchInput.getText().toString().trim();

        // Fetch from DB
        List<Entry> entries;
        if (query.isEmpty() && "all".equals(currentTypeFilter)) {
            entries = db.getAllEntries();
        } else {
            entries = db.searchEntries(query, currentTypeFilter);
        }

        // Risk filter (client-side)
        if (!"all".equals(currentRiskFilter)) {
            List<Entry> filtered = new ArrayList<Entry>();
            for (Entry e : entries) {
                if (currentRiskFilter.equals(e.riskLevel)) filtered.add(e);
            }
            entries = filtered;
        }

        // Sort
        sortEntries(entries, currentSort);

        // Clear old cards
        for (int i = recordsContainer.getChildCount() - 1; i >= 0; i--) {
            if (recordsContainer.getChildAt(i) != emptyState)
                recordsContainer.removeViewAt(i);
        }

        int n = entries.size();
        recordCount.setText(n + (n == 1 ? " entry" : " entries"));

        if (entries.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
            return;
        }
        emptyState.setVisibility(View.GONE);

        for (Entry entry : entries) {
            recordsContainer.addView(buildEntryCard(entry));
        }
    }

    private void sortEntries(List<Entry> list, String sort) {
        if ("oldest".equals(sort)) {
            Collections.reverse(list);
        } else if ("name".equals(sort)) {
            Collections.sort(list, new Comparator<Entry>() {
                public int compare(Entry a, Entry b) {
                    return a.getDisplayName().compareToIgnoreCase(b.getDisplayName());
                }
            });
        } else if ("risk".equals(sort)) {
            Collections.sort(list, new Comparator<Entry>() {
                public int compare(Entry a, Entry b) {
                    return riskOrder(b.riskLevel) - riskOrder(a.riskLevel);
                }
            });
        }
    }

    private int riskOrder(String r) {
        if ("High".equals(r))   return 3;
        if ("Medium".equals(r)) return 2;
        if ("Low".equals(r))    return 1;
        return 0;
    }

    // ===== BUILD CARD =====
    // ════════════════════════════════════
    private View buildEntryCard(final Entry entry) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_card);
        card.setPadding(dp(14), dp(5), dp(14), dp(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        card.setLayoutParams(lp);

        // Row 1: Name + favourite star + type badge
        android.widget.RelativeLayout row = new android.widget.RelativeLayout(this);
        row.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(44)));

        // Name
        TextView nameView = new TextView(this);
        String displayName = (entry.isFavourite ? "★ " : "") + entry.getDisplayName();
        nameView.setText(displayName);
        nameView.setTextColor(entry.isFavourite ? 0xFFf59e0b : 0xFFe6edf3);
        nameView.setTextSize(14);
        nameView.setTypeface(null, android.graphics.Typeface.BOLD);
        android.widget.RelativeLayout.LayoutParams nlp =
            new android.widget.RelativeLayout.LayoutParams(
            android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT,
            android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT);
        nlp.addRule(android.widget.RelativeLayout.ALIGN_PARENT_LEFT);
        nlp.addRule(android.widget.RelativeLayout.CENTER_VERTICAL);
        nameView.setLayoutParams(nlp);

        // Type badge
        TextView badge = new TextView(this);
        badge.setText(entry.type != null ? entry.type.toUpperCase() : "NORMAL");
        badge.setTextSize(10);
        badge.setTypeface(null, android.graphics.Typeface.BOLD);
        badge.setPadding(dp(8), dp(3), dp(8), dp(3));
        android.widget.RelativeLayout.LayoutParams blp =
            new android.widget.RelativeLayout.LayoutParams(
            android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT,
            android.widget.RelativeLayout.LayoutParams.WRAP_CONTENT);
        blp.addRule(android.widget.RelativeLayout.ALIGN_PARENT_RIGHT);
        blp.addRule(android.widget.RelativeLayout.CENTER_VERTICAL);
        badge.setLayoutParams(blp);
        if ("Target".equals(entry.type)) {
            badge.setTextColor(0xFFef4444);
            badge.setBackgroundResource(R.drawable.bg_filter_danger);
        } else {
            badge.setTextColor(0xFF10b981);
            badge.setBackgroundResource(R.drawable.bg_filter_success);
        }
        row.addView(nameView);
        row.addView(badge);
        card.addView(row);

        // Row 2: username
        if (entry.username != null && !entry.username.isEmpty()) {
            TextView uname = new TextView(this);
            uname.setText("@" + entry.username);
            uname.setTextColor(0xFF38bdf8);
            uname.setTextSize(11);
            card.addView(uname);
        }

        // Row 3: phone + risk + date
        LinearLayout subRow = new LinearLayout(this);
        subRow.setOrientation(LinearLayout.HORIZONTAL);
		subRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
        subRow.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT));

        String phone = entry.getFirstPhone();
        String meta  = (phone.equals("—") ? "" : phone + "  •  ") +
                       (entry.createdAt != null ? entry.createdAt : "");
        TextView sub = new TextView(this);
        sub.setText(meta);
        sub.setTextColor(0xFF8b949e);
        sub.setTextSize(11);
        sub.setLayoutParams(new LinearLayout.LayoutParams(0,
            LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        subRow.addView(sub);

        if (entry.riskLevel != null && !entry.riskLevel.isEmpty()) {
			TextView risk = new TextView(this);
			risk.setTextSize(8);
			risk.setTypeface(null, android.graphics.Typeface.BOLD);
			risk.setPadding(dp(6), dp(2), dp(5), dp(2));
			if ("High".equals(entry.riskLevel)) {
				risk.setText("⚠ High");
				risk.setTextColor(0xFFef4444);
				risk.setBackgroundResource(R.drawable.bg_filter_danger);
			} else if ("Medium".equals(entry.riskLevel)) {
				risk.setText("⚠ Medium");
				risk.setTextColor(0xFFf59e0b);
				risk.setBackgroundResource(R.drawable.bg_filter_warning);
			} else if ("Low".equals(entry.riskLevel)) {
				risk.setText("Low");
				risk.setTextColor(0xFF10b981);
				risk.setBackgroundResource(R.drawable.bg_filter_success);
			} else if ("Unknown".equals(entry.riskLevel)) {
				risk.setText("Unknown");
				risk.setTextColor(0xFF8b949e);
				risk.setBackgroundResource(R.drawable.bg_card);
			} else {
				risk = null;
			}
			if (risk != null) {
				LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
					LinearLayout.LayoutParams.WRAP_CONTENT,
					LinearLayout.LayoutParams.WRAP_CONTENT);
				rp.leftMargin = dp(6);
				risk.setLayoutParams(rp);
				subRow.addView(risk);
			}
		}
        card.addView(subRow);

        card.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                Intent intent = new Intent(RecordsActivity.this, EntryDetailActivity.class);
                intent.putExtra(EntryDetailActivity.EXTRA_ENTRY_ID, entry.id);
                startActivity(intent);
            }
        });

        return card;
    }
}
