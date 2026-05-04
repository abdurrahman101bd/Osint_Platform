package com.ar.osint;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;


public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME    = "osint.db";
    private static final int    DB_VERSION = 1;

    public static final String TABLE_ENTRIES = "entries";
    public static final String TABLE_PHONES  = "phones";
    public static final String TABLE_EMAILS  = "emails";
    public static final String TABLE_SOCIALS = "socials";
    public static final String TABLE_FILES = "files";

    // ── Common ──
    public static final String COL_ID       = "id";
    public static final String COL_ENTRY_ID = "entry_id";

    // ── Section 1: Identity ──
    public static final String COL_TYPE        = "type";
    public static final String COL_GENDER      = "gender";
	public static final String COL_RISK_LEVEL  = "risk_level";
    public static final String COL_FULL_NAME   = "full_name";
    public static final String COL_USERNAME    = "username";
    public static final String COL_ALIASES     = "aliases";
    public static final String COL_PROFILE_ID  = "profile_id";
    public static final String COL_AVATAR_PATH = "avatar_path";

    // ── Section 2: Personal ──
    public static final String COL_NID            = "nid";
    public static final String COL_DOB            = "dob";
    public static final String COL_AGE            = "age";
    public static final String COL_BLOOD_GROUP    = "blood_group";
    public static final String COL_NATIONALITY    = "nationality";
    public static final String COL_LANGUAGES      = "languages";
    public static final String COL_HEIGHT         = "height";
    public static final String COL_WEIGHT         = "weight";
    public static final String COL_HAIR_COLOR     = "hair_color";
    public static final String COL_EYE_COLOR      = "eye_color";
    public static final String COL_SKIN_TONE      = "skin_tone";
    public static final String COL_MARKS          = "marks";
    public static final String COL_MARITAL_STATUS = "marital_status";
    public static final String COL_SPOUSE         = "spouse";

    // ── Section 4: Address ──
    public static final String COL_COUNTRY            = "country";
    public static final String COL_CITY               = "city";
    public static final String COL_CURRENT_ADDRESS    = "current_address";
    public static final String COL_PERMANENT_ADDRESS  = "permanent_address";
    public static final String COL_STREET             = "street";
    public static final String COL_ZIP_CODE           = "zip_code";
    public static final String COL_COORDINATES        = "coordinates";
    public static final String COL_FREQUENT_LOCATIONS = "frequent_locations";

    // ── Section 5: Family ──
    public static final String COL_FAMILY_DATA = "family_data";

    // ── Section 6: Education ──
    public static final String COL_EDUCATION_LEVEL   = "education_level";
    public static final String COL_INSTITUTION       = "institution";
    public static final String COL_INSTITUTION_TYPE  = "institution_type";
    public static final String COL_PASSING_YEAR      = "passing_year";
    public static final String COL_DEGREE            = "degree";
    public static final String COL_RESULT            = "result";
    public static final String COL_CERTIFICATIONS    = "certifications";

    // ── Section 7: Employment ──
    public static final String COL_EMPLOYMENT_STATUS  = "employment_status";
    public static final String COL_COMPANY            = "company";
    public static final String COL_JOB_TITLE          = "job_title";
    public static final String COL_EMPLOYMENT_START   = "employment_start";
    public static final String COL_INCOME             = "income";
    public static final String COL_EMPLOYMENT_HISTORY = "employment_history";
    public static final String COL_BUSINESS_OWNERSHIP = "business_ownership";
    public static final String COL_REGISTERED_COMPANY = "registered_company";
    public static final String COL_OFFICE_ADDRESS     = "office_address";

    // ── Section 8: Financial ──
    public static final String COL_BANK_DETAILS     = "bank_details";
    public static final String COL_MFS_ACCOUNTS     = "mfs_accounts";
    public static final String COL_INCOME_SOURCE    = "income_source";
    public static final String COL_LOAN_INFO        = "loan_info";
    public static final String COL_TIN              = "tin";
    public static final String COL_TAX_RECORDS      = "tax_records";
    public static final String COL_CREDIT_INFO      = "credit_info";
    public static final String COL_FINANCIAL_RISK   = "financial_risk";
    public static final String COL_FINANCIAL_NOTES  = "financial_notes";

    // ── Section 9: Legal ──
    public static final String COL_LEGAL_STATUS      = "legal_status";
    public static final String COL_CRIMINAL_RECORD   = "criminal_record";
    public static final String COL_COURT_CASES       = "court_cases";
    public static final String COL_LEGAL_DOCS        = "legal_docs";
    public static final String COL_IMMIGRATION       = "immigration";
    public static final String COL_MILITARY_SERVICE  = "military_service";
    public static final String COL_VOTER_INFO        = "voter_info";
    public static final String COL_LEGAL_NOTES       = "legal_notes";

    // ── Section 10: Digital ──
    public static final String COL_PRIMARY_SOCIAL      = "primary_social";
    public static final String COL_ALL_SOCIAL_PROFILES = "all_social_profiles";
    public static final String COL_PLATFORM_USERNAMES  = "platform_usernames";
    public static final String COL_FORUM_HANDLES       = "forum_handles";

    // ── Section 11: Assets ──
    public static final String COL_VEHICLES       = "vehicles";
    public static final String COL_REAL_ESTATE    = "real_estate";
    public static final String COL_BUSINESS_ASSETS = "business_assets";
    public static final String COL_TRADEMARKS     = "trademarks";
    public static final String COL_PATENTS        = "patents";
    public static final String COL_INSURANCE      = "insurance";
    public static final String COL_SUBSCRIPTIONS  = "subscriptions";

    // ── Section 12: Technical ──
    public static final String COL_PRIMARY_DEVICE    = "primary_device";
    public static final String COL_IP_ADDRESSES      = "ip_addresses";
    public static final String COL_DEVICE_IDS        = "device_ids";
    public static final String COL_BROWSER_INFO      = "browser_info";
    public static final String COL_WIFI_NETWORKS     = "wifi_networks";
    public static final String COL_BLUETOOTH_DEVICES = "bluetooth_devices";
    public static final String COL_LOCATION_HISTORY  = "location_history";
    public static final String COL_CALL_LOGS         = "call_logs";

    // ── Section 13: Intelligence ──
    public static final String COL_TIMELINE              = "timeline";  
    public static final String COL_BEHAVIORAL_OBS        = "behavioral_obs";
    public static final String COL_COMMUNICATION_PATTERNS = "communication_patterns";
    public static final String COL_ASSOCIATES            = "associates";
    public static final String COL_ORGANIZATIONS         = "organizations";
    public static final String COL_INTEL_NOTES           = "intel_notes";

    // ── Meta ──
    public static final String COL_IS_DRAFT   = "is_draft";
    public static final String COL_IS_FAVOURITE = "is_favourite";
    public static final String COL_CREATED_AT = "created_at";

    // ── Socials table ──
    public static final String COL_SOCIAL_PLATFORM = "platform";
    public static final String COL_SOCIAL_URL      = "url";
    public static final String COL_FILE_PATH     = "file_path";
    public static final String COL_FILE_NAME     = "file_name";
    public static final String COL_FILE_TYPE     = "file_type"; // photo/video/audio/doc
    public static final String COL_FILE_ADDED_AT = "added_at";


    // ── Phones/Emails ──
    public static final String COL_PHONE = "phone";
    public static final String COL_EMAIL = "email";

    // Singleton
    private static DatabaseHelper instance;
    public static DatabaseHelper getInstance(Context ctx) {
        if (instance == null)
            instance = new DatabaseHelper(ctx.getApplicationContext());
        return instance;
    }

    private DatabaseHelper(Context ctx) {
        super(ctx, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
            "CREATE TABLE " + TABLE_ENTRIES + " (" +
            COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            // Section 1
            COL_TYPE + " TEXT DEFAULT 'Normal', " +
            COL_GENDER + " TEXT DEFAULT '', " +
			COL_RISK_LEVEL + " TEXT DEFAULT 'Low', " +
            COL_FULL_NAME + " TEXT NOT NULL, " +
            COL_USERNAME + " TEXT DEFAULT '', " +
            COL_ALIASES + " TEXT DEFAULT '', " +
            COL_PROFILE_ID + " TEXT DEFAULT '', " +
            COL_AVATAR_PATH + " TEXT DEFAULT '', " +
            // Section 2
            COL_NID + " TEXT DEFAULT '', " +
            COL_DOB + " TEXT DEFAULT '', " +
            COL_AGE + " TEXT DEFAULT '', " +
            COL_BLOOD_GROUP + " TEXT DEFAULT '', " +
            COL_NATIONALITY + " TEXT DEFAULT '', " +
            COL_LANGUAGES + " TEXT DEFAULT '', " +
            COL_HEIGHT + " TEXT DEFAULT '', " +
            COL_WEIGHT + " TEXT DEFAULT '', " +
            COL_HAIR_COLOR + " TEXT DEFAULT '', " +
            COL_EYE_COLOR + " TEXT DEFAULT '', " +
            COL_SKIN_TONE + " TEXT DEFAULT '', " +
            COL_MARKS + " TEXT DEFAULT '', " +
            COL_MARITAL_STATUS + " TEXT DEFAULT '', " +
            COL_SPOUSE + " TEXT DEFAULT '', " +
            // Section 4
            COL_COUNTRY + " TEXT DEFAULT '', " +
            COL_CITY + " TEXT DEFAULT '', " +
            COL_CURRENT_ADDRESS + " TEXT DEFAULT '', " +
            COL_PERMANENT_ADDRESS + " TEXT DEFAULT '', " +
            COL_STREET + " TEXT DEFAULT '', " +
            COL_ZIP_CODE + " TEXT DEFAULT '', " +
            COL_COORDINATES + " TEXT DEFAULT '', " +
            COL_FREQUENT_LOCATIONS + " TEXT DEFAULT '', " +
            // Section 5
            COL_FAMILY_DATA + " TEXT DEFAULT '', " +
            // Section 6
            COL_EDUCATION_LEVEL + " TEXT DEFAULT '', " +
            COL_INSTITUTION + " TEXT DEFAULT '', " +
            COL_INSTITUTION_TYPE + " TEXT DEFAULT '', " +
            COL_PASSING_YEAR + " TEXT DEFAULT '', " +
            COL_DEGREE + " TEXT DEFAULT '', " +
            COL_RESULT + " TEXT DEFAULT '', " +
            COL_CERTIFICATIONS + " TEXT DEFAULT '', " +
            // Section 7
            COL_EMPLOYMENT_STATUS + " TEXT DEFAULT '', " +
            COL_COMPANY + " TEXT DEFAULT '', " +
            COL_JOB_TITLE + " TEXT DEFAULT '', " +
            COL_EMPLOYMENT_START + " TEXT DEFAULT '', " +
            COL_INCOME + " TEXT DEFAULT '', " +
            COL_EMPLOYMENT_HISTORY + " TEXT DEFAULT '', " +
            COL_BUSINESS_OWNERSHIP + " TEXT DEFAULT '', " +
            COL_REGISTERED_COMPANY + " TEXT DEFAULT '', " +
            COL_OFFICE_ADDRESS + " TEXT DEFAULT '', " +
            // Section 8
            COL_BANK_DETAILS + " TEXT DEFAULT '', " +
            COL_MFS_ACCOUNTS + " TEXT DEFAULT '', " +
            COL_INCOME_SOURCE + " TEXT DEFAULT '', " +
            COL_LOAN_INFO + " TEXT DEFAULT '', " +
            COL_TIN + " TEXT DEFAULT '', " +
            COL_TAX_RECORDS + " TEXT DEFAULT '', " +
            COL_CREDIT_INFO + " TEXT DEFAULT '', " +
            COL_FINANCIAL_RISK + " TEXT DEFAULT '', " +
            COL_FINANCIAL_NOTES + " TEXT DEFAULT '', " +
            // Section 9
            COL_LEGAL_STATUS + " TEXT DEFAULT '', " +
            COL_CRIMINAL_RECORD + " TEXT DEFAULT '', " +
            COL_COURT_CASES + " TEXT DEFAULT '', " +
            COL_LEGAL_DOCS + " TEXT DEFAULT '', " +
            COL_IMMIGRATION + " TEXT DEFAULT '', " +
            COL_MILITARY_SERVICE + " TEXT DEFAULT '', " +
            COL_VOTER_INFO + " TEXT DEFAULT '', " +
            COL_LEGAL_NOTES + " TEXT DEFAULT '', " +
            // Section 10
            COL_PRIMARY_SOCIAL + " TEXT DEFAULT '', " +
            COL_ALL_SOCIAL_PROFILES + " TEXT DEFAULT '', " +
            COL_PLATFORM_USERNAMES + " TEXT DEFAULT '', " +
            COL_FORUM_HANDLES + " TEXT DEFAULT '', " +
            // Section 11
            COL_VEHICLES + " TEXT DEFAULT '', " +
            COL_REAL_ESTATE + " TEXT DEFAULT '', " +
            COL_BUSINESS_ASSETS + " TEXT DEFAULT '', " +
            COL_TRADEMARKS + " TEXT DEFAULT '', " +
            COL_PATENTS + " TEXT DEFAULT '', " +
            COL_INSURANCE + " TEXT DEFAULT '', " +
            COL_SUBSCRIPTIONS + " TEXT DEFAULT '', " +
            // Section 12
            COL_PRIMARY_DEVICE + " TEXT DEFAULT '', " +
            COL_IP_ADDRESSES + " TEXT DEFAULT '', " +
            COL_DEVICE_IDS + " TEXT DEFAULT '', " +
            COL_BROWSER_INFO + " TEXT DEFAULT '', " +
            COL_WIFI_NETWORKS + " TEXT DEFAULT '', " +
            COL_BLUETOOTH_DEVICES + " TEXT DEFAULT '', " +
            COL_LOCATION_HISTORY + " TEXT DEFAULT '', " +
            COL_CALL_LOGS + " TEXT DEFAULT '', " +
            // Section 13
            COL_TIMELINE + " TEXT DEFAULT '', " +           
            COL_BEHAVIORAL_OBS + " TEXT DEFAULT '', " +
            COL_COMMUNICATION_PATTERNS + " TEXT DEFAULT '', " +
            COL_ASSOCIATES + " TEXT DEFAULT '', " +
            COL_ORGANIZATIONS + " TEXT DEFAULT '', " +
            COL_INTEL_NOTES + " TEXT DEFAULT '', " +
            // Meta
            COL_IS_DRAFT + " INTEGER DEFAULT 0, " +
            COL_IS_FAVOURITE + " INTEGER DEFAULT 0, " +
            COL_CREATED_AT + " TEXT DEFAULT ''" +
            ")"
        );

        db.execSQL(
            "CREATE TABLE " + TABLE_PHONES + " (" +
            COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_ENTRY_ID + " INTEGER, " +
            COL_PHONE + " TEXT)"
        );

        db.execSQL(
            "CREATE TABLE " + TABLE_EMAILS + " (" +
            COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_ENTRY_ID + " INTEGER, " +
            COL_EMAIL + " TEXT)"
        );

        db.execSQL(
            "CREATE TABLE " + TABLE_SOCIALS + " (" +
            COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_ENTRY_ID + " INTEGER, " +
            COL_SOCIAL_PLATFORM + " TEXT, " +
            COL_SOCIAL_URL + " TEXT)"
        );
        
        db.execSQL(
            "CREATE TABLE " + TABLE_FILES + " (" +
            COL_ID        + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_ENTRY_ID  + " INTEGER, " +
            COL_FILE_PATH + " TEXT, " +
            COL_FILE_NAME + " TEXT, " +
            COL_FILE_TYPE + " TEXT, " +
            COL_FILE_ADDED_AT + " TEXT DEFAULT (datetime('now','localtime')))"
        );
    }

    @Override
	public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {	
		// ════════════════════════════════════════════════════════
		// if (oldV < 2) {
		//     db.execSQL("ALTER TABLE " + TABLE_ENTRIES +
		//                " ADD COLUMN new_column TEXT DEFAULT ''");
		// }
		// if (oldV < 3) {
		//     db.execSQL("CREATE TABLE IF NOT EXISTS new_table (...)");
		// }
		// ════════════════════════════════════════════════════════
	}

   
    // SAVE ENTRY
    // ════════════════════════════════════
    public long saveEntry(Entry e, boolean isDraft) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv  = entryToValues(e, isDraft, true);
        long id = db.insert(TABLE_ENTRIES, null, cv);
        if (id != -1) {
            saveRelated(db, (int) id, e);
        }
        return id;
    }

    
    // UPDATE ENTRY
    // ════════════════════════════════════
    public boolean updateEntry(Entry e) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv  = entryToValues(e, false, false);
        int rows = db.update(TABLE_ENTRIES, cv,
							 COL_ID + "=?", new String[]{String.valueOf(e.id)});
        deleteRelated(db, e.id);
        saveRelated(db, e.id, e);
        return rows > 0;
    }

    
    // DELETE ENTRY
    // ════════════════════════════════════
    public void deleteEntry(int id) {
		SQLiteDatabase db = getWritableDatabase();
		db.delete(TABLE_ENTRIES, COL_ID + "=?", new String[]{String.valueOf(id)});
		deleteRelated(db, id);

	}
	
	// deleteFileByPath():
	public void deleteFileByPath(String path) {
		getWritableDatabase().delete(TABLE_FILES,
									 COL_FILE_PATH + "=?", new String[]{path});
	}
	
	
	public void deleteFilesForEntry(int entryId) {
		getWritableDatabase().delete(TABLE_FILES,
									 COL_ENTRY_ID + "=?",
									 new String[]{String.valueOf(entryId)});
	}

    
    // GET SINGLE ENTRY
    // ════════════════════════════════════
    public Entry getEntry(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
            "SELECT * FROM " + TABLE_ENTRIES + " WHERE " + COL_ID + "=?",
            new String[]{String.valueOf(id)});
        Entry entry = null;
        if (c.moveToFirst()) {
            entry = cursorToEntry(c);
            loadRelated(entry);
        }
        c.close();
        return entry;
    }

   
    // GET ALL ENTRIES (saved)
    // ════════════════════════════════════
    public List<Entry> getAllEntries() {
        return getEntries("SELECT * FROM " + TABLE_ENTRIES +
						  " WHERE " + COL_IS_DRAFT + "=0 ORDER BY " + COL_ID + " DESC");
    }


    // GET ALL DRAFTS
    // ════════════════════════════════════
    public List<Entry> getAllDrafts() {
        return getEntries("SELECT * FROM " + TABLE_ENTRIES +
						  " WHERE " + COL_IS_DRAFT + "=1 ORDER BY " + COL_ID + " DESC");
    }

    // SEARCH
    // ════════════════════════════════════
    public List<Entry> searchEntries(String query, String type) {
        String q = "%" + query + "%";
        String sql;
        if ("all".equals(type)) {
            sql = "SELECT * FROM " + TABLE_ENTRIES +
                " WHERE " + COL_IS_DRAFT + "=0 AND (" +
                COL_FULL_NAME + " LIKE ? OR " +
                COL_USERNAME + " LIKE ? OR " +
                COL_NID + " LIKE ? OR " +
                COL_ALIASES + " LIKE ?) ORDER BY " + COL_ID + " DESC";
            return getEntries(sql, new String[]{q, q, q, q});
        } else {
            sql = "SELECT * FROM " + TABLE_ENTRIES +
                " WHERE " + COL_IS_DRAFT + "=0 AND " +
                COL_TYPE + "=? AND (" +
                COL_FULL_NAME + " LIKE ? OR " +
                COL_USERNAME + " LIKE ?) ORDER BY " + COL_ID + " DESC";
            return getEntries(sql, new String[]{type, q, q});
        }
    }

    // SEARCH DRAFTS
    // ════════════════════════════════════
    public List<Entry> searchDrafts(String query) {
        String q = "%" + query + "%";
        String sql = "SELECT * FROM " + TABLE_ENTRIES +
            " WHERE " + COL_IS_DRAFT + "=1 AND (" +
            COL_FULL_NAME + " LIKE ? OR " +
            COL_USERNAME + " LIKE ?) ORDER BY " + COL_ID + " DESC";
        return getEntries(sql, new String[]{q, q});
    }

    // COUNTS (for Dashboard)
    // ════════════════════════════════════
    public int countAll() {
        return countQuery("SELECT COUNT(*) FROM " + TABLE_ENTRIES +
						  " WHERE " + COL_IS_DRAFT + "=0");
    }

    public int countByType(String type) {
        return countQuery("SELECT COUNT(*) FROM " + TABLE_ENTRIES +
						  " WHERE " + COL_IS_DRAFT + "=0 AND " + COL_TYPE + "='" + type + "'");
    }

    public int countByRisk(String risk) {
        return countQuery("SELECT COUNT(*) FROM " + TABLE_ENTRIES +
						  " WHERE " + COL_IS_DRAFT + "=0 AND " + COL_RISK_LEVEL + "='" + risk + "'");
    }

    public int countDrafts() {
        return countQuery("SELECT COUNT(*) FROM " + TABLE_ENTRIES +
						  " WHERE " + COL_IS_DRAFT + "=1");
    }
    
    public int countFavourites() {
        return countQuery("SELECT COUNT(*) FROM " + TABLE_ENTRIES +
            " WHERE " + COL_IS_DRAFT + "=0 AND " + COL_IS_FAVOURITE + "=1");
    }

    // Save files (call after entry is saved)
    public void saveFiles(int entryId, java.util.List<String> filePaths) {
		SQLiteDatabase db = getWritableDatabase();
		// Delete everything first.
		db.delete(TABLE_FILES, COL_ENTRY_ID + "=?",
				  new String[]{String.valueOf(entryId)});

		//   If so, just delete and return.
		if (filePaths == null || filePaths.isEmpty()) return;

		for (String path : filePaths) {
			String name;
			if (path.contains("||")) {
				name = path.substring(path.indexOf("||") + 2);
			} else if (path.contains("/")) {
				name = path.substring(path.lastIndexOf('/') + 1);
			} else {
				name = path;
			}
			String type = detectFileType(name);
			ContentValues cv = new ContentValues();
			cv.put(COL_ENTRY_ID,  entryId);
			cv.put(COL_FILE_PATH, path);
			cv.put(COL_FILE_NAME, name);
			cv.put(COL_FILE_TYPE, type);
			db.insert(TABLE_FILES, null, cv);
		}
	}

    // read entry files
    public java.util.List<String> getFilesForEntry(int entryId) {
        java.util.List<String> list = new java.util.ArrayList<String>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
            "SELECT " + COL_FILE_PATH + " FROM " + TABLE_FILES +
            " WHERE " + COL_ENTRY_ID + "=?",
            new String[]{String.valueOf(entryId)});
        while (c.moveToNext()) list.add(c.getString(0));
        c.close();
        return list;
    }

    // [file] count
    public int[] countMediaByType() {
		int[] counts = new int[10];
		SQLiteDatabase db = getReadableDatabase();
		String[] types = {
			"photo", "video", "audio", "pdf",
			"document", "spreadsheet", "text",
			"code", "archive", "apk"
		};
		for (int i = 0; i < types.length; i++) {
			Cursor c = db.rawQuery(
				"SELECT COUNT(*) FROM " + TABLE_FILES + " f" +
				" INNER JOIN " + TABLE_ENTRIES + " e ON f." + COL_ENTRY_ID + "=e." + COL_ID +
				" WHERE f." + COL_FILE_TYPE + "=? AND e." + COL_IS_DRAFT + "=0",
				new String[]{types[i]});
			if (c.moveToFirst()) counts[i] = c.getInt(0);
			c.close();
		}
		return counts;
	}

    public String detectFileTypePublic(String name) {
        return detectFileType(name);
    }

    // extension 
    private String detectFileType(String name) {
		if (name == null) return "doc";
		String lower = name.toLowerCase();
		// Photo
		if (lower.matches(".*\\.(jpg|jpeg|png|gif|webp|bmp|heic|svg|ico|tiff|tif)"))
			return "photo";
		// Video
		if (lower.matches(".*\\.(mp4|mkv|avi|mov|3gp|webm|wmv|flv|m4v)"))
			return "video";
		// Audio
		if (lower.matches(".*\\.(mp3|aac|wav|ogg|m4a|flac|opus|wma|amr)"))
			return "audio";
		// PDF
		if (lower.matches(".*\\.(pdf)"))
			return "pdf";
		// Document
		if (lower.matches(".*\\.(doc|docx|rtf|odt|pages)"))
			return "document";
		// Spreadsheet
		if (lower.matches(".*\\.(xls|xlsx|xlsm|xlsb|xltx|ods|xlw|csv)"))
			return "spreadsheet";
		// Text
		if (lower.matches(".*\\.(txt|log|md|markdown)"))
			return "text";
		// Code
		if (lower.matches(".*\\.(py|js|html|htm|php|css|java|kt|xml|json|sh|ts|c|cpp|h|rb|go|rs|sql)"))
			return "code";
		// Archive
		if (lower.matches(".*\\.(zip|rar|7z|tar|gz|bz2|xz|tgz)"))
			return "archive";
		// APK
		if (lower.matches(".*\\.(apk|aab)"))
			return "apk";
		return "doc";
	}
    

     // returns int[]{photos, videos, audios, docs}
    public int[] countMedia() {
		return countMediaByType();
	}

    // CLEAR ALL
    // ════════════════════════════════════
    public void clearAllData() {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_ENTRIES, null, null);
        db.delete(TABLE_PHONES,  null, null);
        db.delete(TABLE_EMAILS,  null, null);
        db.delete(TABLE_SOCIALS, null, null);
        db.delete(TABLE_FILES, null, null);
    }

    // SOCIALS helpers
    // ════════════════════════════════════
    public List<String> getSocialsForEntry(int entryId) {
        List<String> list = new ArrayList<String>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
            "SELECT " + COL_SOCIAL_PLATFORM + ", " + COL_SOCIAL_URL +
            " FROM " + TABLE_SOCIALS + " WHERE " + COL_ENTRY_ID + "=?",
            new String[]{String.valueOf(entryId)});
        while (c.moveToNext())
            list.add(c.getString(0) + "|" + c.getString(1));
        c.close();
        return list;
    }

    // PRIVATE HELPERS
    // ════════════════════════════════════
    private ContentValues entryToValues(Entry e, boolean isDraft, boolean setTime) {
        ContentValues cv = new ContentValues();
        // Section 1
        cv.put(COL_TYPE,        safe(e.type));
        cv.put(COL_GENDER,      safe(e.gender));
		cv.put(COL_RISK_LEVEL,  safe(e.riskLevel, "Low"));
        cv.put(COL_FULL_NAME,   safe(e.fullName));
        cv.put(COL_USERNAME,    safe(e.username));
        cv.put(COL_ALIASES,     safe(e.aliases));
        cv.put(COL_PROFILE_ID,  safe(e.profileId));
        cv.put(COL_AVATAR_PATH, safe(e.avatarPath));
        // Section 2
        cv.put(COL_NID,            safe(e.nid));
        cv.put(COL_DOB,            safe(e.dob));
        cv.put(COL_AGE,            safe(e.age));
        cv.put(COL_BLOOD_GROUP,    safe(e.bloodGroup));
        cv.put(COL_NATIONALITY,    safe(e.nationality));
        cv.put(COL_LANGUAGES,      safe(e.languages));
        cv.put(COL_HEIGHT,         safe(e.height));
        cv.put(COL_WEIGHT,         safe(e.weight));
        cv.put(COL_HAIR_COLOR,     safe(e.hairColor));
        cv.put(COL_EYE_COLOR,      safe(e.eyeColor));
        cv.put(COL_SKIN_TONE,      safe(e.skinTone));
        cv.put(COL_MARKS,          safe(e.marks));
        cv.put(COL_MARITAL_STATUS, safe(e.maritalStatus));
        cv.put(COL_SPOUSE,         safe(e.spouse));
        // Section 4
        cv.put(COL_COUNTRY,            safe(e.country));
        cv.put(COL_CITY,               safe(e.city));
        cv.put(COL_CURRENT_ADDRESS,    safe(e.currentAddress));
        cv.put(COL_PERMANENT_ADDRESS,  safe(e.permanentAddress));
        cv.put(COL_STREET,             safe(e.street));
        cv.put(COL_ZIP_CODE,           safe(e.zipCode));
        cv.put(COL_COORDINATES,        safe(e.coordinates));
        cv.put(COL_FREQUENT_LOCATIONS, safe(e.frequentLocations));
        // Section 5
        cv.put(COL_FAMILY_DATA, safe(e.familyData));
        // Section 6
        cv.put(COL_EDUCATION_LEVEL,  safe(e.educationLevel));
        cv.put(COL_INSTITUTION,      safe(e.institution));
        cv.put(COL_INSTITUTION_TYPE, safe(e.institutionType));
        cv.put(COL_PASSING_YEAR,     safe(e.passingYear));
        cv.put(COL_DEGREE,           safe(e.degree));
        cv.put(COL_RESULT,           safe(e.result));
        cv.put(COL_CERTIFICATIONS,   safe(e.certifications));
        // Section 7
        cv.put(COL_EMPLOYMENT_STATUS,  safe(e.employmentStatus));
        cv.put(COL_COMPANY,            safe(e.company));
        cv.put(COL_JOB_TITLE,          safe(e.jobTitle));
        cv.put(COL_EMPLOYMENT_START,   safe(e.employmentStart));
        cv.put(COL_INCOME,             safe(e.income));
        cv.put(COL_EMPLOYMENT_HISTORY, safe(e.employmentHistory));
        cv.put(COL_BUSINESS_OWNERSHIP, safe(e.businessOwnership));
        cv.put(COL_REGISTERED_COMPANY, safe(e.registeredCompany));
        cv.put(COL_OFFICE_ADDRESS,     safe(e.officeAddress));
        // Section 8
        cv.put(COL_BANK_DETAILS,    safe(e.bankDetails));
        cv.put(COL_MFS_ACCOUNTS,    safe(e.mfsAccounts));
        cv.put(COL_INCOME_SOURCE,   safe(e.incomeSource));
        cv.put(COL_LOAN_INFO,       safe(e.loanInfo));
        cv.put(COL_TIN,             safe(e.tin));
        cv.put(COL_TAX_RECORDS,     safe(e.taxRecords));
        cv.put(COL_CREDIT_INFO,     safe(e.creditInfo));
        cv.put(COL_FINANCIAL_RISK,  safe(e.financialRisk));
        cv.put(COL_FINANCIAL_NOTES, safe(e.financialNotes));
        // Section 9
        cv.put(COL_LEGAL_STATUS,     safe(e.legalStatus));
        cv.put(COL_CRIMINAL_RECORD,  safe(e.criminalRecord));
        cv.put(COL_COURT_CASES,      safe(e.courtCases));
        cv.put(COL_LEGAL_DOCS,       safe(e.legalDocs));
        cv.put(COL_IMMIGRATION,      safe(e.immigrationRecord));
        cv.put(COL_MILITARY_SERVICE, safe(e.militaryService));
        cv.put(COL_VOTER_INFO,       safe(e.voterInfo));
        cv.put(COL_LEGAL_NOTES,      safe(e.legalNotes));
        // Section 10
        cv.put(COL_PRIMARY_SOCIAL,      safe(e.primarySocial));
        cv.put(COL_ALL_SOCIAL_PROFILES, safe(e.allSocialProfiles));
        cv.put(COL_PLATFORM_USERNAMES,  safe(e.platformUsernames));
        cv.put(COL_FORUM_HANDLES,       safe(e.forumHandles));
        // Section 11
        cv.put(COL_VEHICLES,        safe(e.vehicles));
        cv.put(COL_REAL_ESTATE,     safe(e.realEstate));
        cv.put(COL_BUSINESS_ASSETS, safe(e.businessAssets));
        cv.put(COL_TRADEMARKS,      safe(e.trademarks));
        cv.put(COL_PATENTS,         safe(e.patents));
        cv.put(COL_INSURANCE,       safe(e.insurance));
        cv.put(COL_SUBSCRIPTIONS,   safe(e.subscriptions));
        // Section 12
        cv.put(COL_PRIMARY_DEVICE,    safe(e.primaryDevice));
        cv.put(COL_IP_ADDRESSES,      safe(e.ipAddresses));
        cv.put(COL_DEVICE_IDS,        safe(e.deviceIds));
        cv.put(COL_BROWSER_INFO,      safe(e.browserInfo));
        cv.put(COL_WIFI_NETWORKS,     safe(e.wifiNetworks));
        cv.put(COL_BLUETOOTH_DEVICES, safe(e.bluetoothDevices));
        cv.put(COL_LOCATION_HISTORY,  safe(e.locationHistory));
        cv.put(COL_CALL_LOGS,         safe(e.callLogs));
        // Section 13
        cv.put(COL_TIMELINE,               safe(e.timeline));       
        cv.put(COL_BEHAVIORAL_OBS,         safe(e.behavioralObs));
        cv.put(COL_COMMUNICATION_PATTERNS, safe(e.communicationPatterns));
        cv.put(COL_ASSOCIATES,             safe(e.associates));
        cv.put(COL_ORGANIZATIONS,          safe(e.organizations));
        cv.put(COL_INTEL_NOTES,            safe(e.intelNotes));
        // Meta
        cv.put(COL_IS_DRAFT, isDraft ? 1 : 0);
        cv.put(COL_IS_FAVOURITE, e.isFavourite ? 1 : 0);
        if (setTime) cv.put(COL_CREATED_AT, getCurrentTime());
        return cv;
    }

    private void saveRelated(SQLiteDatabase db, int entryId, Entry e) {
        if (e.phones != null) {
            for (String p : e.phones) {
                if (p == null || p.trim().isEmpty()) continue;
                ContentValues cv = new ContentValues();
                cv.put(COL_ENTRY_ID, entryId);
                cv.put(COL_PHONE, p.trim());
                db.insert(TABLE_PHONES, null, cv);
            }
        }
        if (e.emails != null) {
            for (String em : e.emails) {
                if (em == null || em.trim().isEmpty()) continue;
                ContentValues cv = new ContentValues();
                cv.put(COL_ENTRY_ID, entryId);
                cv.put(COL_EMAIL, em.trim());
                db.insert(TABLE_EMAILS, null, cv);
            }
        }
        if (e.socials != null) {
            for (String s : e.socials) {
                if (s == null || s.trim().isEmpty()) continue;
                String[] parts = s.split("\\|", 2);
                ContentValues cv = new ContentValues();
                cv.put(COL_ENTRY_ID, entryId);
                cv.put(COL_SOCIAL_PLATFORM, parts.length > 0 ? parts[0] : "");
                cv.put(COL_SOCIAL_URL,      parts.length > 1 ? parts[1] : "");
                db.insert(TABLE_SOCIALS, null, cv);
            }
        }
    }

	private void deleteRelated(SQLiteDatabase db, int entryId) {
		String id = String.valueOf(entryId);
		db.delete(TABLE_PHONES,  COL_ENTRY_ID + "=?", new String[]{id});
		db.delete(TABLE_EMAILS,  COL_ENTRY_ID + "=?", new String[]{id});
		db.delete(TABLE_SOCIALS, COL_ENTRY_ID + "=?", new String[]{id}); 
	}

    private void loadRelated(Entry e) {
        e.phones  = getPhonesForEntry(e.id);
        e.emails  = getEmailsForEntry(e.id);
        e.socials = getSocialsForEntry(e.id);
    }

    private List<Entry> getEntries(String sql) { return getEntries(sql, null); }

    private List<Entry> getEntries(String sql, String[] args) {
        List<Entry> list = new ArrayList<Entry>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(sql, args);
        while (c.moveToNext()) {
            Entry e = cursorToEntry(c);
            loadRelated(e);
            list.add(e);
        }
        c.close();
        return list;
    }

    private Entry cursorToEntry(Cursor c) {
        Entry e = new Entry();
        e.id            = c.getInt(c.getColumnIndex(COL_ID));
        e.type          = c.getString(c.getColumnIndex(COL_TYPE));
        e.gender        = c.getString(c.getColumnIndex(COL_GENDER));
		e.riskLevel     = c.getString(c.getColumnIndex(COL_RISK_LEVEL));
        e.fullName      = c.getString(c.getColumnIndex(COL_FULL_NAME));
        e.username      = c.getString(c.getColumnIndex(COL_USERNAME));
        e.aliases       = c.getString(c.getColumnIndex(COL_ALIASES));
        e.profileId     = c.getString(c.getColumnIndex(COL_PROFILE_ID));
        e.avatarPath    = c.getString(c.getColumnIndex(COL_AVATAR_PATH));
        e.nid           = c.getString(c.getColumnIndex(COL_NID));
        e.dob           = c.getString(c.getColumnIndex(COL_DOB));
        e.age           = c.getString(c.getColumnIndex(COL_AGE));
        e.bloodGroup    = c.getString(c.getColumnIndex(COL_BLOOD_GROUP));
        e.nationality   = c.getString(c.getColumnIndex(COL_NATIONALITY));
        e.languages     = c.getString(c.getColumnIndex(COL_LANGUAGES));
        e.height        = c.getString(c.getColumnIndex(COL_HEIGHT));
        e.weight        = c.getString(c.getColumnIndex(COL_WEIGHT));
        e.hairColor     = c.getString(c.getColumnIndex(COL_HAIR_COLOR));
        e.eyeColor      = c.getString(c.getColumnIndex(COL_EYE_COLOR));
        e.skinTone      = c.getString(c.getColumnIndex(COL_SKIN_TONE));
        e.marks         = c.getString(c.getColumnIndex(COL_MARKS));
        e.maritalStatus = c.getString(c.getColumnIndex(COL_MARITAL_STATUS));
        e.spouse        = c.getString(c.getColumnIndex(COL_SPOUSE));
        e.country            = c.getString(c.getColumnIndex(COL_COUNTRY));
        e.city               = c.getString(c.getColumnIndex(COL_CITY));
        e.currentAddress     = c.getString(c.getColumnIndex(COL_CURRENT_ADDRESS));
        e.permanentAddress   = c.getString(c.getColumnIndex(COL_PERMANENT_ADDRESS));
        e.street             = c.getString(c.getColumnIndex(COL_STREET));
        e.zipCode            = c.getString(c.getColumnIndex(COL_ZIP_CODE));
        e.coordinates        = c.getString(c.getColumnIndex(COL_COORDINATES));
        e.frequentLocations  = c.getString(c.getColumnIndex(COL_FREQUENT_LOCATIONS));
        e.familyData         = c.getString(c.getColumnIndex(COL_FAMILY_DATA));
        e.educationLevel     = c.getString(c.getColumnIndex(COL_EDUCATION_LEVEL));
        e.institution        = c.getString(c.getColumnIndex(COL_INSTITUTION));
        e.institutionType    = c.getString(c.getColumnIndex(COL_INSTITUTION_TYPE));
        e.passingYear        = c.getString(c.getColumnIndex(COL_PASSING_YEAR));
        e.degree             = c.getString(c.getColumnIndex(COL_DEGREE));
        e.result             = c.getString(c.getColumnIndex(COL_RESULT));
        e.certifications     = c.getString(c.getColumnIndex(COL_CERTIFICATIONS));
        e.employmentStatus   = c.getString(c.getColumnIndex(COL_EMPLOYMENT_STATUS));
        e.company            = c.getString(c.getColumnIndex(COL_COMPANY));
        e.jobTitle           = c.getString(c.getColumnIndex(COL_JOB_TITLE));
        e.employmentStart    = c.getString(c.getColumnIndex(COL_EMPLOYMENT_START));
        e.income             = c.getString(c.getColumnIndex(COL_INCOME));
        e.employmentHistory  = c.getString(c.getColumnIndex(COL_EMPLOYMENT_HISTORY));
        e.businessOwnership  = c.getString(c.getColumnIndex(COL_BUSINESS_OWNERSHIP));
        e.registeredCompany  = c.getString(c.getColumnIndex(COL_REGISTERED_COMPANY));
        e.officeAddress      = c.getString(c.getColumnIndex(COL_OFFICE_ADDRESS));
        e.bankDetails        = c.getString(c.getColumnIndex(COL_BANK_DETAILS));
        e.mfsAccounts        = c.getString(c.getColumnIndex(COL_MFS_ACCOUNTS));
        e.incomeSource       = c.getString(c.getColumnIndex(COL_INCOME_SOURCE));
        e.loanInfo           = c.getString(c.getColumnIndex(COL_LOAN_INFO));
        e.tin                = c.getString(c.getColumnIndex(COL_TIN));
        e.taxRecords         = c.getString(c.getColumnIndex(COL_TAX_RECORDS));
        e.creditInfo         = c.getString(c.getColumnIndex(COL_CREDIT_INFO));
        e.financialRisk      = c.getString(c.getColumnIndex(COL_FINANCIAL_RISK));
        e.financialNotes     = c.getString(c.getColumnIndex(COL_FINANCIAL_NOTES));
        e.legalStatus        = c.getString(c.getColumnIndex(COL_LEGAL_STATUS));
        e.criminalRecord     = c.getString(c.getColumnIndex(COL_CRIMINAL_RECORD));
        e.courtCases         = c.getString(c.getColumnIndex(COL_COURT_CASES));
        e.legalDocs          = c.getString(c.getColumnIndex(COL_LEGAL_DOCS));
        e.immigrationRecord  = c.getString(c.getColumnIndex(COL_IMMIGRATION));
        e.militaryService    = c.getString(c.getColumnIndex(COL_MILITARY_SERVICE));
        e.voterInfo          = c.getString(c.getColumnIndex(COL_VOTER_INFO));
        e.legalNotes         = c.getString(c.getColumnIndex(COL_LEGAL_NOTES));
        e.primarySocial      = c.getString(c.getColumnIndex(COL_PRIMARY_SOCIAL));
        e.allSocialProfiles  = c.getString(c.getColumnIndex(COL_ALL_SOCIAL_PROFILES));
        e.platformUsernames  = c.getString(c.getColumnIndex(COL_PLATFORM_USERNAMES));
        e.forumHandles       = c.getString(c.getColumnIndex(COL_FORUM_HANDLES));
        e.vehicles           = c.getString(c.getColumnIndex(COL_VEHICLES));
        e.realEstate         = c.getString(c.getColumnIndex(COL_REAL_ESTATE));
        e.businessAssets     = c.getString(c.getColumnIndex(COL_BUSINESS_ASSETS));
        e.trademarks         = c.getString(c.getColumnIndex(COL_TRADEMARKS));
        e.patents            = c.getString(c.getColumnIndex(COL_PATENTS));
        e.insurance          = c.getString(c.getColumnIndex(COL_INSURANCE));
        e.subscriptions      = c.getString(c.getColumnIndex(COL_SUBSCRIPTIONS));
        e.primaryDevice      = c.getString(c.getColumnIndex(COL_PRIMARY_DEVICE));
        e.ipAddresses        = c.getString(c.getColumnIndex(COL_IP_ADDRESSES));
        e.deviceIds          = c.getString(c.getColumnIndex(COL_DEVICE_IDS));
        e.browserInfo        = c.getString(c.getColumnIndex(COL_BROWSER_INFO));
        e.wifiNetworks       = c.getString(c.getColumnIndex(COL_WIFI_NETWORKS));
        e.bluetoothDevices   = c.getString(c.getColumnIndex(COL_BLUETOOTH_DEVICES));
        e.locationHistory    = c.getString(c.getColumnIndex(COL_LOCATION_HISTORY));
        e.callLogs           = c.getString(c.getColumnIndex(COL_CALL_LOGS));
        e.timeline              = c.getString(c.getColumnIndex(COL_TIMELINE));      
        e.behavioralObs         = c.getString(c.getColumnIndex(COL_BEHAVIORAL_OBS));
        e.communicationPatterns = c.getString(c.getColumnIndex(COL_COMMUNICATION_PATTERNS));
        e.associates            = c.getString(c.getColumnIndex(COL_ASSOCIATES));
        e.organizations         = c.getString(c.getColumnIndex(COL_ORGANIZATIONS));
        e.intelNotes            = c.getString(c.getColumnIndex(COL_INTEL_NOTES));
        e.isDraft               = c.getInt(c.getColumnIndex(COL_IS_DRAFT)) == 1;
        e.isFavourite           = c.getInt(c.getColumnIndex(COL_IS_FAVOURITE)) == 1;
        e.createdAt             = c.getString(c.getColumnIndex(COL_CREATED_AT));
        return e;
    }

    private List<String> getPhonesForEntry(int id) {
        List<String> list = new ArrayList<String>();
        Cursor c = getReadableDatabase().rawQuery(
            "SELECT " + COL_PHONE + " FROM " + TABLE_PHONES +
            " WHERE " + COL_ENTRY_ID + "=?", new String[]{String.valueOf(id)});
        while (c.moveToNext()) list.add(c.getString(0));
        c.close();
        return list;
    }

    private List<String> getEmailsForEntry(int id) {
        List<String> list = new ArrayList<String>();
        Cursor c = getReadableDatabase().rawQuery(
            "SELECT " + COL_EMAIL + " FROM " + TABLE_EMAILS +
            " WHERE " + COL_ENTRY_ID + "=?", new String[]{String.valueOf(id)});
        while (c.moveToNext()) list.add(c.getString(0));
        c.close();
        return list;
    }

    private int countQuery(String sql) {
        Cursor c = getReadableDatabase().rawQuery(sql, null);
        int n = 0;
        if (c.moveToFirst()) n = c.getInt(0);
        c.close();
        return n;
    }

    private String safe(String s) { return s != null ? s : ""; }
    private String safe(String s, String def) { return (s != null && !s.isEmpty()) ? s : def; }

    private String getCurrentTime() {
        java.text.SimpleDateFormat sdf =
            new java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a");
        return sdf.format(new java.util.Date());
    }
}

