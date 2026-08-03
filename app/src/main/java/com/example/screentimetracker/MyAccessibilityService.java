package com.example.screentimetracker;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.content.SharedPreferences;

public class MyAccessibilityService extends AccessibilityService {

    private static final String TAG = "MyAccessibilityService";

    @Override
    public void onServiceConnected() {
        AccessibilityServiceInfo info = new AccessibilityServiceInfo();
        info.eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED;  // Listen to app state change
        info.feedbackType = AccessibilityServiceInfo.FEEDBACK_SPOKEN;  // Provide spoken feedback
        info.notificationTimeout = 100;  // Event timeout
        setServiceInfo(info);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            String packageName = event.getPackageName().toString();
            if (packageName != null) {
                // Log the package name of the app in the foreground
                Log.d(TAG, "Foreground App: " + packageName);

                // Track app usage time
                trackAppUsage(packageName);
            }
        }
    }

    @Override
    public void onInterrupt() {
        // Handle interruptions (if necessary)
    }

    private void trackAppUsage(String packageName) {
        // Save app usage time using SharedPreferences
        SharedPreferences preferences = getSharedPreferences("AppUsage", MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();

        long currentTime = System.currentTimeMillis();

        // Check if the app was already tracked
        if (preferences.contains(packageName)) {
            long lastUsedTime = preferences.getLong(packageName, 0);

            // Calculate the time difference (in seconds)
            long usageDuration = (currentTime - lastUsedTime) / 1000;
            Log.d(TAG, "App " + packageName + " used for: " + usageDuration + " seconds");
        }

        // Store the current timestamp for this app
        editor.putLong(packageName, currentTime);
        editor.apply();
    }
}
