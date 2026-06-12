package com.karinalestari.kehadiran;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;
import com.karinalestari.kehadiran.api.ApiService;
import com.karinalestari.kehadiran.api.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {
    private static final String TAG = "MainActivity";
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;

    DrawerLayout drawerlayout;
    NavigationView navigationView;
    ActionBarDrawerToggle drawerToggle;
    FloatingActionButton fabScan;
    private SharedPreferences sharedPreferences;
    private ApiService apiService;

    private FusedLocationProviderClient fusedLocationClient;
    private TextView tvJarak;

    // Lokasi target (misalnya lokasi sekolah atau kantor)
    private static final double TARGET_LAT = -6.8731;
    private static final double TARGET_LNG = 107.5421;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        drawerlayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.sidenavprofile);
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        drawerToggle = new ActionBarDrawerToggle(this, drawerlayout, R.string.Open, R.string.Close);
        drawerlayout.addDrawerListener(drawerToggle);
        drawerToggle.syncState();
        navigationView.bringToFront();

        ImageView btnProfile = findViewById(R.id.btnProfile);
        btnProfile.setOnClickListener(v -> drawerlayout.openDrawer(GravityCompat.END));

        navigationView.setNavigationItemSelectedListener(this);

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            if (item.getItemId() == R.id.nav_data_kamu) {
                selectedFragment = new DataKamuFragment();
            } else if (item.getItemId() == R.id.nav_absen) {
                selectedFragment = new AbsenFragment();
            }
            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
            }
            return true;
        });

        View headerView = navigationView.getHeaderView(0);
        TextView tvNama = headerView.findViewById(R.id.name);
        TextView tvNisn = headerView.findViewById(R.id.nisn);
        TextView tvName_side = headerView.findViewById(R.id.name_side);
        TextView tvNisn_side = headerView.findViewById(R.id.nisn_side);
        TextView tvKelas_side = headerView.findViewById(R.id.kelas_side);
        TextView tvNoabsen_side = headerView.findViewById(R.id.noabsen_side);
        TextView tvEmail_side = headerView.findViewById(R.id.email_side);
        ImageView imgProfile = headerView.findViewById(R.id.profile);

        sharedPreferences = getSharedPreferences("user_session", MODE_PRIVATE);
        String token = sharedPreferences.getString("token", null);
        apiService = RetrofitClient.getAuthInstance(token);

        String nama = sharedPreferences.getString("name", "Nama User");
        String nisn = sharedPreferences.getString("nisn", "0000000000");
        String kelas = sharedPreferences.getString("kelas", "Tidak Ada Kelas");
        String noAbsen = sharedPreferences.getString("no_absen", "-");
        String email = sharedPreferences.getString("email", "email@example.com");
        String photoUrl = sharedPreferences.getString("photo", null);

        tvNama.setText(nama);
        tvNisn.setText(nisn);
        tvName_side.setText("Nama: " + nama);
        tvNisn_side.setText("NISN: " + nisn);
        tvKelas_side.setText("Kelas: " + kelas);
        tvNoabsen_side.setText("No. Absen: " + noAbsen);
        tvEmail_side.setText("Email: " + email);

        if (photoUrl != null && !photoUrl.isEmpty()) {
            Glide.with(this).load(photoUrl).into(imgProfile);
        } else {
            imgProfile.setImageResource(R.drawable.user_avatar);
        }

        fabScan = findViewById(R.id.fabScan);
        fabScan.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, KodeQr.class);
            startActivity(intent);
        });

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new DataKamuFragment())
                    .commit();
            bottomNav.setSelectedItemId(R.id.nav_data_kamu);
        }

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        tvJarak = findViewById(R.id.tvJarakLokasi);
        getDistanceFromTarget();
    }

    private void getDistanceFromTarget() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                double jarak = hitungJarak(location.getLatitude(), location.getLongitude());
                tvJarak.setText("Jarak Anda: " + Math.round(jarak) + " meter dari QR");
            } else {
                tvJarak.setText("Lokasi tidak ditemukan.");
            }
        });
    }

    public static double hitungJarak(double latPengguna, double lngPengguna) {
        final int R = 6371;

        double latDistance = Math.toRadians(TARGET_LAT - latPengguna);
        double lonDistance = Math.toRadians(TARGET_LNG - lngPengguna);

        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(latPengguna)) * Math.cos(Math.toRadians(TARGET_LAT))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return R * c * 1000; // Hasil dalam meter
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getDistanceFromTarget();
        } else {
            Toast.makeText(this, "Izin lokasi diperlukan untuk mengukur jarak.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.side_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        drawerlayout.closeDrawer(GravityCompat.END);
        if (item.getItemId() == R.id.logout_side) {
            showLogoutConfirmation();
            return true;
        }
        return false;
    }

    private void showLogoutConfirmation() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Yakin ingin keluar?")
                .setPositiveButton("Ya", (dialog, which) -> logoutUser())
                .setNegativeButton("Tidak", null)
                .show();
    }

    private void logoutUser() {
        Call<Void> call = apiService.logout();
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.clear();
                    editor.apply();
                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(MainActivity.this, "Gagal logout. Silakan coba lagi.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Koneksi gagal saat logout.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
