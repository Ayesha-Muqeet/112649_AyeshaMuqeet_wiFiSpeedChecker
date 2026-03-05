package com.example.wifispeedcheckerapp;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class SettingsActivity extends AppCompatActivity {

    private SharedPreferences sharedPreferences;
    private TextView tvCurrentUnit;
    private AppDatabase db;

    @Override
    protected void attachBaseContext(Context newBase) {
        SharedPreferences prefs = newBase.getSharedPreferences("AppPrefs", MODE_PRIVATE);
        String lang = prefs.getString("Language", "en");
        super.attachBaseContext(LocaleHelper.onAttach(newBase, lang));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        db = AppDatabase.getInstance(this);
        sharedPreferences = getSharedPreferences("AppPrefs", MODE_PRIVATE);

        Toolbar toolbar = findViewById(R.id.settingsToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        // 1. Dark Mode - Auto Detect Current State
        SwitchMaterial switchDarkMode = findViewById(R.id.switchDarkMode);
        
        // Detect if the app is currently in night mode
        int nightModeFlags = getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        boolean isCurrentlyDark = (nightModeFlags == android.content.res.Configuration.UI_MODE_NIGHT_YES);
        
        // Sync switch with current theme state
        switchDarkMode.setChecked(isCurrentlyDark);

        switchDarkMode.setOnClickListener(v -> {
            boolean isChecked = switchDarkMode.isChecked();
            sharedPreferences.edit().putBoolean("DarkMode", isChecked).apply();
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
            Toast.makeText(this, "Theme Updated", Toast.LENGTH_SHORT).show();
        });

        // 2. Unit Selection
        tvCurrentUnit = findViewById(R.id.tvCurrentUnit);
        String unit = sharedPreferences.getString("SpeedUnit", "Mbps");
        tvCurrentUnit.setText(unit);
        findViewById(R.id.rowUnitSelection).setOnClickListener(v -> showUnitDialog());

        // 3. Language
        findViewById(R.id.rowChangeLanguage).setOnClickListener(v -> showLanguageBottomSheet());

        // 4. Clear History
        findViewById(R.id.rowClearHistory).setOnClickListener(v -> showClearHistoryDialog());

        // 5. Rate Us
        findViewById(R.id.rowRateUs).setOnClickListener(v -> openPlayStore());

        // 6. Report a Bug
        findViewById(R.id.rowReportBug).setOnClickListener(v -> sendFeedback());

        // 7. Privacy Policy
        findViewById(R.id.rowPrivacyPolicy).setOnClickListener(v -> 
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")))
        );
    }

    private void showLanguageBottomSheet() {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_language, null);
        bottomSheetDialog.setContentView(view);

        RadioGroup rg = view.findViewById(R.id.rgLanguages);
        MaterialButton btnApply = view.findViewById(R.id.btnApplyLanguage);

        btnApply.setOnClickListener(v -> {
            String langCode = "en";
            int checkedId = rg.getCheckedRadioButtonId();
            if (checkedId == R.id.rbUrdu) langCode = "ur";
            else if (checkedId == R.id.rbHindi) langCode = "hi";
            else if (checkedId == R.id.rbArabic) langCode = "ar";
            else if (checkedId == R.id.rbSpanish) langCode = "es";

            sharedPreferences.edit().putString("Language", langCode).apply();
            bottomSheetDialog.dismiss();
            
            Intent intent = new Intent(this, SplashActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        bottomSheetDialog.show();
    }

    private void showUnitDialog() {
        String[] units = {"Mbps", "MB/s"};
        new AlertDialog.Builder(this)
                .setTitle("Select Speed Unit")
                .setItems(units, (dialog, which) -> {
                    sharedPreferences.edit().putString("SpeedUnit", units[which]).apply();
                    tvCurrentUnit.setText(units[which]);
                })
                .show();
    }

    private void showClearHistoryDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Clear Logs")
                .setMessage("Delete all WiFi connection records?")
                .setPositiveButton("Delete", (dialog, which) -> new Thread(() -> {
                    db.speedDao().deleteAll();
                    runOnUiThread(() -> Toast.makeText(this, "Logs cleared", Toast.LENGTH_SHORT).show());
                }).start())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void openPlayStore() {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + getPackageName()));
        try { startActivity(intent); } catch (Exception e) {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + getPackageName())));
        }
    }

    private void sendFeedback() {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:support@wifipro.com"));
        intent.putExtra(Intent.EXTRA_SUBJECT, "Feedback - WiFi Speed Pro");
        try { startActivity(intent); } catch (Exception e) {
            Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show();
        }
    }
}