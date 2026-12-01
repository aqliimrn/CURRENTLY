package com.example.currently;

import android.os.Bundle;
import android.view.View;
import android.view.Gravity;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.PopupMenu;
import android.widget.Toast;
import android.content.res.ColorStateList;
import android.graphics.Color;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class BillDetailActivity extends AppCompatActivity {

    // Receipt components
    TextView tvDetailMonth;
    TextView tvDetailUnits;
    TextView tvDetailBeforeRebate;
    TextView tvDetailRebatePercent;
    TextView tvDetailRebateAmount;
    TextView tvDetailFinalCost;

    Button btnManageBill;

    DatabaseHelper databaseHelper;

    // Bill information
    int billId;
    String month;
    int units;
    int rebate;
    double totalCharges;
    double finalCost;

    // Theme colors
    int darkTeal = Color.rgb(23, 79, 74);
    int teal = Color.rgb(40, 124, 117);
    int softGreen = Color.rgb(168, 220, 197);

    String[] months = {
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_detail);

        // Connect receipt XML components
        tvDetailMonth = findViewById(R.id.tvDetailMonth);
        tvDetailUnits = findViewById(R.id.tvDetailUnits);
        tvDetailBeforeRebate = findViewById(R.id.tvDetailBeforeRebate);
        tvDetailRebatePercent = findViewById(R.id.tvDetailRebatePercent);
        tvDetailRebateAmount = findViewById(R.id.tvDetailRebateAmount);
        tvDetailFinalCost = findViewById(R.id.tvDetailFinalCost);
        btnManageBill = findViewById(R.id.btnManageBill);

        // Initialize database
        databaseHelper = new DatabaseHelper(this);

        // Receive bill information
        billId = getIntent().getIntExtra("billId", -1);
        month = getIntent().getStringExtra("month");
        units = getIntent().getIntExtra("units", 0);
        rebate = getIntent().getIntExtra("rebate", 0);
        totalCharges = getIntent().getDoubleExtra("totalCharges", 0);
        finalCost = getIntent().getDoubleExtra("finalCost", 0);

        // Display bill
        displayBill();

        // Manage Bill button
        btnManageBill.setOnClickListener(v -> showManageMenu(v));
    }

    // Display bill information
    private void displayBill() {

        tvDetailMonth.setText(month);
        tvDetailUnits.setText(units + " kWh");

        tvDetailBeforeRebate.setText(
                String.format("RM %.2f", totalCharges));

        tvDetailRebatePercent.setText(rebate + "%");

        double rebateAmount = totalCharges - finalCost;

        tvDetailRebateAmount.setText(
                String.format("- RM %.2f", rebateAmount));

        tvDetailFinalCost.setText(
                String.format("RM %.2f", finalCost));
    }

    // Manage Bill popup menu
    private void showManageMenu(View view) {

        PopupMenu popupMenu = new PopupMenu(this, view);

        popupMenu.getMenu().add("Edit Bill");
        popupMenu.getMenu().add("Delete Bill");

        popupMenu.setOnMenuItemClickListener(item -> {

            String selected = item.getTitle().toString();

            if (selected.equals("Edit Bill")) {
                showEditDialog();
                return true;
            }

            if (selected.equals("Delete Bill")) {
                confirmDeleteBill();
                return true;
            }

            return false;
        });

        popupMenu.show();
    }

    // Open custom Edit Bill popup
    private void showEditDialog() {

        // Load our custom XML layout
        View dialogView = getLayoutInflater().inflate(
                R.layout.dialog_edit_bill,
                null
        );

        // Connect popup components
        Spinner spinnerEditMonth =
                dialogView.findViewById(R.id.spinnerEditMonth);

        EditText etEditUnits =
                dialogView.findViewById(R.id.etEditUnits);

        TextView tvEditRebateValue =
                dialogView.findViewById(R.id.tvEditRebateValue);

        SeekBar seekEditRebate =
                dialogView.findViewById(R.id.seekEditRebate);

        Button btnCancelEdit =
                dialogView.findViewById(R.id.btnCancelEdit);

        Button btnSaveEdit =
                dialogView.findViewById(R.id.btnSaveEdit);

        // Setup month dropdown
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        monthAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerEditMonth.setAdapter(monthAdapter);

        // Select the current month
        for (int i = 0; i < months.length; i++) {
            if (months[i].equals(month)) {
                spinnerEditMonth.setSelection(i);
                break;
            }
        }

        // Show current units
        etEditUnits.setText(String.valueOf(units));

        // Setup rebate slider
        seekEditRebate.setMax(5);
        seekEditRebate.setProgress(rebate);

        // Set slider colors
        seekEditRebate.setProgressTintList(
                ColorStateList.valueOf(teal)
        );

        seekEditRebate.setThumbTintList(
                ColorStateList.valueOf(teal)
        );

        seekEditRebate.setProgressBackgroundTintList(
                ColorStateList.valueOf(softGreen)
        );

        // Show current rebate
        tvEditRebateValue.setText(rebate + "%");

        // Update rebate text when slider moves
        seekEditRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        tvEditRebateValue.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        // Create dialog
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        dialog.show();

        // Remove default padding and set dialog width
        if (dialog.getWindow() != null) {

            dialog.getWindow().setBackgroundDrawableResource(
                    android.R.color.transparent
            );

            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels
                            * 0.90),
                    android.view.WindowManager.LayoutParams.WRAP_CONTENT
            );
        }

        // Cancel button
        btnCancelEdit.setOnClickListener(v -> dialog.dismiss());

        // Save button
        btnSaveEdit.setOnClickListener(v -> saveEditedBill(
                dialog,
                spinnerEditMonth,
                etEditUnits,
                seekEditRebate
        ));
    }

    // Save edited bill
    private void saveEditedBill(
            AlertDialog dialog,
            Spinner spinnerEditMonth,
            EditText etEditUnits,
            SeekBar seekEditRebate) {

        String unitsInput = etEditUnits.getText().toString().trim();

        // Check empty input
        if (unitsInput.isEmpty()) {
            etEditUnits.setError("Please enter electricity usage");
            return;
        }

        int newUnits;

        try {
            newUnits = Integer.parseInt(unitsInput);
        } catch (NumberFormatException e) {
            etEditUnits.setError("Please enter a valid number");
            return;
        }

        // Validate usage
        if (newUnits < 1 || newUnits > 1000) {
            etEditUnits.setError("Units must be between 1 and 1000");
            return;
        }

        // Get new values
        String newMonth = spinnerEditMonth.getSelectedItem().toString();
        int newRebate = seekEditRebate.getProgress();

        // Calculate new charges
        double newTotalCharges = calculateCharges(newUnits);

        double newFinalCost = newTotalCharges
                - (newTotalCharges * newRebate / 100.0);

        // Update SQLite database
        int result = databaseHelper.updateBill(
                billId,
                newMonth,
                newUnits,
                newRebate,
                newTotalCharges,
                newFinalCost
        );

        if (result > 0) {

            // Update current bill variables
            month = newMonth;
            units = newUnits;
            rebate = newRebate;
            totalCharges = newTotalCharges;
            finalCost = newFinalCost;

            // Refresh receipt immediately
            displayBill();

            Toast.makeText(
                    this,
                    "Bill updated successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            dialog.dismiss();

        } else {

            Toast.makeText(
                    this,
                    "Failed to update bill.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Progressive electricity tariff calculation
    private double calculateCharges(int units) {

        double charges = 0;

        // First 200 kWh @ RM 0.218
        if (units > 0) {
            charges += Math.min(units, 200) * 0.218;
        }

        // Next 100 kWh @ RM 0.334
        if (units > 200) {
            charges += Math.min(units - 200, 100) * 0.334;
        }

        // Next 300 kWh @ RM 0.516
        if (units > 300) {
            charges += Math.min(units - 300, 300) * 0.516;
        }

        // Next 300 kWh @ RM 0.546
        if (units > 600) {
            charges += Math.min(units - 600, 300) * 0.546;
        }

        return charges;
    }

    // Delete confirmation popup
    private void confirmDeleteBill() {

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage("Are you sure you want to delete this bill?")
                .setPositiveButton("YES", (d, which) -> deleteBill())
                .setNegativeButton("CANCEL", null)
                .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(Color.RED);

        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                .setTextColor(teal);
    }

    // Delete bill from database
    private void deleteBill() {

        int result = databaseHelper.deleteBill(billId);

        if (result > 0) {

            Toast.makeText(
                    this,
                    "Bill deleted successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {

            Toast.makeText(
                    this,
                    "Failed to delete bill.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
