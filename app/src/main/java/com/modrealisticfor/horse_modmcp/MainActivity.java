package com.modrealisticfor.horse_modmcp;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private EditText editTextOriginalPrice, editTextCouponValue;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textCouponSavingsResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextOriginalPrice = findViewById(R.id.editTextOriginalPrice);
        editTextCouponValue = findViewById(R.id.editTextCouponValue);
        btnCalculate = findViewById(R.id.btnCalculateCouponSavings);
        btnCopy = findViewById(R.id.btnCopyCouponSavings);
        btnShare = findViewById(R.id.btnShareCouponSavings);
        btnReset = findViewById(R.id.btnResetCouponSavings);
        resultCard = findViewById(R.id.resultCardCouponSavings);
        textCouponSavingsResult = findViewById(R.id.textCouponSavingsResult);

        resultCard.setVisibility(View.VISIBLE);
        textCouponSavingsResult.setText("Final price will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateCouponSavings();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateCouponSavings() {
        String originalStr = editTextOriginalPrice.getText().toString().trim();
        String couponStr = editTextCouponValue.getText().toString().trim();

        if (originalStr.isEmpty() || couponStr.isEmpty()) {
            Toast.makeText(this, "Enter original price and coupon value.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double original = Double.parseDouble(originalStr);
            double coupon = Double.parseDouble(couponStr);

            if (original < 0 || coupon < 0) {
                resultText = "Original price and coupon must be ≥ 0.";
                btnCopy.setVisibility(View.GONE);
                btnShare.setVisibility(View.GONE);
            } else {
                double finalPrice = original - coupon;
                if(finalPrice < 0) finalPrice = 0;
                resultText = "Final Price: " + String.format("%.2f", finalPrice);
                btnCopy.setVisibility(View.VISIBLE);
                btnShare.setVisibility(View.VISIBLE);
            }

            textCouponSavingsResult.setText(resultText);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input! Use numbers only.", Toast.LENGTH_SHORT).show();
            textCouponSavingsResult.setText("Final price will appear here.");
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("CouponSavings Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextOriginalPrice.setText("");
        editTextCouponValue.setText("");
        resultText = "";
        textCouponSavingsResult.setText("Final price will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}