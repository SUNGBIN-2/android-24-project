package com.example.obdserverapp

import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity   // ✅ appcompat import
import okhttp3.OkHttpClient                      // ✅ okhttp3 import
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.MediaType.Companion.toMediaType
import java.io.IOException


class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var responseText: TextView
    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)  // ✅ Compose 대신 XML 연결

        statusText = findViewById(R.id.statusText)
        responseText = findViewById(R.id.responseText)

        val btnSearch = findViewById<Button>(R.id.btnSearch)
        val btnConnect = findViewById<Button>(R.id.btnConnect)
        val btnSend = findViewById<Button>(R.id.sendBtn)

        btnSearch.setOnClickListener { searchBluetooth() }
        btnConnect.setOnClickListener { connectBluetooth() }
        btnSend.setOnClickListener { sendToServer() }
    }

    private fun searchBluetooth() {
        Toast.makeText(this, "블루투스 장치를 검색 중...", Toast.LENGTH_SHORT).show()
        if (bluetoothAdapter == null) {
            Toast.makeText(this, "이 기기는 블루투스를 지원하지 않습니다.", Toast.LENGTH_SHORT).show()
        } else if (!bluetoothAdapter.isEnabled) {
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            startActivityForResult(enableBtIntent, 1)
        } else {
            Toast.makeText(this, "블루투스가 이미 활성화되어 있습니다.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun connectBluetooth() {
        if (bluetoothAdapter?.isEnabled == true) {
            statusText.text = "연결 완료 ✅"
            statusText.setTextColor(Color.GREEN)
        } else {
            statusText.text = "연결 안 됨 ❌"
            statusText.setTextColor(Color.RED)
        }
    }

    private fun sendToServer() {
        val url = "http://192.168.0.84:8000/obd"
        val json = """{"rpm":2300,"speed":55,"temp":74}"""

        val client = OkHttpClient()
        val body = RequestBody.create("application/json".toMediaType(), json)
        val request = Request.Builder()
            .url(url)
            .post(body)
            .addHeader("Content-Type", "application/json")
            .build()

        client.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: IOException) {
                runOnUiThread {
                    responseText.text = "❌ 전송 실패: ${e.message}"
                    responseText.setTextColor(Color.RED)
                }
            }

            override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                val result = response.body?.string()
                runOnUiThread {
                    responseText.text = result ?: "응답 없음"
                    responseText.setTextColor(Color.WHITE)
                }
            }
        })
    }
}
