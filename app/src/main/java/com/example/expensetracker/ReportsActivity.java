package com.example.expensetracker;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        TextView tvSummary = findViewById(R.id.tvSummary);
        MaterialButton btnBack = findViewById(R.id.btnBack);

        List<Transaction> list = dbHelper.getAllTransactions();
        Map<String, Double> categoryTotals = new HashMap<>();

        double totalIncome = dbHelper.getTotalByType("Income");
        double totalExpense = dbHelper.getTotalByType("Expense");

        for (Transaction t : list) {
            if (t.getType().equals("Expense")) {
                double current = categoryTotals.getOrDefault(t.getCategory(), 0.0);
                categoryTotals.put(t.getCategory(), current + t.getAmount());
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Total Transactions: ").append(list.size()).append("\n");
        sb.append("Total Income: Rs. ").append((int) totalIncome).append("\n");
        sb.append("Total Expense: Rs. ").append((int) totalExpense).append("\n");
        sb.append("Net Savings: Rs. ").append((int) (totalIncome - totalExpense)).append("\n\n");
        sb.append("--- Expense by Category ---\n");

        if (categoryTotals.isEmpty()) {
            sb.append("No expenses recorded yet.");
        } else {
            for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
                sb.append("• ").append(entry.getKey()).append(": Rs. ")
                        .append(entry.getValue().intValue()).append("\n");
            }
        }

        tvSummary.setText(sb.toString());
        btnBack.setOnClickListener(v -> finish());
    }
}