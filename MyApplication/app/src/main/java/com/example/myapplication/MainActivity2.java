package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity2 extends AppCompatActivity {

    private LinearLayout checkbox_ll00,checkbox_ll01, checkbox_ll02, checkbox_ll03;
    private ImageView checkbox00, uncheckbox00, checkbox01, uncheckbox01, checkbox02, uncheckbox02, checkbox03, uncheckbox03;

    private FrameLayout next;

    private int  price01, price02, price03;

    private int count01 = 0, count02 = 0, count03 = 0;

    private int c01 = 0, c02 = 0, c03 = 0;

    private TextView countText01;

    private ImageView cha01, hap01;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);
/*
        checkbox_ll00 = findViewById(R.id.checkbox_ll00);
        checkbox00 = findViewById(R.id.checkbox00);
        uncheckbox00 = findViewById(R.id.uncheckbox00);

        checkbox_ll01 = findViewById(R.id.checkbox_ll01);
        checkbox01 = findViewById(R.id.checkbox01);
        uncheckbox01 = findViewById(R.id.uncheckbox01);

        checkbox_ll02 = findViewById(R.id.checkbox_ll02);
        checkbox02 = findViewById(R.id.checkbox02);
        uncheckbox02 = findViewById(R.id.uncheckbox02);

        checkbox_ll03 = findViewById(R.id.checkbox_ll03);
        checkbox03 = findViewById(R.id.checkbox03);
        uncheckbox03 = findViewById(R.id.uncheckbox03);

        cha01 = findViewById(R.id.cha01);
        hap01 = findViewById(R.id.hap01);
        countText01 = findViewById(R.id.countText01);

        next = findViewById(R.id.next);

        cha01.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (count01 > 0) {
                    count01--;
                    countText01.setText(String.valueOf(count01));
                }
            }
        });

        hap01.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                count01++;
                countText01.setText(String.valueOf(count01));
            }
        });

        checkbox_ll00.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(uncheckbox00.getVisibility() == View.VISIBLE){
                    checkbox00.setVisibility(View.VISIBLE);
                    uncheckbox00.setVisibility(View.GONE);

                    checkbox01.setVisibility(View.VISIBLE);
                    uncheckbox01.setVisibility(View.GONE);

                    checkbox02.setVisibility(View.VISIBLE);
                    uncheckbox02.setVisibility(View.GONE);

                    checkbox03.setVisibility(View.VISIBLE);
                    uncheckbox03.setVisibility(View.GONE);

                    Toast.makeText(getApplicationContext(), "체크선택", Toast.LENGTH_LONG).show();
                }

                else {
                    checkbox00.setVisibility(View.GONE);
                    uncheckbox00.setVisibility(View.VISIBLE);

                    checkbox01.setVisibility(View.GONE);
                    uncheckbox01.setVisibility(View.VISIBLE);

                    checkbox02.setVisibility(View.GONE);
                    uncheckbox02.setVisibility(View.VISIBLE);

                    checkbox03.setVisibility(View.GONE);
                    uncheckbox03.setVisibility(View.VISIBLE);
                    Toast.makeText(getApplicationContext(), "체크해제", Toast.LENGTH_LONG).show();
                }
            }
        });


        checkbox_ll01.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (uncheckbox01.getVisibility() == View.VISIBLE) {
                    checkbox01.setVisibility(View.VISIBLE);
                    uncheckbox01.setVisibility(View.GONE);
                    Toast.makeText(getApplicationContext(), "체크선택", Toast.LENGTH_LONG).show();
                    c01 = 1;
                    price01 = 28000;
                } else {
                    checkbox01.setVisibility(View.GONE);
                    uncheckbox01.setVisibility(View.VISIBLE);
                    Toast.makeText(getApplicationContext(), "체크해제", Toast.LENGTH_LONG).show();
                    c01 = 0;
                    price01 = 0;
                }
                if (checkbox01.getVisibility() == View.VISIBLE &&
                        checkbox02.getVisibility() == View.VISIBLE &&
                        checkbox03.getVisibility() == View.VISIBLE) {

                    checkbox00.setVisibility(View.VISIBLE);
                    uncheckbox00.setVisibility(View.GONE);
                } else {
                    checkbox00.setVisibility(View.GONE);
                    uncheckbox00.setVisibility(View.VISIBLE);
                }
            }
        });

        checkbox_ll02.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (uncheckbox02.getVisibility() == View.VISIBLE) {
                    checkbox02.setVisibility(View.VISIBLE);
                    uncheckbox02.setVisibility(View.GONE);
                    Toast.makeText(getApplicationContext(), "체크선택", Toast.LENGTH_LONG).show();
                    c02 = 1;
                    price02 = 72000;
                } else {
                    checkbox02.setVisibility(View.GONE);
                    uncheckbox02.setVisibility(View.VISIBLE);
                    Toast.makeText(getApplicationContext(), "체크해제", Toast.LENGTH_LONG).show();
                    c02 = 0;
                    price02 = 0;
                }
                if (checkbox01.getVisibility() == View.VISIBLE &&
                        checkbox02.getVisibility() == View.VISIBLE &&
                        checkbox03.getVisibility() == View.VISIBLE) {

                    checkbox00.setVisibility(View.VISIBLE);
                    uncheckbox00.setVisibility(View.GONE);
                } else {
                    checkbox00.setVisibility(View.GONE);
                    uncheckbox00.setVisibility(View.VISIBLE);
                }
            }
        });

        checkbox_ll03.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (uncheckbox03.getVisibility() == View.VISIBLE) {
                    checkbox03.setVisibility(View.VISIBLE);
                    uncheckbox03.setVisibility(View.GONE);
                    Toast.makeText(getApplicationContext(), "체크선택", Toast.LENGTH_LONG).show();
                    c03 = 1;
                    price03 = 88000;
                } else {
                    checkbox03.setVisibility(View.GONE);
                    uncheckbox03.setVisibility(View.VISIBLE);
                    Toast.makeText(getApplicationContext(), "체크해제", Toast.LENGTH_LONG).show();
                    c03 = 0;
                    price03 = 0;
                }
                if (checkbox01.getVisibility() == View.VISIBLE &&
                        checkbox02.getVisibility() == View.VISIBLE &&
                        checkbox03.getVisibility() == View.VISIBLE) {

                    checkbox00.setVisibility(View.VISIBLE);
                    uncheckbox00.setVisibility(View.GONE);
                } else {
                    checkbox00.setVisibility(View.GONE);
                    uncheckbox00.setVisibility(View.VISIBLE);
                }
            }
        });*/

        next.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int total = price01 * count01 + price02 * count02 + price03 * count03;
                int co = c01 + c02 + c03;
                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                intent.putExtra("total", total);
                intent.putExtra("count", co);
                startActivity(intent);
            }
        });
    }
}
