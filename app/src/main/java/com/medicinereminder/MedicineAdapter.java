package com.medicinereminder;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MedicineAdapter extends RecyclerView.Adapter<MedicineAdapter.MedicineViewHolder> {

    private final Context context;
    private final List<Medicine> medicineList;
    private final boolean isAdmin;

    public MedicineAdapter(Context context, List<Medicine> medicineList, boolean isAdmin) {
        this.context = context;
        this.medicineList = medicineList;
        this.isAdmin = isAdmin;
    }

    @NonNull
    @Override
    public MedicineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.medicine_card, parent, false);
        return new MedicineViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MedicineViewHolder holder, int position) {
        Medicine medicine = medicineList.get(position);
        if (medicine == null) return;

        holder.tvName.setText(medicine.getName());
        holder.tvTime.setText("Time: " + medicine.getTime());

        DatabaseHelper db = DatabaseHelper.getInstance(context);

        if (isAdmin) {
            holder.btnMarkTaken.setText("Delete");
            holder.btnMarkTaken.setBackgroundColor(Color.parseColor("#E53935"));
            holder.btnMarkTaken.setVisibility(View.VISIBLE);
            
            holder.btnMarkTaken.setOnClickListener(v -> {
                db.deleteMedicine(medicine.getId());
                // List will be refreshed via Firestore listener in Activity usually, 
                // but for manual list:
                medicineList.remove(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, medicineList.size());
            });

            holder.cardView.setOnClickListener(v -> {
                Intent intent = new Intent(context, AddMedicineActivity.class);
                intent.putExtra("isEdit", true);
                intent.putExtra("medId", medicine.getId());
                intent.putExtra("medName", medicine.getName());
                intent.putExtra("medTime", medicine.getTime());
                context.startActivity(intent);
            });
        } else {
            if (medicine.isTaken()) {
                holder.btnMarkTaken.setText("✓ Taken");
                holder.btnMarkTaken.setEnabled(false);
                holder.cardView.setAlpha(0.6f);
            } else {
                holder.btnMarkTaken.setText("Mark as Taken");
                holder.btnMarkTaken.setEnabled(true);
                holder.cardView.setAlpha(1.0f);
            }

            holder.btnMarkTaken.setOnClickListener(v -> {
                db.markAsTaken(medicine.getId(), true);
                medicine.setTaken(true);
                notifyItemChanged(position);
            });
        }
    }

    @Override
    public int getItemCount() {
        return medicineList.size();
    }

    static class MedicineViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvName, tvTime;
        Button btnMarkTaken;

        MedicineViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.cardView);
            tvName = itemView.findViewById(R.id.tvMedicineName);
            tvTime = itemView.findViewById(R.id.tvMedicineTime);
            btnMarkTaken = itemView.findViewById(R.id.btnMarkTaken);
        }
    }
}
