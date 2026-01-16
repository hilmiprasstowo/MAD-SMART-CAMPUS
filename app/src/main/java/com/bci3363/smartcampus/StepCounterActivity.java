package com.bci3363.smartcampus;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class StepCounterActivity extends AppCompatActivity implements SensorEventListener {

    private static final String TAG = "StepCounterActivity";
    private static final int ACTIVITY_RECOGNITION_REQUEST = 100;

    private SensorManager sensorManager;
    private Sensor stepSensor;
    private boolean isSensorPresent = false;
    private boolean isStepCounter = false;

    // UI Components
    private TextView tvStepCount;
    private TextView tvDistance;
    private TextView tvCalories;
    private TextView tvActiveTime;
    private TextView tvCO2Saved;
    private TextView tvProgressPercent;
    private TextView tvProgressTarget;
    private TextView tvWeeklyProgress;
    private TextView tvWeeklySteps;
    private ProgressBar progressBar;
    private Button btnReset;
    private CardView cardMain;

    // Step tracking variables
    private int stepCount = 0;
    private int dailyGoal = 10000;
    private float strideLength = 0.78f; // meters (average)

    // For accelerometer-based step detection
    private static final float STEP_THRESHOLD = 11.0f;
    private static final int STEP_DELAY_MS = 250;
    private long lastStepTime = 0;
    private float lastMagnitude = 0;

    // For step counter sensor
    private int initialStepCount = -1;  // -1 means not initialized
    private int lastSensorValue = 0;

    // SharedPreferences
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "StepCounterPrefs";
    private static final String STEP_COUNT_KEY = "stepCount";
    private static final String LAST_DATE_KEY = "lastDate";
    private static final String WEEKLY_STEPS_KEY = "weeklySteps";

    private long startTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_step_counter);

        Log.d(TAG, "onCreate: Starting StepCounterActivity");

        // Initialize views
        initializeViews();

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        // Check and request permissions
        checkPermissions();

        // Setup sensor
        setupSensor();

        // Load saved data
        loadStepData();

        // Setup reset button
        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetStepCount();
            }
        });

        // Update UI
        updateUI();

        startTime = System.currentTimeMillis();
    }

    private void initializeViews() {
        tvStepCount = findViewById(R.id.tvStepCount);
        tvDistance = findViewById(R.id.tvDistance);
        tvCalories = findViewById(R.id.tvCalories);
        tvActiveTime = findViewById(R.id.tvActiveTime);
        tvCO2Saved = findViewById(R.id.tvCO2Saved);
        tvProgressPercent = findViewById(R.id.tvProgressPercent);
        tvProgressTarget = findViewById(R.id.tvProgressTarget);
        tvWeeklyProgress = findViewById(R.id.tvWeeklyProgress);
        tvWeeklySteps = findViewById(R.id.tvWeeklySteps);
        progressBar = findViewById(R.id.progressBar);
        btnReset = findViewById(R.id.btnReset);
        cardMain = findViewById(R.id.cardMain);
    }

    private void checkPermissions() {
        // Android 10+ requires ACTIVITY_RECOGNITION permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION)
                    != PackageManager.PERMISSION_GRANTED) {
                Log.d(TAG, "Requesting ACTIVITY_RECOGNITION permission");
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.ACTIVITY_RECOGNITION},
                        ACTIVITY_RECOGNITION_REQUEST);
            } else {
                Log.d(TAG, "ACTIVITY_RECOGNITION permission already granted");
            }
        }
    }

    private void setupSensor() {
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);

        if (sensorManager != null) {
            // Try to get step counter sensor first (more accurate)
            stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);

            if (stepSensor != null) {
                isSensorPresent = true;
                isStepCounter = true;
                Log.d(TAG, "Step Counter Sensor available");
                Toast.makeText(this, "Using Step Counter Sensor", Toast.LENGTH_SHORT).show();
            } else {
                // Fallback to accelerometer
                stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
                if (stepSensor != null) {
                    isSensorPresent = true;
                    isStepCounter = false;
                    Log.d(TAG, "Using Accelerometer as fallback");
                    Toast.makeText(this, "Using Accelerometer", Toast.LENGTH_SHORT).show();
                } else {
                    isSensorPresent = false;
                    Log.e(TAG, "No sensor available!");
                    Toast.makeText(this, "No sensor available", Toast.LENGTH_LONG).show();
                }
            }
        }
    }

    private void loadStepData() {
        String today = getCurrentDate();
        String lastDate = sharedPreferences.getString(LAST_DATE_KEY, "");

        Log.d(TAG, "loadStepData: today=" + today + ", lastDate=" + lastDate);

        if (today.equals(lastDate)) {
            // Same day, load saved steps
            stepCount = sharedPreferences.getInt(STEP_COUNT_KEY, 0);
            Log.d(TAG, "Same day - loaded stepCount: " + stepCount);
        } else {
            // New day, reset steps but save to weekly
            int yesterdaySteps = sharedPreferences.getInt(STEP_COUNT_KEY, 0);
            int weeklySteps = sharedPreferences.getInt(WEEKLY_STEPS_KEY, 0);
            weeklySteps += yesterdaySteps;

            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putInt(WEEKLY_STEPS_KEY, weeklySteps);
            editor.putString(LAST_DATE_KEY, today);
            editor.putInt(STEP_COUNT_KEY, 0);
            editor.apply();

            stepCount = 0;
            initialStepCount = -1; // Reset initialization flag
            Log.d(TAG, "New day - reset stepCount, moved " + yesterdaySteps + " to weekly");
        }
    }

    private void saveStepData() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt(STEP_COUNT_KEY, stepCount);
        editor.putString(LAST_DATE_KEY, getCurrentDate());
        editor.apply();
    }

    private String getCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf.format(new Date());
    }

    private void updateUI() {
        // Update step count
        tvStepCount.setText(String.format(Locale.getDefault(), "%,d", stepCount));

        // Calculate and update distance (km)
        float distanceKm = (stepCount * strideLength) / 1000;
        tvDistance.setText(String.format(Locale.getDefault(), "%.2f km", distanceKm));

        // Calculate and update calories
        int calories = (int) (stepCount * 0.04); // Approximate: 0.04 cal per step
        tvCalories.setText(String.format(Locale.getDefault(), "%d kcal", calories));

        // Calculate and update active time
        long currentTime = System.currentTimeMillis();
        long elapsedTimeMs = currentTime - startTime;

        // Safety check
        if (elapsedTimeMs < 0 || elapsedTimeMs > 86400000) {
            startTime = currentTime;
            elapsedTimeMs = 0;
        }

        long elapsedTimeMinutes = elapsedTimeMs / 1000 / 60;

        if (elapsedTimeMinutes < 60) {
            tvActiveTime.setText(String.format(Locale.getDefault(), "%d min", elapsedTimeMinutes));
        } else {
            long hours = elapsedTimeMinutes / 60;
            long minutes = elapsedTimeMinutes % 60;
            tvActiveTime.setText(String.format(Locale.getDefault(), "%dh %dm", hours, minutes));
        }

        // Calculate CO2 saved
        int co2Saved = (int) (distanceKm * 140);
        tvCO2Saved.setText(String.format(Locale.getDefault(), "%d", co2Saved));

        // Update progress
        int progressPercent = (int) ((stepCount / (float) dailyGoal) * 100);
        progressPercent = Math.min(progressPercent, 100);
        tvProgressPercent.setText(String.format(Locale.getDefault(), "%d%% Daily Goal", progressPercent));
        tvProgressTarget.setText(String.format(Locale.getDefault(), "Target: %,d steps", dailyGoal));
        progressBar.setProgress(progressPercent);

        // Weekly progress
        int weeklySteps = sharedPreferences.getInt(WEEKLY_STEPS_KEY, 0) + stepCount;
        tvWeeklySteps.setText(String.format(Locale.getDefault(), "You have walked %,d steps this week. Keep it up!", weeklySteps));
    }

    private void resetStepCount() {
        stepCount = 0;
        startTime = System.currentTimeMillis();
        initialStepCount = -1; // Reset initialization
        saveStepData();
        updateUI();
        Toast.makeText(this, "Step counter reset", Toast.LENGTH_SHORT).show();
        Log.d(TAG, "Step counter reset");
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event == null) return;

        if (isStepCounter && event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {
            // Using hardware step counter
            int currentSensorValue = (int) event.values[0];

            // First time initialization
            if (initialStepCount == -1) {
                initialStepCount = currentSensorValue;
                lastSensorValue = currentSensorValue;
                Log.d(TAG, "Initialized step counter. Initial value: " + initialStepCount);
                Toast.makeText(this, "Step counter initialized", Toast.LENGTH_SHORT).show();
                return; // Don't update yet
            }

            // Calculate step increment
            int newSteps = currentSensorValue - lastSensorValue;

            // Only update if there's a positive increment
            if (newSteps > 0 && newSteps < 100) { // Sanity check: max 100 steps at once
                stepCount += newSteps;
                lastSensorValue = currentSensorValue;

                Log.d(TAG, "Steps detected! Total: " + stepCount + " (+" + newSteps + ")");

                saveStepData();
                updateUI();
            } else if (newSteps < 0) {
                // Sensor reset (device reboot) - reinitialize
                Log.d(TAG, "Sensor reset detected, reinitializing");
                initialStepCount = currentSensorValue;
                lastSensorValue = currentSensorValue;
            }

        } else if (!isStepCounter && event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            // Using accelerometer (fallback method)
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            // Calculate magnitude of acceleration
            float magnitude = (float) Math.sqrt(x * x + y * y + z * z);

            // Detect step: look for peaks
            long currentTime = System.currentTimeMillis();

            if (currentTime - lastStepTime > STEP_DELAY_MS) {
                // Detect rising edge threshold crossing
                if (magnitude > STEP_THRESHOLD && lastMagnitude <= STEP_THRESHOLD) {
                    stepCount++;
                    lastStepTime = currentTime;

                    Log.d(TAG, "Step detected (accelerometer). Total: " + stepCount);

                    // Update UI every 5 steps to reduce overhead
                    if (stepCount % 5 == 0) {
                        saveStepData();
                        updateUI();
                    }
                }
            }

            lastMagnitude = magnitude;
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        Log.d(TAG, "Sensor accuracy changed: " + accuracy);
        if (accuracy == SensorManager.SENSOR_STATUS_UNRELIABLE) {
            Toast.makeText(this, "Sensor accuracy is low", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume");

        if (isSensorPresent && stepSensor != null) {
            boolean registered = sensorManager.registerListener(this, stepSensor,
                    SensorManager.SENSOR_DELAY_NORMAL);
            Log.d(TAG, "Sensor listener registered: " + registered);

            if (!registered) {
                Toast.makeText(this, "Failed to register sensor listener", Toast.LENGTH_LONG).show();
            }
        } else {
            Log.e(TAG, "Cannot register sensor - sensor not available");
        }

        // Reset start time for active time tracking
        startTime = System.currentTimeMillis();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause");

        if (isSensorPresent && sensorManager != null) {
            sensorManager.unregisterListener(this);
            Log.d(TAG, "Sensor listener unregistered");
        }
        saveStepData();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == ACTIVITY_RECOGNITION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.d(TAG, "ACTIVITY_RECOGNITION permission granted");
                Toast.makeText(this, "Permission granted! Please restart the app.", Toast.LENGTH_LONG).show();

                // Reinitialize sensor
                setupSensor();
            } else {
                Log.d(TAG, "ACTIVITY_RECOGNITION permission denied");
                Toast.makeText(this, "Permission required for step counting", Toast.LENGTH_LONG).show();
            }
        }
    }
}