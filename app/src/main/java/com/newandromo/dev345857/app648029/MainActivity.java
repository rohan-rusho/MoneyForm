package com.newandromo.dev345857.app648029;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private EditText inputAmountMoneyForm;
    private Spinner spinnerCurrency;
    private Button btnFormat, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textFormattedMoney, textMoneyDetail;

    private static final Map<String, CurrencyFormat> CURRENCY_MAP = new HashMap<>();
    static {
        CURRENCY_MAP.put("BDT", new CurrencyFormat("৳", "Bangladeshi Taka", "BD", "#,##0.00"));
        CURRENCY_MAP.put("INR", new CurrencyFormat("₹", "Indian Rupee", "IN", "#,##,##0.00"));
        CURRENCY_MAP.put("USD", new CurrencyFormat("$", "US Dollar", "US", "#,##0.00"));
        CURRENCY_MAP.put("EUR", new CurrencyFormat("€", "Euro", "EU", "#,##0.00"));
        CURRENCY_MAP.put("GBP", new CurrencyFormat("£", "British Pound", "UK", "#,##0.00"));
        CURRENCY_MAP.put("JPY", new CurrencyFormat("¥", "Japanese Yen", "JP", "#,##0"));
        CURRENCY_MAP.put("AUD", new CurrencyFormat("A$", "Australian Dollar", "AU", "#,##0.00"));
        CURRENCY_MAP.put("CAD", new CurrencyFormat("C$", "Canadian Dollar", "CA", "#,##0.00"));
        CURRENCY_MAP.put("SGD", new CurrencyFormat("S$", "Singapore Dollar", "SG", "#,##0.00"));
        // Add more as needed
    }

    private static final String[] CURRENCY_CODES = {
            "BDT", "INR", "USD", "EUR", "GBP", "JPY", "AUD", "CAD", "SGD"
    };

    private static class CurrencyFormat {
        String symbol, name, country, pattern;
        CurrencyFormat(String symbol, String name, String country, String pattern) {
            this.symbol = symbol; this.name = name; this.country = country; this.pattern = pattern;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        inputAmountMoneyForm = findViewById(R.id.inputAmountMoneyForm);
        spinnerCurrency = findViewById(R.id.spinnerCurrency);
        btnFormat = findViewById(R.id.btnFormatMoney);
        btnCopy = findViewById(R.id.btnCopyMoneyForm);
        btnShare = findViewById(R.id.btnShareMoneyForm);
        btnReset = findViewById(R.id.btnResetMoneyForm);
        resultCard = findViewById(R.id.resultCardMoneyForm);
        textFormattedMoney = findViewById(R.id.textFormattedMoney);
        textMoneyDetail = findViewById(R.id.textMoneyDetail);

        // Setup spinner with currency codes
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, CURRENCY_CODES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCurrency.setAdapter(adapter);

        btnFormat.setOnClickListener(v -> formatCurrency());

        btnReset.setOnClickListener(v -> {
            inputAmountMoneyForm.setText("");
            spinnerCurrency.setSelection(0);
            resultCard.setVisibility(View.GONE);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        });

        btnCopy.setOnClickListener(v -> {
            String payload = textFormattedMoney.getText().toString() + "\n" +
                    textMoneyDetail.getText().toString();
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null) {
                ClipData clip = ClipData.newPlainText("MoneyForm Result", payload);
                clipboard.setPrimaryClip(clip);
                Toast.makeText(MainActivity.this, "Copied!", Toast.LENGTH_SHORT).show();
            }
        });

        btnShare.setOnClickListener(v -> {
            String payload = textFormattedMoney.getText().toString() + "\n" +
                    textMoneyDetail.getText().toString();
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, payload);
            startActivity(Intent.createChooser(shareIntent, "Share via"));
        });
    }

    private void formatCurrency() {
        String amountStr = inputAmountMoneyForm.getText().toString().trim();
        String currencyCode = spinnerCurrency.getSelectedItem().toString();

        if (TextUtils.isEmpty(amountStr)) {
            inputAmountMoneyForm.setError("Enter an amount");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException ex) {
            inputAmountMoneyForm.setError("Invalid amount");
            return;
        }

        CurrencyFormat format = CURRENCY_MAP.get(currencyCode);
        if (format == null) {
            textFormattedMoney.setText("Unknown currency");
            textMoneyDetail.setText("--");
            resultCard.setVisibility(View.VISIBLE);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
            return;
        }

        // Custom format for INR (Indian Rupee) with lakhs/crores
        String formattedAmount;
        if ("INR".equals(currencyCode)) {
            formattedAmount = formatINR(amount, format.symbol);
        } else {
            DecimalFormat df = new DecimalFormat(format.pattern);
            formattedAmount = format.symbol + " " + df.format(amount);
        }

        textFormattedMoney.setText(formattedAmount);
        textMoneyDetail.setText(format.name + " • " + format.country);
        resultCard.setVisibility(View.VISIBLE);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    // Custom Indian Rupee formatting (lakhs/crores)
    private String formatINR(double amount, String symbol) {
        String s = String.format(Locale.US, "%.2f", amount);
        String[] parts = s.split("\\.");
        String intPart = parts[0];
        String decPart = parts.length > 1 ? parts[1] : "00";

        StringBuilder result = new StringBuilder();
        int len = intPart.length();

        if (len > 3) {
            result.append(intPart.substring(0, len - 3));
            int commas = (len - 3) / 2;
            for (int i = 0; i < commas; i++) {
                int pos = len - 3 - (i + 1) * 2;
                if (pos >= 0) {
                    result.insert(pos, ',');
                }
            }
            result.append(",").append(intPart.substring(len - 3));
        } else {
            result.append(intPart);
        }

        return symbol + " " + result.toString() + "." + decPart;
    }
}