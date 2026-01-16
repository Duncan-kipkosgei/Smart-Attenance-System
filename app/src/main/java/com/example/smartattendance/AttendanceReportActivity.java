package com.example.smartattendance;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

public class AttendanceReportActivity extends AppCompatActivity {

    private RecyclerView attendanceRecyclerView;
    private AttendanceAdapter attendanceAdapter;
    private ArrayList<Attendance> attendanceList;
    private FirebaseFirestore db;

    private EditText unitCodeFilterEt, dateFilterEt;
    private Button filterBtn, clearFilterBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_report);

        unitCodeFilterEt = findViewById(R.id.unitCodeFilterEt);
        dateFilterEt = findViewById(R.id.dateFilterEt);
        filterBtn = findViewById(R.id.filterBtn);
        clearFilterBtn = findViewById(R.id.clearFilterBtn);

        attendanceRecyclerView = findViewById(R.id.attendanceRecyclerView);
        attendanceList = new ArrayList<>();
        attendanceAdapter = new AttendanceAdapter(attendanceList);
        attendanceRecyclerView.setAdapter(attendanceAdapter);

        db = FirebaseFirestore.getInstance();

        loadAttendanceData(null, null); // Load all data initially

        filterBtn.setOnClickListener(v -> {
            String unitCode = unitCodeFilterEt.getText().toString().trim();
            String date = dateFilterEt.getText().toString().trim();
            loadAttendanceData(unitCode, date);
        });

        clearFilterBtn.setOnClickListener(v -> {
            unitCodeFilterEt.setText("");
            dateFilterEt.setText("");
            loadAttendanceData(null, null);
        });
    }

    private void loadAttendanceData(String unitCode, String date) {
        Query query = db.collection("attendance");

        if (unitCode != null && !unitCode.isEmpty()) {
            query = query.whereEqualTo("unitCode", unitCode);
        }

        if (date != null && !date.isEmpty()) {
            query = query.whereEqualTo("date", date);
        }

        query.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                attendanceList.clear();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Attendance attendance = document.toObject(Attendance.class);
                    attendanceList.add(attendance);
                }
                attendanceAdapter.notifyDataSetChanged();

                if (attendanceList.isEmpty()) {
                    Toast.makeText(this, "No records found for the selected filters.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Error getting documents: " + task.getException(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
