package com.example.aplikasipertama;

import android.app.Activity;
import android.os.Bundle;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private EditText productInput, benefitInput, linkInput;
    private TextView resultText;
    private int bg = Color.rgb(13, 17, 32);
    private int panel = Color.rgb(27, 34, 57);
    private int purple = Color.rgb(137, 108, 255);
    private int white = Color.WHITE;
    private int muted = Color.rgb(190, 195, 215);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        getWindow().getDecorView().setSystemUiVisibility(0);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(bg);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(24), dp(20), dp(32));
        scroll.addView(page);

        TextView brand = text("AI AFFILIATE STUDIO", 13, purple, true);
        brand.setLetterSpacing(0.08f);
        page.addView(brand);
        TextView title = text("Konten promosi\nlebih cepat dibuat.", 29, white, true);
        LinearLayout.LayoutParams titleParams = params(-1, -2);
        titleParams.topMargin = dp(10);
        page.addView(title, titleParams);
        TextView intro = text("Masukkan produk, lalu buat caption dan storyboard siap edit.", 14, muted, false);
        LinearLayout.LayoutParams introParams = params(-1, -2);
        introParams.topMargin = dp(8);
        page.addView(intro, introParams);

        LinearLayout form = card();
        LinearLayout.LayoutParams formParams = params(-1, -2);
        formParams.topMargin = dp(22);
        page.addView(form, formParams);
        form.addView(text("DATA PRODUK", 12, purple, true));
        productInput = field("Nama produk (contoh: Sandal wanita casual)");
        form.addView(productInput, spaced());
        benefitInput = field("Keunggulan produk (contoh: ringan, anti licin)");
        form.addView(benefitInput, spaced());
        linkInput = field("Link affiliate (opsional)");
        form.addView(linkInput, spaced());

        Button captionButton = button("BUAT CAPTION + HASHTAG");
        LinearLayout.LayoutParams b1 = params(-1, dp(52));
        b1.topMargin = dp(16);
        form.addView(captionButton, b1);
        captionButton.setOnClickListener(v -> makeCaption());

        Button storyButton = button("BUAT STORYBOARD 15 DETIK");
        LinearLayout.LayoutParams b2 = params(-1, dp(52));
        b2.topMargin = dp(10);
        form.addView(storyButton, b2);
        storyButton.setOnClickListener(v -> makeStoryboard());

        LinearLayout output = card();
        LinearLayout.LayoutParams outParams = params(-1, -2);
        outParams.topMargin = dp(18);
        page.addView(output, outParams);
        TextView outputTitle = text("HASIL KONTEN", 12, purple, true);
        output.addView(outputTitle);
        resultText = text("Hasil yang kamu buat akan muncul di sini.\n\nCatatan: versi awal ini memakai template lokal, jadi bisa digunakan tanpa internet. Integrasi AI online akan ditambahkan pada tahap berikutnya.", 14, white, false);
        resultText.setLineSpacing(dp(5), 1f);
        LinearLayout.LayoutParams resultParams = params(-1, -2);
        resultParams.topMargin = dp(12);
        output.addView(resultText, resultParams);
        Button copyButton = button("SALIN HASIL");
        LinearLayout.LayoutParams copyParams = params(-1, dp(48));
        copyParams.topMargin = dp(16);
        output.addView(copyButton, copyParams);
        copyButton.setOnClickListener(v -> copyResult());

        TextView footer = text("AI Affiliate Studio • Versi 1.0", 12, muted, false);
        footer.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams footerParams = params(-1, -2);
        footerParams.topMargin = dp(22);
        page.addView(footer, footerParams);
        setContentView(scroll);
    }

    private void makeCaption() {
        String product = value(productInput);
        String benefit = value(benefitInput);
        String link = value(linkInput);
        if (product.isEmpty()) {
            productInput.setError("Isi nama produk terlebih dahulu");
            productInput.requestFocus();
            return;
        }
        if (benefit.isEmpty()) benefit = "nyaman digunakan dan cocok untuk aktivitas sehari-hari";
        String result = "Lagi cari " + product + "? Coba cek yang satu ini! ✨\n\n" +
                "Punya keunggulan " + benefit + ". Bisa jadi pilihan menarik untuk kamu yang ingin belanja praktis.\n\n" +
                "Cek detail produk dan harga terbarunya di sini 👇" +
                (link.isEmpty() ? "\n[Tempel link affiliate kamu]" : "\n" + link) +
                "\n\n#ShopeeAffiliate #AffiliateIndonesia #RekomendasiProduk #RacunShopee #BelanjaOnline";
        resultText.setText(result);
    }

    private void makeStoryboard() {
        String product = value(productInput);
        String benefit = value(benefitInput);
        if (product.isEmpty()) {
            productInput.setError("Isi nama produk terlebih dahulu");
            productInput.requestFocus();
            return;
        }
        if (benefit.isEmpty()) benefit = "tampilkan keunggulan utama produk";
        String result = "STORYBOARD VIDEO 15 DETIK — " + product + "\n\n" +
                "00–03 DETIK | HOOK\nVisual: Tampilkan produk dari jarak dekat.\nTeks layar: ‘Lagi cari " + product + "?’\n\n" +
                "03–07 DETIK | TUNJUKKAN PRODUK\nVisual: Ambil 2–3 sudut produk dan detail bahan/bentuk.\nTeks layar: ‘Desain menarik, wajib cek!’\n\n" +
                "07–11 DETIK | KEUNGGULAN\nVisual: Perlihatkan produk saat digunakan atau detailnya.\nTeks layar: ‘" + benefit + "’\n\n" +
                "11–15 DETIK | AJAKAN\nVisual: Tampilkan produk dan arahkan ke keranjang/link.\nTeks layar: ‘Cek harga dan detailnya sekarang!’\n\n" +
                "Catatan: gunakan foto/video produk asli dan pastikan klaim sesuai informasi penjual.";
        resultText.setText(result);
    }

    private void copyResult() {
        String content = resultText.getText().toString();
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        clipboard.setPrimaryClip(ClipData.newPlainText("Konten Affiliate", content));
        Toast.makeText(this, "Hasil berhasil disalin", Toast.LENGTH_SHORT).show();
    }

    private String value(EditText input) { return input.getText().toString().trim(); }

    private LinearLayout card() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(18), dp(16), dp(18));
        box.setBackground(round(panel, 20));
        return box;
    }

    private EditText field(String hint) {
        EditText edit = new EditText(this);
        edit.setSingleLine(false);
        edit.setTextSize(14);
        edit.setTextColor(white);
        edit.setHintTextColor(Color.rgb(145, 153, 178));
        edit.setHint(hint);
        edit.setPadding(dp(13), dp(11), dp(13), dp(11));
        edit.setBackground(round(Color.rgb(39, 47, 73), 12));
        return edit;
    }

    private Button button(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(12);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setTextColor(white);
        button.setAllCaps(false);
        button.setBackground(round(purple, 14));
        return button;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        return shape;
    }

    private LinearLayout.LayoutParams params(int width, int height) {
        return new LinearLayout.LayoutParams(width, height);
    }

    private LinearLayout.LayoutParams spaced() {
        LinearLayout.LayoutParams p = params(-1, -2);
        p.topMargin = dp(10);
        return p;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
