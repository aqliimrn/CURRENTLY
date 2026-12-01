
package com.example.currently;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

public class EditBillActivity extends Activity {

    Spinner spinnerEditMonth;
    EditText etEditUnits;
    SeekBar seekBarEditRebate;
    TextView tvEditRebateValue;
    Button btnSaveChanges, btnCancelEdit;

    DatabaseHelper databaseHelper;

    int billId;

    String[] months = {
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_bill);

        spinnerEditMonth = findViewById(R.id.spinnerEditMonth);
        etEditUnits = findViewById(R.id.etEditUnits);
        seekBarEditRebate = findViewById(R.id.seekBarEditRebate);
        tvEditRebateValue = findViewById(R.id.tvEditRebateValue);
        btnSaveChanges = findViewById(R.id.btnSaveChanges);
        btnCancelEdit = findViewById(R.id.btnCancelEdit);

        databaseHelper = new DatabaseHelper(this);

        // Receive existing bill information
        billId = getIntent().getIntExtra("billId", -1);

        String savedMonth = getIntent().getStringExtra("month");
        int savedUnits = getIntent().getIntExtra("units", 0);
        int savedRebate = getIntent().getIntExtra("rebate", 0);

        // Set up Month Spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerEditMonth.setAdapter(adapter);

        // Select saved month
        for (int i = 0; i < months.length; i++) {
            if (months[i].equals(savedMonth)) {
                spinnerEditMonth.setSelection(i);
                break;
            }
        }

        // Display saved units
        etEditUnits.setText(String.valueOf(savedUnits));

        // Display saved rebate
        seekBarEditRebate.setProgress(savedRebate);
        tvEditRebateValue.setText(savedRebate + "%");

        // Update rebate text when slider changes
        seekBarEditRebate.setOnSeekBarChangeListener(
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

        // Save button
        btnSaveChanges.setOnClickListener(v -> saveChanges());

        // Cancel button
        btnCancelEdit.setOnClickListener(v -> finish());
    }

    private void saveChanges() {

        String unitsText = etEditUnits.getText().toString().trim();

        if (unitsText.isEmpty()) {
            etEditUnits.setError("Please enter electricity usage");
            etEditUnits.requestFocus();
            return;
        }

        int units = Integer.parseInt(unitsText);

        if (units < 1 || units > 1000) {
            etEditUnits.setError("Units must be between 1 and 1000 kWh");
            etEditUnits.requestFocus();
            return;
        }

        String month = spinnerEditMonth.getSelectedItem().toString();
        int rebate = seekBarEditRebate.getProgress();

        double charges = calculateCharges(units);
        double rebateAmount = charges * rebate / 100.0;
        double finalCost = charges - rebateAmount;

        int updated = databaseHelper.updateBill(
                billId,
                month,
                units,
                rebate,
                charges,
                finalCost
        );

        if (updated > 0) {

            Toast.makeText(
                    this,
                    "Bill updated successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            // Return to History after saving
            Intent intent = new Intent(this, HistoryActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();

        } else {

            Toast.makeText(
                    this,
                    "Failed to update bill",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private double calculateCharges(int units) {

        double charges;

        if (units <= 200) {
            charges = units * 0.218;

        } else if (units <= 300) {
            charges = (200 * 0.218)
                    + ((units - 200) * 0.334);

        } else if (units <= 600) {
            charges = (200 * 0.218)
                    + (100 * 0.334)
                    + ((units - 300) * 0.516);

        } else {
            charges = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((units - 600) * 0.546);
        }

        return charges;
    }
}
