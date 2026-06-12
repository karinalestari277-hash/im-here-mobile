package com.karinalestari.kehadiran.model;

import com.google.gson.annotations.SerializedName;

public class AbsenResponse {
    @SerializedName("status")
    private String status;
    @SerializedName("message") // Ini akan ada di respons store dan not_found
    private String message;
    @SerializedName("data") // Ini akan ada di respons success
    private Attendance attendanceData;

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public Attendance getAttendanceData() {
        return attendanceData;
    }

    // Setters (opsional, tergantung kebutuhan)
    public void setStatus(String status) { this.status = status; }
    public void setMessage(String message) { this.message = message; }
    public void setAttendanceData(Attendance attendanceData) { this.attendanceData = attendanceData; }
}
