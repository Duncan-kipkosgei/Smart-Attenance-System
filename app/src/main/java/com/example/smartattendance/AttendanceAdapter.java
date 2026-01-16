package com.example.smartattendance;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.AttendanceViewHolder> {

    private ArrayList<Attendance> attendanceList;

    public AttendanceAdapter(ArrayList<Attendance> attendanceList) {
        this.attendanceList = attendanceList;
    }

    @NonNull
    @Override
    public AttendanceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.attendance_item, parent, false);
        return new AttendanceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AttendanceViewHolder holder, int position) {
        Attendance attendance = attendanceList.get(position);
        holder.studentIdTv.setText("Student ID: " + attendance.getStudentId());
        holder.unitCodeTv.setText("Unit Code: " + attendance.getUnitCode());
        holder.dateTv.setText("Date: " + attendance.getDate());
        holder.timeTv.setText("Time: " + attendance.getTime());
    }

    @Override
    public int getItemCount() {
        return attendanceList.size();
    }

    public static class AttendanceViewHolder extends RecyclerView.ViewHolder {
        TextView studentIdTv, unitCodeTv, dateTv, timeTv;

        public AttendanceViewHolder(@NonNull View itemView) {
            super(itemView);
            studentIdTv = itemView.findViewById(R.id.studentIdTv);
            unitCodeTv = itemView.findViewById(R.id.unitCodeTv);
            dateTv = itemView.findViewById(R.id.dateTv);
            timeTv = itemView.findViewById(R.id.timeTv);
        }
    }
}
