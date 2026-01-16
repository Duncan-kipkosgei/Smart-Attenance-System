package com.example.smartattendance;

public class Attendance {
    private String studentId;
    private String unitCode;
    private String date;
    private String time;

    public Attendance() {
        // Default constructor required for calls to DataSnapshot.getValue(Attendance.class)
    }

    public Attendance(String studentId, String unitCode, String date, String time) {
        this.studentId = studentId;
        this.unitCode = unitCode;
        this.date = date;
        this.time = time;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getUnitCode() {
        return unitCode;
    }

    public void setUnitCode(String unitCode) {
        this.unitCode = unitCode;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }
}
