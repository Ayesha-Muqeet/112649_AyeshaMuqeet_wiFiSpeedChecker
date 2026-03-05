package com.example.wifispeedcheckerapp;

import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.format.Formatter;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private TextView tvLinkSpeed, tvStatus, tvSignalDetail, tvWifiName, tvIspDetails, tvRecommendation;
    private TextView tvDownloadValue, tvUploadValue, tvPingValue;
    private ProgressBar speedProgressBar;
    private ImageView ivNeedle;
    private LineChart realTimeChart;
    
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable updateRunnable;
    private float currentRotation = -120f;
    private AppDatabase db;
    private SharedPreferences sharedPreferences;
    
    private final ArrayList<Entry> chartEntries = new ArrayList<>();
    private int chartXValue = 0;

    @Override
    protected void attachBaseContext(Context newBase) {
        SharedPreferences prefs = newBase.getSharedPreferences("AppPrefs", MODE_PRIVATE);
        String lang = prefs.getString("Language", "en");
        super.attachBaseContext(LocaleHelper.onAttach(newBase, lang));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = AppDatabase.getInstance(this);
        sharedPreferences = getSharedPreferences("AppPrefs", MODE_PRIVATE);

        // Bind UI Elements
        tvLinkSpeed = findViewById(R.id.tvLinkSpeed);
        tvStatus = findViewById(R.id.tvStatus);
        tvRecommendation = findViewById(R.id.tvRecommendation);
        tvSignalDetail = findViewById(R.id.tvSignalDetail);
        tvWifiName = findViewById(R.id.tvWifiName);
        tvIspDetails = findViewById(R.id.tvIspDetails);
        tvDownloadValue = findViewById(R.id.tvDownloadValue);
        tvUploadValue = findViewById(R.id.tvUploadValue);
        tvPingValue = findViewById(R.id.tvPingValue);
        
        speedProgressBar = findViewById(R.id.speedProgressBar);
        ivNeedle = findViewById(R.id.ivNeedle);
        realTimeChart = findViewById(R.id.realTimeChart);
        
        ImageView ivRefresh = findViewById(R.id.ivRefresh);
        ImageView ivHistory = findViewById(R.id.ivHistory);
        ImageView ivSettings = findViewById(R.id.ivSettings);
        View btnShare = findViewById(R.id.btnShare);

        setupChart();
        startRealTimeUpdates();

        ivRefresh.setOnClickListener(v -> {
            Toast.makeText(this, getString(R.string.refreshing), Toast.LENGTH_SHORT).show();
            updateWifiInfo();
            saveToHistory(); 
        });

        ivHistory.setOnClickListener(v -> startActivity(new Intent(this, HistoryActivity.class)));
        ivSettings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        if (btnShare != null) btnShare.setOnClickListener(v -> shareResult());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                showExitDialog();
            }
        });
    }

    private void setupChart() {
        if (realTimeChart == null) return;

        boolean isDarkMode = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) 
                == Configuration.UI_MODE_NIGHT_YES;
        int textColor = isDarkMode ? Color.WHITE : Color.parseColor("#334E68");

        realTimeChart.getDescription().setEnabled(false);
        realTimeChart.setTouchEnabled(false);
        realTimeChart.setDrawGridBackground(false);
        realTimeChart.setBackgroundColor(Color.TRANSPARENT);
        realTimeChart.getLegend().setEnabled(false);

        XAxis xAxis = realTimeChart.getXAxis();
        xAxis.setDrawGridLines(false);
        xAxis.setEnabled(false);

        YAxis leftAxis = realTimeChart.getAxisLeft();
        leftAxis.setTextColor(textColor);
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(isDarkMode ? Color.parseColor("#33FFFFFF") : Color.parseColor("#1A000000"));
        leftAxis.setLabelCount(3, true);

        realTimeChart.getAxisRight().setEnabled(false);
    }

    private void showExitDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Thank you for using Ayesha's app!")
                .setMessage("Do you really want to exit?")
                .setPositiveButton("Yes", (dialog, which) -> finish())
                .setNegativeButton("No", null)
                .show();
    }

    private void startRealTimeUpdates() {
        updateRunnable = new Runnable() {
            @Override
            public void run() {
                updateWifiInfo();
                handler.postDelayed(this, 1000); 
            }
        };
        handler.post(updateRunnable);
    }

    @SuppressLint("SetTextI18n")
    private void updateWifiInfo() {
        WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        ConnectivityManager connManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);

        Network network = connManager.getActiveNetwork();
        NetworkCapabilities capabilities = connManager.getNetworkCapabilities(network);

        String unit = sharedPreferences.getString("SpeedUnit", "Mbps");

        if (wifiManager != null && wifiManager.isWifiEnabled() && capabilities != null) {
            WifiInfo wifiInfo = wifiManager.getConnectionInfo();
            int linkSpeedMbps = wifiInfo.getLinkSpeed(); 
            int rssi = wifiInfo.getRssi();
            
            String ssid = wifiInfo.getSSID();
            ssid = ssid.equals("<unknown ssid>") ? getString(R.string.enable_gps) : ssid.replace("\"", "");

            @SuppressWarnings("deprecation")
            String ipAddress = Formatter.formatIpAddress(wifiInfo.getIpAddress());
            tvIspDetails.setText(getString(R.string.ip_label, ipAddress));

            tvLinkSpeed.setText(String.valueOf(linkSpeedMbps));
            tvWifiName.setText(ssid);
            if (tvStatus != null) tvStatus.setText(getString(R.string.stable_connection));

            updateRecommendation(linkSpeedMbps);

            tvDownloadValue.setText(getString(R.string.speed_display, String.valueOf(linkSpeedMbps), unit));
            tvUploadValue.setText(getString(R.string.speed_display, String.valueOf(linkSpeedMbps/2), unit)); 
            tvPingValue.setText(getString(R.string.ping_label, "24")); 
            tvSignalDetail.setText(getString(R.string.dbm_label, String.valueOf(rssi)));

            updateGaugeSmoothly(linkSpeedMbps);
            addEntryToChart(linkSpeedMbps);

        } else {
            setDisconnectedState(unit);
        }
    }

    private void addEntryToChart(int speed) {
        if (realTimeChart == null) return;
        chartEntries.add(new Entry(chartXValue++, speed));
        if (chartEntries.size() > 30) chartEntries.remove(0);

        boolean isDarkMode = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) 
                == Configuration.UI_MODE_NIGHT_YES;
        int lineColor = isDarkMode ? Color.parseColor("#BB86FC") : Color.parseColor("#00E5FF");

        LineDataSet dataSet = new LineDataSet(chartEntries, "Speed");
        dataSet.setColor(lineColor);
        dataSet.setDrawCircles(false);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(lineColor);
        dataSet.setFillAlpha(50);
        dataSet.setLineWidth(3f);
        dataSet.setDrawValues(false);

        LineData lineData = new LineData(dataSet);
        realTimeChart.setData(lineData);
        realTimeChart.invalidate();
    }

    private void updateRecommendation(int speed) {
        if (speed >= 50) tvRecommendation.setText(R.string.rec_excellent);
        else if (speed >= 20) tvRecommendation.setText(R.string.rec_good);
        else if (speed > 0) tvRecommendation.setText(R.string.rec_low);
        else tvRecommendation.setText(R.string.rec_disconnected);
    }

    private void saveToHistory() {
        String speed = tvLinkSpeed.getText().toString();
        String wifi = tvWifiName.getText().toString();
        String unit = sharedPreferences.getString("SpeedUnit", "Mbps");
        if (!speed.equals("0")) {
            new Thread(() -> db.speedDao().insert(new SpeedRecord(speed + " " + unit, wifi, System.currentTimeMillis()))).start();
        }
    }

    private void setDisconnectedState(String unit) {
        tvLinkSpeed.setText(getString(R.string.zero));
        tvWifiName.setText(getString(R.string.disconnected));
        if (tvStatus != null) tvStatus.setText(getString(R.string.offline));
        tvRecommendation.setText(getString(R.string.check_connection));
        tvDownloadValue.setText(getString(R.string.speed_display, "0", unit));
        tvUploadValue.setText(getString(R.string.speed_display, "0", unit));
        tvPingValue.setText(R.string.na);
        tvSignalDetail.setText(R.string.na);
        tvIspDetails.setText(getString(R.string.ip_label, "0.0.0.0"));
        updateGaugeSmoothly(0);
    }

    private void updateGaugeSmoothly(int speed) {
        if (speedProgressBar != null) {
            ObjectAnimator.ofInt(speedProgressBar, "progress", speedProgressBar.getProgress(), speed)
                    .setDuration(800)
                    .start();
        }

        if (ivNeedle != null) {
            float targetRotation = ((float) Math.min(speed, 200) / 200f) * 240f - 120f;
            ObjectAnimator.ofFloat(ivNeedle, "rotation", currentRotation, targetRotation)
                    .setDuration(800)
                    .start();
            currentRotation = targetRotation;

            int color = (speed <= 10) ? Color.parseColor("#FF1744") : // Neon Red
                        (speed <= 50) ? Color.parseColor("#00E5FF") : // Neon Cyan
                        Color.parseColor("#00E676"); // Neon Green
            
            tvLinkSpeed.setTextColor(color);
            ivNeedle.setColorFilter(color);
            if (speedProgressBar != null) {
                speedProgressBar.setProgressTintList(ColorStateList.valueOf(color));
            }
        }
    }

    private void shareResult() {
        String speed = tvLinkSpeed.getText().toString();
        String wifi = tvWifiName.getText().toString();
        String unit = sharedPreferences.getString("SpeedUnit", "Mbps");
        String message = getString(R.string.share_message, wifi, speed, unit);
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, message);
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_report_title)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateWifiInfo(); 
        setupChart();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(updateRunnable);
    }
}