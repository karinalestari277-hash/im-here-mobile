package com.karinalestari.kehadiran;

import static com.karinalestari.kehadiran.model.HistoryAbsenResponse.*;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.karinalestari.kehadiran.adapter.HistoryAbsenAdapter;
import com.karinalestari.kehadiran.api.ApiService;
import com.karinalestari.kehadiran.api.RetrofitClient;
import com.karinalestari.kehadiran.model.DeleteResponse;
import com.karinalestari.kehadiran.model.HistoryAbsenResponse;

import com.karinalestari.kehadiran.api.RetrofitClient;
import com.karinalestari.kehadiran.model.HistoryAbsenResponse.HistoryItem;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DataKamuFragment extends Fragment {

    private RecyclerView recyclerView;

    private HistoryAbsenAdapter adapter;

    private List<HistoryItem> historyList = new ArrayList<>();

    private ApiService apiService;

    private Context context;
    public String token;


    public DataKamuFragment() {
// Required empty public constructor
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_data_kamu, container, false);
        context = view.getContext();
        recyclerView = view.findViewById(R.id.rv_data_kamu);
        recyclerView.setLayoutManager(new LinearLayoutManager(context));
        adapter = new HistoryAbsenAdapter(historyList, context);
        recyclerView.setAdapter(adapter);
        setUpItemTouchHelper();
// Ambil user_id dari SharedPreferences
        SharedPreferences sharedPreferences = context.getSharedPreferences("user_session", Context.MODE_PRIVATE);
        token = sharedPreferences.getString("token", null);
        if (token != null) {
            fetchHistory(token);
        } else {
            Toast.makeText(context, "Token tidak ditemukan", Toast.LENGTH_SHORT).show();
        }
        return view;
    }



    private void fetchHistory(String token) {
        apiService = RetrofitClient.getClient(context).create(ApiService.class);
        Call<HistoryAbsenResponse> call = apiService.getHistory("Bearer " + token);
        call.enqueue(new Callback<HistoryAbsenResponse>() {
            @Override
            public void onResponse(Call<HistoryAbsenResponse> call, Response<HistoryAbsenResponse> response) {
                Log.d("RESPONSE", response.toString());
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    historyList.clear();
                    historyList.addAll(response.body().getData());
                    adapter.notifyDataSetChanged();
                } else {
                    Log.d("RESPONSE", String.valueOf(response.body()));
                    Toast.makeText(context, "Gagal memuat data: " + response.message(), Toast.LENGTH_SHORT).show();
                }
            }



            @Override
            public void onFailure(Call<HistoryAbsenResponse> call, Throwable t) {
                Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void deleteHistory(int id, int pos) {
        apiService = RetrofitClient.getClient(context).create(ApiService.class);
        Call<DeleteResponse> call = apiService.deleteHistoryItem(id, "Bearer " + token);
        call.enqueue(new Callback<DeleteResponse>() {
            @Override
            public void onResponse(Call<DeleteResponse> call, Response<DeleteResponse> response) {
                Log.d("RESPONSE", response.toString());
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    historyList.remove(pos);
                    adapter.notifyItemRemoved(pos);
                    Toast.makeText(context, response.body().getMessage(), Toast.LENGTH_SHORT).show();

                } else {
                    Log.d("RESPONSE", String.valueOf(response.body()));
                    Toast.makeText(context, "Gagal memuat data: " + response.message(), Toast.LENGTH_SHORT).show();
                    adapter.notifyItemChanged(pos);
                }
            }



            @Override
            public void onFailure(Call<DeleteResponse> call, Throwable t) {
                Toast.makeText(context, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                adapter.notifyItemChanged(pos);

            }
        });
    }

    private void setUpItemTouchHelper() {
        ItemTouchHelper.SimpleCallback simpleCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }
            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                HistoryItem item = historyList.get(position);
                new AlertDialog.Builder(context)
                        .setTitle("Konfirmasi Hapus")
                        .setMessage("Yakin ingin menghapus item ini?")
                        .setPositiveButton("Ya", (dialog, which) -> {
                            // coba :> gagal memuat data oopsi sorry hahahahahahahahahahahha noooo
                            deleteHistory(item.getId(), position);
                        })
                        .setNegativeButton("Tidak", (dialog, which) -> adapter.notifyItemChanged(position))
                        .setOnCancelListener(dialog -> adapter.notifyItemChanged(position))
                        .show();
            }
        };
        new ItemTouchHelper(simpleCallback).attachToRecyclerView(recyclerView);
    }

}



