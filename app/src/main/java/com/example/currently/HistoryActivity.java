package com.example.currently;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    LinearLayout listBillsContainer;
    DatabaseHelper databaseHelper;
    ArrayList<Bill> billList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listBillsContainer = findViewById(R.id.listBillsContainer);

        databaseHelper = new DatabaseHelper(this);
        billList = new ArrayList<>();

        loadBills();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && listBillsContainer != null) {
            loadBills();
        }
    }

    // Load bills from SQLite database
    private void loadBills() {

        billList.clear();
        listBillsContainer.removeAllViews();

        Cursor cursor = databaseHelper.getAllBills();

        if (cursor != null) {

            while (cursor.moveToNext()) {

                Bill bill = new Bill();

                bill.id = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));

                bill.month = cursor.getString(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MONTH));

                bill.units = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_UNITS));

                bill.rebate = cursor.getInt(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_REBATE));

                bill.totalCharges = cursor.getDouble(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TOTAL_CHARGES));

                bill.finalCost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_FINAL_COST));

                billList.add(bill);
            }

            cursor.close();
        }

        // Display every bill card directly inside the layout
        for (Bill bill : billList) {
            addBillCard(bill);
        }
    }

    // Create and display an individual bill card
    private void addBillCard(Bill bill) {

        View cardView = LayoutInflater.from(this).inflate(
                R.layout.item_bill_history,
                listBillsContainer,
                false
        );

        TextView tvHistoryMonth = cardView.findViewById(R.id.tvHistoryMonth);
        TextView tvHistoryCost = cardView.findViewById(R.id.tvHistoryCost);

        tvHistoryMonth.setText(bill.month);

        tvHistoryCost.setText(
                String.format(Locale.getDefault(), "RM %.2f", bill.finalCost)
        );

        // Open bill details when the card is clicked
        cardView.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HistoryActivity.this,
                    BillDetailActivity.class
            );

            intent.putExtra("billId", bill.id);
            intent.putExtra("month", bill.month);
            intent.putExtra("units", bill.units);
            intent.putExtra("rebate", bill.rebate);
            intent.putExtra("totalCharges", bill.totalCharges);
            intent.putExtra("finalCost", bill.finalCost);

            startActivity(intent);
        });

        // Add spacing between bill cards
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );

        params.bottomMargin = dpToPx(12);

        listBillsContainer.addView(cardView, params);
    }

    // Convert dp to pixels
    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density + 0.5f);
    }

    // Bill data model
    class Bill {

        int id;
        String month;
        int units;
        int rebate;
        double totalCharges;
        double finalCost;
    }
}
