package com.example.myapplication;

import android.util.Log;

import java.util.Locale;

class Student{
    String name;
    int engScore;

    int mathScore;

    Student(String name, int engScore, int mathScore){
        this.name = name;
        this.engScore = engScore;
        this.mathScore = mathScore;
    }

    int getTotal(){
        return engScore + mathScore;
    }

    double getAverage(){
        return getTotal()/2.0;
    }

    void showResult(){
        String message = String.format(Locale.getDefault(),
                "%s(국어: %d, 수학: %d, 총점: %d, 평균: %.2f)",
                name, engScore, mathScore, getTotal(), getAverage());
        Log.d("test", message);
    }
}