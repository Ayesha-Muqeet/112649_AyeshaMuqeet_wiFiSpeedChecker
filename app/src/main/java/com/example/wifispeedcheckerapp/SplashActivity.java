package com.example.wifispeedcheckerapp;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    private TextView tvLoadingStatus;
    private LinearProgressIndicator progressBar;
    private MaterialButton btnStart;
    private View btnStartContainer;
    private ProgressBar btnLoadingSpinner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        progressBar = findViewById(R.id.splashProgress);
        btnStart = findViewById(R.id.btnStart);
        btnStartContainer = findViewById(R.id.btnStartContainer);
        btnLoadingSpinner = findViewById(R.id.btnLoadingSpinner);
        tvLoadingStatus = findViewById(R.id.tvLoadingStatus);
        ImageView ivLogoPulse = findViewById(R.id.ivLogoPulse);

        // 1. Pulse Animation for Logo
        ObjectAnimator pulseAnim = ObjectAnimator.ofPropertyValuesHolder(
                ivLogoPulse,
                PropertyValuesHolder.ofFloat("scaleX", 1.0f, 1.5f),
                PropertyValuesHolder.ofFloat("scaleY", 1.0f, 1.5f),
                PropertyValuesHolder.ofFloat("alpha", 0.3f, 0.0f)
        );
        pulseAnim.setDuration(1500);
        pulseAnim.setRepeatCount(ValueAnimator.INFINITE);
        pulseAnim.start();

        // 2. Continuous Pulse for START Button (when visible)
        ObjectAnimator btnPulse = ObjectAnimator.ofPropertyValuesHolder(
                btnStartContainer,
                PropertyValuesHolder.ofFloat("scaleX", 1.0f, 1.05f),
                PropertyValuesHolder.ofFloat("scaleY", 1.0f, 1.05f)
        );
        btnPulse.setDuration(800);
        btnPulse.setRepeatMode(ValueAnimator.REVERSE);
        btnPulse.setRepeatCount(ValueAnimator.INFINITE);

        // Change Status Text
        Handler statusHandler = new Handler();
        statusHandler.postDelayed(() -> tvLoadingStatus.setText("Searching for best server..."), 1000);
        statusHandler.postDelayed(() -> tvLoadingStatus.setText("Initializing network diagnostics..."), 2000);

        // Show Button after 3.5s
        new Handler().postDelayed(() -> {
            progressBar.setVisibility(View.GONE);
            tvLoadingStatus.setVisibility(View.GONE);
            btnStartContainer.setVisibility(View.VISIBLE);
            btnPulse.start();
        }, 3500);

        btnStart.setOnClickListener(v -> {
            // 3. Loading State inside Button
            btnStart.setText("Optimizing...");
            btnLoadingSpinner.setVisibility(View.VISIBLE);
            btnStart.setEnabled(false);

            new Handler().postDelayed(() -> {
                Intent intent = new Intent(SplashActivity.this, MainActivity.class);
                startActivity(intent);
                // Apply smooth fade transition
                overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
                finish();
            }, 1500);
        });
    }
}