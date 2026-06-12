// File: app/src/main/java/com/karinalestari/kehadiran/model/Kelas.java
package com.karinalestari.kehadiran.model;

import com.google.gson.annotations.SerializedName;

public class Kelas {
    @SerializedName("id")
    private int id;
    @SerializedName("nama_kelas") // Nama kolom di tabel 'classes'
    private String nama;

    public int getId() { return id; }
    public String getNama() { return nama; }

    public void setId(int id) { this.id = id; }
    public void setNama(String nama) { this.nama = nama; }
}