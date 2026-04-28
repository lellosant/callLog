package com.lellosant.registrochiamate;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CODE = 100;

    private RecyclerView recyclerView;
    private CallListAdapter adapter;
    private DatabaseHelper dbHelper;
    private List<CallRecord> callList;
    private List<CallRecord> fullCallList;
    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        etSearch = findViewById(R.id.etSearch);
        callList = new ArrayList<>();
        fullCallList = new ArrayList<>();
        adapter = new CallListAdapter(callList);
        recyclerView.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterList(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        dbHelper = new DatabaseHelper(this);

        checkPermissionsAndInit();
    }

    private void checkPermissionsAndInit() {
        String[] permissions = {
                Manifest.permission.READ_CALL_LOG,
                Manifest.permission.READ_CONTACTS,
                Manifest.permission.READ_PHONE_STATE
        };

        boolean allPermissionsGranted = true;
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                allPermissionsGranted = false;
                break;
            }
        }

        if (allPermissionsGranted) {
            initApp();
        } else {
            ActivityCompat.requestPermissions(this, permissions, PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }

            if (allGranted) {
                initApp();
            } else {
                Toast.makeText(this, "Permessi necessari per l'app", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void initApp() {
        // Schedule background job for future changes
        BootReceiver.scheduleJob(this);

        // Sync immediately on UI thread (or preferrably background thread)
        new Thread(() -> {
            DatabaseHelper.syncCallLogs(MainActivity.this);
            loadCallsFromDatabase();
        }).start();
    }

    private void loadCallsFromDatabase() {
        fullCallList = dbHelper.getAllCalls();
        runOnUiThread(() -> {
            filterList(etSearch.getText().toString());
        });
    }

    private void filterList(String query) {
        if (query == null || query.trim().isEmpty()) {
            adapter.updateData(fullCallList);
            return;
        }

        String lowerCaseQuery = query.toLowerCase().trim();
        List<CallRecord> filteredList = new ArrayList<>();
        
        for (CallRecord record : fullCallList) {
            String name = record.getName() != null ? record.getName().toLowerCase() : "";
            String number = record.getNumber() != null ? record.getNumber().toLowerCase() : "";
            
            if (name.contains(lowerCaseQuery) || number.contains(lowerCaseQuery)) {
                filteredList.add(record);
            }
        }
        
        adapter.updateData(filteredList);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CALL_LOG) == PackageManager.PERMISSION_GRANTED) {
            // Also sync and reload when coming back to the app
            new Thread(() -> {
                DatabaseHelper.syncCallLogs(MainActivity.this);
                loadCallsFromDatabase();
            }).start();
        }
    }
}