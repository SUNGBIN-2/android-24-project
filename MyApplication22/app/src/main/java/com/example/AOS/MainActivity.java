package com.example.myapplication;

import android.bluetooth.BluetoothAdapter;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {

    private TextView statusText;
    private TextView responseText;
    private BluetoothAdapter bluetoothAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusText = findViewById(R.id.statusText);
        responseText = findViewById(R.id.responseText);

        Button btnSearch = findViewById(R.id.btnSearch);
        Button btnConnect = findViewById(R.id.btnConnect);
        Button btnSend = findViewById(R.id.sendBtn);

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

        btnSearch.setOnClickListener(v -> searchBluetooth());
        btnConnect.setOnClickListener(v -> connectBluetooth());
        btnSend.setOnClickListener(v -> sendToServer());
    }

    private void searchBluetooth() {
        Toast.makeText(this, "🔍 블루투스 장치를 검색 중...", Toast.LENGTH_SHORT).show();

        if (bluetoothAdapter == null) {
            Toast.makeText(this, "❌ 이 기기는 블루투스를 지원하지 않습니다.", Toast.LENGTH_SHORT).show();
        } else if (!bluetoothAdapter.isEnabled()) {
            Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            startActivityForResult(enableBtIntent, 1);
        } else {
            Toast.makeText(this, "✅ 블루투스가 이미 활성화되어 있습니다.", Toast.LENGTH_SHORT).show();
        }
    }

    private void connectBluetooth() {
        if (bluetoothAdapter != null && bluetoothAdapter.isEnabled()) {
            statusText.setText("연결 완료 ✅");
            statusText.setTextColor(Color.GREEN);
        } else {
            statusText.setText("연결 안 됨 ❌");
            statusText.setTextColor(Color.RED);
        }
    }

    private void sendToServer() {
        String url = "http://192.168.0.84:8000/obd";
        String json = "{\"rpm\":2300,\"speed\":55,\"temp\":74}";

        OkHttpClient client = new OkHttpClient();
        MediaType JSON = MediaType.parse("application/json; charset=utf-8");
        RequestBody body = RequestBody.create(JSON, json);
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .addHeader("Content-Type", "application/json")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    responseText.setText("❌ 전송 실패: " + e.getMessage());
                    responseText.setTextColor(Color.RED);
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                final String result = response.body() != null ? response.body().string() : "응답 없음";
                runOnUiThread(() -> {
                    responseText.setText(result);
                    responseText.setTextColor(Color.WHITE);
                });
            }
        });
    }
}
