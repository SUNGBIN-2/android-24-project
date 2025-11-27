package com.example.obd_view;

import retrofit2.Call;
import retrofit2.http.GET;

public interface N8nApiService {
    // 원래의 올바른 API 경로로 복구
    @GET("webhook/score")
    Call<ScoreResponse> getDrivingScore();

    // 원래의 올바른 API 경로로 복구
    @GET("webhook/feedback")
    Call<FeedbackResponse> getAiFeedback();

    // 원래의 올바른 API 경로로 복구
    @GET("webhook/obd")
    Call<ObdRealtimeData> getObdRealtimeData();
}
