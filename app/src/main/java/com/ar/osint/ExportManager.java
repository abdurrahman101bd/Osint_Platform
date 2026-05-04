package com.ar.osint;

import android.content.Context;
import android.os.Environment;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import java.util.zip.ZipInputStream;

public class ExportManager {

    private final Context        context;
    private final DatabaseHelper db;

    public interface ExportCallback {
        void onSuccess(String filePath);
        void onError(String message);
    }

    public ExportManager(Context context) {
        this.context = context;
        this.db      = DatabaseHelper.getInstance(context);
    }

	public void exportToUri(final android.net.Uri treeUri,
							final ExportCallback callback) {
		new Thread(new Runnable() {
				public void run() {
					try {
						String date = new SimpleDateFormat(
							"yyyy-MM-dd_HH-mm", Locale.ENGLISH).format(new Date());
						String fileName = "OSINT_Export_" + date + ".zip";

						android.net.Uri docUri = android.provider.DocumentsContract
							.buildDocumentUriUsingTree(treeUri,
													   android.provider.DocumentsContract.getTreeDocumentId(treeUri));

						// create new file
						android.net.Uri fileUri = android.provider.DocumentsContract
							.createDocument(context.getContentResolver(),
											docUri, "application/zip", fileName);

						if (fileUri == null) {
							callback.onError("Cannot create file in selected folder");
							return;
						}

						// write ZIP 
						java.io.OutputStream os =
							context.getContentResolver().openOutputStream(fileUri);
						ZipOutputStream zos = new ZipOutputStream(os);

						// data.json
						String json = buildJson();
						zos.putNextEntry(new ZipEntry("data.json"));
						byte[] jsonBytes = json.getBytes("UTF-8");
						zos.write(jsonBytes, 0, jsonBytes.length);
						zos.closeEntry();

						// Avatar + attachments
						List<Entry> entries = db.getAllEntries();
						List<Entry> drafts  = db.getAllDrafts();
						entries.addAll(drafts);

						for (Entry e : entries) {
							if (e.avatarPath != null && !e.avatarPath.isEmpty()) {
								File avatar = new File(e.avatarPath);
								if (avatar.exists())
									addFileToZip(zos, avatar,
												 "avatars/" + avatar.getName());
							}
							List<String> paths = db.getFilesForEntry(e.id);
							for (String path : paths) {
								File f = new File(path);
								if (f.exists())
									addFileToZip(zos, f,
												 "attachments/entry_" + e.id + "/" + f.getName());
							}
						}

						// Outside files
						List<String> outsidePaths = db.getFilesForEntry(0);
						for (String path : outsidePaths) {
							File f = new File(path);
							if (f.exists())
								addFileToZip(zos, f, "outside/" + f.getName());
						}

						zos.finish();
						zos.close();
						os.close();

						// Export notification
						android.content.SharedPreferences prefs =
							context.getSharedPreferences("osint", Context.MODE_PRIVATE);
						if (prefs.getBoolean("notif_allow", false)) {
							android.app.NotificationManager nm =
								(android.app.NotificationManager)
								context.getSystemService(Context.NOTIFICATION_SERVICE);
							if (android.os.Build.VERSION.SDK_INT >=
								android.os.Build.VERSION_CODES.O) {
								android.app.NotificationChannel ch =
									new android.app.NotificationChannel(
									"osint_channel", "OSINT Alerts",
									android.app.NotificationManager.IMPORTANCE_DEFAULT);
								nm.createNotificationChannel(ch);
							}
							android.app.Notification notif =
								new androidx.core.app.NotificationCompat.Builder(
								context, "osint_channel")
								.setSmallIcon(R.mipmap.ic_launcher)
								.setContentTitle("Export Complete")
								.setContentText("\"" + fileName + "\" exported successfully.")
								.setAutoCancel(true)
								.build();
							nm.notify((int) System.currentTimeMillis(), notif);
						}
						callback.onSuccess(fileName);
					} catch (Exception e) {
						callback.onError(e.getMessage());
					}
				}
			}).start();
	}
  

