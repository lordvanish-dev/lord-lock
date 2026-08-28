package com.lordlock.app;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.view.accessibility.AccessibilityEvent;

public class AppLockService extends AccessibilityService {

    private String lastPackage = "";

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {

        if (event == null ||
                event.getEventType() !=
                AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            return;
        }

        CharSequence packageName = event.getPackageName();

        if (packageName == null) {
            return;
        }

        String currentPackage = packageName.toString();

        if (currentPackage.equals(getPackageName())) {
            return;
        }

        if (currentPackage.equals(lastPackage)) {
            return;
        }

        lastPackage = currentPackage;

        checkApp(currentPackage);
    }

    private void checkApp(String packageName) {

        android.content.SharedPreferences prefs =
                getSharedPreferences("LORD_LOCK", MODE_PRIVATE);

        boolean locked = prefs.getBoolean(
                "locked_" + packageName,
                false
        );

        long unlockedUntil = prefs.getLong(
                "unlocked_until",
                0
        );

        boolean stillUnlocked =
                System.currentTimeMillis() < unlockedUntil;

        if (locked && !stillUnlocked) {

            Intent intent = new Intent(
                    this,
                    LockActivity.class
            );

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TOP |
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            intent.putExtra(
                    "locked_package",
                    packageName
            );

            startActivity(intent);
        }
    }

    @Override
    public void onInterrupt() {
    }
}
