package com.gyanbrowser.baaztv;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.KeyEvent;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Full-screen Display Calibrator with D-pad switchable test patterns and Display Settings shortcut.
 */
public final class DisplayCalibratorActivity extends Activity {

    private CalibratorView calibratorView;
    private TextView tvPatternLabel;
    private TextView btnSystemDisplay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_display_calibrator);

        calibratorView = findViewById(R.id.calibratorView);
        tvPatternLabel = findViewById(R.id.tvPatternLabel);
        btnSystemDisplay = findViewById(R.id.btnSystemDisplay);

        PrefsManager prefs = new PrefsManager(this);
        ThemeManager.ThemeSpec theme = ThemeManager.getThemeById(prefs.getThemeId());
        ThemeManager.attachFocusAnimation(btnSystemDisplay, theme, 10f, false);

        btnSystemDisplay.setOnClickListener(v -> openDisplaySettings());
        updateLabel();
        calibratorView.requestFocus();
    }

    private void openDisplaySettings() {
        try {
            startActivity(new Intent(Settings.ACTION_DISPLAY_SETTINGS));
        } catch (Exception e) {
            try {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            } catch (Exception ex) {
                Toast.makeText(this, "Display settings unavailable", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void updateLabel() {
        int p = calibratorView.getPattern();
        String name;
        if (p == CalibratorView.PATTERN_RGB_BARS) {
            name = "RGB Color Bars";
        } else if (p == CalibratorView.PATTERN_GRAYSCALE) {
            name = "Grayscale Contrast";
        } else {
            name = "Overscan Border Frame";
        }
        tvPatternLabel.setText("Pattern: " + name + "  |  ◀ ▶ Switch Pattern  |  ");
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) {
            calibratorView.setPattern(calibratorView.getPattern() + 1);
            updateLabel();
            return true;
        } else if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT) {
            calibratorView.setPattern(calibratorView.getPattern() - 1);
            updateLabel();
            return true;
        } else if (keyCode == KeyEvent.KEYCODE_BACK) {
            finish();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }
}
