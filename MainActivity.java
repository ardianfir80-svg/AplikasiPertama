package com.example.aplikasipertama;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.Gravity;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(30, 30, 30, 30);

        TextView judul = new TextView(this);
        judul.setText("Halo, Dunia!");
        judul.setTextSize(28);
        judul.setGravity(Gravity.CENTER);

        Button tombol = new Button(this);
        tombol.setText("Klik Saya");

        tombol.setOnClickListener(v -> {
            judul.setText("Aplikasi Android Pertama Saya!");
        });

        layout.addView(judul);
        layout.addView(tombol);

        setContentView(layout);
    }
}