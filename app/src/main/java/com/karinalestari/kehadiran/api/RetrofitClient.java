// File: app/src/main/java/com/karinalestari/kehadiran/api/RetrofitClient.java
package com.karinalestari.kehadiran.api;

import android.content.Context;

import com.karinalestari.kehadiran.utils.AuthInterceptor; // Perbaikan: Impor AuthInterceptor di package yang benar

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Kelas ini menyediakan instance Retrofit untuk koneksi API.
 * Ada dua instance: satu untuk publik (tanpa otorisasi) dan satu untuk terotentikasi.
 */
public class RetrofitClient {
    // Base URL untuk API
    public static final String BASE_URL = "https://2382ff7bb738.ngrok-free.app";  //ini harus diubah setiap ngrok mati

    private static final String IMAGE_BASE_URL = BASE_URL + "/storage/";
    private static final String API_BASE_URL = BASE_URL + "/api/";

    // Instance Retrofit untuk endpoint tanpa otorisasi (misal: login, register)
    public static ApiService publicInstance;
    private static Retrofit retrofit;

    static {
        // Inisialisasi instance publik saat kelas dimuat
        publicInstance = new Retrofit.Builder()
                .baseUrl(API_BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService.class);
    }

    public static Retrofit getClient(Context context) {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(API_BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    /**
     * Mengembalikan instance ApiService yang menggunakan token otorisasi.
     * @param token Token otorisasi dari pengguna.
     * @return Instance ApiService dengan otorisasi.
     */
    public static ApiService getAuthInstance(String token) {
        // Buat OkHttpClient dengan interceptor otorisasi
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .addInterceptor(new AuthInterceptor(token))
                .build();

        // Buat dan kembalikan instance Retrofit dengan client yang sudah dimodifikasi
        return new Retrofit.Builder()
                .baseUrl(API_BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .client(okHttpClient) // Menggunakan client dengan interceptor
                .build()
                .create(ApiService.class);
    }

    public static String getImageUrl() { return IMAGE_BASE_URL; }


}
