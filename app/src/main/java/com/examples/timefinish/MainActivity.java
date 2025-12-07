package com.examples.timefinish;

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
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextSpeed, editTextWorkload;
    private AppCompatButton btnCalc, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textTimeFinishResult;
    private String resultText = "";

    DecimalFormat format = new DecimalFormat("#,##0.00");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextSpeed = findViewById(R.id.editTextSpeed);
        editTextWorkload = findViewById(R.id.editTextWorkload);
        btnCalc = findViewById(R.id.btnCalculateTimeFinish);
        btnCopy = findViewById(R.id.btnCopyTimeFinish);
        btnShare = findViewById(R.id.btnShareTimeFinish);
        btnReset = findViewById(R.id.btnResetTimeFinish);
        resultCard = findViewById(R.id.resultCardTimeFinish);
        textTimeFinishResult = findViewById(R.id.textTimeFinishResult);

        resultCard.setVisibility(View.VISIBLE);
        textTimeFinishResult.setText("Estimated time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateTimeFinish();
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetFields();
            }
        });
    }

    private void calculateTimeFinish() {
        String speedStr = editTextSpeed.getText().toString().trim();
        String workloadStr = editTextWorkload.getText().toString().trim();

        if (speedStr.isEmpty() || workloadStr.isEmpty()) {
            Toast.makeText(this, "Enter both speed and workload.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            double speed = Double.parseDouble(speedStr);
            double workload = Double.parseDouble(workloadStr);

            if (speed <= 0 || workload < 0) {
                Toast.makeText(this, "Values must be positive.", Toast.LENGTH_SHORT).show();
                return;
            }

            double time = workload / speed;
            String timeString;
            if (time < 1.0) {
                timeString = format.format(time * 60.0) + " minutes";
            } else if (time < 24.0) {
                timeString = format.format(time) + " hours";
            } else {
                timeString = format.format(time / 24.0) + " days";
            }

            resultText = "Estimated time: " + timeString;
            textTimeFinishResult.setText(resultText);

            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("TimeFinish Result", resultText);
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
        editTextSpeed.setText("");
        editTextWorkload.setText("");
        resultText = "";
        textTimeFinishResult.setText("Estimated time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}