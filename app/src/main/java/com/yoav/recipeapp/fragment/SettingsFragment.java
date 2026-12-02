package com.yoav.recipeapp.fragment;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.yoav.recipeapp.LoginActivity;
import com.yoav.recipeapp.R;
import com.yoav.recipeapp.receiver.ShoppingReminderReceiver;

public class SettingsFragment extends Fragment {

    private TextView tvLoggedUser;
    private SwitchMaterial switchNotifications;
    private MaterialButton btnScheduleReminder, btnLogout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        tvLoggedUser = view.findViewById(R.id.tvLoggedUser);
        switchNotifications = view.findViewById(R.id.switchNotifications);
        btnScheduleReminder = view.findViewById(R.id.btnScheduleReminder);
        btnLogout = view.findViewById(R.id.btnLogout);

        SharedPreferences prefs = requireActivity().getSharedPreferences(LoginActivity.PREF_NAME, Context.MODE_PRIVATE);
        String username = prefs.getString(LoginActivity.KEY_USERNAME, "User");
        tvLoggedUser.setText("Logged in as: " + username);

        btnScheduleReminder.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                scheduleShoppingReminder();
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performLogout();
            }
        });

        return view;
    }

    private void scheduleShoppingReminder() {
        if (!switchNotifications.isChecked()) {
            Toast.makeText(getContext(), "Please enable notifications first", Toast.LENGTH_SHORT).show();
            return;
        }

        AlarmManager alarmManager = (AlarmManager) requireContext().getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(requireContext(), ShoppingReminderReceiver.class);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                requireContext(),
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Schedule for 10 seconds from now for easy testing
        long triggerTime = System.currentTimeMillis() + 10000;

        if (alarmManager != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
            }
            Toast.makeText(getContext(), "Shopping reminder set for 10 seconds from now!", Toast.LENGTH_LONG).show();
        }
    }

    private void performLogout() {
        SharedPreferences prefs = requireActivity().getSharedPreferences(LoginActivity.PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.apply();

        Toast.makeText(getContext(), "Logged out", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }
}
