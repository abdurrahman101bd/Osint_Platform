package com.ar.osint;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

public class QuickUploadActivity extends Activity {

    private static final int REQ_PICK = 201;
    private DatabaseHelper db;
    private FileManager fileManager;
	private boolean pickerOpened = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db          = DatabaseHelper.getInstance(this);
        fileManager = new FileManager(this);
        openFilePicker();
    }

    private void openFilePicker() {
		pickerOpened = true;
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.setType("*/*");
        i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        startActivityForResult(
            Intent.createChooser(i, "Select Files"), REQ_PICK);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);

        if (req == REQ_PICK && res == RESULT_OK && data != null) {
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
                // Merge existing files + new files
                List<String> existing = db.getFilesForEntry(0);
                List<String> allPaths = new ArrayList<String>(existing);
                allPaths.addAll(paths);
                db.saveFiles(0, allPaths);
                Toast.makeText(this,
							   paths.size() + " file(s) added",
							   Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this,
							   "Failed to add files",
							   Toast.LENGTH_SHORT).show();
            }
        }
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (pickerOpened) finish();
    }
                      }
