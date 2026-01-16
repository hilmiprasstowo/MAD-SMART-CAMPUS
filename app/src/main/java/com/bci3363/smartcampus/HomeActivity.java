package com.bci3363.smartcampus;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class HomeActivity extends AppCompatActivity {

    private TextView tvWelcome, tvUserInfo;
    private CardView cardJadualKelas, cardQRScanner, cardBerita,
            cardLostFound, cardStepCounter, cardEmergency, cardProfile;

    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "UserProfile";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        initViews();
        setUserInfo();
        setClickListeners();
    }

    private void initViews() {
        tvWelcome = findViewById(R.id.tvWelcome);
        tvUserInfo = findViewById(R.id.tvUserInfo);
        cardJadualKelas = findViewById(R.id.cardJadualKelas);
        cardQRScanner = findViewById(R.id.cardQRScanner);
        cardBerita = findViewById(R.id.cardBerita);
        cardLostFound = findViewById(R.id.cardLostFound);
        cardStepCounter = findViewById(R.id.cardStepCounter);
        cardEmergency = findViewById(R.id.cardEmergency);
        cardProfile = findViewById(R.id.cardProfile);
    }

    private void setUserInfo() {
        String name = sharedPreferences.getString("name", "Muhammad Ali bin Ahmad");
        String matricNo = sharedPreferences.getString("matricNo", "CD22001");
        String faculty = sharedPreferences.getString("faculty", "Faculty of Computer Science and Information Technology");

        tvWelcome.setText("Welcome!");
        tvUserInfo.setText(name + "\n" + matricNo + " - " + faculty);
    }

    private void setClickListeners() {
        cardProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, ProfileActivity.class);
                startActivity(intent);
            }
        });

        cardJadualKelas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, ClassScheduleActivity.class);
                startActivity(intent);
            }
        });

        cardStepCounter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, StepCounterActivity.class);
                startActivity(intent);
            }
        });

        cardEmergency.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, EmergencyActivity.class);
                startActivity(intent);
            }
        });

        cardQRScanner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, QrScannerActivity.class);
                startActivity(intent);
            }
        });

        cardLostFound.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HomeActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });

        View.OnClickListener dummyListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(HomeActivity.this, "Feature under development", Toast.LENGTH_SHORT).show();
            }
        };

        cardBerita.setOnClickListener(dummyListener);
    }

    @Override
    protected void onResume() {
        super.onResume();
        setUserInfo();
    }
}