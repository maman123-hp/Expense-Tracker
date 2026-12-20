package com.example.expensetracker;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextView tvBalance, tvIncome, tvExpense;
    private RecyclerView recyclerView;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        prefs = getSharedPreferences("settings", MODE_PRIVATE);
        boolean isDark = prefs.getBoolean("dark_mode", false);
        AppCompatDelegate.setDefaultNightMode(
                isDark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        tvBalance = findViewById(R.id.tvBalance);
        tvIncome = findViewById(R.id.tvIncome);
        tvExpense = findViewById(R.id.tvExpense);
        recyclerView = findViewById(R.id.recyclerView);
        ExtendedFloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        MaterialButton btnReports = findViewById(R.id.btnReports);
        MaterialButton btnDarkMode = findViewById(R.id.btnDarkMode);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AddTransactionActivity.class)));

        btnReports.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ReportsActivity.class)));

        btnDarkMode.setOnClickListener(v -> {
            boolean current = prefs.getBoolean("dark_mode", false);
            prefs.edit().putBoolean("dark_mode", !current).apply();
            AppCompatDelegate.setDefaultNightMode(
                    !current ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
            );
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        double income = dbHelper.getTotalByType("Income");
        double expense = dbHelper.getTotalByType("Expense");
        double balance = income - expense;

        tvBalance.setText(String.format("Rs. %.0f", balance));
        tvIncome.setText(String.format("Income: Rs. %.0f", income));
        tvExpense.setText(String.format("Expense: Rs. %.0f", expense));

        List<Transaction> list = dbHelper.getAllTransactions();
        TransactionAdapter adapter = new TransactionAdapter(list, transaction ->
                new AlertDialog.Builder(this)
                        .setTitle("Delete Transaction")
                        .setMessage("Delete \"" + transaction.getTitle() + "\"?")
                        .setPositiveButton("Delete", (d, w) -> {
                            dbHelper.deleteTransaction(transaction.getId());
                            loadData();
                        })
                        .setNegativeButton("Cancel", null)
                        .show()
        );
        recyclerView.setAdapter(adapter);
    }
}