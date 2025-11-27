package com.example.obd_client;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {

    private TextView tvScore;
    private TextView tvSpeed;
    private TextView tvDistance;
    private TextView tvFuelPercent;

    private ProgressBar progressFuel;
    private ProgressBar progressScore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvScore = findViewById(R.id.tv_score);
        tvSpeed = findViewById(R.id.tv_speed);
        tvDistance = findViewById(R.id.tv_distance);
        tvFuelPercent = findViewById(R.id.tv_fuel_percent);

        progressFuel = findViewById(R.id.progress_fuel);
        progressScore = findViewById(R.id.progress_score);

        // ★ BLE / OBD-II 값 들어오면 아래 함수만 값 바꾸면 자동 UI 반영됨
        updateUI();
    }

    private void updateUI() {
        int speed = 88;
        int distance = 1234;
        int score = 92;
        int fuel = 75;

        tvSpeed.setText(speed + " km/h");
        tvDistance.setText(String.format("%,d km", distance));
        tvScore.setText(score + "점");

        progressScore.setProgress(score);
        progressFuel.setProgress(fuel);
        tvFuelPercent.setText(fuel + "%");
    }
}
