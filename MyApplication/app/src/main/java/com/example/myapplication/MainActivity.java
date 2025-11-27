package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;


public class MainActivity extends AppCompatActivity {

    private TextView total_product_price, hap;

    private TextView total_count;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        //setContentView(R.layout.main_0519);

        ArrayList<Student> students = new ArrayList<>();

        students.add(new Student("홍길동", 90,85));
        students.add(new Student("김영희", 75,95));
        students.add(new Student("이철수", 60,70));

        for(int i = 0; i < students.size(); i++){
            students.get(i).showResult();
        }

        //total_product_price = findViewById(R.id.total_product_price);
        //hap = findViewById(R.id.hap);
        //total_count = findViewById(R.id.total_count);


        //Intent intent = getIntent();
        //int total = intent.getIntExtra("total", 0);
        //int co = intent.getIntExtra("count", 0);

        //Log.d("test", "total = " + total);
        //Log.d("test", "count = " + co);


        //total_product_price.setText(String.format("%,d", total));
        //hap.setText(String.format("%,d", total));
        //total_count.setText(String.format("%d개", co));

        //total_product_price.setText(total);

    }
}
