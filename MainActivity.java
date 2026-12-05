
package com.example.aplikasipertama;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {

    ImageView fotoProduk;
    TextView hasil;
    Uri gambarDipilih;

    int ungu = Color.rgb(139, 92, 246);
    int gelap = Color.rgb(15, 18, 35);

    LinearLayout layout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(28, 35, 28, 35);
        layout.setBackgroundColor(gelap);
        scroll.addView(layout);

        TextView logo = new TextView(this);
        logo.setText("AI AFFILIATE STUDIO");
        logo.setTextColor(ungu);
        logo.setTextSize(16);
        logo.setGravity(Gravity.CENTER);
        layout.addView(logo);

        TextView judul = new TextView(this);
        judul.setText("Konten promosi\nlebih cepat dibuat.");
        judul.setTextColor(Color.WHITE);
        judul.setTextSize(28);
        judul.setPadding(0, 30, 0, 10);
        layout.addView(judul);

        TextView sub = new TextView(this);
        sub.setText("Cukup upload foto produk. Konten akan disiapkan otomatis.");
        sub.setTextColor(Color.LTGRAY);
        sub.setTextSize(14);
        layout.addView(sub);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(18, 20, 18, 20);
        panel.setBackgroundColor(Color.rgb(31, 37, 65));

        LinearLayout.LayoutParams pp =
            new LinearLayout.LayoutParams(-1, -2);
        pp.setMargins(0, 25, 0, 20);
        layout.addView(panel, pp);

        TextView label = new TextView(this);
        label.setText("UPLOAD FOTO PRODUK");
        label.setTextColor(ungu);
        label.setTextSize(14);
        panel.addView(label);

        fotoProduk = new ImageView(this);
        fotoProduk.setImageResource(android.R.drawable.ic_menu_camera);
        fotoProduk.setBackgroundColor(Color.rgb(42, 49, 76));
        fotoProduk.setScaleType(ImageView.ScaleType.FIT_CENTER);

        LinearLayout.LayoutParams ip =
            new LinearLayout.LayoutParams(-1, 250);
        ip.setMargins(0, 18, 0, 18);
        panel.addView(fotoProduk, ip);

        Button upload = new Button(this);
        upload.setText("PILIH FOTO DARI GALERI");
        panel.addView(upload);

        upload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
                intent.setType("image/*");
                startActivityForResult(intent, 100);
            }
        });

        Button generate = new Button(this);
        generate.setText("GENERATE CONTENT");
        generate.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(ungu));
        panel.addView(generate);

        hasil = new TextView(this);
        hasil.setText(
            "HASIL KONTEN\n\n" +
            "Belum ada konten. Silakan upload foto produk."
        );
        hasil.setTextColor(Color.WHITE);
        hasil.setTextSize(15);
        hasil.setPadding(15, 25, 15, 25);

        layout.addView(hasil);

        generate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (gambarDipilih == null) {
                    Toast.makeText(
                        MainActivity.this,
                        "Upload foto produk terlebih dahulu",
                        Toast.LENGTH_SHORT
                    ).show();
                    return;
                }

                hasil.setText(
                    "FOTO PRODUK BERHASIL DIPILIH!\n\n" +
                    "Foto sudah siap untuk dianalisis.\n\n" +
                    "Tahap berikutnya adalah menghubungkan AI Vision " +
                    "agar dapat membaca foto dan membuat:\n\n" +
                    "1. Judul produk otomatis\n\n" +
                    "2. Deskripsi produk\n\n" +
                    "3. Caption promosi\n\n" +
                    "4. Hashtag relevan\n\n" +
                    "5. Storyboard video 15 detik"
                );
            }
        });

        Button salin = new Button(this);
        salin.setText("SALIN HASIL");
        layout.addView(salin);

        salin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ClipboardManager clipboard =
                    (ClipboardManager) getSystemService(
                        Context.CLIPBOARD_SERVICE);

                ClipData clip = ClipData.newPlainText(
                    "Hasil Konten", hasil.getText());

                clipboard.setPrimaryClip(clip);

                Toast.makeText(
                    MainActivity.this,
                    "Hasil disalin",
                    Toast.LENGTH_SHORT
                ).show();
            }
        });

        TextView footer = new TextView(this);
        footer.setText("\nAI Affiliate Studio • Versi 2.0");
        footer.setTextColor(Color.LTGRAY);
        footer.setGravity(Gravity.CENTER);
        layout.addView(footer);

        setContentView(scroll);
    }

    @Override
    protected void onActivityResult(
        int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100 &&
            resultCode == RESULT_OK &&
            data != null) {

            gambarDipilih = data.getData();
            fotoProduk.setImageURI(gambarDipilih);
            fotoProduk.setScaleType(
                ImageView.ScaleType.CENTER_CROP);

            Toast.makeText(
                this,
                "Foto berhasil dipilih",
                Toast.LENGTH_SHORT
            ).show();
        }
    }
}
