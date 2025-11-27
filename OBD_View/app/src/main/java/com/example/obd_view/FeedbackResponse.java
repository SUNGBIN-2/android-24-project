package com.example.obd_view;

import com.google.gson.annotations.SerializedName;

public class FeedbackResponse {
    // n8n에서 오는 JSON의 키를 "output"에서 "ai_feedback"으로 수정
    @SerializedName("ai_feedback")
    private String feedback;

    public String getFeedback() {
        return feedback;
    }
}
