package com.example.wifispeedcheckerapp;

import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.util.DisplayMetrics;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class LanguageActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_language);

        findViewById(R.id.btnEnglish).setOnClickListener(v -> startApp("en"));
        findViewById(R.id.btnUrdu).setOnClickListener(v -> startApp("ur"));
        findViewById(R.id.btnArabic).setOnClickListener(v -> startApp("ar"));
        findViewById(R.id.btnHindi).setOnClickListener(v -> startApp("hi"));
        findViewById(R.id.btnSpanish).setOnClickListener(v -> startApp("es"));
        findViewById(R.id.btnFrench).setOnClickListener(v -> startApp("fr"));
        findViewById(R.id.btnChinese).setOnClickListener(v -> startApp("zh"));
        findViewById(R.id.btnRussian).setOnClickListener(v -> startApp("ru"));
        findViewById(R.id.btnPortuguese).setOnClickListener(v -> startApp("pt"));
        findViewById(R.id.btnGerman).setOnClickListener(v -> startApp("de"));
    }

    private void startApp(String langCode) {
        setLocale(langCode);
        Intent intent = new Intent(LanguageActivity.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void setLocale(String lang) {
        Locale myLocale = new Locale(lang);
        Resources res = getResources();
        DisplayMetrics dm = res.getDisplayMetrics();
        Configuration conf = res.getConfiguration();
        conf.setLocale(myLocale);
        res.updateConfiguration(conf, dm);
        
        // Save language preference
        getSharedPreferences("AppPrefs", MODE_PRIVATE).edit().putString("Language", lang).apply();
    }
}