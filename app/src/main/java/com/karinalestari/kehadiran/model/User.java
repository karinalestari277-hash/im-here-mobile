package com.karinalestari.kehadiran.model;

import com.google.gson.annotations.SerializedName;
import com.karinalestari.kehadiran.api.RetrofitClient;

public class User {
    @SerializedName("name")
    private String name;
    @SerializedName("id")
    private String id; // Perhatikan: ini didefinisikan sebagai String
    @SerializedName("nisn")
    private String nisn;
    @SerializedName("no_absen")
    private String noAbsen; // Menggunakan camelCase untuk Java
    @SerializedName("kelas")
    private Kelas kelas;
    @SerializedName("photo")
    private String photo;
    @SerializedName("email") // Tambahkan ini jika belum ada
    private String email;
    @SerializedName("role") // PASTIKAN properti ini ada dan namanya "role"
    private String role;


    // --- Getters ---
    public String getName() {
        return name;
    }

    public String getPhoto() {
        return photo != null ? RetrofitClient.getImageUrl() + photo : "";
    }

    public int getId() {
        // PERHATIAN: Properti 'id' didefinisikan sebagai String, tetapi getter ini mengembalikan int.
        // Ini bisa menyebabkan ClassCastException atau NumberFormatException jika nilai 'id' tidak bisa diubah ke int.
        // Sebaiknya, pastikan tipe data 'id' di sini dan di API konsisten (misalnya, keduanya String atau keduanya int).
        // Jika dari API selalu berupa angka, Anda bisa mengonversinya:
        try {
            return Integer.parseInt(id);
        } catch (NumberFormatException e) {
            // Tangani kasus jika 'id' bukan angka, misalnya kembalikan nilai default atau log error
            e.printStackTrace();
            return -1; // Atau throw new RuntimeException("ID tidak valid");
        }
    }

    public String getNisn() {
        return nisn;
    }

    public String getNoAbsen() {
        return noAbsen;
    }

    public Kelas getKelas() {
        return kelas;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    // --- Setters ---
    public void setName(String name) {
        this.name = name;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public void setId(int id) {
        // PERHATIAN: Properti 'id' didefinisikan sebagai String, tetapi setter ini menerima int.
        // Ini akan mengonversi int menjadi String.
        this.id = String.valueOf(id);
    }

    public void setNisn(String nisn) {
        this.nisn = nisn;
    }

    public void setNoAbsen(String noAbsen) {
        this.noAbsen = noAbsen;
    }

    public void setKelas(Kelas kelas) {
        this.kelas = kelas;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
