package com.example.obd_view;

import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;

public class RetrofitClient {

    private static final String BASE_URL = "https://loans-lay-decor-connection.trycloudflare.com/";

    private static Retrofit retrofit = null;

    public static Retrofit getClient() {
        if (retrofit == null) {
            // n8n 서버의 응답이 길어질 수 있으므로 타임아웃을 30초로 늘립니다.
            OkHttpClient okHttpClient = new OkHttpClient.Builder()
                    .connectTimeout(60, TimeUnit.SECONDS)
                    .readTimeout(60, TimeUnit.SECONDS)
                    .writeTimeout(60, TimeUnit.SECONDS)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(okHttpClient) // 커스텀 OkHttpClient 설정
                    .addConverterFactory(GsonConverterFactory.create())   // 1. JSON 변환기
                    .addConverterFactory(ScalarsConverterFactory.create()) // 2. 텍스트 변환기
                    .build();
        }
        return retrofit;
    }
}
