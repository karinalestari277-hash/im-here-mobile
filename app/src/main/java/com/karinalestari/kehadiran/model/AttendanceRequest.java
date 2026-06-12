package com.karinalestari.kehadiran.model;

import com.google.gson.annotations.SerializedName;

public class AttendanceRequest {
    @SerializedName("status")
    private String status;
    @SerializedName("notes")
    private String notes;

    public AttendanceRequest(String status, String notes) {
        this.status = status;
        this.notes = notes; //aku pilih sakiy/ pilih sakit? humm
    }

    // Getters (opsional)
    public String getStatus() {
        return status;
    }

    public String getNotes() {
        return notes;
    }
}
