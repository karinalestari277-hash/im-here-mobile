package com.karinalestari.kehadiran;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log; // Import Log
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast; // Tetap digunakan untuk feedback user

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.textfield.TextInputEditText; // Import TextInputEditText
import com.karinalestari.kehadiran.api.ApiService;
import com.karinalestari.kehadiran.api.RetrofitClient;
import com.karinalestari.kehadiran.model.AbsenResponse;
import com.karinalestari.kehadiran.model.AttendanceRequest;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AbsenFragment extends Fragment {

    private static final String TAG = "AbsenFragment";

    private TextInputEditText etTanggal;
    private TextInputEditText etWaktu;
    private RadioGroup rgPilihan;
    private RadioButton rbIzin;
    private RadioButton rbSakit;
    private TextInputEditText etKeterangan;
    private Button btnSubmitAbsen;
    private ProgressBar submitProgressBar; // ProgressBar khusus untuk tombol submit

    private ApiService apiService;
    private String authToken;

    private Calendar calendar; // Untuk DatePicker dan TimePicker

    public AbsenFragment() {
        // Diperlukan konstruktor kosong
    }

    @SuppressLint("MissingInflatedId")
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_absen, container, false);

        // Inisialisasi UI dari XML baru
        etTanggal = view.findViewById(R.id.et_tanggal);
        etWaktu = view.findViewById(R.id.et_waktu);
        rgPilihan = view.findViewById(R.id.rg_pilihan);
        rbIzin = view.findViewById(R.id.rb_izin);
        rbSakit = view.findViewById(R.id.rb_sakit);
        etKeterangan = view.findViewById(R.id.et_keterangan);
        btnSubmitAbsen = view.findViewById(R.id.btn_submit_absen);
        submitProgressBar = view.findViewById(R.id.submit_progress_bar); // Inisialisasi ProgressBar

        calendar = Calendar.getInstance(); // Inisialisasi Calendar

        // Set tanggal dan waktu saat ini secara default
        updateDateInView();
        updateTimeInView();

