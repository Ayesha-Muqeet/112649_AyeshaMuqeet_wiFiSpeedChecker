package com.example.wifispeedcheckerapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView rvHistory;
    private HistoryAdapter adapter;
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
        setContentView(R.layout.activity_history);

        Toolbar toolbar = findViewById(R.id.historyToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        rvHistory = findViewById(R.id.rvHistory);
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        
        db = AppDatabase.getInstance(this);
        loadHistory();
    }

    private void loadHistory() {
        new Thread(() -> {
            List<SpeedRecord> records = db.speedDao().getAllRecords();
            runOnUiThread(() -> {
                adapter = new HistoryAdapter(records);
                rvHistory.setAdapter(adapter);
            });
        }).start();
    }

    private static class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {
        private final List<SpeedRecord> records;

        public HistoryAdapter(List<SpeedRecord> records) {
            this.records = records;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            SpeedRecord record = records.get(position);
            holder.tvSpeed.setText(record.speed);
            holder.tvWifi.setText(record.wifiName);
            
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
            holder.tvTime.setText(sdf.format(new Date(record.timestamp)));
        }

        @Override
        public int getItemCount() {
            return records.size();
        }

        public static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvSpeed, tvWifi, tvTime;
            public ViewHolder(View view) {
                super(view);
                tvSpeed = view.findViewById(R.id.tvHistorySpeed);
                tvWifi = view.findViewById(R.id.tvHistoryWifi);
                tvTime = view.findViewById(R.id.tvHistoryTime);
            }
        }
    }
}