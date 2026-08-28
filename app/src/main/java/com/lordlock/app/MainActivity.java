package com.lordlock.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;

import java.util.List;

public class MainActivity extends Activity {

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("LORD_LOCK", MODE_PRIVATE);

        if (prefs.getString("pin", "").isEmpty()) {
            showSetup();
        } else {
            showLogin();
        }
    }

    private LinearLayout base() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(30, 30, 30, 30);
        l.setBackgroundColor(Color.BLACK);
        return l;
    }

    private TextView title(String value) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextColor(Color.WHITE);
        t.setTextSize(28);
        t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, 20, 0, 20);
        return t;
    }

    private Button button(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextSize(16);
        return b;
    }

    private EditText pinBox(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setInputType(2);
        e.setGravity(Gravity.CENTER);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(Color.GRAY);
        e.setTextSize(20);
        return e;
    }

    private void showSetup() {
        LinearLayout l = base();
        l.setGravity(Gravity.CENTER);

        l.addView(title("🔐 LORD LOCK"));
        l.addView(text("Create your 4-digit PIN"));

        EditText pin = pinBox("4-digit PIN");
        l.addView(pin);

        Button create = button("CREATE PIN");
        l.addView(create);

        create.setOnClickListener(v -> {
            String value = pin.getText().toString();

            if (value.length() != 4) {
                Toast.makeText(this,
                        "Enter exactly 4 digits",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            prefs.edit().putString("pin", value).apply();
            showLogin();
        });

        setContentView(l);
    }

    private void showLogin() {
        LinearLayout l = base();
        l.setGravity(Gravity.CENTER);

        l.addView(title("🔒 LORD LOCK"));
        l.addView(text("Enter your PIN"));

        EditText pin = pinBox("PIN");
        l.addView(pin);

        Button unlock = button("UNLOCK");
        l.addView(unlock);

        unlock.setOnClickListener(v -> {
            if (pin.getText().toString()
                    .equals(prefs.getString("pin", ""))) {
                showDashboard();
            } else {
                pin.setText("");
                Toast.makeText(this,
                        "Wrong PIN ❌",
                        Toast.LENGTH_SHORT).show();
            }
        });

        setContentView(l);
    }

    private TextView text(String value) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextColor(Color.LTGRAY);
        t.setTextSize(17);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, 10, 0, 15);
        return t;
    }

    private void showDashboard() {
        LinearLayout l = base();

        l.addView(title("🛡️ LORD LOCK"));
        l.addView(text("APP LOCK DASHBOARD"));

        Button enable = button("🟢 ENABLE APP LOCK");
        Button apps = button("📱 SELECT APPS TO LOCK");
        Button settings = button("⚙️ LOCK SETTINGS");
        Button changePin = button("🔑 CHANGE PIN");

        l.addView(enable);
        l.addView(apps);
        l.addView(settings);
        l.addView(changePin);

        enable.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(
                        Settings.ACTION_ACCESSIBILITY_SETTINGS);
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this,
                        "Unable to open Accessibility Settings",
                        Toast.LENGTH_SHORT).show();
            }
        });

        apps.setOnClickListener(v -> showApps());

        settings.setOnClickListener(v ->
                Toast.makeText(this,
                        "Lock settings coming soon ⚙️",
                        Toast.LENGTH_SHORT).show());

        changePin.setOnClickListener(v -> {
            prefs.edit().remove("pin").apply();
            showSetup();
        });

        setContentView(l);
    }

    private void showApps() {
        LinearLayout l = base();

        l.addView(title("📱 YOUR APPS"));
        l.addView(text("Choose apps LORD LOCK should protect:"));

        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);

        PackageManager pm = getPackageManager();

        List<ApplicationInfo> apps =
                pm.getInstalledApplications(
                        PackageManager.GET_META_DATA);

        for (ApplicationInfo app : apps) {

            if ((app.flags & ApplicationInfo.FLAG_SYSTEM) != 0) {
                continue;
            }

            CheckBox check = new CheckBox(this);

            check.setText(app.loadLabel(pm));
            check.setTextColor(Color.WHITE);
            check.setTextSize(16);

            String packageName = app.packageName;

            check.setChecked(
                    prefs.getBoolean(
                            "locked_" + packageName,
                            false));

            check.setOnCheckedChangeListener(
                    (buttonView, isChecked) ->
                            prefs.edit()
                                    .putBoolean(
                                            "locked_" + packageName,
                                            isChecked)
                                    .apply());

            list.addView(check);
        }

        l.addView(list);

        Button back = button("← BACK");
        l.addView(back);

        back.setOnClickListener(v -> showDashboard());

        setContentView(l);
    }
}
