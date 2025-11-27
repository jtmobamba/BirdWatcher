package com.example.birdwatching.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.birdwatching.R;
import com.example.birdwatching.models.Bird;

import java.util.List;

public class BirdAdapter extends RecyclerView.Adapter<BirdAdapter.VH> {

    public interface BirdListener {
        void onEdit(Bird bird);
        void onDelete(Bird bird);
    }

    List<Bird> list;
    BirdListener listener;

    public BirdAdapter(List<Bird> list, BirdListener listener){
        this.list = list;
        this.listener = listener;
    }

    @Override
    public VH onCreateViewHolder(ViewGroup parent, int viewType){
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_bird, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(VH holder, int position){
        Bird b = list.get(position);
        holder.tvSpecies.setText(b.species);
        holder.tvDetails.setText("Loc: " + b.location + " | Qty: " + b.quantity + " | Behav: " + b.behaviour);
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(b));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(b));
        if (b.image != null){
            holder.iv.setImageBitmap(b.image);
        } else {
            holder.iv.setImageResource(android.R.drawable.ic_menu_report_image);
        }
    }

    @Override
    public int getItemCount(){ return list.size(); }

    static class VH extends RecyclerView.ViewHolder{
        TextView tvSpecies, tvDetails;
        Button btnEdit, btnDelete;
        ImageView iv;
        public VH(View itemView){
            super(itemView);
            tvSpecies = itemView.findViewById(R.id.tvBirdSpecies);
            tvDetails = itemView.findViewById(R.id.tvBirdDetails);
            btnEdit = itemView.findViewById(R.id.btnEditBird);
            btnDelete = itemView.findViewById(R.id.btnDeleteBird);
            iv = itemView.findViewById(R.id.ivBird);
        }
    }
}