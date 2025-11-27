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
import androidx.appcompat.app.AppCompatActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import java.io.IOException;
import java.text.DecimalFormat;
import java.util.concurrent.atomic.AtomicInteger;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AnalysisActivity extends AppCompatActivity {

    private static final String TAG = "AnalysisActivity";
    private static final long AI_REFRESH_INTERVAL = 30 * 60 * 1000;
    private static final long REALTIME_REFRESH_INTERVAL = 2000;

    // '엔진 온도'와 '배터리 상태' 관련 변수 선언을 완전히 삭제했습니다.
    private TextView tvSpeed, tvSummary, tvSuggestion, tvRpm, tvCoolant, tvThrottle, tvFuel, tvTotalDistance;
    private ProgressBar speedProgress;
    private SwipeRefreshLayout swipeRefreshLayout;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable aiAutoRefreshRunnable, realtimeAutoRefreshRunnable;

    private N8nApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analysis);

        initViews();
        apiService = RetrofitClient.getClient().create(N8nApiService.class);

        setupNavigation();
        swipeRefreshLayout.setOnRefreshListener(this::refreshAllData);

        refreshAllData();
        startAiAutoRefresh();
        startRealtimeAutoRefresh();
    }

    private void initViews() {
        tvSpeed = findViewById(R.id.tv_now_speed);
        tvSummary = findViewById(R.id.tv_summary_text);
        tvSuggestion = findViewById(R.id.tv_suggestion_text);
        tvRpm = findViewById(R.id.tv_rpm_value);
        tvCoolant = findViewById(R.id.tv_coolant_value);
        tvThrottle = findViewById(R.id.tv_throttle_value);
        tvFuel = findViewById(R.id.tv_fuel_value);
        tvTotalDistance = findViewById(R.id.tv_total_distance);

        // '엔진 온도'와 '배터리 상태' 관련 findViewById 코드를 완전히 삭제했습니다.

        speedProgress = findViewById(R.id.speed_progress);
        speedProgress.setMax(180);
        swipeRefreshLayout = findViewById(R.id.swipe_refresh_layout_analysis);
    }

    private void setupNavigation() {
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // 1페이지(대시보드) 이동
        findViewById(R.id.nav_dashboard).setOnClickListener(v -> {
            startActivity(new Intent(this, DashboardActivity.class));
            finish();
        });

        // ⭐ 3페이지(기록) 이동 — 여기 추가!
        findViewById(R.id.nav_history).setOnClickListener(v -> {
            startActivity(new Intent(this, HistoryActivity.class));
            finish();
        });
    }


    private void refreshAllData() {
        if (!swipeRefreshLayout.isRefreshing()) {
            swipeRefreshLayout.setRefreshing(true);
        }
        AtomicInteger pendingCalls = new AtomicInteger(2);
        fetchAiFeedback(pendingCalls);
        fetchObdRealtimeData(pendingCalls);
    }

    private void onRefreshComplete(AtomicInteger pendingCalls) {
        if (pendingCalls.decrementAndGet() == 0) {
            swipeRefreshLayout.setRefreshing(false);
        }
    }

    private void fetchAiFeedback(AtomicInteger pendingCalls) {
        apiService.getAiFeedback().enqueue(new Callback<FeedbackResponse>() {
            @Override
            public void onResponse(Call<FeedbackResponse> call, Response<FeedbackResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.i(TAG, "[SUCCESS] AI Feedback received.");
                    processAndDisplayFeedback(response.body().getFeedback());
                } else {
                    handleApiError(call, response, "AI Feedback");
                }
                if (pendingCalls != null) onRefreshComplete(pendingCalls);
            }

            @Override
            public void onFailure(Call<FeedbackResponse> call, Throwable t) {
                handleApiFailure(call, t, "AI Feedback");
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
        int currentSpeed = (int) data.getSpeed();
        animateSpeedText(currentSpeed);
        animateSpeedGauge(mapSpeedToAngle(currentSpeed));

        DecimalFormat formatter = new DecimalFormat("#,###");
        DecimalFormat decimalFormatter = new DecimalFormat("#,##0.0");

        tvRpm.setText(formatter.format(data.getRpm()));
        tvCoolant.setText(String.valueOf(data.getCoolantTemp()));

        // 👇 [수정 완료] 스로틀과 연료량 표시 코드를 정상적으로 복구하고 수정했습니다.
        tvThrottle.setText(decimalFormatter.format(data.getThrottlePosition()));
        tvFuel.setText(String.valueOf((int) data.getFuelLevel()));

        tvTotalDistance.setText(formatter.format(data.getOdometer()) + " km");
    }

    private void processAndDisplayFeedback(String rawFeedback) {
        if (rawFeedback == null || rawFeedback.isEmpty()) {
            tvSummary.setText("피드백 데이터가 없습니다.");
            tvSuggestion.setText("");
            return;
        }

        String processedFeedback = rawFeedback.replaceAll("\\$\\{[^}]*\\}", "[데이터]");
        final String summaryTitle = "**종합 분석**";
        final String suggestionTitle = "**개선 제안**";
        String summaryText = "";
        String suggestionText = "";
        int summaryIndex = processedFeedback.indexOf(summaryTitle);
        int suggestionIndex = processedFeedback.indexOf(suggestionTitle);

        if (summaryIndex != -1 && suggestionIndex != -1) {
            summaryText = processedFeedback.substring(summaryIndex + summaryTitle.length(), suggestionIndex).trim();
            suggestionText = processedFeedback.substring(suggestionIndex + suggestionTitle.length()).trim();
        } else if (summaryIndex != -1) {
            summaryText = processedFeedback.substring(summaryIndex + summaryTitle.length()).trim();
        } else {
            summaryText = processedFeedback;
        }

        tvSummary.setText(summaryText);
        tvSuggestion.setText(suggestionText);
    }

    private void startAiAutoRefresh() {
        aiAutoRefreshRunnable = () -> {
            fetchAiFeedback(null);
            handler.postDelayed(aiAutoRefreshRunnable, AI_REFRESH_INTERVAL);
        };
        handler.postDelayed(aiAutoRefreshRunnable, AI_REFRESH_INTERVAL);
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

    private int mapSpeedToAngle(int speed) {
        return Math.min(speed, 180);
    }

    private void animateSpeedGauge(int progress) {
        ObjectAnimator.ofInt(speedProgress, "progress", speedProgress.getProgress(), progress).setDuration(400).start();
    }

    private void animateSpeedText(int speed) {
        try {
            int start = Integer.parseInt(tvSpeed.getText().toString());
            ValueAnimator animator = ValueAnimator.ofInt(start, speed);
            animator.setDuration(400);
            animator.addUpdateListener(a -> tvSpeed.setText(a.getAnimatedValue().toString()));
            animator.start();
        } catch (Exception ignored) {
            tvSpeed.setText(String.valueOf(speed));
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(aiAutoRefreshRunnable);
        handler.removeCallbacks(realtimeAutoRefreshRunnable);
    }
}
