package com.karinalestari.kehadiran.api;


import com.karinalestari.kehadiran.model.AbsenResponse;
import com.karinalestari.kehadiran.model.AttendanceRequest;
import com.karinalestari.kehadiran.model.DeleteResponse;
import com.karinalestari.kehadiran.model.HistoryAbsenResponse;
import com.karinalestari.kehadiran.model.LoginResponse;
import com.karinalestari.kehadiran.model.User;

import retrofit2.Call;
import retrofit2.http.DELETE;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.Body;
import retrofit2.http.Path;


public interface ApiService {
    @FormUrlEncoded
    @POST("login")
    Call<LoginResponse> loginUser(
            @Field("nisn") String nisn,
            @Field("password") String password
    );

    // Endpoint untuk mendapatkan data user yang sudah terautentikasi.
    @GET("user")
    Call<User> getAuthenticatedUser();

    // BARU: Endpoint untuk mengirim data absensi manual (izin/sakit)
    @POST("absen") // Sesuaikan dengan route API Laravel kamu
    Call<AbsenResponse> submitAbsenManual(@Body AttendanceRequest request);

    @POST("logout")
    Call<Void> logout();


    @GET("attendance/today")
    Call<HistoryAbsenResponse> getHistory(@Header("Authorization") String token);

//great prisuut/
    @DELETE("delete/{id}") // Ganti dengan endpoint yang benar di Laravel, hadeehhhhhhhh ayoayoayoayoo bisa bisa bisa bsia bisa bisa bisa ymye m baddddd mb mb mb mb
    Call<DeleteResponse> deleteHistoryItem(@Path("id") int id, @Header("Authorization") String token);
}
