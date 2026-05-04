package com.ar.osint;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.*;
import java.util.ArrayList;
import java.util.List;
import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.graphics.drawable.ColorDrawable;
import android.graphics.*;
import android.media.ThumbnailUtils;
import android.webkit.MimeTypeMap;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import android.app.AlertDialog;
import android.widget.Button;
import android.os.Build;

public class MainActivity extends BaseActivity {

    private static final int REQ_CAMERA  = 101;
    private static final int REQ_GALLERY = 102;
    private static final int REQ_FILE    = 103;
	private FileManager fileManager;

    // ── Section 1 ──
    private Spinner   spinnerType, spinnerGender, spinnerRisk;
    private EditText  inputFullName, inputUsername, inputAliases, inputProfileId;
    private ImageView avatarImage;
    private String    avatarPath = "";
	

    // ── Section 2 ──
    private EditText inputNid, inputDob, inputAge, inputNationality, inputLanguages;
    private EditText inputHeight, inputWeight, inputHair, inputEye, inputSkin;
    private EditText inputMarks, inputMarital, inputSpouse;
    private Spinner  spinnerBlood;

    // ── Section 3 ──
    private LinearLayout phoneContainer, emailContainer, socialContainer;

    // ── Section 4 ──
    private EditText inputCountry, inputCity, inputCurrentAddr, inputPermAddr;
    private EditText inputStreet, inputZip, inputCoords, inputFreqLoc;

    // ── Section 5 ──
    private EditText inputFamilyData;

    // ── Section 6 ──
    private Spinner  spinnerEducation, spinnerInstType;
    private EditText inputInstitution, inputPassYear, inputDegree, inputResult, inputCerts;

    // ── Section 7 ──
    private Spinner  spinnerEmployment;
    private EditText inputCompany, inputJobTitle, inputEmpStart, inputIncome;
    private EditText inputEmpHistory, inputBusiness, inputOfficeAddr;

    // ── Section 8 ──
    private EditText inputBank, inputMfs, inputIncomeSource, inputTin, inputLoan;
    private EditText inputFinancialNotes;
    private Spinner  spinnerFinancialRisk;

    // ── Section 9 ──
    private Spinner  spinnerLegal;
    private EditText inputCriminal, inputCourt, inputImmigration, inputLegalNotes;

    // ── Section 10 ──
    private EditText inputPrimarySocial, inputAllSocial, inputUsernames, inputForumHandles;

    // ── Section 11 ──
    private EditText inputVehicles, inputRealEstate, inputInsurance;

    // ── Section 12 ──
    private EditText inputDevice, inputIp, inputDeviceIds, inputCallLogs;

    // ── Section 13 ──    
    private EditText inputTimeline, inputBehavior, inputAssociates, inputIntelNotes;

    // ── Section 14 ──
    private LinearLayout attachedFilesContainer;
    private List<String> attachedFilePaths = new ArrayList<String>();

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
        setContentView(R.layout.activity_main);
		getWindow().setSoftInputMode(
			WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);

        setupSidebarAndNav();
        setActivePage(R.id.navNewEntry);
        db = DatabaseHelper.getInstance(this);
		fileManager = new FileManager(this);

