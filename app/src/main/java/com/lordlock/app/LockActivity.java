package com.lordlock.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class LockActivity extends Activity {

    private SharedPreferences prefs;
    private EditText pinInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("LORD_LOCK", MODE_PRIVATE);

        showLockScreen();
    }

    private void showLockScreen() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(40, 40, 40, 40);
        layout.setBackgroundColor(Color.BLACK);

        TextView icon = new TextView(this);
        icon.setText("🔒");
        icon.setTextSize(60);
        icon.setGravity(Gravity.CENTER);
        layout.addView(icon);

        TextView title = new TextView(this);
        title.setText("LORD LOCK");
        title.setTextColor(Color.WHITE);
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView message = new TextView(this);
        message.setText("This app is protected");
        message.setTextColor(Color.LTGRAY);
        message.setTextSize(17);
        message.setGravity(Gravity.CENTER);
        message.setPadding(0, 10, 0, 25);
        layout.addView(message);

        pinInput = new EditText(this);
        pinInput.setHint("Enter PIN");
        pinInput.setInputType(2);
        pinInput.setGravity(Gravity.CENTER);
        pinInput.setTextColor(Color.WHITE);
        pinInput.setHintTextColor(Color.GRAY);
        layout.addView(pinInput);

        Button unlock = new Button(this);
        unlock.setText("UNLOCK");
        unlock.setTextSize(16);
        layout.addView(unlock);

        unlock.setOnClickListener(v -> {

            String entered = pinInput.getText().toString();
            String saved = prefs.getString("pin", "");

            if (entered.equals(saved)) {

                prefs.edit()
                        .putLong("unlocked_until",
                                System.currentTimeMillis() + 30000)
                        .apply();

                finish();

            } else {

                pinInput.setText("");

                Toast.makeText(
                        this,
                        "Wrong PIN ❌",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });

        setContentView(layout);
    }
}
