package com.karinalestari.kehadiran.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.karinalestari.kehadiran.R;
import com.karinalestari.kehadiran.model.HistoryAbsenResponse.HistoryItem;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistoryAbsenAdapter  extends RecyclerView.Adapter<HistoryAbsenAdapter.ViewHolder> {

    private List<HistoryItem> historyList;
    private Context context;

    public HistoryAbsenAdapter(List<HistoryItem> historyList, Context context) {
        this.historyList = historyList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_absen, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HistoryItem item = historyList.get(position);

        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("EEEE, d MMMM yyyy", new Locale("id", "ID"));

            Date date = inputFormat.parse(item.getDate());
            String formattedDate = outputFormat.format(date);

            holder.tvTanggal.setText(formattedDate);
        } catch (ParseException e) {
            e.printStackTrace();
            holder.tvTanggal.setText(item.getDate());
        }


        holder.tvKehadiran.setText(item.getStatus());
        holder.tvCatat.setText(item.getNotes());

        holder.itemView.setOnClickListener(null);
        holder.itemView.setOnLongClickListener(null);
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCatat, tvTanggal, tvKehadiran;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCatat = itemView.findViewById(R.id.tv_notes);
            tvTanggal = itemView.findViewById(R.id.tv_tanggal_absen);
            tvKehadiran = itemView.findViewById(R.id.tv_status_absen);
        }
    }
}
