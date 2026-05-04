package com.ar.osint;

import android.content.Intent;
import android.os.Bundle;
import android.os.Build;
import android.graphics.Color;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;


public class DashboardActivity extends BaseActivity {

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
        setContentView(R.layout.activity_dashboard);

        setupSidebarAndNav();
        setActivePage(R.id.navDashboard);
        db = DatabaseHelper.getInstance(this);

        click(R.id.btnNewEntry,    new View.OnClickListener() { public void onClick(View v) { go(MainActivity.class); } });
        click(R.id.btnViewRecords, new View.OnClickListener() { public void onClick(View v) { go(RecordsActivity.class); } });
        click(R.id.btnViewAll,     new View.OnClickListener() { public void onClick(View v) { go(RecordsActivity.class); } });

        setDate();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStats();
        loadRecentEntries();
        loadTimeline();
    }

    // DATE
    private void setDate() {
        TextView tv = (TextView) findViewById(R.id.dashDate);
        if (tv == null) return;
        String date = new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(new Date());
        tv.setText(date);
    }

    // ===== STATS =====
    // ════════════════════════════════════
    private void loadStats() {
        int total   = db.countAll();
        int targets = db.countByType("Target");
        int drafts  = db.countDrafts();
        int high    = db.countByRisk("High");
        int med     = db.countByRisk("Medium");
        int low     = db.countByRisk("Low");
        int favs    = db.countFavourites();
        int[] media = db.countMedia();

        set(R.id.statTargets,    String.valueOf(targets));
        set(R.id.statFavourites, String.valueOf(favs));
        set(R.id.statTotal,      String.valueOf(total));
        set(R.id.statDrafts,     String.valueOf(drafts));
        set(R.id.statMedia,      String.valueOf(media[0] + media[1] + media[2] + media[3]));
        set(R.id.subtitleText,   total + " entr" + (total == 1 ? "y" : "ies") + " recorded");

        set(R.id.statLowRisk,  String.valueOf(low));
        set(R.id.statMedRisk,  String.valueOf(med));
        set(R.id.statHighRisk, String.valueOf(high));

        // Risk bars
        int riskTotal = low + med + high;
        updateRiskBar(R.id.riskLowBar,  low,  riskTotal);
        updateRiskBar(R.id.riskMedBar,  med,  riskTotal);
        updateRiskBar(R.id.riskHighBar, high, riskTotal);

        // Media intelligence
		set(R.id.statMedia, String.valueOf(
				media[0] + media[1] + media[2] + media[3] +
				media[4] + media[5] + media[6] + media[7] + media[8] + media[9]));

		set(R.id.mediaPhotos,      media[0] + " Photos");
		set(R.id.mediaVideos,      media[1] + " Videos");
		set(R.id.mediaAudios,      media[2] + " Audios");
		set(R.id.mediaPdfs,        media[3] + " PDFs");
		set(R.id.mediaDocs,        media[4] + " Docs");
		set(R.id.mediaSheets,      media[5] + " Sheets");
		set(R.id.mediaTexts,       media[6] + " Texts");
		set(R.id.mediaCodes,       media[7] + " Codes");
		set(R.id.mediaArchives,    media[8] + " Archives");
		set(R.id.mediaApks,        media[9] + " APKs");
    }

    // ── final fix: bar and pct finalized ──
    private void updateRiskBar(int barId, int count, final int total) {
		final View bar = findViewById(barId);
		if (bar == null || total == 0) {
			if (bar != null) bar.setLayoutParams(
					new android.widget.FrameLayout.LayoutParams(0, android.widget.FrameLayout.LayoutParams.MATCH_PARENT));
			return;
		}
		final float pct = (float) count / total;
		bar.post(new Runnable() {
				public void run() {
					View parent = (View) bar.getParent();
					if (parent == null) return;
					int parentWidth = parent.getWidth();
					android.widget.FrameLayout.LayoutParams lp =
						new android.widget.FrameLayout.LayoutParams(
						(int)(parentWidth * pct), android.widget.FrameLayout.LayoutParams.MATCH_PARENT);
					bar.setLayoutParams(lp);
				}
			});
	}

    // ===== RECENT ENTRIES =====
    // ════════════════════════════════════
    private void loadRecentEntries() {
        LinearLayout recentList = (LinearLayout) findViewById(R.id.recentList);
        final View emptyState   = findViewById(R.id.emptyState);
        if (recentList == null) return;

        recentList.removeAllViews();
		if (emptyState != null) recentList.addView(emptyState);

        List<Entry> entries = db.getAllEntries();
        if (entries.isEmpty()) {
            if (emptyState != null) emptyState.setVisibility(View.VISIBLE);
            return;
        }
        if (emptyState != null) emptyState.setVisibility(View.GONE);

        int limit = Math.min(entries.size(), 5);
        for (int i = 0; i < limit; i++) {
            recentList.addView(buildEntryCard(entries.get(i)));
        }
    }

    private View buildEntryCard(final Entry entry) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_card);
        card.setPadding(dp(14), dp(10), dp(14), dp(20));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        card.setLayoutParams(lp);

        // Name + badge row
        RelativeLayout row = new RelativeLayout(this);
        row.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(36)));

        TextView nameView = new TextView(this);
        nameView.setText(entry.getDisplayName());
        nameView.setTextColor(0xFFe6edf3);
        nameView.setTextSize(14);
        nameView.setTypeface(null, android.graphics.Typeface.BOLD);
        RelativeLayout.LayoutParams nlp = new RelativeLayout.LayoutParams(
            RelativeLayout.LayoutParams.WRAP_CONTENT,
            RelativeLayout.LayoutParams.WRAP_CONTENT);
        nlp.addRule(RelativeLayout.ALIGN_PARENT_LEFT);
        nlp.addRule(RelativeLayout.CENTER_VERTICAL);
        nameView.setLayoutParams(nlp);
        row.addView(nameView);
        row.addView(buildBadge(entry.type));
        card.addView(row);

        // Sub row
        LinearLayout subRow = new LinearLayout(this);
        subRow.setOrientation(LinearLayout.HORIZONTAL);
		subRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
		LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
			LinearLayout.LayoutParams.MATCH_PARENT,
			LinearLayout.LayoutParams.WRAP_CONTENT);
		subLp.topMargin = dp(4);
		subRow.setLayoutParams(subLp);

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
			risk.setTextSize(9);
			risk.setTypeface(null, android.graphics.Typeface.BOLD);
			risk.setPadding(dp(6), dp(2), dp(6), dp(2));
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
                Intent intent = new Intent(DashboardActivity.this, EntryDetailActivity.class);
                intent.putExtra(EntryDetailActivity.EXTRA_ENTRY_ID, entry.id);
                startActivity(intent);
            }
        });
        return card;
    }

    private TextView buildBadge(String type) {
        TextView badge = new TextView(this);
        badge.setText(type != null ? type.toUpperCase() : "NORMAL");
        badge.setTextSize(10);
        badge.setTypeface(null, android.graphics.Typeface.BOLD);
        badge.setPadding(dp(8), dp(3), dp(8), dp(3));
        RelativeLayout.LayoutParams blp = new RelativeLayout.LayoutParams(
            RelativeLayout.LayoutParams.WRAP_CONTENT,
            RelativeLayout.LayoutParams.WRAP_CONTENT);
        blp.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        blp.addRule(RelativeLayout.CENTER_VERTICAL);
        badge.setLayoutParams(blp);
        if ("Target".equals(type)) {
            badge.setTextColor(0xFFef4444);
            badge.setBackgroundResource(R.drawable.bg_filter_danger);
        } else {
            badge.setTextColor(0xFF10b981);
            badge.setBackgroundResource(R.drawable.bg_filter_success);
        }
        return badge;
    }

    // ===== TIMELINE =====
    // ════════════════════════════════════
    private void loadTimeline() {
        LinearLayout timeline = (LinearLayout) findViewById(R.id.activityTimeline);
        final View emptyItem  = findViewById(R.id.timelineEmpty);
        if (timeline == null) return;

        List<Entry> entries = db.getAllEntries();
        if (entries.isEmpty()) {
            if (emptyItem != null) emptyItem.setVisibility(View.VISIBLE);
            return;
        }
        if (emptyItem != null) emptyItem.setVisibility(View.GONE);

		timeline.removeAllViews();
        if (emptyItem != null) timeline.addView(emptyItem);

        int limit = Math.min(entries.size(), 5);
        for (int i = 0; i < limit; i++) {
            Entry e = entries.get(i);
            timeline.addView(buildTimelineItem(e.getDisplayName(), e.createdAt, e.type));
        }
    }

    private View buildTimelineItem(String name, String date, String type) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(10);
        row.setLayoutParams(lp);

        View dot = new View(this);
        dot.setBackgroundResource(R.drawable.bg_timeline_dot);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(8), dp(8));
        dlp.rightMargin = dp(10);
        dot.setLayoutParams(dlp);
        row.addView(dot);

        LinearLayout text = new LinearLayout(this);
        text.setOrientation(LinearLayout.VERTICAL);
        text.setLayoutParams(new LinearLayout.LayoutParams(0,
            LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView nameView = new TextView(this);
        nameView.setText("Entry added: " + name);
        nameView.setTextColor(0xFFe6edf3);
        nameView.setTextSize(12);
        nameView.setTypeface(null, android.graphics.Typeface.BOLD);
        text.addView(nameView);

        TextView dateMeta = new TextView(this);
        dateMeta.setText((type != null ? type : "Normal") + " • " + (date != null ? date : ""));
        dateMeta.setTextColor(0xFF8b949e);
        dateMeta.setTextSize(10);
        text.addView(dateMeta);

        row.addView(text);
        return row;
    }

    // HELPERS
    private void set(int id, String val) {
        TextView tv = (TextView) findViewById(id);
        if (tv != null) tv.setText(val);
    }

    private void click(int id, View.OnClickListener l) {
        View v = findViewById(id);
        if (v != null) v.setOnClickListener(l);
    }
}
