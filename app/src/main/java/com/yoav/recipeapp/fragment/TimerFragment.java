package com.yoav.recipeapp.fragment;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.yoav.recipeapp.R;

import java.util.Locale;

public class TimerFragment extends Fragment {

    private EditText etMinutes;
    private TextView tvCountdown;
    private MaterialButton btnStart, btnStop;

    private CountDownTimer countDownTimer;
    private boolean isTimerRunning = false;
    private long timeLeftInMillis = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_timer, container, false);

        etMinutes = view.findViewById(R.id.etTimerMinutes);
        tvCountdown = view.findViewById(R.id.tvCountdown);
        btnStart = view.findViewById(R.id.btnStartTimer);
        btnStop = view.findViewById(R.id.btnStopTimer);

        btnStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isTimerRunning) {
                    startTimer();
                }
            }
        });

        btnStop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isTimerRunning) {
                    stopTimer();
                }
            }
        });

        return view;
    }

    private void startTimer() {
        String inputMinutes = etMinutes.getText().toString().trim();
        if (TextUtils.isEmpty(inputMinutes)) {
            Toast.makeText(getContext(), "Please enter minutes", Toast.LENGTH_SHORT).show();
            return;
        }

        long minutes = Long.parseLong(inputMinutes);
        if (minutes <= 0) {
            Toast.makeText(getContext(), "Please enter a value greater than 0", Toast.LENGTH_SHORT).show();
            return;
        }

        if (timeLeftInMillis == 0) {
            timeLeftInMillis = minutes * 60 * 1000;
        }

        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateCountdownText();
            }

            @Override
            public void onFinish() {
                isTimerRunning = false;
                btnStart.setEnabled(true);
                btnStart.setText(R.string.start);
                timeLeftInMillis = 0;
                updateCountdownText();
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Cooking timer finished! Bon Appétit!", Toast.LENGTH_LONG).show();
                }
            }
        }.start();

        isTimerRunning = true;
        btnStart.setEnabled(false);
    }

    private void stopTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        isTimerRunning = false;
        timeLeftInMillis = 0;
        btnStart.setEnabled(true);
        btnStart.setText(R.string.start);
        updateCountdownText();
        Toast.makeText(getContext(), "Timer stopped", Toast.LENGTH_SHORT).show();
    }

    private void updateCountdownText() {
        int minutes = (int) (timeLeftInMillis / 1000) / 60;
        int seconds = (int) (timeLeftInMillis / 1000) % 60;

        String formatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
        tvCountdown.setText(formatted);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
