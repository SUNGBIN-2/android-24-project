package com.example.obd_view;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import java.io.IOException;
import java.text.DecimalFormat;
import java.util.concurrent.atomic.AtomicInteger;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardActivity extends AppCompatActivity {

    private static final String TAG = "DashboardActivity";
    private static final long SCORE_REFRESH_INTERVAL = 30 * 60 * 1000; // 30분
    private static final long REALTIME_REFRESH_INTERVAL = 2000; // 2초

    // 뷰
    private TextView tvScore, tvFuelPercent, tvSpeedValue, tvTotalDistance;
    private ProgressBar scoreProgress, fuelProgress;
    private SwipeRefreshLayout swipeRefreshLayout;

    // 핸들러
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable scoreAutoRefreshRunnable, realtimeAutoRefreshRunnable;

    private N8nApiService apiService;
    private double lastSpeed = 0.0;


    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        initViews();
        apiService = RetrofitClient.getClient().create(N8nApiService.class);

        // 2페이지(분석)로 이동
        findViewById(R.id.nav_analysis).setOnClickListener(v ->
                startActivity(new Intent(this, AnalysisActivity.class)));

        // ⭐ 3페이지(기록)으로 이동 (여기 추가)
        findViewById(R.id.nav_history).setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));

        swipeRefreshLayout.setOnRefreshListener(this::refreshAllData);

        refreshAllData();

        startScoreAutoRefresh();
        startRealtimeAutoRefresh();
    }


    private void initViews() {
        tvScore = findViewById(R.id.tv_score);
        tvFuelPercent = findViewById(R.id.tv_fuel_percent);
        tvSpeedValue = findViewById(R.id.tv_speed_value);
        tvTotalDistance = findViewById(R.id.tv_distance_value);
        scoreProgress = findViewById(R.id.progress_safe);
        fuelProgress = findViewById(R.id.fuel_bar);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_layout);
    }

    private void refreshAllData() {
        if (!swipeRefreshLayout.isRefreshing()) {
            swipeRefreshLayout.setRefreshing(true);
        }

        AtomicInteger pendingCalls = new AtomicInteger(2);
        fetchDrivingScore(pendingCalls);
        fetchObdRealtimeData(pendingCalls);
    }

    private void onRefreshComplete(AtomicInteger pendingCalls) {
        if (pendingCalls.decrementAndGet() == 0) {
            swipeRefreshLayout.setRefreshing(false);
        }
    }

    private void fetchDrivingScore(AtomicInteger pendingCalls) {
        apiService.getDrivingScore().enqueue(new Callback<ScoreResponse>() {
            @Override
            public void onResponse(Call<ScoreResponse> call, Response<ScoreResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    int score = response.body().getScore();
                    Log.i(TAG, "[SUCCESS] Score: " + score);
                    animateNumber(tvScore, score, "");
                    animateGauge(scoreProgress, score);
                } else {
                    handleApiError(call, response, "Score");
                }
                if (pendingCalls != null) onRefreshComplete(pendingCalls);
            }

            @Override
            public void onFailure(Call<ScoreResponse> call, Throwable t) {
                handleApiFailure(call, t, "Score");
                if (pendingCalls != null) onRefreshComplete(pendingCalls);
            }
        });
    }

    private void fetchObdRealtimeData(AtomicInteger pendingCalls) {
        apiService.getObdRealtimeData().enqueue(new Callback<ObdRealtimeData>() {
            @Override
            public void onResponse(Call<ObdRealtimeData> call, Response<ObdRealtimeData> response) {
                if (response.isSuccessful() && response.body() != null) {
                    updateRealtimeUI(response.body());
                } else {
                    handleApiError(call, response, "Realtime Data");
                }
                if (pendingCalls != null) onRefreshComplete(pendingCalls);
            }

            @Override
            public void onFailure(Call<ObdRealtimeData> call, Throwable t) {
                handleApiFailure(call, t, "Realtime Data");
                if (pendingCalls != null) onRefreshComplete(pendingCalls);
            }
        });
    }

    private void updateRealtimeUI(ObdRealtimeData data) {
        animateSpeedSmooth(lastSpeed, data.getSpeed());
        lastSpeed = data.getSpeed();

        DecimalFormat formatter = new DecimalFormat("#,###");
        tvTotalDistance.setText(formatter.format(data.getOdometer()));

        // 👇 [수정 완료] getFuelLevel() 결과를 int로 형 변환
        animateNumber(tvFuelPercent, (int) data.getFuelLevel(), "%");
        animateGauge(fuelProgress, (int) data.getFuelLevel());
    }

    private void startScoreAutoRefresh() {
        scoreAutoRefreshRunnable = () -> {
            fetchDrivingScore(null);
            handler.postDelayed(scoreAutoRefreshRunnable, SCORE_REFRESH_INTERVAL);
        };
        handler.postDelayed(scoreAutoRefreshRunnable, SCORE_REFRESH_INTERVAL);
    }

    private void startRealtimeAutoRefresh() {
        realtimeAutoRefreshRunnable = () -> {
            fetchObdRealtimeData(null);
            handler.postDelayed(realtimeAutoRefreshRunnable, REALTIME_REFRESH_INTERVAL);
        };
        handler.post(realtimeAutoRefreshRunnable);
    }

    private void handleApiError(Call<?> call, Response<?> response, String apiName) {
        try {
            String errorBody = (response.errorBody() != null) ? response.errorBody().string() : "Empty body";
            Log.e(TAG, "[ERROR] " + apiName + ": Code=" + response.code() + ", URL=" + call.request().url() + ", Body=" + errorBody);
        } catch (IOException e) {
            Log.e(TAG, "[ERROR] Error parsing error body for " + apiName, e);
        }
    }

    private void handleApiFailure(Call<?> call, Throwable t, String apiName) {
        Log.e(TAG, "[FAILURE] " + apiName + ": " + t.getMessage(), t);
    }

    private void animateSpeedSmooth(double from, double to) {
        ValueAnimator animator = ValueAnimator.ofInt((int) from, (int) to);
        animator.setDuration(400);
        animator.addUpdateListener(a -> tvSpeedValue.setText(String.valueOf(a.getAnimatedValue())));
        animator.start();
    }

    private void animateNumber(TextView tv, int target, String unit) {
        int start = 0;
        try {
            String currentText = tv.getText().toString().replaceAll("[^\\d.-]", "");
            if (!currentText.isEmpty()) {
                start = Integer.parseInt(currentText);
            }
        } catch (Exception ignored) {}

        ValueAnimator animator = ValueAnimator.ofInt(start, target);
        animator.setDuration(1200);
        animator.addUpdateListener(a -> tv.setText(a.getAnimatedValue() + unit));
        animator.start();
    }

    private void animateGauge(ProgressBar bar, int target) {
        ObjectAnimator.ofInt(bar, "progress", bar.getProgress(), target)
                .setDuration(1200).start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(scoreAutoRefreshRunnable);
        handler.removeCallbacks(realtimeAutoRefreshRunnable);
    }
}
