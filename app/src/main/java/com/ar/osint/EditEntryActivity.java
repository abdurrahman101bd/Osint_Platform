package com.ar.osint;

import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.*;
import java.util.ArrayList;
import java.util.List;
import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.graphics.drawable.ColorDrawable;
import android.content.Intent;
import android.net.Uri;
import java.io.File;
import android.os.Build;
import android.graphics.*;
import android.provider.MediaStore;
import android.content.ContentValues;

public class EditEntryActivity extends BaseActivity {

    public static final String EXTRA_ENTRY_ID = "entry_id";

	private FileManager fileManager;
	private ImageView   avatarImageEdit;
	private LinearLayout attachedFilesContainer;
	private List<String> currentFilePaths = new ArrayList<String>();
	private static final int REQ_AVATAR_CAMERA  = 201;
	private static final int REQ_AVATAR_GALLERY = 202;
	private static final int REQ_FILE           = 203;
    private int            entryId    = -1;
    private Entry          entry;
    private DatabaseHelper db;
    private boolean        isEditMode = true;

    // ── Spinners ──
    private Spinner spinnerTargetType, spinnerGender, spinnerRisk, spinnerBloodGroup;
    private Spinner spinnerEducation, spinnerInstitutionType, spinnerEmployment;
    private Spinner spinnerFinancialRisk, spinnerLegalStatus;
    
    // ── Dynamic containers ──
    private LinearLayout phoneContainer, emailContainer, socialContainer;

    // ── All EditTexts — match activity_main.xml IDs ──
    private EditText inputFullName, inputUsername, inputAliases, inputProfileId;
    private EditText inputNid, inputDob, inputAge, inputNationality, inputLanguages;
    private EditText inputHeight, inputWeight, inputHair, inputEye, inputSkin;
    private EditText inputMarks, inputMarital, inputSpouse;
    private EditText inputCountry, inputCity, inputStreet, inputZip;
    private EditText inputCurrentAddress, inputPermanentAddress, inputCoords, inputFreqLocations;
    private EditText inputFamilyData;
    private EditText inputInstitution, inputPassingYear, inputDegree, inputResult, inputCertifications;
    private EditText inputCompany, inputJobTitle, inputEmpStart, inputIncome, inputEmpHistory, inputBusiness;
    private EditText inputOfficeAddress;
    private EditText inputBank, inputMfs, inputIncomeSource, inputTin, inputLoan, inputFinancialNotes;
    private EditText inputCriminal, inputCourt, inputImmigration, inputLegalNotes;
    private EditText inputPrimarySocial, inputAllSocial, inputUsernames, inputForumHandles;
    private EditText inputVehicles, inputRealEstate, inputInsurance;
    private EditText inputDevice, inputIp, inputDeviceIds, inputCallLogs;
    private EditText inputTimeline, inputBehavior, inputAssociates, inputIntelNotes;

    private ImageView btnToggleMode;
    private Button   btnUpdate;

