package com.example.smartcampus;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private ImageView ivProfilePic, ivBack, ivEditPhoto;
    private EditText etName, etMatricNo, etEmail, etPhone;
    private Spinner spinnerFaculty, spinnerProgram;
    private Button btnSave;

    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "UserProfile";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        initViews();
        setupSpinners();
        loadUserData();
        setClickListeners();
    }

    private void initViews() {
        ivProfilePic = findViewById(R.id.ivProfilePic);
        ivBack = findViewById(R.id.ivBack);
        ivEditPhoto = findViewById(R.id.ivEditPhoto);
        etName = findViewById(R.id.etName);
        etMatricNo = findViewById(R.id.etMatricNo);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        spinnerFaculty = findViewById(R.id.spinnerFaculty);
        spinnerProgram = findViewById(R.id.spinnerProgram);
        btnSave = findViewById(R.id.btnSave);
    }

    private void setupSpinners() {
        String[] faculties = {
                "Faculty of Computer Science and Information Technology",
                "Faculty of Electrical Engineering",
                "Faculty of Civil Engineering",
                "Faculty of Mechanical Engineering",
                "Faculty of Applied Sciences"
        };
        ArrayAdapter<String> facultyAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, faculties
        );
        facultyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFaculty.setAdapter(facultyAdapter);

        String[] programs = {
                "Bachelor of Computer Science",
                "Bachelor of Information Technology",
                "Bachelor of Software Engineering",
                "Bachelor of Data Science",
                "Bachelor of Cyber Security"
        };
        ArrayAdapter<String> programAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, programs
        );
        programAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerProgram.setAdapter(programAdapter);
    }

    private void loadUserData() {
        String name = sharedPreferences.getString("name", "Muhammad Ali bin Ahmad");
        String matricNo = sharedPreferences.getString("matricNo", "CD22001");
        String email = sharedPreferences.getString("email", "ali@graduate.umpsa.edu.my");
        String phone = sharedPreferences.getString("phone", "+60 12-345 6789");
        String faculty = sharedPreferences.getString("faculty", "Faculty of Computer Science and Information Technology");
        String program = sharedPreferences.getString("program", "Bachelor of Computer Science");

        etName.setText(name);
        etMatricNo.setText(matricNo);
        etEmail.setText(email);
        etPhone.setText(phone);

        setSpinnerSelection(spinnerFaculty, faculty);
        setSpinnerSelection(spinnerProgram, program);
    }

    private void setSpinnerSelection(Spinner spinner, String value) {
        ArrayAdapter adapter = (ArrayAdapter) spinner.getAdapter();
        for (int i = 0; i < adapter.getCount(); i++) {
            if (adapter.getItem(i).toString().equals(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private void setClickListeners() {
        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        ivEditPhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(ProfileActivity.this,
                        "Photo upload feature is under development", Toast.LENGTH_SHORT).show();
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveProfileData();
            }
        });
    }

    private void saveProfileData() {
        String name = etName.getText().toString().trim();
        String matricNo = etMatricNo.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String faculty = spinnerFaculty.getSelectedItem().toString();
        String program = spinnerProgram.getSelectedItem().toString();

        if (name.isEmpty() || matricNo.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString("name", name);
        editor.putString("matricNo", matricNo);
        editor.putString("email", email);
        editor.putString("phone", phone);
        editor.putString("faculty", faculty);
        editor.putString("program", program);
        editor.apply();

        Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
        finish();
    }
}