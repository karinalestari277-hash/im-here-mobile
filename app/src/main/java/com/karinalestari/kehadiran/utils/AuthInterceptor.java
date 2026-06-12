// File: app/src/main/java/com/karinalestari/kehadiran/api/AuthInterceptor.java
package com.karinalestari.kehadiran.utils; // Perbaikan: Pastikan package ini benar

import android.util.Log;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Kelas ini berfungsi sebagai Interceptor untuk menambahkan header otorisasi ke setiap request.
 */
public class AuthInterceptor implements Interceptor {
    private String token;

    public AuthInterceptor(String token) {
        this.token = token;
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        // Dapatkan request asli
        Request originalRequest = chain.request();

        // Buat builder untuk memodifikasi request
        Request.Builder builder = originalRequest.newBuilder()
                .header("Authorization", "Bearer " + token);

        // Bangun request baru
        Request newRequest = builder.build();
        Log.d("AUTH_INTERCEPTOR", "Token digunakan: " + token);

        // Lanjutkan dengan request baru
        return chain.proceed(newRequest);
    }
}
