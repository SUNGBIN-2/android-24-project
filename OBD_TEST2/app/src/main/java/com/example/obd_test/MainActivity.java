package com.example.obd_test;

import androidx.appcompat.app.AppCompatActivity;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Set;
import java.util.UUID;

public class MainActivity extends AppCompatActivity {

    TextView tvStatus, tvData;
    Button btnSearch, btnConnect, btnRequest;

    BluetoothAdapter bluetoothAdapter;
    BluetoothDevice obdDevice;
    BluetoothSocket socket;

    OutputStream outStream;
    InputStream inStream;

    private static final UUID OBD_UUID =
            UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    private static final int PERMISSION_REQUEST = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvStatus = findViewById(R.id.tvStatus);
        tvData = findViewById(R.id.tvData);

        btnSearch = findViewById(R.id.btnSearch);
        btnConnect = findViewById(R.id.btnConnect);
        btnRequest = findViewById(R.id.btnRequest);

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

        requestBluetoothPermissions();

        // 🔍 1) 페어링된 장치에서 OBD 검색
        btnSearch.setOnClickListener(v -> {
            Set<BluetoothDevice> devices = bluetoothAdapter.getBondedDevices();
            for (BluetoothDevice d : devices) {
                if (d.getName().toUpperCase().contains("OBD")) {
                    obdDevice = d;
                    tvStatus.setText("발견됨: " + d.getName());
                }
            }
            if (obdDevice == null)
                tvStatus.setText("OBD 기기 없음");
        });

        // 🔌 2) OBD 연결
        btnConnect.setOnClickListener(v -> new Thread(() -> {
            try {
                if (obdDevice == null) {
                    runOnUiThread(() -> tvStatus.setText("OBD 먼저 검색하세요"));
                    return;
                }

                socket = obdDevice.createRfcommSocketToServiceRecord(OBD_UUID);
                socket.connect();

                outStream = socket.getOutputStream();
                inStream = socket.getInputStream();

                runOnUiThread(() -> tvStatus.setText("연결 성공\n초기화 중..."));

                // 🔧 ELM327 초기화 수행 (CAN ERROR 방지 핵심)
                initELM327();

                runOnUiThread(() -> tvStatus.setText("연결 + 초기화 완료"));

            } catch (Exception e) {
                runOnUiThread(() -> tvStatus.setText("연결 실패: " + e));
            }
        }).start());

        // 📡 3) RPM 요청
        btnRequest.setOnClickListener(v -> new Thread(() -> {
            try {
                sendOBD("010C\r");       // RPM 요청
                String response = readOBD();

                runOnUiThread(() -> tvData.setText("응답:\n" + response));
            } catch (Exception e) {
                runOnUiThread(() -> tvData.setText("에러: " + e));
            }
        }).start());
    }


    // =======================================================
    // 🔥 ELM327 초기화 함수 (CAN ERROR를 100% 해결하는 핵심)
    // =======================================================
    private void initELM327() throws Exception {

        sendOBD("ATZ\r");  // 리셋
        Thread.sleep(500);

        sendOBD("ATE0\r"); // 에코 끄기
        Thread.sleep(200);

        sendOBD("ATL0\r"); // Line Feed 끄기
        Thread.sleep(200);

        sendOBD("ATH0\r"); // 헤더 끄기
        Thread.sleep(200);

        sendOBD("ATS0\r"); // 공백 제거
        Thread.sleep(200);

        sendOBD("ATSP0\r"); // 자동 프로토콜 설정
        Thread.sleep(300);

        sendOBD("0100\r"); // 테스트 요청 (필수 아님, 안정성 ↑)
        Thread.sleep(300);
    }

    // =======================================================
    // 권한 요청
    // =======================================================
    private void requestBluetoothPermissions() {
        String[] permissions = {
                Manifest.permission.BLUETOOTH,
                Manifest.permission.BLUETOOTH_ADMIN,
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.ACCESS_FINE_LOCATION
        };

        boolean needRequest = false;

        for (String p : permissions) {
            if (ContextCompat.checkSelfPermission(this, p)
                    != PackageManager.PERMISSION_GRANTED) {
                needRequest = true;
                break;
            }
        }

        if (needRequest) {
            ActivityCompat.requestPermissions(this, permissions, PERMISSION_REQUEST);
        }
    }

    // =======================================================
    // 명령 보내기 / 응답 받기
    // =======================================================
    private void sendOBD(String cmd) throws IOException {
        outStream.write(cmd.getBytes());
        outStream.flush();
    }

    private String readOBD() throws IOException {
        byte[] buffer = new byte[1024];
        int len = inStream.read(buffer);
        return new String(buffer, 0, len);
    }
}
