package com.example.obd_view;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import com.example.obd_view.R;
import com.example.obd_view.WeeklyBarGraphView;

public class HistoryActivity extends AppCompatActivity {

    private WeeklyBarGraphView graph;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);   // XML 파일명 맞춰줘

        initGraph();
    }

    private void initGraph() {
        graph = findViewById(R.id.weekly_graph);

        // 예시 데이터 (월~일)
        float[] values = {58, 72, 40, 63, 80, 96, 120};

        // 최대값 구하기
        float max = 0f;
        for (float v : values) {
            if (v > max) max = v;
        }

        // 0~1 범위로 정규화
        float[] ratio = new float[7];
        for (int i = 0; i < values.length; i++) {
            ratio[i] = values[i] / max;
        }

        // 그래프에 적용
        graph.setValues(ratio);
    }
}
