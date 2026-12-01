package com.ziachi.adbtile;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class ToggleActivity extends Activity {

    private TextView statusView;
    private Button toggleButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        int pad = (int) (24 * getResources().getDisplayMetrics().density);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("ADB WiFi QS Switcher");
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        statusView = new TextView(this);
        statusView.setTextSize(18);
        statusView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = pad;
        root.addView(statusView, lp);

        toggleButton = new Button(this);
        toggleButton.setOnClickListener(v -> toggle());
        root.addView(toggleButton, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        Button devOptions = new Button(this);
        devOptions.setText("Open Developer Options");
        devOptions.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));
            } catch (Exception e) {
                Toast.makeText(this, "Cannot open Developer Options", Toast.LENGTH_SHORT).show();
            }
        });
        root.addView(devOptions, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView hint = new TextView(this);
        hint.setTextSize(13);
        hint.setGravity(Gravity.CENTER);
        hint.setText("\nAdd the tile to your Quick Settings panel:\n"
                + "Swipe down the notification panel -> edit (pencil) -> find \"ADB WiFi\".\n\n"
                + "If the toggle does nothing, grant the permission once via adb:\n"
                + "adb shell pm grant com.ziachi.adbtile "
                + "android.permission.WRITE_SECURE_SETTINGS");
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hintLp.topMargin = pad;
        root.addView(hint, hintLp);

        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshUi();
    }

    private boolean hasPermission() {
        return checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void refreshUi() {
        boolean on = AdbWifi.isEnabled(this);
        boolean granted = hasPermission();

        statusView.setText((on ? "Wireless debugging: ON" : "Wireless debugging: OFF")
                + (granted ? "" : "\n\n(WRITE_SECURE_SETTINGS permission not granted)"));
        toggleButton.setText(on ? "Disable" : "Enable");
        toggleButton.setEnabled(granted);
    }

    private void toggle() {
        boolean target = !AdbWifi.isEnabled(this);
        boolean ok = AdbWifi.setEnabled(this, target);
        Toast.makeText(this, ok
                ? (target ? "Wireless debugging ON" : "Wireless debugging OFF")
                : "Failed to change setting", Toast.LENGTH_SHORT).show();
        refreshUi();
    }
}