    // BUILD ZIP
    // ════════════════════════════════════
    private void addFileToZip(ZipOutputStream zos,
                               File file, String entryName) throws Exception {
        zos.putNextEntry(new ZipEntry(entryName));
        FileInputStream fis = new FileInputStream(file);
        byte[] buf = new byte[4096];
        int len;
        while ((len = fis.read(buf)) > 0) zos.write(buf, 0, len);
        fis.close();
        zos.closeEntry();
    }

    // BUILD JSON
    // ════════════════════════════════════
    private String buildJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"version\": 1,\n");
        sb.append("  \"exported_at\": \"")
          .append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",
              Locale.ENGLISH).format(new Date()))
          .append("\",\n");
        sb.append("  \"entries\": [\n");

        List<Entry> entries = db.getAllEntries();
        // Drafts include 
        List<Entry> drafts  = db.getAllDrafts();
        entries.addAll(drafts);

        for (int i = 0; i < entries.size(); i++) {
            Entry e = entries.get(i);
            sb.append("    {\n");
            sb.append(field("id",               String.valueOf(e.id)));
            sb.append(field("type",             e.type));
            sb.append(field("gender",           e.gender));
            sb.append(field("full_name",        e.fullName));
            sb.append(field("username",         e.username));
            sb.append(field("aliases",          e.aliases));
            sb.append(field("profile_id",       e.profileId));
            sb.append(field("avatar_path",      e.avatarPath));
            sb.append(field("nid",              e.nid));
            sb.append(field("dob",              e.dob));
            sb.append(field("age",              e.age));
            sb.append(field("blood_group",      e.bloodGroup));
            sb.append(field("nationality",      e.nationality));
            sb.append(field("languages",        e.languages));
            sb.append(field("height",           e.height));
            sb.append(field("weight",           e.weight));
            sb.append(field("hair_color",       e.hairColor));
            sb.append(field("eye_color",        e.eyeColor));
            sb.append(field("skin_tone",        e.skinTone));
            sb.append(field("marks",            e.marks));
            sb.append(field("marital_status",   e.maritalStatus));
            sb.append(field("spouse",           e.spouse));
            sb.append(field("country",          e.country));
            sb.append(field("city",             e.city));
            sb.append(field("current_address",  e.currentAddress));
            sb.append(field("permanent_address",e.permanentAddress));
            sb.append(field("street",           e.street));
            sb.append(field("zip_code",         e.zipCode));
            sb.append(field("coordinates",      e.coordinates));
            sb.append(field("frequent_locations",e.frequentLocations));
            sb.append(field("family_data",      e.familyData));
            sb.append(field("education_level",  e.educationLevel));
            sb.append(field("institution",      e.institution));
            sb.append(field("institution_type", e.institutionType));
            sb.append(field("passing_year",     e.passingYear));
            sb.append(field("degree",           e.degree));
            sb.append(field("result",           e.result));
            sb.append(field("certifications",   e.certifications));
            sb.append(field("employment_status",e.employmentStatus));
            sb.append(field("company",          e.company));
            sb.append(field("job_title",        e.jobTitle));
            sb.append(field("employment_start", e.employmentStart));
            sb.append(field("income",           e.income));
            sb.append(field("employment_history",e.employmentHistory));
            sb.append(field("business_ownership",e.businessOwnership));
            sb.append(field("registered_company",e.registeredCompany));
            sb.append(field("office_address",   e.officeAddress));
            sb.append(field("bank_details",     e.bankDetails));
            sb.append(field("mfs_accounts",     e.mfsAccounts));
            sb.append(field("income_source",    e.incomeSource));
            sb.append(field("loan_info",        e.loanInfo));
            sb.append(field("tin",              e.tin));
            sb.append(field("tax_records",      e.taxRecords));
            sb.append(field("credit_info",      e.creditInfo));
            sb.append(field("financial_risk",   e.financialRisk));
            sb.append(field("financial_notes",  e.financialNotes));
            sb.append(field("legal_status",     e.legalStatus));
            sb.append(field("criminal_record",  e.criminalRecord));
            sb.append(field("court_cases",      e.courtCases));
            sb.append(field("legal_docs",       e.legalDocs));
            sb.append(field("immigration",      e.immigrationRecord));
            sb.append(field("military_service", e.militaryService));
            sb.append(field("voter_info",       e.voterInfo));
            sb.append(field("legal_notes",      e.legalNotes));
            sb.append(field("primary_social",   e.primarySocial));
            sb.append(field("all_social_profiles",e.allSocialProfiles));
            sb.append(field("platform_usernames",e.platformUsernames));
            sb.append(field("forum_handles",    e.forumHandles));
            sb.append(field("vehicles",         e.vehicles));
            sb.append(field("real_estate",      e.realEstate));
            sb.append(field("business_assets",  e.businessAssets));
            sb.append(field("trademarks",       e.trademarks));
            sb.append(field("patents",          e.patents));
            sb.append(field("insurance",        e.insurance));
            sb.append(field("subscriptions",    e.subscriptions));
            sb.append(field("primary_device",   e.primaryDevice));
            sb.append(field("ip_addresses",     e.ipAddresses));
            sb.append(field("device_ids",       e.deviceIds));
            sb.append(field("browser_info",     e.browserInfo));
            sb.append(field("wifi_networks",    e.wifiNetworks));
            sb.append(field("bluetooth_devices",e.bluetoothDevices));
            sb.append(field("location_history", e.locationHistory));
            sb.append(field("call_logs",        e.callLogs));
            sb.append(field("timeline",         e.timeline));
            sb.append(field("risk_level",       e.riskLevel));
            sb.append(field("behavioral_obs",   e.behavioralObs));
            sb.append(field("communication_patterns",e.communicationPatterns));
            sb.append(field("associates",       e.associates));
            sb.append(field("organizations",    e.organizations));
            sb.append(field("intel_notes",      e.intelNotes));
            sb.append(field("is_draft",         e.isDraft ? "1" : "0"));
            sb.append(field("is_favourite",     e.isFavourite ? "1" : "0"));
            sb.append(field("created_at",       e.createdAt));

            // Phones
            sb.append("      \"phones\": [");
            if (e.phones != null) {
                for (int p = 0; p < e.phones.size(); p++) {
                    sb.append("\"").append(escape(e.phones.get(p))).append("\"");
                    if (p < e.phones.size() - 1) sb.append(", ");
                }
            }
            sb.append("],\n");

            // Emails
            sb.append("      \"emails\": [");
            if (e.emails != null) {
                for (int m = 0; m < e.emails.size(); m++) {
                    sb.append("\"").append(escape(e.emails.get(m))).append("\"");
                    if (m < e.emails.size() - 1) sb.append(", ");
                }
            }
            sb.append("],\n");

            // Socials
            sb.append("      \"socials\": [");
            if (e.socials != null) {
                for (int s = 0; s < e.socials.size(); s++) {
                    sb.append("\"").append(escape(e.socials.get(s))).append("\"");
                    if (s < e.socials.size() - 1) sb.append(", ");
                }
            }
            sb.append("],\n");

            // Files
            List<String> files = db.getFilesForEntry(e.id);
            sb.append("      \"files\": [");
            for (int f = 0; f < files.size(); f++) {
                sb.append("\"").append(escape(files.get(f))).append("\"");
                if (f < files.size() - 1) sb.append(", ");
            }
            sb.append("]\n");

            sb.append("    }");
            if (i < entries.size() - 1) sb.append(",");
            sb.append("\n");
        }

        sb.append("  ]\n");
        sb.append("}");
        return sb.toString();
    }

    // ════════════════════════════════════
    // IMPORT
    // ════════════════════════════════════
    public void importData(final String zipPath,
                           final boolean mergeMode,
                           final ExportCallback callback) {
        new Thread(new Runnable() {
            public void run() {
                try {
                    File zipFile = new File(zipPath);
                    if (!zipFile.exists()) {
                        callback.onError("File not found: " + zipPath);
                        return;
                    }

                    // Extract ZIP to temp dir
                    File tempDir = new File(
                        context.getFilesDir(), "import_temp");
                    if (tempDir.exists()) deleteDir(tempDir);
                    tempDir.mkdirs();

                    extractZip(zipFile, tempDir);

                    // Parse data.json
                    File jsonFile = new File(tempDir, "data.json");
                    if (!jsonFile.exists()) {
                        callback.onError("Invalid backup: data.json not found");
                        return;
                    }

                    String json = readFile(jsonFile);

                    // Clear existing if not merge
                    if (!mergeMode) db.clearAllData();

                    // Parse + insert entries
                    importFromJson(json, tempDir, mergeMode);

                    // Cleanup temp
                    deleteDir(tempDir);

                    // Import notification
					android.content.SharedPreferences prefs =
						context.getSharedPreferences("osint", Context.MODE_PRIVATE);
					if (prefs.getBoolean("notif_allow", false)) {
						android.app.NotificationManager nm =
							(android.app.NotificationManager)
							context.getSystemService(Context.NOTIFICATION_SERVICE);
						if (android.os.Build.VERSION.SDK_INT >=
							android.os.Build.VERSION_CODES.O) {
							android.app.NotificationChannel ch =
								new android.app.NotificationChannel(
								"osint_channel", "OSINT Alerts",
								android.app.NotificationManager.IMPORTANCE_DEFAULT);
							nm.createNotificationChannel(ch);
						}
						android.app.Notification notif =
							new androidx.core.app.NotificationCompat.Builder(
							context, "osint_channel")
							.setSmallIcon(R.mipmap.ic_launcher)
							.setContentTitle("Import Complete")
							.setContentText("Data imported successfully.")
							.setAutoCancel(true)
							.build();
						nm.notify((int) System.currentTimeMillis(), notif);
					}
					callback.onSuccess("Import complete");
                } catch (Exception e) {
                    callback.onError(e.getMessage());
                }
            }
        }).start();
    }

    // IMPORT FROM JSON
    // ════════════════════════════════════
    private void importFromJson(String json, File tempDir,
								boolean mergeMode) throws Exception {
		int arrStart = json.indexOf("\"entries\"");
		if (arrStart == -1) return;
		arrStart = json.indexOf("[", arrStart);
		int arrEnd = json.lastIndexOf("]");
		if (arrStart == -1 || arrEnd == -1) return;

		String entriesJson = json.substring(arrStart + 1, arrEnd).trim();

		int pos = 0;
		while (pos < entriesJson.length()) {
			int objStart = entriesJson.indexOf("{", pos);
			if (objStart == -1) break;
			int objEnd = findMatchingBrace(entriesJson, objStart);
			if (objEnd == -1) break;

			String obj = entriesJson.substring(objStart, objEnd + 1);
			importEntry(obj, tempDir);

			pos = objEnd + 1;
		}

		importOutsideFiles(tempDir, mergeMode);
	}

    private void importEntry(String obj, File tempDir) throws Exception {
        Entry e = new Entry();
        e.type               = getStr(obj, "type");
        e.gender             = getStr(obj, "gender");
		e.riskLevel          = getStr(obj, "risk_level");
        e.fullName           = getStr(obj, "full_name");
        e.username           = getStr(obj, "username");
        e.aliases            = getStr(obj, "aliases");
        e.profileId          = getStr(obj, "profile_id");
        e.nid                = getStr(obj, "nid");
        e.dob                = getStr(obj, "dob");
        e.age                = getStr(obj, "age");
        e.bloodGroup         = getStr(obj, "blood_group");
        e.nationality        = getStr(obj, "nationality");
        e.languages          = getStr(obj, "languages");
        e.height             = getStr(obj, "height");
        e.weight             = getStr(obj, "weight");
        e.hairColor          = getStr(obj, "hair_color");
        e.eyeColor           = getStr(obj, "eye_color");
        e.skinTone           = getStr(obj, "skin_tone");
        e.marks              = getStr(obj, "marks");
        e.maritalStatus      = getStr(obj, "marital_status");
        e.spouse             = getStr(obj, "spouse");
        e.country            = getStr(obj, "country");
        e.city               = getStr(obj, "city");
        e.currentAddress     = getStr(obj, "current_address");
        e.permanentAddress   = getStr(obj, "permanent_address");
        e.street             = getStr(obj, "street");
        e.zipCode            = getStr(obj, "zip_code");
        e.coordinates        = getStr(obj, "coordinates");
        e.frequentLocations  = getStr(obj, "frequent_locations");
        e.familyData         = getStr(obj, "family_data");
        e.educationLevel     = getStr(obj, "education_level");
        e.institution        = getStr(obj, "institution");
        e.institutionType    = getStr(obj, "institution_type");
        e.passingYear        = getStr(obj, "passing_year");
        e.degree             = getStr(obj, "degree");
        e.result             = getStr(obj, "result");
        e.certifications     = getStr(obj, "certifications");
        e.employmentStatus   = getStr(obj, "employment_status");
        e.company            = getStr(obj, "company");
        e.jobTitle           = getStr(obj, "job_title");
        e.employmentStart    = getStr(obj, "employment_start");
        e.income             = getStr(obj, "income");
        e.employmentHistory  = getStr(obj, "employment_history");
        e.businessOwnership  = getStr(obj, "business_ownership");
        e.registeredCompany  = getStr(obj, "registered_company");
        e.officeAddress      = getStr(obj, "office_address");
        e.bankDetails        = getStr(obj, "bank_details");
        e.mfsAccounts        = getStr(obj, "mfs_accounts");
        e.incomeSource       = getStr(obj, "income_source");
        e.loanInfo           = getStr(obj, "loan_info");
        e.tin                = getStr(obj, "tin");
        e.taxRecords         = getStr(obj, "tax_records");
        e.creditInfo         = getStr(obj, "credit_info");
        e.financialRisk      = getStr(obj, "financial_risk");
        e.financialNotes     = getStr(obj, "financial_notes");
        e.legalStatus        = getStr(obj, "legal_status");
        e.criminalRecord     = getStr(obj, "criminal_record");
        e.courtCases         = getStr(obj, "court_cases");
        e.legalDocs          = getStr(obj, "legal_docs");
        e.immigrationRecord  = getStr(obj, "immigration");
        e.militaryService    = getStr(obj, "military_service");
        e.voterInfo          = getStr(obj, "voter_info");
        e.legalNotes         = getStr(obj, "legal_notes");
        e.primarySocial      = getStr(obj, "primary_social");
        e.allSocialProfiles  = getStr(obj, "all_social_profiles");
        e.platformUsernames  = getStr(obj, "platform_usernames");
        e.forumHandles       = getStr(obj, "forum_handles");
        e.vehicles           = getStr(obj, "vehicles");
        e.realEstate         = getStr(obj, "real_estate");
        e.businessAssets     = getStr(obj, "business_assets");
        e.trademarks         = getStr(obj, "trademarks");
        e.patents            = getStr(obj, "patents");
        e.insurance          = getStr(obj, "insurance");
        e.subscriptions      = getStr(obj, "subscriptions");
        e.primaryDevice      = getStr(obj, "primary_device");
        e.ipAddresses        = getStr(obj, "ip_addresses");
        e.deviceIds          = getStr(obj, "device_ids");
        e.browserInfo        = getStr(obj, "browser_info");
        e.wifiNetworks       = getStr(obj, "wifi_networks");
        e.bluetoothDevices   = getStr(obj, "bluetooth_devices");
        e.locationHistory    = getStr(obj, "location_history");
        e.callLogs           = getStr(obj, "call_logs");
        e.timeline           = getStr(obj, "timeline");
        e.behavioralObs      = getStr(obj, "behavioral_obs");
        e.communicationPatterns = getStr(obj, "communication_patterns");
        e.associates         = getStr(obj, "associates");
        e.organizations      = getStr(obj, "organizations");
        e.intelNotes         = getStr(obj, "intel_notes");
        e.isDraft            = "1".equals(getStr(obj, "is_draft"));
        e.isFavourite        = "1".equals(getStr(obj, "is_favourite"));
        e.createdAt          = getStr(obj, "created_at");

        // phones, emails, socials
        e.phones  = getArray(obj, "phones");
        e.emails  = getArray(obj, "emails");
        e.socials = getArray(obj, "socials");

        boolean isDraft = e.isDraft;
        long newId = db.saveEntry(e, isDraft);
        if (newId == -1) return;

        // Avatar copy
        String oldAvatarName = getStr(obj, "avatar_path");
        if (oldAvatarName != null && !oldAvatarName.isEmpty()) {
            File oldAvatar = new File(oldAvatarName);
            File srcAvatar = new File(tempDir, "avatars/" + oldAvatar.getName());
            if (srcAvatar.exists()) {
                File destDir = new File(context.getFilesDir(), "avatars");
                if (!destDir.exists()) destDir.mkdirs();
                File destAvatar = new File(destDir, "avatar_" + newId + ".jpg");
                copyFile(srcAvatar, destAvatar);
                // Update avatar path in DB
                android.content.ContentValues cv = new android.content.ContentValues();
                cv.put(DatabaseHelper.COL_AVATAR_PATH, destAvatar.getAbsolutePath());
                db.getWritableDatabase().update(
                    DatabaseHelper.TABLE_ENTRIES, cv,
                    DatabaseHelper.COL_ID + "=?",
                    new String[]{String.valueOf(newId)});
            }
        }

        // Attachment files copy
        List<String> oldFiles = getArray(obj, "files");
        if (oldFiles != null && !oldFiles.isEmpty()) {
            List<String> newPaths = new java.util.ArrayList<String>();
            for (String oldPath : oldFiles) {
                File oldFile = new File(oldPath);
                File srcFile = new File(tempDir,
                    "attachments/entry_" + getStr(obj, "id") + "/" + oldFile.getName());
                if (srcFile.exists()) {
                    File destDir = new File(
                        context.getFilesDir(), "attachments/entry_" + newId);
                    if (!destDir.exists()) destDir.mkdirs();
                    File destFile = new File(destDir, oldFile.getName());
                    copyFile(srcFile, destFile);
                    newPaths.add(destFile.getAbsolutePath());
                }
            }
            if (!newPaths.isEmpty()) db.saveFiles((int) newId, newPaths);
        }
    }
	
	private void importOutsideFiles(File tempDir,
									boolean mergeMode) throws Exception {
		File outsideDir = new File(tempDir, "outside");
		if (!outsideDir.exists()) return;

		File[] files = outsideDir.listFiles();
		if (files == null || files.length == 0) return;

		// Check existing files in merge mode.
		List<String> existingPaths = db.getFilesForEntry(0);
		List<String> existingNames = new java.util.ArrayList<String>();
		for (String p : existingPaths) {
			existingNames.add(new File(p).getName());
		}

		List<String> newPaths = new java.util.ArrayList<String>();
		for (File f : files) {
			//  Skip same name file in merge mode
			if (mergeMode && existingNames.contains(f.getName())) continue;

			File destDir = new File(context.getFilesDir(), "manual");
			if (!destDir.exists()) destDir.mkdirs();

			//  If there is a same name conflict, rename it.
			File dest = new File(destDir, f.getName());
			if (dest.exists()) {
				String name = f.getName();
				String base = name.contains(".") ?
					name.substring(0, name.lastIndexOf('.')) : name;
				String ext  = name.contains(".") ?
					name.substring(name.lastIndexOf('.')) : "";
				dest = new File(destDir, base + "_" + System.currentTimeMillis() + ext);
			}
			copyFile(f, dest);
			newPaths.add(dest.getAbsolutePath());
		}

		if (!newPaths.isEmpty()) {
			// Append instead of replacing saveFiles
			List<String> allPaths = new java.util.ArrayList<String>(existingPaths);
			allPaths.addAll(newPaths);
			db.saveFiles(0, allPaths);
		}
	}

    // FILE HELPERS
    // ════════════════════════════════════
    private void extractZip(File zipFile, File destDir) throws Exception {
        ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFile));
        ZipEntry entry;
        while ((entry = zis.getNextEntry()) != null) {
            File outFile = new File(destDir, entry.getName());
            outFile.getParentFile().mkdirs();
            FileOutputStream fos = new FileOutputStream(outFile);
            byte[] buf = new byte[4096];
            int len;
            while ((len = zis.read(buf)) > 0) fos.write(buf, 0, len);
            fos.close();
            zis.closeEntry();
        }
        zis.close();
    }

    private String readFile(File file) throws Exception {
        StringBuilder sb  = new StringBuilder();
        java.io.BufferedReader br = new java.io.BufferedReader(
            new java.io.FileReader(file));
        String line;
        while ((line = br.readLine()) != null) sb.append(line).append("\n");
        br.close();
        return sb.toString();
    }

    private void copyFile(File src, File dest) throws Exception {
        FileInputStream  in  = new FileInputStream(src);
        FileOutputStream out = new FileOutputStream(dest);
        byte[] buf = new byte[4096];
        int len;
        while ((len = in.read(buf)) > 0) out.write(buf, 0, len);
        in.close();
        out.close();
    }

    private void deleteDir(File dir) {
        if (dir.isDirectory()) {
            for (File child : dir.listFiles()) deleteDir(child);
        }
        dir.delete();
    }

    // JSON HELPERS
    // ════════════════════════════════════
    private String field(String key, String value) {
        return "      \"" + key + "\": \"" + escape(value) + "\",\n";
    }

    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    private String getStr(String json, String key) {
        String search = "\"" + key + "\"";
        int idx = json.indexOf(search);
        if (idx == -1) return "";
        int colon = json.indexOf(":", idx + search.length());
        if (colon == -1) return "";
        int valStart = json.indexOf("\"", colon + 1);
        if (valStart == -1) return "";
        int valEnd = valStart + 1;
        while (valEnd < json.length()) {
            if (json.charAt(valEnd) == '"' && json.charAt(valEnd - 1) != '\\') break;
            valEnd++;
        }
        return json.substring(valStart + 1, valEnd)
                   .replace("\\\"", "\"")
                   .replace("\\n", "\n")
                   .replace("\\\\", "\\");
    }

    private List<String> getArray(String json, String key) {
        List<String> list = new java.util.ArrayList<String>();
        String search = "\"" + key + "\"";
        int idx = json.indexOf(search);
        if (idx == -1) return list;
        int arrStart = json.indexOf("[", idx);
        if (arrStart == -1) return list;
        int arrEnd = json.indexOf("]", arrStart);
        if (arrEnd == -1) return list;
        String inner = json.substring(arrStart + 1, arrEnd).trim();
        if (inner.isEmpty()) return list;
        // Split by "," outside quotes
        int pos = 0;
        while (pos < inner.length()) {
            int start = inner.indexOf("\"", pos);
            if (start == -1) break;
            int end = start + 1;
            while (end < inner.length()) {
                if (inner.charAt(end) == '"' && inner.charAt(end - 1) != '\\') break;
                end++;
            }
            list.add(inner.substring(start + 1, end));
            pos = end + 1;
        }
        return list;
    }

    private int findMatchingBrace(String s, int openIdx) {
        int depth = 0;
        for (int i = openIdx; i < s.length(); i++) {
            if (s.charAt(i) == '{') depth++;
            else if (s.charAt(i) == '}') {
                depth--;
                if (depth == 0) return i;
            }
        }
        return -1;
    }
}
