package com.example.currently;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText etUnits;
    SeekBar seekBarRebate;
    TextView tvRebateValue;
    TextView tvTotalCharges;
    TextView tvFinalCost;
    Button btnCalculate;
    Button btnHistory;

    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Connect components
        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebateValue = findViewById(R.id.tvRebateValue);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnHistory = findViewById(R.id.btnHistory);

        // Initialize database
        databaseHelper = new DatabaseHelper(this);

        // Month list
        String[] months = {
                "January", "February", "March", "April",
                "May", "June", "July", "August",
                "September", "October", "November", "December"
        };

        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        monthAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(monthAdapter);

        // Rebate slider
        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress, boolean fromUser) {
                        tvRebateValue.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        // Calculate button
        btnCalculate.setOnClickListener(v -> calculateBill());

        // History button
        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });
    }

    private void calculateBill() {

        // Get usage input
        String unitsText = etUnits.getText().toString().trim();

        if (unitsText.isEmpty()) {
            etUnits.setError("Please enter your electricity usage");
            etUnits.requestFocus();
            return;
        }

        int units;

        try {
            units = Integer.parseInt(unitsText);
        } catch (NumberFormatException e) {
            etUnits.setError("Please enter a valid number");
            etUnits.requestFocus();
            return;
        }

        // Validate usage
        if (units < 1 || units > 1000) {
            etUnits.setError("Usage must be between 1 and 1000 kWh");
            etUnits.requestFocus();
            return;
        }

        // Calculate charges
        double charges = 0;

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

        // Get month and rebate
        String month = spinnerMonth.getSelectedItem().toString();
        int rebate = seekBarRebate.getProgress();

        // Calculate final cost
        double finalCost = charges - (charges * rebate / 100.0);

        // Display results
        tvTotalCharges.setText(String.format("RM %.2f", charges));
        tvFinalCost.setText(String.format("RM %.2f", finalCost));

        // Save bill
        long result = databaseHelper.insertBill(
                month, units, rebate, charges, finalCost
        );

        if (result != -1) {
            Toast.makeText(
                    this,
                    "Bill calculated and saved successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            etUnits.setError(null);
        } else {
            Toast.makeText(
                    this,
                    "Calculation completed but failed to save.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
