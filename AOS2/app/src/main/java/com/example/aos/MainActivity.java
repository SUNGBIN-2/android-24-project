package com.example.aos;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;

import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import androidx.core.app.ActivityCompat;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;


public class MainActivity extends AppCompatActivity {

    // UI
    private TextView statusText, responseText;
    private TextView tvSpeed, tvRpm, tvCoolant, tvEngineTemp, tvThrottle, tvFuel, tvBattery, tvOdometer;

    private Button btnSend;        // 서버 자동 전송
    private Button btnLiveData;    // OBD 실시간
    private Button btnRefresh;     // URL GET 자동 새로고침

    // Bluetooth
    private BluetoothAdapter bluetoothAdapter;
    private BluetoothSocket btSocket;
    private OutputStream btOut;
    private InputStream btIn;

    private boolean isLive = false;
    private Handler handler = new Handler();

    // 서버 자동 전송
    private boolean isSending = false;
    private Handler sendHandler = new Handler();

    // URL 자동 새로고침
    private boolean isRefreshing = false;
    private Handler refreshHandler = new Handler();

    private static final UUID OBD_UUID =
            UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    // Server
    private OkHttpClient httpClient;

    private final ActivityResultLauncher<Intent> btEnableLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> {});


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // UI 연결
        statusText   = findViewById(R.id.statusText);
        responseText = findViewById(R.id.responseText);

        tvSpeed       = findViewById(R.id.tvSpeed);
        tvRpm         = findViewById(R.id.tvRpm);
        tvCoolant     = findViewById(R.id.tvCoolant);
        tvEngineTemp  = findViewById(R.id.tvEngineTemp);
        tvThrottle    = findViewById(R.id.tvThrottle);
        tvFuel        = findViewById(R.id.tvFuel);
        tvBattery     = findViewById(R.id.tvBattery);
        tvOdometer    = findViewById(R.id.tvOdometer);

        Button btnSearch   = findViewById(R.id.btnSearch);
        Button btnConnect  = findViewById(R.id.btnConnect);

        btnSend      = findViewById(R.id.btnSend);
        btnLiveData  = findViewById(R.id.btnLiveData);
        btnRefresh   = findViewById(R.id.btnRefresh);

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

        httpClient = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();

        requestBtPermissions();

        btnSearch.setOnClickListener(v -> checkBluetoothEnabled());
        btnConnect.setOnClickListener(v -> tryConnectObd());

        btnSend.setOnClickListener(v -> toggleAutoSend());
        btnLiveData.setOnClickListener(v -> toggleLive());
        btnRefresh.setOnClickListener(v -> toggleAutoRefresh());
    }


    /* --------------------------------------------------------
     * 🔥 1) 서버 자동 전송 기능
     * -------------------------------------------------------- */

    private void toggleAutoSend() {
        if (!isSending) {
            isSending = true;
            btnSend.setText("🛑 서버 전송 중지");
            startAutoSending();
        } else {
            isSending = false;
            btnSend.setText("🌐 서버로 데이터 전송");
            sendHandler.removeCallbacks(autoSendRunnable);
        }
    }

    private void startAutoSending() {
        sendHandler.post(autoSendRunnable);
    }

    private final Runnable autoSendRunnable = new Runnable() {
        @Override
        public void run() {

            if (!isSending) return;

            Random r = new Random();
            int rpm = 500 + r.nextInt(4500);
            int speed = r.nextInt(180);
            int coolant = 60 + r.nextInt(50);

            sendRandomToServer(rpm, speed, coolant);

            sendHandler.postDelayed(this, 1000); // 1초마다 반복
        }
    };

    private void sendRandomToServer(int rpm, int speed, int coolant) {

        String url = "https://unpoetic-kaila-fleshlier.ngrok-free.dev/obd/push";

        String json = "{\n" +
                "  \"speed_kmh\": " + speed + ",\n" +
                "  \"rpm\": " + rpm + ",\n" +
                "  \"coolant_c\": " + coolant + ",\n" +
                "  \"engine_temp_c\": 0,\n" +
                "  \"throttle_pct\": 0,\n" +
                "  \"fuel_level_pct\": 0,\n" +
                "  \"battery_soc_pct\": 0,\n" +
                "  \"odometer_km\": 0\n" +
                "}";

        RequestBody body = RequestBody.create(
                json, MediaType.get("application/json; charset=utf-8")
        );

        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .header("Content-Type", "application/json")
                .build();

        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() ->
                        responseText.setText("❌ 실패: " + e.getMessage()));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String result =
                        response.body() != null ? response.body().string() : "응답 없음";

                runOnUiThread(() ->
                        responseText.setText("📡 서버 응답:\n" + result));
            }
        });
    }


    /* --------------------------------------------------------
     * 🔥 2) URL 자동 새로고침 GET 요청
     * -------------------------------------------------------- */

    private void toggleAutoRefresh() {
        if (!isRefreshing) {
            isRefreshing = true;
            btnRefresh.setText("🛑 새로고침 중지");
            refreshHandler.post(autoRefreshRunnable);
        } else {
            isRefreshing = false;
            btnRefresh.setText("🌐 URL 자동 새로고침");
            refreshHandler.removeCallbacks(autoRefreshRunnable);
        }
    }

    private final Runnable autoRefreshRunnable = new Runnable() {
        @Override
        public void run() {

            if (!isRefreshing) return;

            runGetRequest();

            refreshHandler.postDelayed(this, 1000); // 1초마다 반복
        }
    };

    private void runGetRequest() {

        String url = "https://loans-lay-decor-connection.trycloudflare.com/webhook/DB";

        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() ->
                        responseText.setText("❌ 요청 실패: " + e.getMessage()));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String result =
                        response.body() != null ? response.body().string() : "응답 없음";

                runOnUiThread(() ->
                        responseText.setText("📡 응답:\n" + result));
            }
        });
    }


    /* --------------------------------------------------------
     * 🔥 3) OBD 연결 + 실시간 데이터
     * -------------------------------------------------------- */

    private void requestBtPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.BLUETOOTH_CONNECT,
                            Manifest.permission.BLUETOOTH_SCAN,
                            Manifest.permission.ACCESS_FINE_LOCATION
                    },
                    100
            );
        }
    }

    private void checkBluetoothEnabled() {
        if (bluetoothAdapter == null) {
            Toast.makeText(this, "❌ 블루투스 미지원", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!bluetoothAdapter.isEnabled()) {
            Intent enableBt = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            btEnableLauncher.launch(enableBt);
        } else {
            Toast.makeText(this, "블루투스 ON", Toast.LENGTH_SHORT).show();
        }
    }


    private void tryConnectObd() {

        if (!bluetoothAdapter.isEnabled()) {
            statusText.setText("❌ 블루투스 꺼져있음");
            return;
        }

        BluetoothDevice obd = findObdDevice();

        if (obd == null) {
            statusText.setText("❌ OBDII 기기 없음");
            return;
        }

        statusText.setText("연결 시도 중...");

        new Thread(() -> {
            try {
                btSocket = obd.createRfcommSocketToServiceRecord(OBD_UUID);
                btSocket.connect();

                btOut = btSocket.getOutputStream();
                btIn = btSocket.getInputStream();

                runOnUiThread(() -> {
                    statusText.setText("연결 성공 ✅");
                    statusText.setTextColor(Color.GREEN);
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    statusText.setText("연결 실패 ❌");
                    statusText.setTextColor(Color.RED);
                });
            }
        }).start();
    }


    private BluetoothDevice findObdDevice() {
        Set<BluetoothDevice> paired = bluetoothAdapter.getBondedDevices();

        for (BluetoothDevice d : paired) {
            if (d.getName() != null &&
                    d.getName().equalsIgnoreCase("OBDII")) {
                return d;
            }
        }
        return null;
    }


    private void toggleLive() {
        if (btSocket == null || !btSocket.isConnected()) {
            Toast.makeText(this, "먼저 OBD 연결하세요!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isLive) {
            isLive = true;
            btnLiveData.setText("🛑 실시간 중지");
            handler.post(liveRunnable);
        } else {
            isLive = false;
            btnLiveData.setText("📡 실시간 정보 받기");
            handler.removeCallbacks(liveRunnable);
        }
    }


    private final Runnable liveRunnable = new Runnable() {
        @Override
        public void run() {
            readObdData();
            if (isLive)
                handler.postDelayed(this, 500);
        }
    };


    private void sendObdCommand(String cmd) throws IOException {
        btOut.write(cmd.getBytes(StandardCharsets.UTF_8));
        btOut.flush();
    }

    private String readLine() throws IOException {
        StringBuilder sb = new StringBuilder();
        int c;
        while ((c = btIn.read()) != -1) {
            if (c == '\r' || c == '\n') break;
            sb.append((char) c);
        }
        return sb.toString();
    }

    private void updateView(TextView tv, String value, String label) {
        tv.setText(label + ": " + value);
    }


    private void readObdData() {
        try {
            sendObdCommand("010D\r");
            String speedRaw = readLine();
            updateView(tvSpeed, parseHex(speedRaw), "속도 (km/h)");

            sendObdCommand("010C\r");
            String rpmRaw = readLine();
            updateView(tvRpm, parseHex(rpmRaw), "RPM");

            sendObdCommand("0105\r");
            String tempRaw = readLine();
            updateView(tvCoolant, parseHex(tempRaw), "냉각수 온도 (°C)");

            sendObdCommand("0111\r");
            String thrRaw = readLine();
            updateView(tvThrottle, parseHex(thrRaw), "스로틀 (%)");

            sendObdCommand("012F\r");
            String fuelRaw = readLine();
            updateView(tvFuel, parseHex(fuelRaw), "연료량 (%)");

            updateView(tvEngineTemp, "No Data", "엔진 온도");
            updateView(tvBattery, "No Data", "배터리 (%)");
            updateView(tvOdometer, "No Data", "주행거리 (km)");

        } catch (Exception ignored) {}
    }


    private String parseHex(String raw) {
        try {
            String[] arr = raw.split(" ");
            int val = Integer.parseInt(arr[arr.length - 1], 16);
            return String.valueOf(val);
        } catch (Exception e) {
            return "No Data";
        }
    }
}
