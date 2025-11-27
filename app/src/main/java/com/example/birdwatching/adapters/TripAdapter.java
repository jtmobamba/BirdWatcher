package com.example.birdwatching.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.birdwatching.R;
import com.example.birdwatching.models.Trip;

import java.util.List;

public class TripAdapter extends RecyclerView.Adapter<TripAdapter.VH> {

    public interface TripListener {
        void onEdit(Trip trip);
        void onDelete(Trip trip);
        void onOpenBirds(Trip trip);
    }

    List<Trip> list;
    TripListener listener;

    public TripAdapter(List<Trip> list, TripListener listener){
        this.list = list;
        this.listener = listener;
    }

    @Override
    public VH onCreateViewHolder(ViewGroup parent, int viewType){
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_trip, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(VH holder, int position){
        Trip t = list.get(position);
        holder.tvName.setText(t.name);
        holder.tvDetails.setText(t.location + " | " + t.date + " " + t.time + " | " + t.hours);
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(t));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(t));
        holder.btnOpenBirds.setOnClickListener(v -> listener.onOpenBirds(t));
    }

    @Override
    public int getItemCount(){ return list.size(); }

    static class VH extends RecyclerView.ViewHolder{
        TextView tvName, tvDetails;
        Button btnEdit, btnDelete, btnOpenBirds;
        public VH(View itemView){
            super(itemView);
            tvName = itemView.findViewById(R.id.tvTripName);
            tvDetails = itemView.findViewById(R.id.tvTripDetails);
            btnEdit = itemView.findViewById(R.id.btnEditTrip);
            btnDelete = itemView.findViewById(R.id.btnDeleteTrip);
            btnOpenBirds = itemView.findViewById(R.id.btnOpenBirds);
        }
    }
}