//        // Listener untuk memilih tanggal
//        etTanggal.setOnClickListener(v -> showDatePickerDialog());
//
//        // Listener untuk memilih waktu
//        etWaktu.setOnClickListener(v -> showTimePickerDialog());

        // Ambil token dari SharedPreferences
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("user_session", Context.MODE_PRIVATE);
        authToken = sharedPreferences.getString("token", null);

        if (authToken == null) {
            // Mengganti Toast dengan Log untuk debugging internal, Toast tetap untuk user
            Log.e(TAG, "Token otorisasi tidak ditemukan. Pengguna perlu login kembali.");
            Toast.makeText(getContext(), "Token otorisasi tidak ditemukan. Silakan login kembali.", Toast.LENGTH_LONG).show();
            // Anda bisa menambahkan Intent untuk kembali ke LoginActivity di sini
            return view;
        }

        // Inisialisasi ApiService dengan token otorisasi
        apiService = RetrofitClient.getAuthInstance(authToken);

        // Set listener untuk tombol submit
        btnSubmitAbsen.setOnClickListener(v -> submitAttendance());

        return view;
    }

    private void showDatePickerDialog() {
        DatePickerDialog.OnDateSetListener dateSetListener = (view, year, monthOfYear, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, monthOfYear);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateDateInView();
        };

        new DatePickerDialog(requireContext(), dateSetListener,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void updateDateInView() {
        String myFormat = "dd/MM/yyyy"; // Format tanggal yang diinginkan
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        etTanggal.setText(sdf.format(calendar.getTime()));
    }

    private void showTimePickerDialog() {
        TimePickerDialog.OnTimeSetListener timeSetListener = (view, hourOfDay, minute) -> {
            calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
            calendar.set(Calendar.MINUTE, minute);
            updateTimeInView();
        };

        new TimePickerDialog(requireContext(), timeSetListener,
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true).show(); // True untuk format 24 jam
    }

    private void updateTimeInView() {
        String myFormat = "HH:mm"; // Format waktu yang diinginkan
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);
        etWaktu.setText(sdf.format(calendar.getTime()));
    }

    private void submitAttendance() {
        String status = "";
        int selectedRadioButtonId = rgPilihan.getCheckedRadioButtonId();
        if (selectedRadioButtonId == R.id.rb_izin) {
            status = "izin";
        } else if (selectedRadioButtonId == R.id.rb_sakit) {
            status = "sakit";
        }

        String notes = etKeterangan.getText().toString().trim();

        if (status.isEmpty()) {
            // Mengganti Toast dengan Log untuk debugging internal, Toast tetap untuk user
            Log.w(TAG, "Pilihan keterangan absensi kosong.");
            Toast.makeText(getContext(), "Pilih keterangan absensi (Izin/Sakit)!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Tampilkan loading
        showLoading(true);

        // Buat objek AttendanceRequest
        // Tanggal dan waktu dari etTanggal/etWaktu tidak dikirim ke API karena API store hanya menerima status dan notes.
        // Backend akan menggunakan tanggal dan waktu server saat ini.
        AttendanceRequest request = new AttendanceRequest(status, notes);

        // Panggil API storeAttendance
        Call<AbsenResponse> call = apiService.submitAbsenManual(request);
        call.enqueue(new Callback<AbsenResponse>() {
            @Override
            public void onResponse(@NonNull Call<AbsenResponse> call, @NonNull Response<AbsenResponse> response) {
                showLoading(false); // Sembunyikan loading

                Log.d(TAG, "HTTP Code: " + response.code());
                Log.d(TAG, "Response Successful: " + response.isSuccessful());

                if (response.isSuccessful() && response.body() != null) {
                    AbsenResponse absenResponse = response.body();
                    Toast.makeText(getContext(), absenResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    // Opsional: Reset form setelah berhasil submit
                    etKeterangan.setText("");
                    rgPilihan.clearCheck();
                } else {
                    String errorMessage = "Gagal mencatat absensi.";
                    try {
                        if (response.errorBody() != null) {
                            String errorBodyString = response.errorBody().string();
                            errorMessage += " Detail: " + errorBodyString;
                            Log.e(TAG, "Error Body: " + errorBodyString); // Menggunakan Log untuk detail error
                        }
                    } catch (IOException e) {
                        // Mengganti e.printStackTrace() dengan Log.e
                        Log.e(TAG, "Error reading error body: " + e.getMessage(), e);
                    }
                    Log.e(TAG, "onResponse ERROR: " + response.code() + ", " + errorMessage); // Menggunakan Log
                    Toast.makeText(getContext(), errorMessage, Toast.LENGTH_LONG).show(); // Toast untuk user
                }
            }

            @Override
            public void onFailure(@NonNull Call<AbsenResponse> call, @NonNull Throwable t) {
                showLoading(false); // Sembunyikan loading
                Log.e(TAG, "onFailure: " + t.getMessage(), t); // Menggunakan Log
                Toast.makeText(getContext(), "Terjadi kesalahan jaringan: " + t.getMessage(), Toast.LENGTH_LONG).show(); // Toast untuk user
            }
        });
    }

    private void showLoading(boolean isLoading) {
        // Memastikan submitProgressBar dan btnSubmitAbsen tidak null sebelum memanggil metodenya
        if (submitProgressBar != null && btnSubmitAbsen != null) {
            if (isLoading) {
                submitProgressBar.setVisibility(View.VISIBLE);
                btnSubmitAbsen.setEnabled(false);
                btnSubmitAbsen.setText(""); // Kosongkan teks tombol saat loading
            } else {
                submitProgressBar.setVisibility(View.GONE);
                btnSubmitAbsen.setEnabled(true);
                btnSubmitAbsen.setText("Kirim Absensi"); // Kembalikan teks tombol
            }
        } else {
            // Log ini akan sangat membantu jika ada masalah inisialisasi UI
            Log.e(TAG, "showLoading: submitProgressBar or btnSubmitAbsen is null. Check your XML layout and initialization.");
        }
    }
    //yappie
}
