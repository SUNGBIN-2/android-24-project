package com.example.myapplication;

import android.util.Log;

public class Printer {
    // 정수출력
    public void print(int number) {
        Log.d("test", "정수: " + number);
    }
    // 문자열출력
    public void print(String text) {
        Log.d("test", "문자열: " + text);
    }
    // 두개의정수출력
    public void print(int a, int b) {
        Log.d("test", "두정수: " + a + ", " + b);
    }
}