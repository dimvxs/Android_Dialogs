package com.example.dialogs;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RatingBar;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS = "app_prefs";
    private static final String KEY_LAUNCH_COUNT = "launch_count";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        checkAppLaunchCount();
    }


    // Счётчик запусков приложения
    private void checkAppLaunchCount() {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        int count = prefs.getInt(KEY_LAUNCH_COUNT, 0) + 1;

        prefs.edit().putInt(KEY_LAUNCH_COUNT, count).apply();

        if (count == 5) {
            showRateDialog();
        }
    }


    // Диалог с RatingBar
    private void showRateDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_rate, null);
        RatingBar ratingBar = view.findViewById(R.id.ratingBar);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .setCancelable(false)
                .setPositiveButton("OK", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            float rating = ratingBar.getRating();

            if (rating == 0) return;

            dialog.dismiss();

            if (rating <= 3) {
                showFeedbackDialog();
            } else {
                showPlayMarketDialog();
            }
        });
    }


    // Диалог фидбека (1–3 звезды)
    private void showFeedbackDialog() {
        new AlertDialog.Builder(this)
                .setTitle("We need your feedback")
                .setMessage("Would you like to leave feedback?")
                .setPositiveButton("Leave feedback", (dialog, which) -> showFeedbackForm())
                .setNegativeButton("No thanks", null)
                .show();
    }

    // Диалог ввода фидбека
    private void showFeedbackForm() {
        EditText input = new EditText(this);
        input.setHint("Your feedback");

        new AlertDialog.Builder(this)
                .setTitle("Feedback")
                .setView(input)
                .setPositiveButton("Send", (dialog, which) -> {
                    String feedback = input.getText().toString().trim();

                    // TODO: сохранить или отправить feedback
                    // Например, Log.d("Feedback", feedback);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Диалог Play Market (4–5 звезд)
    private void showPlayMarketDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Enjoying the app?")
                .setMessage("Please rate us on Google Play!")
                .setPositiveButton("Go to Play Market", (dialog, which) -> openPlayMarket())
                .setNegativeButton("Later", null)
                .show();
    }

    // Переход в Google Play
    private void openPlayMarket() {
        String appPackageName = "com.whatsapp"; // любое приложение

        try {
            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=" + appPackageName)));
        } catch (ActivityNotFoundException e) {
            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + appPackageName)));
        }
    }
}