        bindViews();
        setupSpinners();
        setupButtons();
		addInitialFields();
    }

    // ===== BIND VIEWS =====
    // ════════════════════════════════════
    private void bindViews() {
        avatarImage = (ImageView) findViewById(R.id.avatarImage);

        // S1
        spinnerType    = (Spinner)  findViewById(R.id.spinnerTargetType);
        spinnerGender  = (Spinner)  findViewById(R.id.spinnerGender);
		spinnerRisk    = (Spinner)  findViewById(R.id.spinnerRisk);
        inputFullName  = (EditText) findViewById(R.id.inputFullName);
        inputUsername  = (EditText) findViewById(R.id.inputUsername);
        inputAliases   = (EditText) findViewById(R.id.inputAliases);
        inputProfileId = (EditText) findViewById(R.id.inputProfileId);
        // S2
        inputNid         = (EditText) findViewById(R.id.inputNid);
        inputDob         = (EditText) findViewById(R.id.inputDob);
        inputAge         = (EditText) findViewById(R.id.inputAge);
        spinnerBlood     = (Spinner)  findViewById(R.id.spinnerBloodGroup);
        inputNationality = (EditText) findViewById(R.id.inputNationality);
        inputLanguages   = (EditText) findViewById(R.id.inputLanguages);
        inputHeight      = (EditText) findViewById(R.id.inputHeight);
        inputWeight      = (EditText) findViewById(R.id.inputWeight);
        inputHair        = (EditText) findViewById(R.id.inputHair);
        inputEye         = (EditText) findViewById(R.id.inputEye);
        inputSkin        = (EditText) findViewById(R.id.inputSkin);
        inputMarks       = (EditText) findViewById(R.id.inputMarks);
        inputMarital     = (EditText) findViewById(R.id.inputMarital);
        inputSpouse      = (EditText) findViewById(R.id.inputSpouse);
        // S3
        phoneContainer  = (LinearLayout) findViewById(R.id.phoneContainer);
        emailContainer  = (LinearLayout) findViewById(R.id.emailContainer);
        socialContainer = (LinearLayout) findViewById(R.id.socialContainer);
        // S4
        inputCountry     = (EditText) findViewById(R.id.inputCountry);
        inputCity        = (EditText) findViewById(R.id.inputCity);
        inputCurrentAddr = (EditText) findViewById(R.id.inputCurrentAddress);
        inputPermAddr    = (EditText) findViewById(R.id.inputPermanentAddress);
        inputStreet      = (EditText) findViewById(R.id.inputStreet);
        inputZip         = (EditText) findViewById(R.id.inputZip);
        inputCoords      = (EditText) findViewById(R.id.inputCoords);
        inputFreqLoc     = (EditText) findViewById(R.id.inputFreqLocations);
        // S5
        inputFamilyData = (EditText) findViewById(R.id.inputFamilyData);
        // S6
        spinnerEducation = (Spinner)  findViewById(R.id.spinnerEducation);
        inputInstitution = (EditText) findViewById(R.id.inputInstitution);
        spinnerInstType  = (Spinner)  findViewById(R.id.spinnerInstitutionType);
        inputPassYear    = (EditText) findViewById(R.id.inputPassingYear);
        inputDegree      = (EditText) findViewById(R.id.inputDegree);
        inputResult      = (EditText) findViewById(R.id.inputResult);
        inputCerts       = (EditText) findViewById(R.id.inputCertifications);
        // S7
        spinnerEmployment = (Spinner)  findViewById(R.id.spinnerEmployment);
        inputCompany      = (EditText) findViewById(R.id.inputCompany);
        inputJobTitle     = (EditText) findViewById(R.id.inputJobTitle);
        inputEmpStart     = (EditText) findViewById(R.id.inputEmpStart);
        inputIncome       = (EditText) findViewById(R.id.inputIncome);
        inputEmpHistory   = (EditText) findViewById(R.id.inputEmpHistory);
        inputBusiness     = (EditText) findViewById(R.id.inputBusiness);
        inputOfficeAddr   = (EditText) findViewById(R.id.inputOfficeAddress);
        // S8
        inputBank            = (EditText) findViewById(R.id.inputBank);
        inputMfs             = (EditText) findViewById(R.id.inputMfs);
        inputIncomeSource    = (EditText) findViewById(R.id.inputIncomeSource);
        inputTin             = (EditText) findViewById(R.id.inputTin);
        spinnerFinancialRisk = (Spinner)  findViewById(R.id.spinnerFinancialRisk);
        inputLoan            = (EditText) findViewById(R.id.inputLoan);
        inputFinancialNotes  = (EditText) findViewById(R.id.inputFinancialNotes);
        // S9
        spinnerLegal     = (Spinner)  findViewById(R.id.spinnerLegalStatus);
        inputCriminal    = (EditText) findViewById(R.id.inputCriminal);
        inputCourt       = (EditText) findViewById(R.id.inputCourt);
        inputImmigration = (EditText) findViewById(R.id.inputImmigration);
        inputLegalNotes  = (EditText) findViewById(R.id.inputLegalNotes);
        // S10
        inputPrimarySocial = (EditText) findViewById(R.id.inputPrimarySocial);
        inputAllSocial     = (EditText) findViewById(R.id.inputAllSocial);
        inputUsernames     = (EditText) findViewById(R.id.inputUsernames);
        inputForumHandles  = (EditText) findViewById(R.id.inputForumHandles);
        // S11
        inputVehicles   = (EditText) findViewById(R.id.inputVehicles);
        inputRealEstate = (EditText) findViewById(R.id.inputRealEstate);
        inputInsurance  = (EditText) findViewById(R.id.inputInsurance);
        // S12
        inputDevice    = (EditText) findViewById(R.id.inputDevice);
        inputIp        = (EditText) findViewById(R.id.inputIp);
        inputDeviceIds = (EditText) findViewById(R.id.inputDeviceIds);
        inputCallLogs  = (EditText) findViewById(R.id.inputCallLogs);
        // S13
        
        inputTimeline   = (EditText) findViewById(R.id.inputTimeline);
        inputBehavior   = (EditText) findViewById(R.id.inputBehavior);
        inputAssociates = (EditText) findViewById(R.id.inputAssociates);
        inputIntelNotes = (EditText) findViewById(R.id.inputIntelNotes);
        // S14
        attachedFilesContainer = (LinearLayout) findViewById(R.id.attachedFilesContainer);
    }
	
	private void addInitialFields() {
		// Clear existing views first
		phoneContainer.removeAllViews();
		emailContainer.removeAllViews();
		socialContainer.removeAllViews();
		addPhoneField();
		addEmailField();
		addSocialField();
	}

    // ===== SETUP SPINNERS =====
    // ════════════════════════════════════
    private void setupSpinners() {
        setSpinner(spinnerType,   new String[]{"Select", "Normal", "Target"});
        setSpinner(spinnerGender, new String[]{"Select", "Unknown", "Male", "Female", "Transgender", "Other"});
		setSpinner(spinnerRisk,   new String[]{"Select", "Unknown", "Low","Medium","High"});
        setSpinner(spinnerBlood,  new String[]{"Unknown","A+","A-","B+","B-","AB+","AB-","O+","O-"});
        setSpinner(spinnerEducation, new String[]{
            "Unknown","No Education","Primary","Secondary (SSC)",
            "Higher Secondary (HSC)","Diploma","Bachelor's","Master's","PhD","Other"});
        setSpinner(spinnerInstType,   new String[]{"Unknown", "Public","Private","NGO","Madrasa","Other"});
        setSpinner(spinnerEmployment, new String[]{
            "Unknown","Employed","Self-Employed","Business Owner",
            "Unemployed","Student","Retired","Other"});
        setSpinner(spinnerFinancialRisk, new String[]{"Unknown", "Low","Medium","High"});
        setSpinner(spinnerLegal, new String[]{
            "Unknown", "Clean","Under Investigation","Arrested","Convicted",
            "On Probation","Wanted"});       
    } 
	
	private void setSpinner(Spinner s, String[] items) {
		if (s == null) return;
		ArrayAdapter<String> a = new ArrayAdapter<String>(
			this, R.layout.spinner_item, items);
		a.setDropDownViewResource(R.layout.spinner_dropdown_item);
		s.setAdapter(a);
	}

    // ===== SETUP BUTTONS =====
    // ════════════════════════════════════
    private void setupButtons() {
        // Avatar camera
        View btnCam = findViewById(R.id.btnAvatarCamera);
        if (btnCam != null)
            btnCam.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Intent i = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                    startActivityForResult(i, REQ_CAMERA);
                }
            });

        // Avatar gallery
        View btnGal = findViewById(R.id.btnAvatarGallery);
        if (btnGal != null)
            btnGal.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Intent i = new Intent(Intent.ACTION_PICK);
					i.setType("image/*");
                    startActivityForResult(i, REQ_GALLERY);
                }
            });
			
		if (avatarImage != null) {
			avatarImage.setOnClickListener(new View.OnClickListener() {
					public void onClick(View v) {
						if (avatarPath == null || avatarPath.isEmpty()) return;
						AlertDialog.Builder builder =
							new AlertDialog.Builder(MainActivity.this);
						LayoutInflater inflater = getLayoutInflater();
						final View avatarPreviewView =
							inflater.inflate(R.layout.image_preview_dialog, null);
						ImageView previewImage = (ImageView)
							avatarPreviewView.findViewById(R.id.previewImage);
						try {
							Bitmap bmp = BitmapFactory.decodeFile(avatarPath);
							if (bmp != null) previewImage.setImageBitmap(bmp);
						} catch (Exception ex) { ex.printStackTrace(); }
						builder.setView(avatarPreviewView);
						final AlertDialog dialog = builder.create();
						dialog.getWindow().setBackgroundDrawable(
							new ColorDrawable(android.graphics.Color.TRANSPARENT));
						dialog.show();

						avatarPreviewView.findViewById(R.id.btnClosePreview)
							.setOnClickListener(new View.OnClickListener() {
								public void onClick(View v) { dialog.dismiss(); }
							});

						View delBtn = avatarPreviewView.findViewById(R.id.btnDeletePreview);
						if (delBtn != null) {
							delBtn.setOnClickListener(new View.OnClickListener() {
									public void onClick(View v) {
										dialog.dismiss();
										showConfirmDialog(
											"Delete Avatar",
											"Should I delete my avatar?",
											"Delete",
											0xFFef4444,
											new ConfirmCallback() {
												public void onConfirm() {
													fileManager.deleteAvatar(avatarPath);
													avatarPath = "";
													if (avatarImage != null)
														avatarImage.setImageResource(R.drawable.ic_avatar);
														avatarImage.setBackgroundResource(R.drawable.bg_splash_logo);
												}
											}
										);
									}
								});
						}
					}
				});
		}
			
		if (inputEmpStart != null) {
			inputEmpStart.setFocusable(false);
			inputEmpStart.setFocusableInTouchMode(false);
			inputEmpStart.setClickable(true);
			inputEmpStart.setOnClickListener(new View.OnClickListener() {
					public void onClick(View v) {
						showYearPickerFor(inputEmpStart);
					}
				});
		}
		
		if (inputPassYear != null) {
			inputPassYear.setFocusable(false);
			inputPassYear.setFocusableInTouchMode(false);
			inputPassYear.setClickable(true);
			inputPassYear.setOnClickListener(new View.OnClickListener() {
					public void onClick(View v) {
						showYearPickerFor(inputPassYear);
					}
				});
		}

		// Add Phone
		View btnAddPhone = findViewById(R.id.btnAddPhone);
		if (btnAddPhone != null)
			btnAddPhone.setOnClickListener(new View.OnClickListener() {
					public void onClick(View v) {
						addPhoneField();
					}
				});

		// Add Email
		View btnAddEmail = findViewById(R.id.btnAddEmail);
		if (btnAddEmail != null)
			btnAddEmail.setOnClickListener(new View.OnClickListener() {
					public void onClick(View v) {
						addEmailField();
					}
				});

		// Add Social
		View btnAddSocial = findViewById(R.id.btnAddSocial);
		if (btnAddSocial != null)
			btnAddSocial.setOnClickListener(new View.OnClickListener() {
					public void onClick(View v) { 
						addSocialField(); 
					}
				});

        // Upload Files (S14)
        View btnUpload = findViewById(R.id.btnUploadFiles);
        if (btnUpload != null)
            btnUpload.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                    i.setType("*/*");
                    i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
                    startActivityForResult(Intent.createChooser(i, "Attach Files"), REQ_FILE);
                }
            });
			
		View btnClearAll = findViewById(R.id.btnClearAttachments);
		if (btnClearAll != null) {
			btnClearAll.setOnClickListener(new View.OnClickListener() {
					public void onClick(View v) {
						showConfirmDialog(
							"Clear All Files",
							"Should I remove all attached files?",
							"Clear All",
							0xFFef4444,
							new ConfirmCallback() {
								public void onConfirm() {
									for (String p : attachedFilePaths)
										fileManager.deleteFile(p);
									attachedFilePaths.clear();
									if (attachedFilesContainer != null) {
										attachedFilesContainer.removeAllViews();
										attachedFilesContainer.setVisibility(View.GONE);
									}
									updateAttachCount();
								}
							}
						);
					}
				});
		}

        // Save Entry
        View btnSave = findViewById(R.id.btnSaveEntry);
        if (btnSave != null)
            btnSave.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (validate()) saveEntry(false);
                }
            });
			
		if (inputDob != null) {
			inputDob.setOnClickListener(new View.OnClickListener() {
					public void onClick(View v) {
						showCustomDatePicker();
					}
				});
				
			View btnDraft = findViewById(R.id.btnSaveDraft);
			if (btnDraft != null) {
				btnDraft.setOnClickListener(new View.OnClickListener() {
						public void onClick(View v) {
							hideKeyboard();
							saveEntry(true);
						}				
					});
			}

			//  To stop the keyboard from coming
			inputDob.setFocusable(false);
			inputDob.setClickable(true);
			}	
    }
	
	private void hideKeyboard() {
		android.view.inputmethod.InputMethodManager imm =
			(android.view.inputmethod.InputMethodManager)
			getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
		View focus = getCurrentFocus();
		if (focus != null && imm != null)
			imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
	}
	
	// ===== CUSTOM DATE PICKER =====
	// ════════════════════════════════════
	private void showCustomDatePicker() {
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		LayoutInflater inflater = getLayoutInflater();
		View dialogView = inflater.inflate(R.layout.date_picker_dialog, null);
		builder.setView(dialogView);

		final AlertDialog dialog = builder.create();
		dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
		dialog.show();

		// NumberPickers setup
		final NumberPicker dayPicker = (NumberPicker) dialogView.findViewById(R.id.numberPickerDay);
		final NumberPicker monthPicker = (NumberPicker) dialogView.findViewById(R.id.numberPickerMonth);
		final NumberPicker yearPicker = (NumberPicker) dialogView.findViewById(R.id.numberPickerYear);

		int whiteColor = android.graphics.Color.WHITE;
		setNumberPickerTextColor(dayPicker, whiteColor);
		setNumberPickerTextColor(monthPicker, whiteColor);
		setNumberPickerTextColor(yearPicker, whiteColor);

		int primaryColor = android.graphics.Color.parseColor("#38bdf8");
		setNumberPickerDividerColor(dayPicker, primaryColor);
		setNumberPickerDividerColor(monthPicker, primaryColor);
		setNumberPickerDividerColor(yearPicker, primaryColor);
		// ------------------------------------------------

		// Day - 1 to 31
		dayPicker.setMinValue(1);
		dayPicker.setMaxValue(31);

		// Month - 1 to 12
		monthPicker.setMinValue(1);
		monthPicker.setMaxValue(12);

		// Year - 1900 to current year
		int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
		yearPicker.setMinValue(1900);
		yearPicker.setMaxValue(currentYear);

		// Current date set 
		if (inputDob.getText().toString().isEmpty()) {
			java.util.Calendar cal = java.util.Calendar.getInstance();
			dayPicker.setValue(cal.get(java.util.Calendar.DAY_OF_MONTH));
			monthPicker.setValue(cal.get(java.util.Calendar.MONTH) + 1);
			yearPicker.setValue(cal.get(java.util.Calendar.YEAR));
		} else {
			try {
				String[] parts = inputDob.getText().toString().split("/");
				if (parts.length == 3) {
					dayPicker.setValue(Integer.parseInt(parts[0]));
					monthPicker.setValue(Integer.parseInt(parts[1]));
					yearPicker.setValue(Integer.parseInt(parts[2]));
				}
			} catch (Exception e) {
				java.util.Calendar cal = java.util.Calendar.getInstance();
				dayPicker.setValue(cal.get(java.util.Calendar.DAY_OF_MONTH));
				monthPicker.setValue(cal.get(java.util.Calendar.MONTH) + 1);
				yearPicker.setValue(cal.get(java.util.Calendar.YEAR));
			}
		}

		// Month change day adjust
		monthPicker.setOnValueChangedListener(new NumberPicker.OnValueChangeListener() {
				@Override
				public void onValueChange(NumberPicker picker, int oldVal, int newVal) {
					int maxDays = getDaysInMonth(newVal, yearPicker.getValue());
					if (dayPicker.getValue() > maxDays) {
						dayPicker.setValue(maxDays);
					}
					dayPicker.setMaxValue(maxDays);
				}
			});

		// Year change day adjust
		yearPicker.setOnValueChangedListener(new NumberPicker.OnValueChangeListener() {
				@Override
				public void onValueChange(NumberPicker picker, int oldVal, int newVal) {
					int maxDays = getDaysInMonth(monthPicker.getValue(), newVal);
					if (dayPicker.getValue() > maxDays) {
						dayPicker.setValue(maxDays);
					}
					dayPicker.setMaxValue(maxDays);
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

		// Cancel button
		dialogView.findViewById(R.id.btnDateCancel).setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					dialog.dismiss();
				}
			});

		// Set button
		dialogView.findViewById(R.id.btnDateSet).setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					int day = dayPicker.getValue();
					int month = monthPicker.getValue();
					int year = yearPicker.getValue();

					String selectedDate = String.format("%02d/%02d/%04d", day, month, year);
					inputDob.setText(selectedDate);

					int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
					int age = currentYear - year;
					inputAge.setText(String.valueOf(age));

					dialog.dismiss();
				}
			});
	}
	
	private void showYearPickerFor(final EditText targetField) {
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
		String existing = targetField.getText().toString().trim();
		try {
			int y = Integer.parseInt(existing);
			if (y >= 1950 && y <= currentYear) yearPicker.setValue(y);
			else yearPicker.setValue(currentYear);
		} catch (Exception e) {
			yearPicker.setValue(currentYear);
		}
		setNumberPickerTextColor(yearPicker, android.graphics.Color.WHITE);
		setNumberPickerDividerColor(yearPicker,
									android.graphics.Color.parseColor("#38bdf8"));
		LinearLayout.LayoutParams pickerParams = new LinearLayout.LayoutParams(
			LinearLayout.LayoutParams.MATCH_PARENT,
			LinearLayout.LayoutParams.WRAP_CONTENT);
		pickerParams.bottomMargin = dp(20);
		yearPicker.setLayoutParams(pickerParams);
		layout.addView(yearPicker);

		LinearLayout btnRow = new LinearLayout(this);
		btnRow.setOrientation(LinearLayout.HORIZONTAL);
		btnRow.setGravity(android.view.Gravity.CENTER);

		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setView(layout);
		final AlertDialog dialog = builder.create();
		dialog.getWindow().setBackgroundDrawable(
			new ColorDrawable(android.graphics.Color.TRANSPARENT));

		// Clear
		Button btnClear = new Button(this);
		btnClear.setText("Clear");
		btnClear.setTextColor(0xFFef4444);
		btnClear.setTextSize(14);
		btnClear.setBackgroundResource(R.drawable.bg_filter_danger);
		LinearLayout.LayoutParams clearParams =
			new LinearLayout.LayoutParams(0, dp(48), 1f);
		clearParams.rightMargin = dp(8);
		btnClear.setLayoutParams(clearParams);
		btnClear.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					targetField.setText("");
					dialog.dismiss();
				}
			});
		btnRow.addView(btnClear);

		// Cancel
		Button btnCancel = new Button(this);
		btnCancel.setText("Cancel");
		btnCancel.setTextColor(0xFF8b949e);
		btnCancel.setTextSize(14);
		btnCancel.setBackgroundResource(R.drawable.bg_btn_outline);
		LinearLayout.LayoutParams cancelParams =
			new LinearLayout.LayoutParams(0, dp(48), 1f);
		cancelParams.rightMargin = dp(8);
		btnCancel.setLayoutParams(cancelParams);
		btnCancel.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) { dialog.dismiss(); }
			});
		btnRow.addView(btnCancel);

		// Set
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
	
	// Helper method to get days in month
	private int getDaysInMonth(int month, int year) {
		switch(month) {
			case 1: case 3: case 5: case 7: case 8: case 10: case 12:
				return 31;
			case 4: case 6: case 9: case 11:
				return 30;
			case 2:
				// Leap year check
				if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) {
					return 29;
				} else {
					return 28;
				}
			default:
				return 31;
		}
	}
	
	// Method to set the text color of NumberPicker
	private void setNumberPickerTextColor(NumberPicker numberPicker, int color) {
		try {
			//  Change the text color of numbers
			java.lang.reflect.Field selectorWheelPaintField = numberPicker.getClass()
				.getDeclaredField("mSelectorWheelPaint");
			selectorWheelPaintField.setAccessible(true);
			((android.graphics.Paint) selectorWheelPaintField.get(numberPicker)).setColor(color);

			//  Change the color of all child views
			final int count = numberPicker.getChildCount();
			for (int i = 0; i < count; i++) {
				View child = numberPicker.getChildAt(i);
				if (child instanceof EditText) {
					((EditText) child).setTextColor(color);
					((EditText) child).setHighlightColor(color); //  Highlight color
				}
			}

			//  Refresh
			numberPicker.invalidate();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

//  Method to set the NumberPicker's divider color (optional)
	private void setNumberPickerDividerColor(NumberPicker numberPicker, int color) {
		try {
			java.lang.reflect.Field dividerField = numberPicker.getClass().getDeclaredField("mSelectionDivider");
			dividerField.setAccessible(true);
			dividerField.set(numberPicker, new android.graphics.drawable.ColorDrawable(color));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
    // ===== SAVE ENTRY =====
    // ════════════════════════════════════
    private void saveEntry(final boolean isDraft) {
		if (!isDraft) {
			String name = inputFullName.getText().toString().trim();
			if (name.isEmpty()) {
				inputFullName.setError("Full name required");
				inputFullName.requestFocus();
				return;
			} else {
				inputFullName.setError(null); // clear error
			}

			if (spinnerType.getSelectedItem().toString().equals("Select")) {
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

		} else {
			String name = inputFullName.getText().toString().trim();
			if (name.isEmpty()) {
				inputFullName.setError("Name required even for draft");
				inputFullName.requestFocus();
				return;
			} else {
				inputFullName.setError(null);
			}
		}

		final Entry e = buildEntry();
		showLoading();
		new Thread(new Runnable() {
				public void run() {
					final long id = db.saveEntry(e, isDraft);
					if (id != -1) {
						List<String> finalPaths = new ArrayList<String>();
						for (String tempPath : attachedFilePaths) {
							File src = new File(tempPath);
							if (src.exists()) {
								String entryPath = fileManager.saveAttachmentFromFile(src, (int) id);
								if (!entryPath.isEmpty()) {
									fileManager.deleteFile(tempPath);
									finalPaths.add(entryPath);
								} else {
									finalPaths.add(tempPath);
								}
							}
						}
						if (!finalPaths.isEmpty()) db.saveFiles((int) id, finalPaths);

						if (!avatarPath.isEmpty()) {
							String renamed = fileManager.renameAvatarToEntryId(avatarPath, (int) id);
							if (!renamed.equals(avatarPath)) {
								android.content.ContentValues cv =
									new android.content.ContentValues();
								cv.put(DatabaseHelper.COL_AVATAR_PATH, renamed);
								db.getWritableDatabase().update(
									DatabaseHelper.TABLE_ENTRIES, cv,
									DatabaseHelper.COL_ID + "=?",
									new String[]{String.valueOf(id)});
							}
						}

						e.id = (int) id;
						e.isDraft = isDraft;
						sendEntryNotification(e, false);

						runOnUiThread(new Runnable() {
								public void run() {
									hideLoading();
									if (isDraft) {
										showColorToast("Draft saved: " + e.fullName, 0xFF6b7280);
									} else {
										showColorToast("Entry saved: " + e.fullName, 0xFF22c55e);
										clearForm();
									}
								}
							});
					} else {
						runOnUiThread(new Runnable() {
								public void run() {
									hideLoading();
									showColorToast("Save failed. Try again.", 0xFFef4444);
								}
							});
					}
				}
			}).start();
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

	private void showRedToast(String msg) {
		showColorToast(msg, 0xFFef4444);
	}

    private Entry buildEntry() {
        Entry e = new Entry();
        // S1
        e.type       = spinnerType.getSelectedItem().toString();
        e.gender     = spinnerGender.getSelectedItem().toString();
		e.riskLevel  = spinnerRisk.getSelectedItem().toString();
        e.fullName   = txt(inputFullName);
        e.username   = txt(inputUsername);
        e.aliases    = txt(inputAliases);
        e.profileId  = txt(inputProfileId);
        e.avatarPath = avatarPath;
        // S2
        e.nid           = txt(inputNid);
        e.dob           = txt(inputDob);
        e.age           = txt(inputAge);
        e.bloodGroup    = spinnerBlood.getSelectedItem().toString();
        e.nationality   = txt(inputNationality);
        e.languages     = txt(inputLanguages);
        e.height        = txt(inputHeight);
        e.weight        = txt(inputWeight);
        e.hairColor     = txt(inputHair);
        e.eyeColor      = txt(inputEye);
        e.skinTone      = txt(inputSkin);
        e.marks         = txt(inputMarks);
        e.maritalStatus = txt(inputMarital);
        e.spouse        = txt(inputSpouse);
        // S3
        e.phones  		= getFieldValues(phoneContainer);
        e.emails  		= getFieldValues(emailContainer);
        e.socials 		= getSocialValues();
        // S4
        e.country           = txt(inputCountry);
        e.city              = txt(inputCity);
        e.currentAddress    = txt(inputCurrentAddr);
        e.permanentAddress  = txt(inputPermAddr);
        e.street            = txt(inputStreet);
        e.zipCode           = txt(inputZip);
        e.coordinates       = txt(inputCoords);
        e.frequentLocations = txt(inputFreqLoc);
        // S5
        e.familyData = txt(inputFamilyData);
        // S6
        e.educationLevel  = spinnerEducation.getSelectedItem().toString();
        e.institution     = txt(inputInstitution);
        e.institutionType = spinnerInstType.getSelectedItem().toString();
        e.passingYear     = txt(inputPassYear);
        e.degree          = txt(inputDegree);
        e.result          = txt(inputResult);
        e.certifications  = txt(inputCerts);
        // S7
        e.employmentStatus  = spinnerEmployment.getSelectedItem().toString();
        e.company           = txt(inputCompany);
        e.jobTitle          = txt(inputJobTitle);
        e.employmentStart   = txt(inputEmpStart);
        e.income            = txt(inputIncome);
        e.employmentHistory = txt(inputEmpHistory);
        e.businessOwnership = txt(inputBusiness);
        e.officeAddress     = txt(inputOfficeAddr);
        // S8
        e.bankDetails    = txt(inputBank);
        e.mfsAccounts    = txt(inputMfs);
        e.incomeSource   = txt(inputIncomeSource);
        e.tin            = txt(inputTin);
        e.financialRisk  = spinnerFinancialRisk.getSelectedItem().toString();
        e.loanInfo       = txt(inputLoan);
        e.financialNotes = txt(inputFinancialNotes);
        // S9
        e.legalStatus       = spinnerLegal.getSelectedItem().toString();
        e.criminalRecord    = txt(inputCriminal);
        e.courtCases        = txt(inputCourt);
        e.immigrationRecord = txt(inputImmigration);
        e.legalNotes        = txt(inputLegalNotes);
        // S10
        e.primarySocial     = txt(inputPrimarySocial);
        e.allSocialProfiles = txt(inputAllSocial);
        e.platformUsernames = txt(inputUsernames);
        e.forumHandles      = txt(inputForumHandles);
        // S11
        e.vehicles   = txt(inputVehicles);
        e.realEstate = txt(inputRealEstate);
        e.insurance  = txt(inputInsurance);
        // S12
        e.primaryDevice = txt(inputDevice);
        e.ipAddresses   = txt(inputIp);
        e.deviceIds     = txt(inputDeviceIds);
        e.callLogs      = txt(inputCallLogs);
        // S13        
        e.timeline      = txt(inputTimeline);
        e.behavioralObs = txt(inputBehavior);
        e.associates    = txt(inputAssociates);
        e.intelNotes    = txt(inputIntelNotes);
        // S14
        e.attachedFiles = new ArrayList<String>(attachedFilePaths);

        return e;
    }

    // VALIDATE
    private boolean validate() {
        if (inputFullName.getText().toString().trim().isEmpty()) {
            inputFullName.setError("Full name is required");
            inputFullName.requestFocus();
            return false;
        }
        return true;
    }

    // ===== CLEAR FORM =====
    // ════════════════════════════════════
    private void clearForm() {
        // S1
        inputFullName.setText(""); inputUsername.setText("");
        inputAliases.setText(""); inputProfileId.setText("");
        spinnerType.setSelection(0); spinnerGender.setSelection(0); spinnerRisk.setSelection(0);
        avatarPath = "";
        if (avatarImage != null) {
			avatarImage.setImageResource(R.drawable.ic_avatar);
			avatarImage.setBackgroundResource(R.drawable.bg_splash_logo);
		}
        // S2
        inputNid.setText(""); inputDob.setText(""); inputAge.setText("");
        inputNationality.setText(""); inputLanguages.setText("");
        inputHeight.setText(""); inputWeight.setText("");
        inputHair.setText(""); inputEye.setText(""); inputSkin.setText("");
        inputMarks.setText(""); inputMarital.setText(""); inputSpouse.setText("");
        spinnerBlood.setSelection(0);
        // S3
        clearContainer(phoneContainer, 1);
        clearContainer(emailContainer, 1);
        clearContainer(socialContainer, 1);
        clearFirstField(phoneContainer);
        clearFirstField(emailContainer);
        // S4
        inputCountry.setText(""); inputCity.setText("");
        inputCurrentAddr.setText(""); inputPermAddr.setText("");
        inputStreet.setText(""); inputZip.setText("");
        inputCoords.setText(""); inputFreqLoc.setText("");
        // S5
        inputFamilyData.setText("");
        // S6
        inputInstitution.setText(""); inputPassYear.setText("");
        inputDegree.setText(""); inputResult.setText(""); inputCerts.setText("");
        spinnerEducation.setSelection(0); spinnerInstType.setSelection(0);
        // S7
        inputCompany.setText(""); inputJobTitle.setText(""); inputEmpStart.setText("");
        inputIncome.setText(""); inputEmpHistory.setText("");
        inputBusiness.setText(""); inputOfficeAddr.setText("");
        spinnerEmployment.setSelection(0);
        // S8
        inputBank.setText(""); inputMfs.setText(""); inputIncomeSource.setText("");
        inputTin.setText(""); inputLoan.setText(""); inputFinancialNotes.setText("");
        spinnerFinancialRisk.setSelection(0);
        // S9
        inputCriminal.setText(""); inputCourt.setText("");
        inputImmigration.setText(""); inputLegalNotes.setText("");
        spinnerLegal.setSelection(0);
        // S10
        inputPrimarySocial.setText(""); inputAllSocial.setText("");
        inputUsernames.setText(""); inputForumHandles.setText("");
        // S11
        inputVehicles.setText(""); inputRealEstate.setText(""); inputInsurance.setText("");
        // S12
        inputDevice.setText(""); inputIp.setText("");
        inputDeviceIds.setText(""); inputCallLogs.setText("");
        // S13
        inputTimeline.setText(""); inputBehavior.setText("");
        inputAssociates.setText(""); inputIntelNotes.setText("");      
        // S14
        attachedFilePaths.clear();
        if (attachedFilesContainer != null) {
            attachedFilesContainer.removeAllViews();
            attachedFilesContainer.setVisibility(View.GONE);
			updateAttachCount();
        }

		
    }

    // ===== ATTACHED FILES =====
    // ════════════════════════════════════
    private void addAttachedFileRow(final String path, final String name) {
		if (attachedFilesContainer == null) return;

		final LinearLayout box = new LinearLayout(this);
		box.setOrientation(LinearLayout.VERTICAL);
		box.setGravity(android.view.Gravity.CENTER);
		box.setBackgroundResource(R.drawable.bg_card);
		LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(dp(90), dp(90));
		bp.rightMargin = dp(8);
		box.setLayoutParams(bp);
		box.setPadding(dp(2), dp(2), dp(2), dp(2));

		final String fileType = getAttachFileType(name);
		final int iconColor = getAttachFileIconColor(fileType);

		// iconView
		final ImageView iconView = new ImageView(this);
		iconView.setScaleType(ImageView.ScaleType.CENTER_CROP);

		// nameTv
		final TextView nameTv = new TextView(this);
		nameTv.setText(name);
		nameTv.setTextColor(0xFFe6edf3);
		nameTv.setTextSize(9);
		nameTv.setMaxLines(2);
		nameTv.setGravity(android.view.Gravity.CENTER);
		nameTv.setEllipsize(android.text.TextUtils.TruncateAt.END);

		if ("image".equals(fileType) || "photo".equals(fileType)) {
			// Full size, no name, no background
			iconView.setLayoutParams(new LinearLayout.LayoutParams(
										 LinearLayout.LayoutParams.MATCH_PARENT,
										 LinearLayout.LayoutParams.MATCH_PARENT));
			box.setBackgroundResource(0);
			nameTv.setVisibility(View.GONE);

			// Background thread এ thumbnail load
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
											iconView.clearColorFilter();
											iconView.setImageBitmap(bmp);
										}
									});
							} else {
								runOnUiThread(new Runnable() {
										public void run() {
											iconView.setImageResource(R.drawable.ic_image);
											iconView.setColorFilter(0xFF38bdf8,
																	android.graphics.PorterDuff.Mode.SRC_IN);
										}
									});
							}
						} catch (Exception e) { e.printStackTrace(); }
					}
				}).start();
		} else {
			// Normal icon
			iconView.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
			iconView.setImageResource(getAttachFileIcon(fileType));
			iconView.setColorFilter(iconColor, android.graphics.PorterDuff.Mode.SRC_IN);
		}

		box.addView(iconView);
		box.addView(nameTv);

		// Click
		box.setOnClickListener(new View.OnClickListener() {
				public void onClick(View v) {
					if ("image".equals(fileType) || "photo".equals(fileType)) {
						showImagePreview(path);
					} else if ("audio".equals(fileType)) {
						showAudioPlayer(path, name);
					} else if ("video".equals(fileType)) {
						showVideoPlayer(path, name);
					} else if ("text".equals(fileType) || "code".equals(fileType) ||
							   "markdown".equals(fileType)) {
						showTextViewer(path, name);
					} else {
						openFile(path);
					}
				}
			});

		// Long press
		box.setOnLongClickListener(new View.OnLongClickListener() {
				public boolean onLongClick(View v) {
					showFileOptionsDialog(
						name, false, true, false, true,
						new OptionsCallback() {
							public void onPreview() {}
							public void onOpenWith() { openFile(path); }
							public void onDownload() {}
							public void onRemove() {
								attachedFilePaths.remove(path);
								fileManager.deleteFile(path);
								attachedFilesContainer.removeView(box);
								if (attachedFilesContainer.getChildCount() == 0)
									attachedFilesContainer.setVisibility(View.GONE);
								updateAttachCount();
							}
						}
					);
					return true;
				}
			});

		attachedFilesContainer.addView(box);
		attachedFilesContainer.setVisibility(View.VISIBLE);
		updateAttachCount();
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
	
	private void showFileRemoveDialog(
        final String path, final String name, final View box) {
		showConfirmDialog(
			"Remove File",
			"\"" + name + "\" will be removed.",
			"Remove",
			0xFFef4444,
			new ConfirmCallback() {
				public void onConfirm() {
					attachedFilePaths.remove(path);
					fileManager.deleteFile(path);
					attachedFilesContainer.removeView(box);
					if (attachedFilesContainer.getChildCount() == 0)
						attachedFilesContainer.setVisibility(View.GONE);
					updateAttachCount();
				}
			}
		);
	}

    //  Icon color according to file type
	private int getAttachFileIconColor(String fileType) {
		switch(fileType) {
			case "image": return 0xFF38bdf8;      // Blue
			case "svg":         return 0xFF38bdf8; // Blue
			case "video": return 0xFFa78bfa;      // Purple
			case "audio": return 0xFF22c55e;      // Green
			case "pdf": return 0xFFef4444;        // Red
			case "document": return 0xFFf59e0b;   // Orange
			case "text": return 0xFF8b949e;       // Gray
			case "python": return 0xFF4B8BBE;     // Python blue
			case "markdown": return 0xFF6c757d;   // Dark gray
			case "html": return 0xFFe34c26;       // HTML orange
			case "php": return 0xFF8892bf;        // PHP purple-blue
			case "code": return 0xFF569cd6;       // Code blue
			case "git": return 0xFFf14e32;        // Git orange-red
			case "spreadsheet": return 0xFF0f9d58; // Google Sheets green
			case "excel": return 0xFF1e6f3f;      // Excel green
			case "apk": return 0xFF10b981; 		  // Teal
			case "zip": return 0xFF6c757d;        // Dark gray
			case "archive": return 0xFF6c757d;    // Dark gray
			default: return 0xFF8b949e;           // Default gray
		}
	}

    //  Determine file type
	private String getAttachFileType(String fileName) {
		if (fileName == null) return "file";
		String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();

		if (extension.matches("jpg|jpeg|png|gif|bmp|webp")) return "image";
		if (extension.matches("svg")) return "svg";
		if (extension.matches("mp4|3gp|avi|mkv|mov|wmv")) return "video";
		if (extension.matches("mp3|wav|aac|ogg|m4a")) return "audio";
		if (extension.matches("pdf")) return "pdf";
		if (extension.matches("doc|docx|rtf")) return "document";
		if (extension.matches("txt")) return "text";
		if (extension.matches("md")) return "markdown";
		if (extension.matches("html")) return "html";
		if (extension.matches("php")) return "php";
		if (extension.matches("py")) return "python";
		if (extension.matches("git")) return "git";
		if (extension.matches("xls|xlsm|xltm|xlsb|xltx|ods|xlw")) return "spreadsheet";
		if (extension.matches("xlsk")) return "excel";
		if (extension.matches("jshtm|css|java|kt|xml|json|sh|ts|c|cpp|h|rb|go|rs|sql")) return "code";
		if (extension.matches("apk|aab")) return "apk";
		if (extension.matches("zip")) return "zip";
		if (extension.matches("rar|7z|tar|gz|gzip|tar.gz|tgz|bz2|xz")) return "archive";

		return "file";
	}

    //  Icons by file type
	private int getAttachFileIcon(String fileType) {
		switch(fileType) {
			case "image": return R.drawable.ic_image;
			case "svg":         return R.drawable.ic_svg;
			case "video": return R.drawable.ic_video;
			case "audio": return R.drawable.ic_music;
			case "pdf": return R.drawable.ic_pdf;
			case "document": return R.drawable.ic_file_word;
			case "text": return R.drawable.ic_file_text;
			case "python": return R.drawable.ic_python;
			case "markdown": return R.drawable.ic_markdown;
			case "html": return R.drawable.ic_html;
			case "php": return R.drawable.ic_php;
			case "code": return R.drawable.ic_code;
			case "git": return R.drawable.ic_git;
			case "spreadsheet": return R.drawable.ic_spreadsheet;
			case "excel": return R.drawable.ic_excel;
			case "apk": return R.drawable.ic_android;
			case "zip": return R.drawable.ic_zip;
			case "archive": return R.drawable.ic_archive;
			default: return R.drawable.ic_documents;
		}
	}

    //  Getting file size
	private String getFileSizeInfo(String path) {
		try {
			if (path.startsWith("content://")) {
				android.database.Cursor cursor = getContentResolver().query(
					android.net.Uri.parse(path), null, null, null, null);
				if (cursor != null && cursor.moveToFirst()) {
					int sizeIndex = cursor.getColumnIndex(MediaStore.MediaColumns.SIZE);
					if (sizeIndex >= 0) {
						long size = cursor.getLong(sizeIndex);
						cursor.close();
						return formatFileSize(size);
					}
					cursor.close();
				}
			} else {
				File file = new File(path);
				if (file.exists()) {
					return formatFileSize(file.length());
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return "Unknown size";
	}

    //  File size format
	private String formatFileSize(long size) {
		if (size <= 0) return "0 B";
		final String[] units = new String[]{"B", "KB", "MB", "GB", "TB"};
		int digitGroups = (int) (Math.log10(size) / Math.log10(1024));
		return new java.text.DecimalFormat("#,##0.#")
			.format(size / Math.pow(1024, digitGroups)) + " " + units[digitGroups];
	}

    // processAttachedFile  Method
	private void processAttachedFile(Uri uri) {
		if (uri == null) return;

		// Duplicate check — by name
		String name = fileManager.getFileName(uri);
		for (String existing : attachedFilePaths) {
			String existingName = existing.contains("/") ?
				existing.substring(existing.lastIndexOf("/") + 1) : existing;
			if (existingName.equals(name)) {
				showToast("File already attached");
				return;
			}
		}

		String savedPath = fileManager.saveManualFile(uri); // temp folder এ রাখো
		if (savedPath.isEmpty()) {
			showToast("Failed to attach file");
			return;
		}

		attachedFilePaths.add(savedPath);
		if (name == null || name.isEmpty()) name = "file_" + attachedFilePaths.size();
		addAttachedFileRow(savedPath, name);
	}

   //  Getting file name from URI
	private String getFileName(Uri uri) {
		String result = null;
		if (uri.getScheme().equals("content")) {
			android.database.Cursor cursor = getContentResolver().query(uri, null, null, null, null);
			try {
				if (cursor != null && cursor.moveToFirst()) {
					int nameIndex = cursor.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME);
					if (nameIndex >= 0) {
						result = cursor.getString(nameIndex);
					}
				}
			} finally {
				if (cursor != null) cursor.close();
			}
		}
		if (result == null) {
			result = uri.getPath();
			int cut = result.lastIndexOf('/');
			if (cut != -1) {
				result = result.substring(cut + 1);
			}
		}
		return result;
	}

    // updateAttachCount Method
	private void updateAttachCount() {
		TextView ct = (TextView) findViewById(R.id.attachCountText);
		View cl = findViewById(R.id.btnClearAttachments);
		int n = attachedFilePaths.size();

		if (ct != null) {
			if (n == 0) {
				ct.setText("No files attached");
				ct.setVisibility(View.VISIBLE);
			} else {
				ct.setText(n + " file" + (n > 1 ? "s" : "") + " attached");
				ct.setVisibility(View.VISIBLE);
			}
		}
		if (cl != null)
			cl.setVisibility(n > 0 ? View.VISIBLE : View.GONE);
		if (attachedFilesContainer != null && n == 0)
			attachedFilesContainer.setVisibility(View.GONE);
	}

   // showToast Method
	private void showToast(String message) {
		Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
	}
	

    // ===== HELPERS =====
    // ════════════════════════════════════
    private String txt(EditText et) {
        return et != null ? et.getText().toString().trim() : "";
    }

    
    private List<String> getFieldValues(LinearLayout container) {
		List<String> list = new ArrayList<String>();
		for (int i = 0; i < container.getChildCount(); i++) {
			View child = container.getChildAt(i);
			if (child instanceof LinearLayout) {
				LinearLayout row = (LinearLayout) child;
				// Find EditText in the row (first child)
				if (row.getChildCount() > 0 && row.getChildAt(0) instanceof EditText) {
					String val = ((EditText) row.getChildAt(0)).getText().toString().trim();
					if (!val.isEmpty()) list.add(val);
				}
			}
		}
		return list;
	}

    private List<String> getSocialValues() {
		List<String> list = new ArrayList<String>();
		for (int i = 0; i < socialContainer.getChildCount(); i++) {
			View child = socialContainer.getChildAt(i);
			if (child instanceof LinearLayout) {
				LinearLayout row = (LinearLayout) child;
				String platform = "", url = "";
				// Platform is first child, URL is second child
				if (row.getChildCount() >= 2) {
					if (row.getChildAt(0) instanceof EditText)
						platform = ((EditText) row.getChildAt(0)).getText().toString().trim();
					if (row.getChildAt(1) instanceof EditText)
						url = ((EditText) row.getChildAt(1)).getText().toString().trim();
				}
				if (!platform.isEmpty() || !url.isEmpty())
					list.add(platform + "|" + url);
			}
		}
		return list;
	}

    private void clearContainer(LinearLayout container, int keepCount) {
		int count = container.getChildCount();
		if (count > keepCount) {
			container.removeViews(keepCount, count - keepCount);
		}
	}

    private void clearFirstField(LinearLayout container) {
		if (container.getChildCount() > 0) {
			View firstChild = container.getChildAt(0);
			if (firstChild instanceof LinearLayout) {
				LinearLayout firstRow = (LinearLayout) firstChild;
				if (firstRow.getChildCount() > 0 && firstRow.getChildAt(0) instanceof EditText) {
					((EditText) firstRow.getChildAt(0)).setText("");
				}
			}
		}
	}
	
	// Add phone field with remove button
	private void addPhoneField() {
		final LinearLayout row = new LinearLayout(this);
		row.setOrientation(LinearLayout.HORIZONTAL);
		row.setGravity(android.view.Gravity.CENTER_VERTICAL);
		LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
			LinearLayout.LayoutParams.MATCH_PARENT,
			LinearLayout.LayoutParams.WRAP_CONTENT);
		rowParams.topMargin = dp(8);
		row.setLayoutParams(rowParams);

		// Phone EditText 
		EditText phoneEdit = new EditText(this);
		phoneEdit.setHint("+880...");
		phoneEdit.setHintTextColor(0xFF484f58);
		phoneEdit.setTextColor(0xFFe6edf3);
		phoneEdit.setTextSize(14);
		phoneEdit.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
		phoneEdit.setBackgroundResource(R.drawable.bg_input);
		phoneEdit.setPadding(dp(12), 0, dp(12), 0);

		LinearLayout.LayoutParams phoneParams = new LinearLayout.LayoutParams(
			0, dp(48), 1f);  // height 48dp
		phoneParams.rightMargin = dp(8);
		phoneEdit.setLayoutParams(phoneParams);

		// Remove button 
		TextView removeBtn = new TextView(this);
		removeBtn.setText("X");
		removeBtn.setTextColor(0xFFFFFFFF); 
		removeBtn.setTextSize(16);  
		removeBtn.setGravity(android.view.Gravity.CENTER);
		removeBtn.setTypeface(null, android.graphics.Typeface.BOLD);  // Bold

		LinearLayout.LayoutParams removeParams = new LinearLayout.LayoutParams(
			dp(46), dp(46));
		removeBtn.setLayoutParams(removeParams);

		// Background with corner radius
		android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
		drawable.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
		drawable.setColor(0xFFef4444);  
		drawable.setCornerRadius(dp(8)); 

		removeBtn.setBackground(drawable);

		// Click listener
		removeBtn.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					if (phoneContainer.getChildCount() > 1) {
						phoneContainer.removeView(row);
					} else {
						Toast.makeText(MainActivity.this, 
									   "At least one phone field required", 
									   Toast.LENGTH_SHORT).show();
					}
				}
			});

		row.addView(phoneEdit);
		row.addView(removeBtn);
		phoneContainer.addView(row);
	}

	// Add email field with remove button
	private void addEmailField() {
		final LinearLayout row = new LinearLayout(this);
		row.setOrientation(LinearLayout.HORIZONTAL);
		row.setGravity(android.view.Gravity.CENTER_VERTICAL);
		LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
			LinearLayout.LayoutParams.MATCH_PARENT,
			LinearLayout.LayoutParams.WRAP_CONTENT);
		rowParams.topMargin = dp(8);
		row.setLayoutParams(rowParams);

		// Email EditText 
		EditText emailEdit = new EditText(this);
		emailEdit.setHint("example@mail.com");
		emailEdit.setHintTextColor(0xFF484f58);
		emailEdit.setTextColor(0xFFe6edf3);
		emailEdit.setTextSize(14);
		emailEdit.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
		emailEdit.setBackgroundResource(R.drawable.bg_input);
		emailEdit.setPadding(dp(12), 0, dp(12), 0);

		LinearLayout.LayoutParams emailParams = new LinearLayout.LayoutParams(
			0, dp(48), 1f); 
		emailParams.rightMargin = dp(8);
		emailEdit.setLayoutParams(emailParams);

		// Remove button 
		TextView removeBtn = new TextView(this);
		removeBtn.setText("X");
		removeBtn.setTextColor(0xFFFFFFFF);
		removeBtn.setTextSize(16);
		removeBtn.setGravity(android.view.Gravity.CENTER);
		removeBtn.setTypeface(null, android.graphics.Typeface.BOLD);

		LinearLayout.LayoutParams removeParams = new LinearLayout.LayoutParams(
			dp(46), dp(46));  // 46x46 square
		removeBtn.setLayoutParams(removeParams);

		android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
		drawable.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
		drawable.setColor(0xFFef4444);
		drawable.setCornerRadius(dp(8));

		removeBtn.setBackground(drawable);

		removeBtn.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					if (emailContainer.getChildCount() > 1) {
						emailContainer.removeView(row);
					} else {
						Toast.makeText(MainActivity.this, 
									   "At least one email field required", 
									   Toast.LENGTH_SHORT).show();
					}
				}
			});

		row.addView(emailEdit);
		row.addView(removeBtn);
		emailContainer.addView(row);
	}

   // Add social field with remove button
	private void addSocialField() {
		final LinearLayout row = new LinearLayout(this);
		row.setOrientation(LinearLayout.HORIZONTAL);
		row.setGravity(android.view.Gravity.CENTER_VERTICAL);
		LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
			LinearLayout.LayoutParams.MATCH_PARENT,
			LinearLayout.LayoutParams.WRAP_CONTENT);
		rowParams.topMargin = dp(8);
		row.setLayoutParams(rowParams);

		// Platform EditText
		EditText platformEdit = new EditText(this);
		platformEdit.setHint("Platform");
		platformEdit.setHintTextColor(0xFF484f58);
		platformEdit.setTextColor(0xFFe6edf3);
		platformEdit.setTextSize(13);
		platformEdit.setBackgroundResource(R.drawable.bg_input);
		platformEdit.setPadding(dp(10), 0, dp(10), 0);
		LinearLayout.LayoutParams platformParams = new LinearLayout.LayoutParams(
			0, dp(48), 1f); 
		platformParams.rightMargin = dp(6);
		platformEdit.setLayoutParams(platformParams);

		// URL/Username 
		EditText urlEdit = new EditText(this);
		urlEdit.setHint("URL / Username");
		urlEdit.setHintTextColor(0xFF484f58);
		urlEdit.setTextColor(0xFFe6edf3);
		urlEdit.setTextSize(13);
		urlEdit.setBackgroundResource(R.drawable.bg_input);
		urlEdit.setPadding(dp(10), 0, dp(10), 0);
		LinearLayout.LayoutParams urlParams = new LinearLayout.LayoutParams(
			0, dp(48), 2f);  
		urlParams.rightMargin = dp(8);
		urlEdit.setLayoutParams(urlParams);

		// Remove button 
		TextView removeBtn = new TextView(this);
		removeBtn.setText("X");
		removeBtn.setTextColor(0xFFFFFFFF);
		removeBtn.setTextSize(16);
		removeBtn.setGravity(android.view.Gravity.CENTER);
		removeBtn.setTypeface(null, android.graphics.Typeface.BOLD);

		LinearLayout.LayoutParams removeParams = new LinearLayout.LayoutParams(
			dp(46), dp(46));  // 46x46 square
		removeBtn.setLayoutParams(removeParams);

		android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
		drawable.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
		drawable.setColor(0xFFef4444);
		drawable.setCornerRadius(dp(8));

		removeBtn.setBackground(drawable);

		removeBtn.setOnClickListener(new View.OnClickListener() {
				@Override
				public void onClick(View v) {
					if (socialContainer.getChildCount() > 1) {
						socialContainer.removeView(row);
					} else {
						Toast.makeText(MainActivity.this, 
									   "At least one social field required", 
									   Toast.LENGTH_SHORT).show();
					}
				}
			});

		row.addView(platformEdit);
		row.addView(urlEdit);
		row.addView(removeBtn);
		socialContainer.addView(row);
	}

    // ===== ACTIVITY RESULT — Avatar + Files =====
    // ══════════════════════════════════════════════
    @Override
	protected void onActivityResult(int req, int res, Intent data) {
		super.onActivityResult(req, res, data);
		if (res != RESULT_OK) return;

		// Avatar gallery result handler - Modified
		if (req == REQ_GALLERY) {
			if (data == null || data.getData() == null) return;
			Uri uri = data.getData();
			String saved = fileManager.saveAvatarTemp(uri);
			if (!saved.isEmpty()) avatarPath = saved;
			else avatarPath = uri.toString();

			try {
				Bitmap bmp = BitmapFactory.decodeFile(avatarPath);
				if (bmp != null) {
					ImageUtils.setCircularImage(avatarImage, bmp);
					avatarImage.setBackgroundResource(R.drawable.bg_avatar);
				} else {
					avatarImage.setImageURI(uri);
				}
			} catch (Exception ex) { ex.printStackTrace(); }
		}

		// Avatar camera result handler - Modified
		if (req == REQ_CAMERA) {
			if (data == null || data.getExtras() == null) return;
			Bitmap bitmap = (Bitmap) data.getExtras().get("data");
			if (bitmap == null || avatarImage == null) return;
			try {
				File tempDir = new File(getFilesDir(), "avatars");
				if (!tempDir.exists()) tempDir.mkdirs();
				File tempFile = new File(tempDir, "avatar_tmp_" + System.currentTimeMillis() + ".jpg");
				java.io.FileOutputStream fos = new java.io.FileOutputStream(tempFile);
				bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
				fos.close();
				avatarPath = tempFile.getAbsolutePath();

				ImageUtils.setCircularImage(avatarImage, bitmap);
				avatarImage.setBackgroundResource(R.drawable.bg_avatar);
			} catch (Exception ex) { ex.printStackTrace(); }
		}

		if (req == REQ_FILE) {
			if (data == null) return;
			if (data.getClipData() != null) {
				int count = data.getClipData().getItemCount();
				for (int i = 0; i < count; i++) {
					Uri uri = data.getClipData().getItemAt(i).getUri();
					processAttachedFile(uri);
				}
			} else if (data.getData() != null) {
				processAttachedFile(data.getData());
			}
		}
	}
	
}


