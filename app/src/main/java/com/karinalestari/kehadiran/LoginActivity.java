package com.karinalestari.kehadiran;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.karinalestari.kehadiran.api.ApiService;
import com.karinalestari.kehadiran.api.RetrofitClient;
import com.karinalestari.kehadiran.model.LoginResponse;
import com.karinalestari.kehadiran.model.User;

import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {
    private TextInputLayout nisnLayout, passwordLayout;
    private TextInputEditText nisnEditText, passwordEditText;
    private Button loginButton;
    private ProgressBar loadingProgressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        nisnLayout = findViewById(R.id.txt_nisn_login);
        passwordLayout = findViewById(R.id.txt_password_login);
        nisnEditText = (TextInputEditText) nisnLayout.getEditText();
        passwordEditText = (TextInputEditText) passwordLayout.getEditText();
        loginButton = findViewById(R.id.btn_login);
        loadingProgressBar = findViewById(R.id.progress_bar);

        loginButton.setOnClickListener(v -> handleLogin());
    }

    private void handleLogin() {
        String nisn = Objects.requireNonNull(nisnEditText).getText().toString().trim();
        String password = Objects.requireNonNull(passwordEditText).getText().toString().trim();

        if (TextUtils.isEmpty(nisn) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "NISN dan Password harus diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);

        ApiService apiService = RetrofitClient.publicInstance;
        Call<LoginResponse> call = apiService.loginUser(nisn, password);

        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                showLoading(false);

                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse loginResponse = response.body();
                    String token = loginResponse.getToken();
                    Log.d("LOGIN", "Token diterima: " + token);

                    if (token == null || token.isEmpty()) {
                        Toast.makeText(LoginActivity.this, "Login gagal: token kosong", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    User user = loginResponse.getUser();
                    if (user != null && "student".equals(user.getRole())) {
                        SharedPreferences sharedPreferences = getSharedPreferences("user_session", MODE_PRIVATE);
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString("token", token);
                        editor.putString("name", user.getName());
                        editor.putString("nisn", user.getNisn());
                        editor.putString("email", user.getEmail());
                        editor.putString("no_absen", user.getNoAbsen());
                        editor.putString("photo", user.getPhoto());
                        editor.putInt("user_id", user.getId());
                        if (user.getKelas() != null) {
                            editor.putString("kelas", user.getKelas().getNama());
                        }
                        editor.apply();

                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, "Login gagal: Bukan siswa.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Log.d("RESPONSE", response.toString());
                    Log.d("RESPONSE", String.valueOf(response.errorBody()));

                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                showLoading(false);
                Toast.makeText(LoginActivity.this, "Gagal terhubung ke server: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLoading(boolean isLoading) {
        loadingProgressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        loginButton.setEnabled(!isLoading);
    }
}
