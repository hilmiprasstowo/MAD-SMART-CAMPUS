package com.example.smartcampus;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ClassScheduleActivity extends AppCompatActivity implements DateAdapter.OnDateClickListener {

    private ImageView ivBack;
    private TextView tvStudentName, tvStudentInfo;
    private RecyclerView recyclerDates, recyclerClasses;
    private DateAdapter dateAdapter;
    private ClassScheduleAdapter classAdapter;
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "UserProfile";
    private String selectedDay = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_class_schedule);

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        initViews();
        setUserInfo();
        setupDateRecyclerView();
        setClickListeners();
    }

    private void initViews() {
        ivBack = findViewById(R.id.ivBack);
        tvStudentName = findViewById(R.id.tvStudentName);
        tvStudentInfo = findViewById(R.id.tvStudentInfo);
        recyclerDates = findViewById(R.id.recyclerDates);
        recyclerClasses = findViewById(R.id.recyclerClasses);
    }

    private void setUserInfo() {
        String name = sharedPreferences.getString("name", "Muhammad Ali bin Ahmad");
        String matricNo = sharedPreferences.getString("matricNo", "CD22001");
        String program = sharedPreferences.getString("program", "Bachelor of Computer Science");

        tvStudentName.setText(name);
        tvStudentInfo.setText(matricNo + " - " + program);
    }

    private void setupDateRecyclerView() {
        List<DateItem> dateList = generateDateList();
        dateAdapter = new DateAdapter(dateList, this);
        recyclerDates.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recyclerDates.setAdapter(dateAdapter);

        int todayPosition = findTodayPosition(dateList);
        if (todayPosition != -1) {
            recyclerDates.scrollToPosition(todayPosition);
            dateAdapter.setSelectedPosition(todayPosition);
            selectedDay = dateList.get(todayPosition).getDayName();
            setupClassRecyclerView(selectedDay);
        }
    }

    private List<DateItem> generateDateList() {
        List<DateItem> dateList = new ArrayList<>();
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_YEAR, -30);

        SimpleDateFormat dayFormat = new SimpleDateFormat("EEE", Locale.ENGLISH);
        SimpleDateFormat dateFormat = new SimpleDateFormat("d", Locale.ENGLISH);

        for (int i = 0; i < 60; i++) {
            String dayName = dayFormat.format(calendar.getTime()).toUpperCase();
            String date = dateFormat.format(calendar.getTime());
            boolean isToday = isToday(calendar);
            dateList.add(new DateItem(dayName, date, isToday));
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        return dateList;
    }

    private boolean isToday(Calendar calendar) {
        Calendar today = Calendar.getInstance();
        return calendar.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                calendar.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR);
    }

    private int findTodayPosition(List<DateItem> dateList) {
        for (int i = 0; i < dateList.size(); i++) {
            if (dateList.get(i).isToday()) {
                return i;
            }
        }
        return -1;
    }

    private void setupClassRecyclerView(String day) {
        List<ClassScheduleItem> classList = getClassesForDay(day);
        classAdapter = new ClassScheduleAdapter(classList);
        recyclerClasses.setLayoutManager(new LinearLayoutManager(this));
        recyclerClasses.setAdapter(classAdapter);
    }

    private List<ClassScheduleItem> getClassesForDay(String day) {
        List<ClassScheduleItem> classList = new ArrayList<>();

        switch (day) {
            case "MON":
                classList.add(new ClassScheduleItem("8:00 AM - 8:50 AM", "BCS383 - 01A - B", "BZ-01-107"));
                classList.add(new ClassScheduleItem("9:00 AM - 9:50 AM", "BCS383 - 01A - B", "BZ-01-107"));
                classList.add(new ClassScheduleItem("2:00 PM - 2:50 PM", "BCS323 - 01 - L", "BZ-01-124"));
                classList.add(new ClassScheduleItem("3:00 PM - 3:50 PM", "BCS323 - 01 - L", "BZ-01-124"));
                break;
            case "TUE":
                classList.add(new ClassScheduleItem("9:00 AM - 9:50 AM", "BCS383 - 01 - L", "BZ-02-104"));
                classList.add(new ClassScheduleItem("10:00 AM - 10:50 AM", "BCS383 - 01 - L", "BZ-02-104"));
                break;
            case "WED":
                classList.add(new ClassScheduleItem("8:00 AM - 8:50 AM", "BCS232 - 02 - B", "BZ-03-076"));
                classList.add(new ClassScheduleItem("9:00 AM - 9:50 AM", "BCS232 - 02 - B", "BZ-03-076"));
                classList.add(new ClassScheduleItem("10:00 AM - 10:50 AM", "BCY1023 - 01 - L", "BZ-01-124"));
                classList.add(new ClassScheduleItem("11:00 AM - 11:50 AM", "BCY1023 - 01 - L", "BZ-01-124"));
                classList.add(new ClassScheduleItem("2:00 PM - 2:50 PM", "BCI2313 - 03 - L", "BZ-03-063"));
                classList.add(new ClassScheduleItem("3:00 PM - 3:50 PM", "BCI2313 - 03 - L", "BZ-03-063"));
                classList.add(new ClassScheduleItem("4:00 PM - 4:50 PM", "BCI2313 - 03A - B", "BZ-03-083"));
                classList.add(new ClassScheduleItem("5:00 PM - 5:50 PM", "BCI2313 - 03A - B", "BZ-03-083"));
                break;
            case "THU":
                classList.add(new ClassScheduleItem("8:00 AM - 8:50 AM", "BCS232 - 01B - B", "BZ-03-093"));
                classList.add(new ClassScheduleItem("9:00 AM - 9:50 AM", "BCS232 - 01B - B", "BZ-03-093"));
                classList.add(new ClassScheduleItem("10:00 AM - 10:50 AM", "BCS232 - 01 - L", "BZ-01-127"));
                classList.add(new ClassScheduleItem("11:00 AM - 11:50 AM", "BCS232 - 01 - L", "BZ-01-127"));
                classList.add(new ClassScheduleItem("2:00 PM - 2:50 PM", "BCS3143 - 01 - L", "BZ-02-101"));
                classList.add(new ClassScheduleItem("3:00 PM - 3:50 PM", "BCS3143 - 01 - L", "BZ-02-101"));
                classList.add(new ClassScheduleItem("4:00 PM - 4:50 PM", "BCY1023 - 01A - B", "BZ-03-064"));
                classList.add(new ClassScheduleItem("5:00 PM - 5:50 PM", "BCY1023 - 01A - B", "BZ-03-064"));
                break;
            case "FRI":
                classList.add(new ClassScheduleItem("9:00 AM - 9:50 AM", "BCS3143 - 01A - B", "BZ-03-076"));
                classList.add(new ClassScheduleItem("10:00 AM - 10:50 AM", "BCS3143 - 01A - B", "BZ-03-076"));
                break;
        }

        return classList;
    }

    @Override
    public void onDateClick(int position, String dayName) {
        selectedDay = dayName;
        setupClassRecyclerView(dayName);
    }

    private void setClickListeners() {
        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}