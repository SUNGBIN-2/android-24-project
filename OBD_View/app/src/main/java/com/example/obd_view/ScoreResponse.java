package com.example.obd_view;

import com.google.gson.annotations.SerializedName;

public class ScoreResponse {
    @SerializedName("output")
    private int score;

    public int getScore() {
        return score;
    }
}
