package com.bci3363.smartcampus;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements LostFoundAdapter.OnItemClickListener {

    private static final int ADD_ITEM_REQUEST = 1;
    private List<LostItem> lostItems;
    private LostFoundAdapter adapter;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = AppDatabase.getDatabase(this);

        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        lostItems = new ArrayList<>();
        adapter = new LostFoundAdapter(lostItems, this);
        recyclerView.setAdapter(adapter);

        loadItems();

        Button reportLostButton = findViewById(R.id.report_lost_button);
        Button iFoundButton = findViewById(R.id.i_found_button);

        View.OnClickListener addListener = v -> {
            Intent intent = new Intent(MainActivity.this, AddItemActivity.class);
            startActivityForResult(intent, ADD_ITEM_REQUEST);
        };

        reportLostButton.setOnClickListener(addListener);
        iFoundButton.setOnClickListener(addListener);

        TextInputEditText searchEditText = findViewById(R.id.search_edit_text);
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void loadItems() {
        new Thread(() -> {
            lostItems = db.lostItemDao().getAll();
            runOnUiThread(() -> adapter.filterList(lostItems));
        }).start();
    }

    private void filter(String text) {
        new Thread(() -> {
            List<LostItem> allItems = db.lostItemDao().getAll();
            List<LostItem> filteredList = new ArrayList<>();
            for (LostItem item : allItems) {
                if (item.getName().toLowerCase().contains(text.toLowerCase())) {
                    filteredList.add(item);
                }
            }
            runOnUiThread(() -> adapter.filterList(filteredList));
        }).start();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == ADD_ITEM_REQUEST && resultCode == RESULT_OK && data != null) {
            String name = data.getStringExtra("name");
            String location = data.getStringExtra("location");
            String date = data.getStringExtra("date");
            String imageUri = data.getStringExtra("imageUri");

            LostItem newItem = new LostItem(name, date, location, imageUri);
            new Thread(() -> {
                db.lostItemDao().insert(newItem);
                loadItems();
            }).start();
        }
    }

    @Override
    public void onItemClick(int position) {
        LostItem clickedItem = adapter.getItem(position);
        Toast.makeText(this, "Contacting the finder of " + clickedItem.getName(), Toast.LENGTH_SHORT).show();
    }
}