package com.ar.osint;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class FileManager {

    private final Context context;

    // ── Folder names ──
    private static final String DIR_AVATARS     = "avatars";
    private static final String DIR_ATTACHMENTS = "attachments";
    private static final String DIR_MANUAL      = "manual";

    public FileManager(Context context) {
        this.context = context.getApplicationContext();
    }

    // AVATAR
    public String saveAvatar(Uri uri, int entryId, String oldAvatarPath) {
        if (uri == null) return "";

        // delete old avatar
        if (oldAvatarPath != null && !oldAvatarPath.isEmpty()) {
            deleteFile(oldAvatarPath);
        }

        File dir = getOrCreateDir(DIR_AVATARS);
        if (dir == null) return "";

        String ext = getExtFromUri(uri);
        File dest = new File(dir, "avatar_" + entryId + "." + ext);

        if (copyUriToFile(uri, dest)) return dest.getAbsolutePath();
        return "";
    }

    public String saveAvatarTemp(Uri uri) {
        if (uri == null) return "";
        File dir = getOrCreateDir(DIR_AVATARS);
        if (dir == null) return "";
        String ext = getExtFromUri(uri);
        File dest = new File(dir, "avatar_tmp_" + System.currentTimeMillis() + "." + ext);
        if (copyUriToFile(uri, dest)) return dest.getAbsolutePath();
        return "";
    }

    public String renameAvatarToEntryId(String tempPath, int entryId) {
        if (tempPath == null || tempPath.isEmpty()) return "";
        File src = new File(tempPath);
        if (!src.exists()) return tempPath;

        String ext = tempPath.contains(".") ?
            tempPath.substring(tempPath.lastIndexOf(".")) : ".jpg";
        File dest = new File(src.getParent(), "avatar_" + entryId + ext);

        // If it is old, delete it.
        if (dest.exists()) dest.delete();

        if (src.renameTo(dest)) return dest.getAbsolutePath();
        return tempPath;
    }

    // ===== ATTACHMENT =====
    // ════════════════════════════════════
    public String saveAttachment(Uri uri, int entryId) {
        if (uri == null) return "";

        File dir = getOrCreateDir(DIR_ATTACHMENTS + "/entry_" + entryId);
        if (dir == null) return "";

        String name = getFileName(uri);
        if (name == null || name.isEmpty()) name = "file_" + System.currentTimeMillis();

        // If it is a duplicate, give it a new name.
        File dest = new File(dir, name);
        if (dest.exists()) {
            String base = name.contains(".") ? name.substring(0, name.lastIndexOf(".")) : name;
            String ext  = name.contains(".") ? name.substring(name.lastIndexOf(".")) : "";
            dest = new File(dir, base + "_" + System.currentTimeMillis() + ext);
        }

        if (copyUriToFile(uri, dest)) return dest.getAbsolutePath();
        return "";
    }


    public String saveManualFile(Uri uri) {
        if (uri == null) return "";
        File dir = getOrCreateDir(DIR_MANUAL);
        if (dir == null) return "";

        String name = getFileName(uri);
        if (name == null || name.isEmpty()) name = "file_" + System.currentTimeMillis();

        File dest = new File(dir, name);
        if (dest.exists()) {
            String base = name.contains(".") ? name.substring(0, name.lastIndexOf(".")) : name;
            String ext  = name.contains(".") ? name.substring(name.lastIndexOf(".")) : "";
            dest = new File(dir, base + "_" + System.currentTimeMillis() + ext);
        }

        if (copyUriToFile(uri, dest)) return dest.getAbsolutePath();
        return "";
    }

    // DELETE
    // ════════════════════════════════════

    /** Single file delete */
    public void deleteFile(String path) {
        if (path == null || path.isEmpty()) return;
        File f = new File(path);
        if (f.exists()) f.delete();
    }

    /** Delete all attachments of the entry (including folders) */
    public void deleteEntryFiles(int entryId) {
        File dir = new File(getBaseDir(), DIR_ATTACHMENTS + "/entry_" + entryId);
        deleteDir(dir);
    }

    /** Delete avatar of entry */
    public void deleteAvatar(String avatarPath) {
        deleteFile(avatarPath);
    }

    // ===== PATH CHECK =====
    // ════════════════════════════════════
    public boolean isAppFile(String path) {
        if (path == null || path.isEmpty()) return false;
        return path.startsWith(getBaseDir().getAbsolutePath());
    }

    public boolean needsMigration(String path) {
        if (path == null || path.isEmpty()) return false;
        return path.startsWith("content://") || path.startsWith("file://");
    }

    // ===== PRIVATE HELPERS =====
    // ════════════════════════════════════
    private File getBaseDir() {
        return context.getFilesDir();
    }

    private File getOrCreateDir(String subPath) {
        File dir = new File(getBaseDir(), subPath);
        if (!dir.exists() && !dir.mkdirs()) return null;
        return dir;
    }

    private boolean copyUriToFile(Uri uri, File dest) {
        try {
            ContentResolver cr = context.getContentResolver();
            InputStream in = cr.openInputStream(uri);
            if (in == null) return false;
            OutputStream out = new FileOutputStream(dest);
            byte[] buf = new byte[4096];
            int len;
            while ((len = in.read(buf)) > 0) out.write(buf, 0, len);
            in.close();
            out.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void deleteDir(File dir) {
        if (dir == null || !dir.exists()) return;
        File[] files = dir.listFiles();
        if (files != null) for (File f : files) {
				if (f.isDirectory()) deleteDir(f);
				else f.delete();
			}
        dir.delete();
    }

    public String getFileName(Uri uri) {
        String result = null;
        try {
            ContentResolver cr = context.getContentResolver();
            Cursor c = cr.query(uri, null, null, null, null);
            if (c != null && c.moveToFirst()) {
                int idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) result = c.getString(idx);
                c.close();
            }
        } catch (Exception ignored) {}
        if (result == null && uri.getPath() != null) {
            result = uri.getPath();
            int cut = result.lastIndexOf('/');
            if (cut != -1) result = result.substring(cut + 1);
        }
        return result != null ? result : "file_" + System.currentTimeMillis();
    }

    private String getExtFromUri(Uri uri) {
        String name = getFileName(uri);
        if (name != null && name.contains("."))
            return name.substring(name.lastIndexOf(".") + 1).toLowerCase();
        try {
            String mime = context.getContentResolver().getType(uri);
            if (mime != null) {
                if (mime.contains("jpeg") || mime.contains("jpg")) return "jpg";
                if (mime.contains("png"))  return "png";
                if (mime.contains("webp")) return "webp";
            }
        } catch (Exception ignored) {}
        return "jpg";
    }
	
	public String saveAttachmentFromFile(File src, int entryId) {
		if (src == null || !src.exists()) return "";
		File dir = getOrCreateDir(DIR_ATTACHMENTS + "/entry_" + entryId);
		if (dir == null) return "";
		File dest = new File(dir, src.getName());
		if (dest.exists()) dest = new File(dir, 
										   System.currentTimeMillis() + "_" + src.getName());
		try {
			java.io.FileInputStream in = new java.io.FileInputStream(src);
			java.io.FileOutputStream out = new java.io.FileOutputStream(dest);
			byte[] buf = new byte[4096];
			int len;
			while ((len = in.read(buf)) > 0) out.write(buf, 0, len);
			in.close(); out.close();
			return dest.getAbsolutePath();
		} catch (Exception e) { e.printStackTrace(); return ""; }
	}
}