    // ── Spinner data ──
    private final String[] TYPES        = {"Select", "Normal", "Target"};
    private final String[] GENDERS      = {"Select", "Unknown", "Male", "Female", "Transgender", "Other"};
	private final String[] RISK_LEVELS  = {"Select", "Unknown", "Low","Medium","High"};
    private final String[] BLOOD        = {"Unknown", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
    private final String[] EDUCATION    = {"Unknown","No Education","Primary","Secondary (SSC)",
                                           "Higher Secondary (HSC)","Diploma","Bachelor's","Master's","PhD","Other"};
    private final String[] INST_TYPES   = {"Unknown", "Public","Private","NGO","Madrasa","Other"};
    private final String[] EMPLOYMENT   = {"Unknown","Employed","Self-Employed","Business Owner",
                                           "Unemployed","Student","Retired","Other"};
    private final String[] FIN_RISK     = {"Unknown", "Low","Medium","High"};
    private final String[] LEGAL_STATUS = {"Unknown", "Clean","Under Investigation","Arrested","Convicted",
                                           "On Probation","Wanted"};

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
        setContentView(R.layout.activity_edit_entry);
		getWindow().setSoftInputMode(
			WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);

        db      = DatabaseHelper.getInstance(this);
		fileManager = new FileManager(this);
        entryId = getIntent().getIntExtra(EXTRA_ENTRY_ID, -1);

        bindViews();
        setupSpinners();
        setupDatePickers();

        // Back
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
				hideKeyboard();
				saveEntry();
				finish();
			}
        });

        // Toggle preview/edit
        btnToggleMode = (ImageView) findViewById(R.id.btnSaveUpdate);
        btnToggleMode.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                hideKeyboard();
                setEditMode(!isEditMode);
            }
        });

        // Update button
        btnUpdate = (Button) findViewById(R.id.btnUpdate);
        btnUpdate.setFocusable(false);
        btnUpdate.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                hideKeyboard();
                saveEntry();
            }
        });
		
		findViewById(R.id.btnCancel).setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					finish();
				}
			});

        // Add phone/email/social
        setupAddButtons();

        loadEntry();
        setEditMode(true);
    }

    // ===== BIND VIEWS =====   
    private void bindViews() {
        // Spinners
        spinnerTargetType      = (Spinner) findViewById(R.id.spinnerTargetType);
        spinnerGender          = (Spinner) findViewById(R.id.spinnerGender);
		spinnerRisk            = (Spinner) findViewById(R.id.spinnerRisk);
        spinnerBloodGroup      = (Spinner) findViewById(R.id.spinnerBloodGroup);
        spinnerEducation       = (Spinner) findViewById(R.id.spinnerEducation);
        spinnerInstitutionType = (Spinner) findViewById(R.id.spinnerInstitutionType);
        spinnerEmployment      = (Spinner) findViewById(R.id.spinnerEmployment);
        spinnerFinancialRisk   = (Spinner) findViewById(R.id.spinnerFinancialRisk);
        spinnerLegalStatus     = (Spinner) findViewById(R.id.spinnerLegalStatus);        

        // Containers
        phoneContainer  = (LinearLayout) findViewById(R.id.phoneContainer);
        emailContainer  = (LinearLayout) findViewById(R.id.emailContainer);
        socialContainer = (LinearLayout) findViewById(R.id.socialContainer);

        // Section 1
        inputFullName  = et(R.id.inputFullName);
        inputUsername  = et(R.id.inputUsername);
        inputAliases   = et(R.id.inputAliases);
        inputProfileId = et(R.id.inputProfileId);
        // Section 2
        inputNid         = et(R.id.inputNid);
        inputDob         = et(R.id.inputDob);
        inputAge         = et(R.id.inputAge);
        inputNationality = et(R.id.inputNationality);
        inputLanguages   = et(R.id.inputLanguages);
        inputHeight      = et(R.id.inputHeight);
        inputWeight      = et(R.id.inputWeight);
        inputHair        = et(R.id.inputHair);
        inputEye         = et(R.id.inputEye);
        inputSkin        = et(R.id.inputSkin);
        inputMarks       = et(R.id.inputMarks);
        inputMarital     = et(R.id.inputMarital);
        inputSpouse      = et(R.id.inputSpouse);
        // Section 4
        inputCountry          = et(R.id.inputCountry);
        inputCity             = et(R.id.inputCity);
        inputStreet           = et(R.id.inputStreet);
        inputZip              = et(R.id.inputZip);
        inputCurrentAddress   = et(R.id.inputCurrentAddress);
        inputPermanentAddress = et(R.id.inputPermanentAddress);
        inputCoords           = et(R.id.inputCoords);
        inputFreqLocations    = et(R.id.inputFreqLocations);
        // Section 5
        inputFamilyData = et(R.id.inputFamilyData);
        // Section 6
        inputInstitution    = et(R.id.inputInstitution);
        inputPassingYear    = et(R.id.inputPassingYear);
        inputDegree         = et(R.id.inputDegree);
        inputResult         = et(R.id.inputResult);
        inputCertifications = et(R.id.inputCertifications);
        // Section 7
        inputCompany       = et(R.id.inputCompany);
        inputJobTitle      = et(R.id.inputJobTitle);
        inputEmpStart      = et(R.id.inputEmpStart);
        inputIncome        = et(R.id.inputIncome);
        inputEmpHistory    = et(R.id.inputEmpHistory);
        inputBusiness      = et(R.id.inputBusiness);
        inputOfficeAddress = et(R.id.inputOfficeAddress);
        // Section 8
        inputBank           = et(R.id.inputBank);
        inputMfs            = et(R.id.inputMfs);
        inputIncomeSource   = et(R.id.inputIncomeSource);
        inputTin            = et(R.id.inputTin);
        inputLoan           = et(R.id.inputLoan);
        inputFinancialNotes = et(R.id.inputFinancialNotes);
        // Section 9
        inputCriminal    = et(R.id.inputCriminal);
        inputCourt       = et(R.id.inputCourt);
        inputImmigration = et(R.id.inputImmigration);
        inputLegalNotes  = et(R.id.inputLegalNotes);
        // Section 10
        inputPrimarySocial = et(R.id.inputPrimarySocial);
        inputAllSocial     = et(R.id.inputAllSocial);
        inputUsernames     = et(R.id.inputUsernames);
        inputForumHandles  = et(R.id.inputForumHandles);
        // Section 11
        inputVehicles   = et(R.id.inputVehicles);
        inputRealEstate = et(R.id.inputRealEstate);
        inputInsurance  = et(R.id.inputInsurance);
        // Section 12
        inputDevice    = et(R.id.inputDevice);
        inputIp        = et(R.id.inputIp);
        inputDeviceIds = et(R.id.inputDeviceIds);
        inputCallLogs  = et(R.id.inputCallLogs);
        // Section 13
        inputTimeline   = et(R.id.inputTimeline);
        inputBehavior   = et(R.id.inputBehavior);
        inputAssociates = et(R.id.inputAssociates);
        inputIntelNotes = et(R.id.inputIntelNotes);
		avatarImageEdit        = (ImageView)    findViewById(R.id.avatarImage);
		attachedFilesContainer = (LinearLayout) findViewById(R.id.attachedFilesContainer);
    }

    private EditText et(int id) { return (EditText) findViewById(id); }

    // ===== SETUP DATE PICKERS =====
    private void setupDatePickers() {
        // DOB date picker
        if (inputDob != null) {
            inputDob.setFocusable(false);
            inputDob.setFocusableInTouchMode(false);
            inputDob.setClickable(true);
            inputDob.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (isEditMode) showDatePickerFor(inputDob, true);
                }
            });
        }

        // Employment Start — year only picker
        if (inputEmpStart != null) {
            inputEmpStart.setFocusable(false);
            inputEmpStart.setFocusableInTouchMode(false);
            inputEmpStart.setClickable(true);
            inputEmpStart.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (isEditMode) showYearPickerFor(inputEmpStart);
                }
            });
        }
		
		if (inputPassingYear != null) {
			inputPassingYear.setFocusable(false);
			inputPassingYear.setFocusableInTouchMode(false);
			inputPassingYear.setClickable(true);
			inputPassingYear.setOnClickListener(new View.OnClickListener() {
					public void onClick(View v) {
						if (isEditMode) showYearPickerFor(inputPassingYear);
					}
				});
		}
    }

    // ===== CUSTOM DATE PICKER (DD/MM/YYYY) =====
    private void showDatePickerFor(final EditText targetField, final boolean calcAge) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.date_picker_dialog, null);
        builder.setView(dialogView);

        final AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialog.show();

        final NumberPicker dayPicker   = (NumberPicker) dialogView.findViewById(R.id.numberPickerDay);
        final NumberPicker monthPicker = (NumberPicker) dialogView.findViewById(R.id.numberPickerMonth);
        final NumberPicker yearPicker  = (NumberPicker) dialogView.findViewById(R.id.numberPickerYear);

        int whiteColor   = android.graphics.Color.WHITE;
        int primaryColor = android.graphics.Color.parseColor("#38bdf8");
        setNumberPickerTextColor(dayPicker,   whiteColor);
        setNumberPickerTextColor(monthPicker, whiteColor);
        setNumberPickerTextColor(yearPicker,  whiteColor);
        setNumberPickerDividerColor(dayPicker,   primaryColor);
        setNumberPickerDividerColor(monthPicker, primaryColor);
        setNumberPickerDividerColor(yearPicker,  primaryColor);

        dayPicker.setMinValue(1);
        dayPicker.setMaxValue(31);
        monthPicker.setMinValue(1);
        monthPicker.setMaxValue(12);
        int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
        yearPicker.setMinValue(1900);
        yearPicker.setMaxValue(currentYear);

        // Pre-fill with existing value or today
        String existing = targetField.getText().toString().trim();
        if (!existing.isEmpty()) {
            try {
                String[] parts = existing.split("/");
                if (parts.length == 3) {
                    dayPicker.setValue(Integer.parseInt(parts[0]));
                    monthPicker.setValue(Integer.parseInt(parts[1]));
                    yearPicker.setValue(Integer.parseInt(parts[2]));
                }
            } catch (Exception e) {
                setPickersToToday(dayPicker, monthPicker, yearPicker);
            }
        } else {
            setPickersToToday(dayPicker, monthPicker, yearPicker);
        }

        // Adjust day max on month/year change
        monthPicker.setOnValueChangedListener(new NumberPicker.OnValueChangeListener() {
            public void onValueChange(NumberPicker p, int o, int n) {
                int max = getDaysInMonth(n, yearPicker.getValue());
                if (dayPicker.getValue() > max) dayPicker.setValue(max);
                dayPicker.setMaxValue(max);
            }
        });
        yearPicker.setOnValueChangedListener(new NumberPicker.OnValueChangeListener() {
            public void onValueChange(NumberPicker p, int o, int n) {
                int max = getDaysInMonth(monthPicker.getValue(), n);
                if (dayPicker.getValue() > max) dayPicker.setValue(max);
                dayPicker.setMaxValue(max);
            }
        });
		
		dialogView.findViewById(R.id.btnDateClear).setOnClickListener(
			new View.OnClickListener() {
				public void onClick(View v) {
					inputDob.setText("");
					inputAge.setText("");
					dialog.dismiss();
				}
			});

        // Cancel
        dialogView.findViewById(R.id.btnDateCancel).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { dialog.dismiss(); }
        });

        // Set
        dialogView.findViewById(R.id.btnDateSet).setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                int day   = dayPicker.getValue();
                int month = monthPicker.getValue();
                int year  = yearPicker.getValue();
                targetField.setText(String.format("%02d/%02d/%04d", day, month, year));
                // Age auto-calculate only for DOB
                if (calcAge && inputAge != null) {
                    int nowYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
                    inputAge.setText(String.valueOf(nowYear - year));
                }
                dialog.dismiss();
            }
        });
    }

    // ===== YEAR ONLY PICKER (Employment Start) =====
    private void showYearPickerFor(final EditText targetField) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = new LinearLayout(this);

        // Build simple dialog with single NumberPicker
        final LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(24), dp(20), dp(24), dp(20));
        layout.setBackgroundResource(R.drawable.bg_card);

        TextView title = new TextView(this);
        title.setText("Select Year");
        title.setTextColor(0xFFe6edf3);
        title.setTextSize(18);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setGravity(android.view.Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT);
        titleParams.bottomMargin = dp(16);
        title.setLayoutParams(titleParams);
        layout.addView(title);

        final NumberPicker yearPicker = new NumberPicker(this);
        int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
        yearPicker.setMinValue(1950);
        yearPicker.setMaxValue(currentYear);

        // Pre-fill
        String existing = targetField.getText().toString().trim();
        try {
            int y = Integer.parseInt(existing);
            if (y >= 1950 && y <= currentYear) yearPicker.setValue(y);
            else yearPicker.setValue(currentYear);
        } catch (Exception e) {
            yearPicker.setValue(currentYear);
        }

        setNumberPickerTextColor(yearPicker, android.graphics.Color.WHITE);
        setNumberPickerDividerColor(yearPicker, android.graphics.Color.parseColor("#38bdf8"));

        LinearLayout.LayoutParams pickerParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT);
        pickerParams.bottomMargin = dp(20);
        yearPicker.setLayoutParams(pickerParams);
        layout.addView(yearPicker);

        // Buttons row
        LinearLayout btnRow = new LinearLayout(this);
		btnRow.setOrientation(LinearLayout.HORIZONTAL);
		btnRow.setGravity(android.view.Gravity.CENTER);
		btnRow.setLayoutParams(new LinearLayout.LayoutParams(
								   LinearLayout.LayoutParams.MATCH_PARENT,
								   LinearLayout.LayoutParams.WRAP_CONTENT));

        builder.setView(layout);
        final AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));

		// Clear button
		Button btnClear = new Button(this);
		btnClear.setText("Clear");
		btnClear.setTextColor(0xFFef4444);
		btnClear.setTextSize(14);
		btnClear.setBackgroundResource(R.drawable.bg_filter_danger);
		LinearLayout.LayoutParams clearParams = new LinearLayout.LayoutParams(0, dp(48), 1f);
		clearParams.rightMargin = dp(8);
		btnClear.setLayoutParams(clearParams);
		btnClear.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					targetField.setText("");
					dialog.dismiss();
				}
			});
		btnRow.addView(btnClear);
		
        // Cancel button
        Button btnCancel = new Button(this);
        btnCancel.setText("Cancel");
        btnCancel.setTextColor(0xFF8b949e);
        btnCancel.setTextSize(14);
        btnCancel.setBackgroundResource(R.drawable.bg_btn_outline);
        LinearLayout.LayoutParams cancelParams = new LinearLayout.LayoutParams(0, dp(48), 1f);
        cancelParams.rightMargin = dp(8);
        btnCancel.setLayoutParams(cancelParams);
        btnCancel.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { dialog.dismiss(); }
        });
        btnRow.addView(btnCancel);

        // Set button
        Button btnSet = new Button(this);
        btnSet.setText("Set");
        btnSet.setTextColor(0xFF0d1117);
        btnSet.setTextSize(14);
        btnSet.setTypeface(null, android.graphics.Typeface.BOLD);
        btnSet.setBackgroundResource(R.drawable.bg_btn_primary);
        btnSet.setLayoutParams(new LinearLayout.LayoutParams(0, dp(48), 1f));
        btnSet.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                targetField.setText(String.valueOf(yearPicker.getValue()));
                dialog.dismiss();
            }
        });
        btnRow.addView(btnSet);

        layout.addView(btnRow);
        dialog.show();
    }

    // ===== SPINNERS =====
    // ════════════════════════════════════
    private void setupSpinners() {
        setSpinner(spinnerTargetType,      TYPES);
        setSpinner(spinnerGender,          GENDERS);
		setSpinner(spinnerRisk,            RISK_LEVELS);
        setSpinner(spinnerBloodGroup,      BLOOD);
        setSpinner(spinnerEducation,       EDUCATION);
        setSpinner(spinnerInstitutionType, INST_TYPES);
        setSpinner(spinnerEmployment,      EMPLOYMENT);
        setSpinner(spinnerFinancialRisk,   FIN_RISK);
        setSpinner(spinnerLegalStatus,     LEGAL_STATUS);      
    }

    private void setSpinner(Spinner s, String[] items) {
        if (s == null) return;
        ArrayAdapter<String> a = new ArrayAdapter<String>(
            this, R.layout.spinner_item, items);
        a.setDropDownViewResource(R.layout.spinner_dropdown_item);
        s.setAdapter(a);
    }

    private void selectSpinner(Spinner s, String[] items, String val) {
        if (s == null || val == null) return;
        for (int i = 0; i < items.length; i++) {
            if (items[i].equalsIgnoreCase(val)) { s.setSelection(i); return; }
        }
    }

    // ===== ADD BUTTONS =====
    // ════════════════════════════════════
    private void setupAddButtons() {
        View btnPhone = findViewById(R.id.btnAddPhone);
        if (btnPhone != null) {
            btnPhone.setFocusable(false);
            btnPhone.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (isEditMode) addTextField(phoneContainer, "+880...", android.text.InputType.TYPE_CLASS_PHONE);
                }
            });
        }
        View btnEmail = findViewById(R.id.btnAddEmail);
        if (btnEmail != null) {
            btnEmail.setFocusable(false);
            btnEmail.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (isEditMode) addTextField(emailContainer, "example@mail.com", android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
                }
            });
        }
        View btnSocial = findViewById(R.id.btnAddSocial);
        if (btnSocial != null) {
            btnSocial.setFocusable(false);
            btnSocial.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (isEditMode) addSocialRow("", "");
                }
            });
        }
		
		
		// Add Files button
		View btnAddFiles = findViewById(R.id.btnAddFiles);
		if (btnAddFiles != null)
			btnAddFiles.setOnClickListener(new View.OnClickListener() {
					public void onClick(View v) {
						if (!isEditMode) return;
						Intent i = new Intent(Intent.ACTION_GET_CONTENT);
						i.setType("*/*");
						i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
						startActivityForResult(Intent.createChooser(i, "Attach Files"), REQ_FILE);
					}
				});

		// Clear All button
		View btnClearAll = findViewById(R.id.btnClearAllFiles);
		if (btnClearAll != null)
			btnClearAll.setOnClickListener(new View.OnClickListener() {
					public void onClick(View v) {
						showConfirmDialog(
							"Clear All Files",
							"All attached files for this entry will be deleted.",
							"Delete All",
							0xFFef4444,
							new ConfirmCallback() {
								public void onConfirm() {
									for (String p : currentFilePaths) {
										fileManager.deleteFile(p);
									}
									db.deleteFilesForEntry(entry.id);
									currentFilePaths.clear();
									if (attachedFilesContainer != null) {
										attachedFilesContainer.removeAllViews();
										attachedFilesContainer.setVisibility(View.GONE);
									}
									setVisibility(R.id.txtNoFiles, View.VISIBLE);
									setVisibility(R.id.btnClearAllFiles, View.GONE);
								}
							}
						);
					}
				});
		setupAvatarButtons();
    }
	
	
	private void setupAvatarButtons() {
		View btnCam = findViewById(R.id.btnAvatarCamera);
		if (btnCam != null)
			btnCam.setOnClickListener(new View.OnClickListener() {
					public void onClick(View v) {
						if (!isEditMode) return;
						Intent i = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
						startActivityForResult(i, REQ_AVATAR_CAMERA);
					}
				});

		View btnGal = findViewById(R.id.btnAvatarGallery);
		if (btnGal != null)
			btnGal.setOnClickListener(new View.OnClickListener() {
					public void onClick(View v) {
						if (!isEditMode) return;
						Intent i = new Intent(Intent.ACTION_PICK);
						i.setType("image/*");
						startActivityForResult(i, REQ_AVATAR_GALLERY);
					}
				});

		// Avatar click → full screen preview
		if (avatarImageEdit != null)
			avatarImageEdit.setOnClickListener(new View.OnClickListener() {
					public void onClick(View v) {
						if (entry != null && entry.avatarPath != null && !entry.avatarPath.isEmpty())
							showAvatarPreview(entry.avatarPath);
					}
				});
	}
	
	private void showAvatarPreview(String path) {
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		View dialogView = getLayoutInflater().inflate(R.layout.image_preview_dialog, null);
		ImageView img = (ImageView) dialogView.findViewById(R.id.previewImage);
		try {
			android.graphics.Bitmap bmp = android.graphics.BitmapFactory.decodeFile(path);
			if (bmp != null) img.setImageBitmap(bmp);
		} catch (Exception e) { e.printStackTrace(); }

		builder.setView(dialogView);
		final AlertDialog dialog = builder.create();
		dialog.getWindow().setBackgroundDrawable(
			new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
		dialog.show();

		dialogView.findViewById(R.id.btnClosePreview).setOnClickListener(
			new View.OnClickListener() {
				public void onClick(View v) { dialog.dismiss(); }
			});

		// Delete button — edit mode 
		View btnDelete = dialogView.findViewById(R.id.btnDeletePreview);
		if (btnDelete != null) {
			btnDelete.setVisibility(isEditMode ? View.VISIBLE : View.GONE);
			btnDelete.setOnClickListener(new View.OnClickListener() {
					public void onClick(View v) {
						dialog.dismiss();
						showConfirmDialog(
							"Delete Avatar",
							"This profile photo will be removed.",
							"Delete",
							0xFFef4444,
							new ConfirmCallback() {
								public void onConfirm() {
									fileManager.deleteAvatar(entry.avatarPath);
									entry.avatarPath = "";
									if (avatarImageEdit != null)
										avatarImageEdit.setImageResource(R.drawable.ic_avatar);
										avatarImageEdit.setBackgroundResource(R.drawable.bg_splash_logo);
								}
							}
						);
					}
				});
		}
	}
	

    // ===== LOAD =====
    // ════════════════════════════════════
    private void loadEntry() {
        if (entryId == -1) { finish(); return; }
        entry = db.getEntry(entryId);
        if (entry == null) { finish(); return; }

        // Section 1
        setText(inputFullName,  entry.fullName);
        setText(inputUsername,  entry.username);
        setText(inputAliases,   entry.aliases);
        setText(inputProfileId, entry.profileId);
        selectSpinner(spinnerTargetType, TYPES,   entry.type);
        selectSpinner(spinnerGender,     GENDERS, entry.gender);
		selectSpinner(spinnerRisk,    RISK_LEVELS, entry.riskLevel);
        // Section 2
        setText(inputNid,         entry.nid);
        setText(inputDob,         entry.dob);
        setText(inputAge,         entry.age);
        setText(inputNationality, entry.nationality);
        setText(inputLanguages,   entry.languages);
        setText(inputHeight,      entry.height);
        setText(inputWeight,      entry.weight);
        setText(inputHair,        entry.hairColor);
        setText(inputEye,         entry.eyeColor);
        setText(inputSkin,        entry.skinTone);
        setText(inputMarks,       entry.marks);
        setText(inputMarital,     entry.maritalStatus);
        setText(inputSpouse,      entry.spouse);
        selectSpinner(spinnerBloodGroup, BLOOD, entry.bloodGroup);
        // Section 3: phones
        loadListIntoContainer(phoneContainer, entry.phones, "+880...", android.text.InputType.TYPE_CLASS_PHONE);
        loadListIntoContainer(emailContainer, entry.emails, "example@mail.com", android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        // socials — "Platform|URL" pairs
        if (entry.socials != null) {
            for (String s : entry.socials) {
                int sep = s.indexOf('|');
                String plat = sep >= 0 ? s.substring(0, sep) : s;
                String url  = sep >= 0 ? s.substring(sep + 1) : "";
                addSocialRow(plat, url);
            }
        }
        // Section 4
        setText(inputCountry,          entry.country);
        setText(inputCity,             entry.city);
        setText(inputStreet,           entry.street);
        setText(inputZip,              entry.zipCode);
        setText(inputCurrentAddress,   entry.currentAddress);
        setText(inputPermanentAddress, entry.permanentAddress);
        setText(inputCoords,           entry.coordinates);
        setText(inputFreqLocations,    entry.frequentLocations);
        // Section 5
        setText(inputFamilyData, entry.familyData);
        // Section 6
        setText(inputInstitution,    entry.institution);
        setText(inputPassingYear,    entry.passingYear);
        setText(inputDegree,         entry.degree);
        setText(inputResult,         entry.result);
        setText(inputCertifications, entry.certifications);
        selectSpinner(spinnerEducation,       EDUCATION,  entry.educationLevel);
        selectSpinner(spinnerInstitutionType, INST_TYPES, entry.institutionType);
        // Section 7
        setText(inputCompany,       entry.company);
        setText(inputJobTitle,      entry.jobTitle);
        setText(inputEmpStart,      entry.employmentStart);
        setText(inputIncome,        entry.income);
        setText(inputEmpHistory,    entry.employmentHistory);
        setText(inputBusiness,      entry.businessOwnership);
        setText(inputOfficeAddress, entry.officeAddress);
        selectSpinner(spinnerEmployment, EMPLOYMENT, entry.employmentStatus);
        // Section 8
        setText(inputBank,           entry.bankDetails);
        setText(inputMfs,            entry.mfsAccounts);
        setText(inputIncomeSource,   entry.incomeSource);
        setText(inputTin,            entry.tin);
        setText(inputLoan,           entry.loanInfo);
        setText(inputFinancialNotes, entry.financialNotes);
        selectSpinner(spinnerFinancialRisk, FIN_RISK, entry.financialRisk);
        // Section 9
        setText(inputCriminal,    entry.criminalRecord);
        setText(inputCourt,       entry.courtCases);
        setText(inputImmigration, entry.immigrationRecord);
        setText(inputLegalNotes,  entry.legalNotes);
        selectSpinner(spinnerLegalStatus, LEGAL_STATUS, entry.legalStatus);
        // Section 10
        setText(inputPrimarySocial, entry.primarySocial);
        setText(inputAllSocial,     entry.allSocialProfiles);
        setText(inputUsernames,     entry.platformUsernames);
        setText(inputForumHandles,  entry.forumHandles);
        // Section 11
        setText(inputVehicles,   entry.vehicles);
        setText(inputRealEstate, entry.realEstate);
        setText(inputInsurance,  entry.insurance);
        // Section 12
        setText(inputDevice,    entry.primaryDevice);
        setText(inputIp,        entry.ipAddresses);
        setText(inputDeviceIds, entry.deviceIds);
        setText(inputCallLogs,  entry.callLogs);
        // Section 13
        setText(inputTimeline,   entry.timeline);
        setText(inputBehavior,   entry.behavioralObs);
        setText(inputAssociates, entry.associates);
        setText(inputIntelNotes, entry.intelNotes);
        
		// Avatar load
		if (avatarImageEdit != null) {
			if (entry.avatarPath != null && !entry.avatarPath.isEmpty()) {
				ImageUtils.setCircularImageFromPath(avatarImageEdit, entry.avatarPath);
				avatarImageEdit.setBackgroundResource(R.drawable.bg_avatar);
			} else {
				avatarImageEdit.setImageResource(R.drawable.ic_avatar);
				avatarImageEdit.setBackgroundResource(R.drawable.bg_splash_logo);
			}
		}

	// Files load
		loadAttachedFiles();
    }
	
	private void loadAttachedFiles() {
		if (attachedFilesContainer == null) return;
		attachedFilesContainer.removeAllViews();
		currentFilePaths.clear();

		List<String> files = db.getFilesForEntry(entry.id);
		if (files == null || files.isEmpty()) {
			attachedFilesContainer.setVisibility(View.GONE);
			return;
		}
		attachedFilesContainer.setVisibility(View.VISIBLE);
		for (String path : files) {
			currentFilePaths.add(path);
			String name = path.contains("/") ?
				path.substring(path.lastIndexOf("/") + 1) : path;
			addFileBox(path, name);
		}
		View noFiles = findViewById(R.id.txtNoFiles);
		if (noFiles != null)
			noFiles.setVisibility(files == null || files.isEmpty() ? View.VISIBLE : View.GONE);
		setVisibility(R.id.txtNoFiles,
					  files == null || files.isEmpty() ? View.VISIBLE : View.GONE);
		setVisibility(R.id.btnClearAllFiles,
					  files != null && !files.isEmpty() ? View.VISIBLE : View.GONE);
	}
	
	
	private void addFileBox(final String path, final String name) {
		if (attachedFilesContainer == null) return;

		final LinearLayout box = new LinearLayout(this);
		box.setOrientation(LinearLayout.VERTICAL);
		box.setBackgroundResource(R.drawable.bg_card);
		box.setGravity(android.view.Gravity.CENTER);
		LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(dp(90), dp(90));
		bp.rightMargin = dp(8);
		bp.bottomMargin = dp(8);
		box.setLayoutParams(bp);
		box.setPadding(dp(2), dp(2), dp(2), dp(2));
		
		String ext = name.contains(".") ?
			name.substring(name.lastIndexOf(".") + 1).toLowerCase() : "";
		final boolean isImage = ext.matches("jpg|jpeg|png|gif|webp|bmp|svg");
		final String fileType = getFileTypeFromExt(ext);
		
		ImageView iconView = new ImageView(this);
		iconView.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
		iconView.setScaleType(ImageView.ScaleType.CENTER_CROP);
		
		
		if ("photo".equals(fileType)) {
			box.setBackgroundResource(0);
			iconView.setLayoutParams(new LinearLayout.LayoutParams(
										 LinearLayout.LayoutParams.MATCH_PARENT,
										 LinearLayout.LayoutParams.MATCH_PARENT));
		} else {
			iconView.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
		}

		// Icon / preview
		
		if ("photo".equals(fileType)) {
			iconView.setImageResource(R.drawable.ic_image);
			iconView.setColorFilter(0xFF38bdf8,
									android.graphics.PorterDuff.Mode.SRC_IN);
			final android.widget.ImageView finalIcon = iconView;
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
			setFileIcon(iconView, path);
		}
		
		box.addView(iconView);

		// File name (truncated)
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

		// Click → preview (With delete option in edit mode)
		box.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					if (isEditMode) {
						showFileOptions(path, name, box);
					} else {
						// View mode — open directly
						if ("photo".equals(fileType)) showImagePreview(path);
						else if ("audio".equals(fileType)) showAudioPlayer(path, name);
						else if ("video".equals(fileType)) showVideoPlayer(path, name);
						else if ("text".equals(fileType) || "code".equals(fileType))
							showTextViewer(path, name);
						else openFile(path);
					}
				}
			});

		attachedFilesContainer.addView(box);
	}
	
	private void showFileOptions(final String path, final String name,
								 final LinearLayout box) {
		String ext = name.contains(".") ?
			name.substring(name.lastIndexOf(".") + 1).toLowerCase() : "";
		final String fileType = getFileTypeFromExt(ext);

		showFileOptionsDialog(
			name, true, true, false, true,
			new OptionsCallback() {
				public void onPreview() {
					if ("photo".equals(fileType)) showImagePreview(path);
					else if ("audio".equals(fileType)) showAudioPlayer(path, name);
					else if ("video".equals(fileType)) showVideoPlayer(path, name);
					else if ("text".equals(fileType) || "code".equals(fileType))
						showTextViewer(path, name);
					else openFile(path);
				}
				public void onOpenWith() { openFile(path); }
				public void onDownload() {}
				public void onRemove() {
					showConfirmDialog(
						"Delete File",
						"\"" + name + "\" will be permanently deleted.",
						"Delete", 0xFFef4444,
						new ConfirmCallback() {
							public void onConfirm() {
								fileManager.deleteFile(path);
								currentFilePaths.remove(path);
								db.deleteFileByPath(path);
								attachedFilesContainer.removeView(box);
								if (attachedFilesContainer.getChildCount() == 0)
									attachedFilesContainer.setVisibility(View.GONE);
							}
						}
					);
				}
			}
		);
	}
	
	private void showImageFullScreen(String path) {
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		View dialogView = getLayoutInflater().inflate(R.layout.image_preview_dialog, null);
		ImageView img = (ImageView) dialogView.findViewById(R.id.previewImage);
		try {
			android.graphics.Bitmap bmp =
				android.graphics.BitmapFactory.decodeFile(path);
			if (bmp != null) img.setImageBitmap(bmp);
		} catch (Exception e) { e.printStackTrace(); }
		builder.setView(dialogView);
		final AlertDialog dialog = builder.create();
		dialog.getWindow().setBackgroundDrawable(
			new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
		dialog.show();
		dialogView.findViewById(R.id.btnClosePreview).setOnClickListener(
			new View.OnClickListener() {
				public void onClick(View v) { dialog.dismiss(); }
			});
	}
	
	private void openFile(String path) {
		try {
			File f = new File(path);
			Uri uri = androidx.core.content.FileProvider.getUriForFile(
				this, getPackageName() + ".provider", f);
			Intent intent = new Intent(Intent.ACTION_VIEW);
			intent.setDataAndType(uri, getMimeType(path));
			intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
			startActivity(Intent.createChooser(intent, "Open with"));
		} catch (Exception e) {
			showColorToast("Cannot open file", 0xFFef4444);
		}
	}

	private String getMimeType(String path) {
		String ext = path.contains(".") ?
			path.substring(path.lastIndexOf(".") + 1).toLowerCase() : "";
		if (ext.matches("jpg|jpeg|png|gif|webp|bmp|svg")) return "image/*";
		if (ext.matches("mp4|mkv|avi|mov|3gp"))       return "video/*";
		if (ext.matches("mp3|aac|wav|ogg|m4a"))        return "audio/*";
		if (ext.equals("pdf"))                          return "application/pdf";
		return "*/*";
	}

    private void loadListIntoContainer(LinearLayout container, List<String> list, String hint, int inputType) {
		container.removeAllViews();
		if (list == null || list.isEmpty()) {
			addTextField(container, hint, inputType);
			return;
		}
		for (String value : list) {
			addTextField(container, hint, inputType);
			LinearLayout row = (LinearLayout) container.getChildAt(container.getChildCount() - 1);
			if (row.getChildCount() > 0 && row.getChildAt(0) instanceof EditText) {
				((EditText) row.getChildAt(0)).setText(value);
			}
		}
	}
	
	private void showRedToast(String msg) {
		showColorToast(msg, 0xFFef4444);
	}
	
	private void showColorToast(String msg, int bgColor) {
		Toast toast = Toast.makeText(this, msg, Toast.LENGTH_SHORT);
		try {
			View view = toast.getView();
			view.setBackgroundColor(bgColor);
			android.widget.TextView tv = view.findViewById(android.R.id.message);
			if (tv != null) {
				tv.setTextColor(android.graphics.Color.WHITE);
				tv.setTypeface(null, android.graphics.Typeface.BOLD);
			}
		} catch (Exception ignored) {}
		toast.show();
	}

    // ===== SAVE =====
    // ════════════════════════════════════
    private void saveEntry() {
		if (!isEditMode) {
			setEditMode(true);
			return;
		}

		String name = inputFullName.getText().toString().trim();
		if (name.isEmpty()) {
			inputFullName.setError("Full name required");
			inputFullName.requestFocus();
			return;
		} else {
			inputFullName.setError(null);
		}

		if (spinnerTargetType.getSelectedItem().toString().equals("Select")) {
			showRedToast("Please select a Target Type");
			return;
		}

		if (spinnerGender.getSelectedItem().toString().equals("Select")) {
			showRedToast("Please select a Gender");
			return;
		}
		
		if (spinnerRisk.getSelectedItem().toString().equals("Select")) {
			showRedToast("Please select a Risk Level");
			return;
		}

        // ===== Section 1 =====
        entry.type      = spinnerTargetType.getSelectedItem().toString();
        entry.gender    = spinnerGender.getSelectedItem().toString();
		entry.riskLevel = spinnerRisk.getSelectedItem().toString();
        entry.fullName  = name;
        entry.username  = val(inputUsername);
        entry.aliases   = val(inputAliases);
        entry.profileId = val(inputProfileId);
        // ===== Section 2 =====
        entry.nid           = val(inputNid);
        entry.dob           = val(inputDob);
        entry.age           = val(inputAge);
        entry.bloodGroup    = spinnerBloodGroup.getSelectedItem().toString();
        entry.nationality   = val(inputNationality);
        entry.languages     = val(inputLanguages);
        entry.height        = val(inputHeight);
        entry.weight        = val(inputWeight);
        entry.hairColor     = val(inputHair);
        entry.eyeColor      = val(inputEye);
        entry.skinTone      = val(inputSkin);
        entry.marks         = val(inputMarks);
        entry.maritalStatus = val(inputMarital);
        entry.spouse        = val(inputSpouse);
        // ===== Section 3 =====
        entry.phones  = getTextValues(phoneContainer);
        entry.emails  = getTextValues(emailContainer);
        entry.socials = getSocialValues();
        // ===== Section 4 =====
        entry.country           = val(inputCountry);
        entry.city              = val(inputCity);
        entry.street            = val(inputStreet);
        entry.zipCode           = val(inputZip);
        entry.currentAddress    = val(inputCurrentAddress);
        entry.permanentAddress  = val(inputPermanentAddress);
        entry.coordinates       = val(inputCoords);
        entry.frequentLocations = val(inputFreqLocations);
        // ===== Section 5 =====
        entry.familyData = val(inputFamilyData);
        // ===== Section 6 =====
        entry.educationLevel  = spinnerEducation.getSelectedItem().toString();
        entry.institution     = val(inputInstitution);
        entry.institutionType = spinnerInstitutionType.getSelectedItem().toString();
        entry.passingYear     = val(inputPassingYear);
        entry.degree          = val(inputDegree);
        entry.result          = val(inputResult);
        entry.certifications  = val(inputCertifications);
        // ===== Section 7 =====
        entry.employmentStatus  = spinnerEmployment.getSelectedItem().toString();
        entry.company           = val(inputCompany);
        entry.jobTitle          = val(inputJobTitle);
        entry.employmentStart   = val(inputEmpStart);
        entry.income            = val(inputIncome);
        entry.employmentHistory = val(inputEmpHistory);
        entry.businessOwnership = val(inputBusiness);
        entry.officeAddress     = val(inputOfficeAddress);
        // ===== Section 8 =====
        entry.bankDetails    = val(inputBank);
        entry.mfsAccounts    = val(inputMfs);
        entry.incomeSource   = val(inputIncomeSource);
        entry.tin            = val(inputTin);
        entry.loanInfo       = val(inputLoan);
        entry.financialNotes = val(inputFinancialNotes);
        entry.financialRisk  = spinnerFinancialRisk.getSelectedItem().toString();
        // ===== Section 9 =====
        entry.legalStatus       = spinnerLegalStatus.getSelectedItem().toString();
        entry.criminalRecord    = val(inputCriminal);
        entry.courtCases        = val(inputCourt);
        entry.immigrationRecord = val(inputImmigration);
        entry.legalNotes        = val(inputLegalNotes);
        // ===== Section 10 =====
        entry.primarySocial     = val(inputPrimarySocial);
        entry.allSocialProfiles = val(inputAllSocial);
        entry.platformUsernames = val(inputUsernames);
        entry.forumHandles      = val(inputForumHandles);
        // ===== Section 11 =====
        entry.vehicles   = val(inputVehicles);
        entry.realEstate = val(inputRealEstate);
        entry.insurance  = val(inputInsurance);
        // ===== Section 12 =====
        entry.primaryDevice = val(inputDevice);
        entry.ipAddresses   = val(inputIp);
        entry.deviceIds     = val(inputDeviceIds);
        entry.callLogs      = val(inputCallLogs);
        // ===== Section 13 =====       
        entry.timeline      = val(inputTimeline);
        entry.behavioralObs = val(inputBehavior);
        entry.associates    = val(inputAssociates);
        entry.intelNotes    = val(inputIntelNotes);
        entry.isDraft       = false;

        showLoading();

		new Thread(new Runnable() {
				public void run() {
					final boolean ok = db.updateEntry(entry);
					db.saveFiles(entry.id, currentFilePaths);
					sendEntryNotification(entry, true);

					runOnUiThread(new Runnable() {
							public void run() {
								hideLoading();
								if (ok) {
									showColorToast("Entry updated", 0xFF22c55e);
									setResult(RESULT_OK);
									finish();
								} else {
									showColorToast("Update failed", 0xFFef4444);
								}
							}
						});
				}
			}).start();
	}

    // ===== EDIT / PREVIEW MODE TOGGLE =====
    // ════════════════════════════════════
    private void setEditMode(boolean editMode) {
        isEditMode = editMode;
        btnToggleMode.setImageResource(editMode ? R.drawable.ic_eye : R.drawable.ic_pencil);

        EditText[] allFields = {
            inputFullName, inputUsername, inputAliases, inputProfileId,
            inputNid, inputAge, inputNationality, inputLanguages,
            inputHeight, inputWeight, inputHair, inputEye, inputSkin,
            inputMarks, inputMarital, inputSpouse,
            inputCountry, inputCity, inputStreet, inputZip,
            inputCurrentAddress, inputPermanentAddress, inputCoords, inputFreqLocations,
            inputFamilyData,
            inputInstitution, inputPassingYear, inputDegree, inputResult, inputCertifications,
            inputCompany, inputJobTitle, inputIncome, inputEmpHistory, inputBusiness, inputOfficeAddress,
            inputBank, inputMfs, inputIncomeSource, inputTin, inputLoan, inputFinancialNotes,
            inputCriminal, inputCourt, inputImmigration, inputLegalNotes,
            inputPrimarySocial, inputAllSocial, inputUsernames, inputForumHandles,
            inputVehicles, inputRealEstate, inputInsurance,
            inputDevice, inputIp, inputDeviceIds, inputCallLogs,
            inputTimeline, inputBehavior, inputAssociates, inputIntelNotes
        };
        for (EditText f : allFields) setFieldEditable(f, editMode);

        // Date fields — special handling: always non-focusable, only clickable in edit mode
        setDateFieldMode(inputDob, editMode);
		setDateFieldMode(inputEmpStart, editMode);
		setDateFieldMode(inputPassingYear, editMode);

        Spinner[] allSpinners = {
            spinnerTargetType, spinnerGender, spinnerBloodGroup,
            spinnerEducation, spinnerInstitutionType, spinnerEmployment,
            spinnerFinancialRisk, spinnerLegalStatus, spinnerRisk
        };
        for (Spinner s : allSpinners) {
            if (s != null) { s.setEnabled(editMode); s.setAlpha(editMode ? 1f : 0.6f); }
        }

        setContainerEditable(phoneContainer,  editMode);
        setContainerEditable(emailContainer,  editMode);
        setContainerEditable(socialContainer, editMode);

        int addVisibility = editMode ? View.VISIBLE : View.GONE;
        setVisibility(R.id.btnAddPhone,  addVisibility);
        setVisibility(R.id.btnAddEmail,  addVisibility);
        setVisibility(R.id.btnAddSocial, addVisibility);
    }

    private void setFieldEditable(EditText f, boolean editable) {
        if (f == null) return;
        f.setFocusable(editable);
        f.setFocusableInTouchMode(editable);
        f.setClickable(editable);
        f.setLongClickable(editable);
        f.setCursorVisible(editable);
        f.setAlpha(editable ? 1f : 0.65f);
    }

    // Date picker fields — never focusable, but clickable only in edit mode 
    private void setDateFieldMode(EditText f, boolean editable) {
        if (f == null) return;
        f.setFocusable(false);
        f.setFocusableInTouchMode(false);
        f.setClickable(editable);
        f.setAlpha(editable ? 1f : 0.65f);
    }

    private void setContainerEditable(LinearLayout c, boolean editable) {
		if (c == null) return;
		for (int i = 0; i < c.getChildCount(); i++) {
			View child = c.getChildAt(i);
			if (child instanceof LinearLayout) {
				LinearLayout row = (LinearLayout) child;
				for (int j = 0; j < row.getChildCount(); j++) {
					View v = row.getChildAt(j);
					if (v instanceof EditText) setFieldEditable((EditText) v, editable);
					else if (v instanceof TextView) {
						// X remove button — hide in preview mode
						v.setVisibility(editable ? View.VISIBLE : View.GONE);
					}
				}
			}
		}
	}

    private void setVisibility(int id, int vis) {
        View v = findViewById(id);
        if (v != null) v.setVisibility(vis);
    }

    // ===== DYNAMIC ROWS =====
    // ════════════════════════════════════
    private void addTextField(final LinearLayout container, String hint, int inputType) {
		final LinearLayout row = new LinearLayout(this);
		row.setOrientation(LinearLayout.HORIZONTAL);
		row.setGravity(android.view.Gravity.CENTER_VERTICAL);
		LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
		rowParams.topMargin = dp(8);
		row.setLayoutParams(rowParams);

		EditText f = new EditText(this);
			f.setHint(hint);
		f.setHintTextColor(0xFF484f58);
		f.setTextColor(0xFFe6edf3);
		f.setTextSize(14);
    	f.setInputType(inputType);
    	f.setBackgroundResource(R.drawable.bg_input);
    	f.setPadding(dp(12), 0, dp(12), 0);
		LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(0, dp(48), 1f);
		ep.rightMargin = dp(8);
		f.setLayoutParams(ep);

		TextView removeBtn = makeRemoveBtn();
		removeBtn.setOnClickListener(new View.OnClickListener() {
        public void onClick(View v) {
		if (container.getChildCount() > 1) container.removeView(row);
		else Toast.makeText(EditEntryActivity.this, "At least one field required", Toast.LENGTH_SHORT).show();
        }
		});
		
		row.addView(f);
		row.addView(removeBtn);
		container.addView(row);
		}

    private void addSocialRow(final String platform, final String url) {
		final LinearLayout row = new LinearLayout(this);
		row.setOrientation(LinearLayout.HORIZONTAL);
		row.setGravity(android.view.Gravity.CENTER_VERTICAL);
		LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
			LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
		rp.topMargin = dp(8);
		row.setLayoutParams(rp);

		EditText platEt = new EditText(this);
		platEt.setHint("Platform");
		platEt.setHintTextColor(0xFF484f58);
		platEt.setTextColor(0xFFe6edf3);
		platEt.setTextSize(13);
		platEt.setBackgroundResource(R.drawable.bg_input);
		platEt.setPadding(dp(10), 0, dp(10), 0);
		if (platform != null && !platform.isEmpty()) platEt.setText(platform);
		LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(0, dp(48), 1f);
		pp.rightMargin = dp(6);
		platEt.setLayoutParams(pp);

		EditText urlEt = new EditText(this);
		urlEt.setHint("URL / Username");
		urlEt.setHintTextColor(0xFF484f58);
		urlEt.setTextColor(0xFFe6edf3);
		urlEt.setTextSize(13);
		urlEt.setBackgroundResource(R.drawable.bg_input);
		urlEt.setPadding(dp(10), 0, dp(10), 0);
		if (url != null && !url.isEmpty()) urlEt.setText(url);
		LinearLayout.LayoutParams up = new LinearLayout.LayoutParams(0, dp(48), 2f);
		up.rightMargin = dp(8);
		urlEt.setLayoutParams(up);

		TextView removeBtn = makeRemoveBtn();
		removeBtn.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					if (socialContainer.getChildCount() > 1) socialContainer.removeView(row);
					else Toast.makeText(EditEntryActivity.this, "At least one social field required", Toast.LENGTH_SHORT).show();
				}
			});

		row.addView(platEt);
		row.addView(urlEt);
		row.addView(removeBtn);
		socialContainer.addView(row);
	}
	
	private TextView makeRemoveBtn() {
		TextView btn = new TextView(this);
		btn.setText("X");
		btn.setTextColor(0xFFFFFFFF);
		btn.setTextSize(16);
		btn.setGravity(android.view.Gravity.CENTER);
		btn.setTypeface(null, android.graphics.Typeface.BOLD);
		LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(46), dp(46));
		btn.setLayoutParams(p);
		android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
		d.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
		d.setColor(0xFFef4444);
		d.setCornerRadius(dp(8));
		btn.setBackground(d);
		return btn;
	}

    // ===== VALUE HELPERS =====
    // ════════════════════════════════════
    private String val(EditText f) {
        return f == null ? "" : f.getText().toString().trim();
    }

    private void setText(EditText f, String v) {
        if (f != null && v != null) f.setText(v);
    }

    private List<String> getTextValues(LinearLayout container) {
		List<String> list = new ArrayList<String>();
		for (int i = 0; i < container.getChildCount(); i++) {
			View child = container.getChildAt(i);
			if (child instanceof LinearLayout) {
				LinearLayout row = (LinearLayout) child;
				if (row.getChildCount() > 0 && row.getChildAt(0) instanceof EditText) {
					String v = ((EditText) row.getChildAt(0)).getText().toString().trim();
					if (!v.isEmpty()) list.add(v);
				}
			}
		}
		return list;
	}

    private List<String> getSocialValues() {
        List<String> list = new ArrayList<String>();
        for (int i = 0; i < socialContainer.getChildCount(); i++) {
            View child = socialContainer.getChildAt(i);
            if (!(child instanceof LinearLayout)) continue;
            LinearLayout row = (LinearLayout) child;
            String plat = "", url = "";
            for (int j = 0; j < row.getChildCount(); j++) {
                if (row.getChildAt(j) instanceof EditText) {
                    String v = ((EditText) row.getChildAt(j)).getText().toString().trim();
                    if (j == 0) plat = v; else url = v;
                }
            }
            if (!plat.isEmpty() || !url.isEmpty()) list.add(plat + "|" + url);
        }
        return list;
    }

    // ===== DATE PICKER HELPERS =====
    // ════════════════════════════════════
    private void setPickersToToday(NumberPicker d, NumberPicker m, NumberPicker y) {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        d.setValue(cal.get(java.util.Calendar.DAY_OF_MONTH));
        m.setValue(cal.get(java.util.Calendar.MONTH) + 1);
        y.setValue(cal.get(java.util.Calendar.YEAR));
    }

    private int getDaysInMonth(int month, int year) {
        switch (month) {
            case 1: case 3: case 5: case 7: case 8: case 10: case 12: return 31;
            case 4: case 6: case 9: case 11: return 30;
            case 2:
                return ((year % 4 == 0 && year % 100 != 0) || year % 400 == 0) ? 29 : 28;
            default: return 31;
        }
    }

    private void setNumberPickerTextColor(NumberPicker np, int color) {
        try {
            java.lang.reflect.Field f = np.getClass().getDeclaredField("mSelectorWheelPaint");
            f.setAccessible(true);
            ((android.graphics.Paint) f.get(np)).setColor(color);
            for (int i = 0; i < np.getChildCount(); i++) {
                View child = np.getChildAt(i);
                if (child instanceof EditText) {
                    ((EditText) child).setTextColor(color);
                }
            }
            np.invalidate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void setNumberPickerDividerColor(NumberPicker np, int color) {
        try {
            java.lang.reflect.Field f = np.getClass().getDeclaredField("mSelectionDivider");
            f.setAccessible(true);
            f.set(np, new android.graphics.drawable.ColorDrawable(color));
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void hideKeyboard() {
        android.view.inputmethod.InputMethodManager imm =
            (android.view.inputmethod.InputMethodManager)
            getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
        View focus = getCurrentFocus();
        if (focus != null && imm != null)
            imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
    }
	
	@Override
	protected void onActivityResult(int req, int res, Intent data) {
		super.onActivityResult(req, res, data);
		if (res != RESULT_OK || data == null) return;

		// REQ_AVATAR_GALLERY
		if (req == REQ_AVATAR_GALLERY) {
			if (data != null && data.getData() != null && entry != null) {
				Uri uri = data.getData();
				try {
					// Convert URI to Bitmap
					Bitmap bmp = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
					if (bmp != null) {
						File dir = new File(getFilesDir(), "avatars");
						if (!dir.exists()) dir.mkdirs();

						if (entry.avatarPath != null && !entry.avatarPath.isEmpty()) {
							File oldFile = new File(entry.avatarPath);
							if (oldFile.exists()) oldFile.delete();
						}

						File tmp = new File(dir, "avatar_" + entry.id + ".jpg");
						java.io.FileOutputStream fos = new java.io.FileOutputStream(tmp);
						bmp.compress(Bitmap.CompressFormat.JPEG, 90, fos);
						fos.close();
						entry.avatarPath = tmp.getAbsolutePath();

						if (avatarImageEdit != null) {
							ImageUtils.setCircularImage(avatarImageEdit, bmp);
							avatarImageEdit.setBackgroundResource(R.drawable.bg_avatar);
						}

						ContentValues cv = new ContentValues();
						cv.put(DatabaseHelper.COL_AVATAR_PATH, entry.avatarPath);
						db.getWritableDatabase().update(DatabaseHelper.TABLE_ENTRIES, cv,
														DatabaseHelper.COL_ID + "=?", new String[]{String.valueOf(entry.id)});
					}
				} catch (Exception e) {
					e.printStackTrace();
					showColorToast("Failed to load image", 0xFFef4444);
				}
			}
		}

		// REQ_AVATAR_CAMERA
		if (req == REQ_AVATAR_CAMERA) {
			if (data != null && data.getExtras() != null && entry != null) {
				Bitmap bmp = (Bitmap) data.getExtras().get("data");
				if (bmp != null) {
					try {
						File dir = new File(getFilesDir(), "avatars");
						if (!dir.exists()) dir.mkdirs();

						if (entry.avatarPath != null && !entry.avatarPath.isEmpty()) {
							File oldFile = new File(entry.avatarPath);
							if (oldFile.exists()) oldFile.delete();
						}

						File tmp = new File(dir, "avatar_" + entry.id + ".jpg");
						java.io.FileOutputStream fos = new java.io.FileOutputStream(tmp);
						bmp.compress(Bitmap.CompressFormat.JPEG, 90, fos);
						fos.close();
						entry.avatarPath = tmp.getAbsolutePath();

						if (avatarImageEdit != null) {
							ImageUtils.setCircularImage(avatarImageEdit, bmp);
							avatarImageEdit.setBackgroundResource(R.drawable.bg_avatar);
						}

						ContentValues cv = new ContentValues();
						cv.put(DatabaseHelper.COL_AVATAR_PATH, entry.avatarPath);
						db.getWritableDatabase().update(DatabaseHelper.TABLE_ENTRIES, cv,
														DatabaseHelper.COL_ID + "=?", new String[]{String.valueOf(entry.id)});

					} catch (Exception e) { 
						e.printStackTrace(); 
						showColorToast("Failed to save avatar", 0xFFef4444);
					}
				}
			}
		}

		if (req == REQ_FILE) {
			if (data.getClipData() != null) {
				int count = data.getClipData().getItemCount();
				for (int i = 0; i < count; i++)
					addNewFile(data.getClipData().getItemAt(i).getUri());
			} else if (data.getData() != null) {
				addNewFile(data.getData());
			}
		}
	}
	
	private void addNewFile(Uri uri) {
		if (uri == null) return;
		String saved = fileManager.saveAttachment(uri, entry.id);
		if (saved.isEmpty()) {
			showColorToast("Failed to attach file", 0xFFef4444);
			return;
		}
		//  Save to DB
		currentFilePaths.add(saved);
		db.saveFiles(entry.id, currentFilePaths);
		// Add to UI
		String name = fileManager.getFileName(uri);
		if (name == null || name.isEmpty())
			name = "file_" + currentFilePaths.size();
		addFileBox(saved, name);
		attachedFilesContainer.setVisibility(View.VISIBLE);
		setVisibility(R.id.txtNoFiles, View.GONE);
		setVisibility(R.id.btnClearAllFiles, View.VISIBLE);
	}

    @Override
    public void onBackPressed() { finish(); }
}


