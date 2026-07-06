package com.example.calculatorjlj;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class Historiqueperso extends RecyclerView.Adapter<Historiqueperso.ViewHolder> {

    ArrayList<String> data;

    public Historiqueperso(ArrayList<String> data) {
        this.data = data;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String line = data.get(position);

        String[] parts = line.split("•");
        holder.txtCalc.setText(parts[0].trim());
        holder.txtDate.setText(parts[1].trim());
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtCalc, txtDate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtCalc = itemView.findViewById(R.id.txtCalc);
            txtDate = itemView.findViewById(R.id.txtDate);
        }
    }
}
