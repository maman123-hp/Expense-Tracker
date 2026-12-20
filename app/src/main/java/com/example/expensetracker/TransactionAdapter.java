package com.example.expensetracker;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    public interface OnItemLongClickListener {
        void onLongClick(Transaction transaction);
    }

    private final List<Transaction> transactions;
    private final OnItemLongClickListener listener;

    public TransactionAdapter(List<Transaction> transactions, OnItemLongClickListener listener) {
        this.transactions = transactions;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaction t = transactions.get(position);
        holder.tvTitle.setText(t.getTitle());
        holder.tvSubtitle.setText(t.getCategory() + " • " + t.getDate());

        if (t.getType().equals("Income")) {
            holder.tvAmount.setText(String.format("+Rs. %.0f", t.getAmount()));
            holder.tvAmount.setTextColor(Color.parseColor("#2E7D32"));
        } else {
            holder.tvAmount.setText(String.format("-Rs. %.0f", t.getAmount()));
            holder.tvAmount.setTextColor(Color.parseColor("#C62828"));
        }

        holder.itemView.setOnLongClickListener(v -> {
            listener.onLongClick(t);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return transactions.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSubtitle, tvAmount;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvSubtitle = itemView.findViewById(R.id.tvSubtitle);
            tvAmount = itemView.findViewById(R.id.tvAmount);
        }
    }
}