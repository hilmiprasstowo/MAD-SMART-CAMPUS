package com.bci3363.smartcampus;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Vibrator;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class EmergencyActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_REQUEST = 100;
    private static final int CALL_PERMISSION_REQUEST = 101;

    // UI Components
    private CardView cardEmergencyAlert;
    private Button btnEmergencyLocation;
    private CardView cardSecurityUMPSA;
    private CardView cardClinicUMPSA;
    private CardView cardBomba;
    private ImageView imgSecurityCall;
    private ImageView imgClinicCall;
    private ImageView imgBombaCall;
    private TextView tvSafetyTip;
    private FloatingActionButton fabPanicButton;

    // Emergency contacts
    private String securityNumber = "+60 9-424 6000";
    private String clinicNumber = "+60 9-424 6111";
    private String bombaNumber = "999";

    // Location
    private LocationManager locationManager;
    private double latitude = 0.0;
    private double longitude = 0.0;

    // Fallback location (UMPSA Pekan Campus)
    private static final double FALLBACK_LAT = 3.5502;
    private static final double FALLBACK_LNG = 103.4200;

    // SharedPreferences for emergency log
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "EmergencyPrefs";

    private boolean isEmergencyActive = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency);

        // Initialize views
        initializeViews();

        // Setup permissions
        checkPermissions();

        // Setup click listeners
        setupClickListeners();

        // Initialize location
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private void initializeViews() {
        cardEmergencyAlert = findViewById(R.id.cardEmergencyAlert);
        btnEmergencyLocation = findViewById(R.id.btnEmergencyLocation);
        cardSecurityUMPSA = findViewById(R.id.cardSecurityUMPSA);
        cardClinicUMPSA = findViewById(R.id.cardClinicUMPSA);
        cardBomba = findViewById(R.id.cardBomba);
        imgSecurityCall = findViewById(R.id.imgSecurityCall);
        imgClinicCall = findViewById(R.id.imgClinicCall);
        imgBombaCall = findViewById(R.id.imgBombaCall);
        tvSafetyTip = findViewById(R.id.tvSafetyTip);
        fabPanicButton = findViewById(R.id.fabPanicButton);
    }

    private void setupClickListeners() {
        // Emergency Location Button
        btnEmergencyLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendEmergencyLocation();
            }
        });

        // Security UMPSA Call
        imgSecurityCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                makePhoneCall(securityNumber);
            }
        });

        cardSecurityUMPSA.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                makePhoneCall(securityNumber);
            }
        });

        // Clinic UMPSA Call
        imgClinicCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                makePhoneCall(clinicNumber);
            }
        });

        cardClinicUMPSA.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                makePhoneCall(clinicNumber);
            }
        });

        // Bomba Call
        imgBombaCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                makePhoneCall(bombaNumber);
            }
        });

        cardBomba.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                makePhoneCall(bombaNumber);
            }
        });

        // Panic Button (Emergency Alert)
        fabPanicButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEmergencyConfirmation();
            }
        });

        // Long press for immediate emergency
        fabPanicButton.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                triggerEmergencyAlert();
                return true;
            }
        });
    }

    private void checkPermissions() {
        // Check location permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST);
        }

        // Check call permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CALL_PHONE},
                    CALL_PERMISSION_REQUEST);
        }
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            try {
                Location location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                if (location != null) {
                    latitude = location.getLatitude();
                    longitude = location.getLongitude();
                } else {
                    // Try network provider
                    location = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                    if (location != null) {
                        latitude = location.getLatitude();
                        longitude = location.getLongitude();
                    } else {
                        // Use fallback location (UMPSA Campus)
                        latitude = FALLBACK_LAT;
                        longitude = FALLBACK_LNG;
                        Toast.makeText(this, "Using UMPSA campus location (Demo Mode)",
                                Toast.LENGTH_SHORT).show();
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                // Use fallback location on error
                latitude = FALLBACK_LAT;
                longitude = FALLBACK_LNG;
                Toast.makeText(this, "GPS unavailable. Using UMPSA location.",
                        Toast.LENGTH_SHORT).show();
            }
        } else {
            // No permission, use fallback
            latitude = FALLBACK_LAT;
            longitude = FALLBACK_LNG;
        }
    }

    private void sendEmergencyLocation() {
        getCurrentLocation();

        // Always have a location (either real or fallback)
        String locationUrl = "https://maps.google.com/?q=" + latitude + "," + longitude;
        String locationName = (latitude == FALLBACK_LAT && longitude == FALLBACK_LNG)
                ? "UMPSA Pekan Campus" : "Current Location";

        String message = "EMERGENCY ALERT!\n\n" +
                "I need immediate assistance!\n" +
                "Location: " + locationName + "\n" +
                locationUrl + "\n\n" +
                "Sent from Smart Campus App";

        // Show options: Share via SMS, WhatsApp, or Copy
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Send Emergency Location");
        builder.setMessage("Location: " + locationName + "\n\nChoose how to send:");

        builder.setPositiveButton("WhatsApp", (dialog, which) -> {
            shareViaWhatsApp(message);
        });

        builder.setNegativeButton("SMS", (dialog, which) -> {
            shareViaSMS(message);
        });

        builder.setNeutralButton("Copy Link", (dialog, which) -> {
            copyToClipboard(locationUrl);
        });

        builder.show();

        // Vibrate
        vibratePhone();
    }

    private void shareViaWhatsApp(String message) {
        try {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.setPackage("com.whatsapp");
            intent.putExtra(Intent.EXTRA_TEXT, message);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "WhatsApp not available", Toast.LENGTH_SHORT).show();
        }
    }

    private void shareViaSMS(String message) {
        try {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("smsto:"));
            intent.putExtra("sms_body", message);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Cannot open SMS", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyToClipboard(String text) {
        android.content.ClipboardManager clipboard = (android.content.ClipboardManager)
                getSystemService(Context.CLIPBOARD_SERVICE);
        android.content.ClipData clip = android.content.ClipData.newPlainText("Emergency Location", text);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Location link copied!", Toast.LENGTH_SHORT).show();
    }

    private void makePhoneCall(String phoneNumber) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                == PackageManager.PERMISSION_GRANTED) {

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Emergency Call");
            builder.setMessage("Are you sure you want to call " + phoneNumber + "?");

            builder.setPositiveButton("Call", (dialog, which) -> {
                try {
                    Intent callIntent = new Intent(Intent.ACTION_CALL);
                    callIntent.setData(Uri.parse("tel:" + phoneNumber));
                    startActivity(callIntent);
                } catch (SecurityException e) {
                    // Fallback to dial
                    Intent dialIntent = new Intent(Intent.ACTION_DIAL);
                    dialIntent.setData(Uri.parse("tel:" + phoneNumber));
                    startActivity(dialIntent);
                }
            });

            builder.setNegativeButton("Cancel", null);
            builder.show();

        } else {
            // If no permission, use ACTION_DIAL (no permission needed)
            Intent dialIntent = new Intent(Intent.ACTION_DIAL);
            dialIntent.setData(Uri.parse("tel:" + phoneNumber));
            startActivity(dialIntent);
            Toast.makeText(this, "Opening dialer...", Toast.LENGTH_SHORT).show();
        }
    }

    private void showEmergencyConfirmation() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Emergency Alert");
        builder.setMessage("Are you in an emergency situation?\n\n" +
                "Press 'YES' to send alert to security.");

        builder.setPositiveButton("YES, Emergency!", (dialog, which) -> {
            triggerEmergencyAlert();
        });

        builder.setNegativeButton("No", null);

        AlertDialog dialog = builder.create();
        dialog.show();

        // Make buttons more prominent
        try {
            Button positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            positiveButton.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            positiveButton.setTextSize(18);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void triggerEmergencyAlert() {
        isEmergencyActive = true;

        // Vibrate strongly
        vibratePhone();

        // Get location
        getCurrentLocation();

        // Show alert dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("EMERGENCY ACTIVATED");
        builder.setCancelable(false);

        String alertMessage = "Emergency alert has been activated!\n\n" +
                "Choose action:\n" +
                "1. Call UMPSA Security\n" +
                "2. Send location to contacts\n" +
                "3. Call 999";

        builder.setMessage(alertMessage);

        builder.setPositiveButton("Call Security", (dialog, which) -> {
            makePhoneCall(securityNumber);
        });

        builder.setNegativeButton("Send Location", (dialog, which) -> {
            sendEmergencyLocation();
        });

        builder.setNeutralButton("Call 999", (dialog, which) -> {
            makePhoneCall(bombaNumber);
        });

        builder.show();

        // Log emergency activation
        logEmergency();

        Toast.makeText(this, "EMERGENCY MODE ACTIVE", Toast.LENGTH_LONG).show();
    }

    private void vibratePhone() {
        try {
            Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (vibrator != null && vibrator.hasVibrator()) {
                long[] pattern = {0, 200, 100, 200, 100, 200};
                vibrator.vibrate(pattern, -1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void logEmergency() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        long timestamp = System.currentTimeMillis();
        editor.putLong("last_emergency", timestamp);
        editor.putString("last_location", latitude + "," + longitude);
        editor.apply();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Location permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Using UMPSA location for demo",
                        Toast.LENGTH_SHORT).show();
            }
        }

        if (requestCode == CALL_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Call permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Will open dialer for calls",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }
}