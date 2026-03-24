package com.example.sit708_2_1p;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

//import Spinner
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.view.View;
import android.widget.AdapterView;

//import Button/edit text/text view
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //connect Spinner
        Spinner categorySpinner = findViewById(R.id.categorySpinner);
        Spinner sourceSpinner = findViewById(R.id.sourceSpinner);
        Spinner destinationSpinner = findViewById(R.id.destinationSpinner);

        //add category spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.category_items,
                android.R.layout.simple_spinner_item
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(adapter);

        Button convertButton = findViewById(R.id.convertButton);
        EditText inputValue = findViewById(R.id.inputValue);
        TextView outputValue = findViewById(R.id.outputValue);

        //click button to convert
        convertButton.setOnClickListener(v -> {
            String category = categorySpinner.getSelectedItem().toString();
            String fromUnit = sourceSpinner.getSelectedItem().toString();
            String toUnit = destinationSpinner.getSelectedItem().toString();
            String inputText = inputValue.getText().toString().trim();

            //error handling
            if (inputText.isEmpty() || inputText.equals(".") || inputText.equals("-") || inputText.equals("-.") || inputText.equals("+")) {
                inputValue.setError("Please enter a valid number");
                return;
            }

            //Ensure user typed number in the text
            double value;
            try {
                value = Double.parseDouble(inputText);
            } catch (NumberFormatException e) {
                inputValue.setError("Please enter a valid number");
                return;
            }

            //check if user input negative value for currency/fuel
            if (isInvalidNegativeValue(category, value)) {
                inputValue.setError(category + "Value cannot be negative");
                return;
            }

            //notify when same conversion unit is selected
            if (fromUnit.equals(toUnit)) {
                outputValue.setText(String.valueOf(value));
                Toast.makeText(MainActivity.this, "No conversion needed. Same unit selected.", Toast.LENGTH_SHORT).show();
                return;
            }

            double result = convertValue(category, fromUnit, toUnit, value);

            if (result == -1) {
                outputValue.setText("");
                Toast.makeText(MainActivity.this, "These units cannot be converted directly.", Toast.LENGTH_SHORT).show();
                return;
            }

            outputValue.setText(String.valueOf(result));
        });

        //Updating source and destination unit after category selected
        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCategory = parent.getItemAtPosition(position).toString();

                int unitArrayId;

                if (selectedCategory.equals("Currency")) {
                    unitArrayId = R.array.currency_unit;
                } else if (selectedCategory.equals("Fuel")) {
                    unitArrayId = R.array.fuel_unit;
                } else {
                    unitArrayId = R.array.temperature_unit;
                }

                ArrayAdapter<CharSequence> unitAdapter = ArrayAdapter.createFromResource(
                        MainActivity.this,
                        unitArrayId,
                        android.R.layout.simple_spinner_item
                );
                unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

                sourceSpinner.setAdapter(unitAdapter);
                destinationSpinner.setAdapter(unitAdapter);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

    }



    //define currency formula
    private double convertCurrency(String fromUnit, String toUnit, double value) {
        double usdValue = value;

        // Convert from source unit to USD
        if (fromUnit.equals("AUD")) {
            usdValue = value / 1.55;
        } else if (fromUnit.equals("EUR")) {
            usdValue = value / 0.92;
        } else if (fromUnit.equals("JPY")) {
            usdValue = value / 148.50;
        } else if (fromUnit.equals("GBP")) {
            usdValue = value / 0.78;
        } else if (fromUnit.equals("USD")) {
            usdValue = value;
        }

        // Convert from USD to destination unit
        if (toUnit.equals("AUD")) {
            return usdValue * 1.55;
        } else if (toUnit.equals("EUR")) {
            return usdValue * 0.92;
        } else if (toUnit.equals("JPY")) {
            return usdValue * 148.50;
        } else if (toUnit.equals("GBP")) {
            return usdValue * 0.78;
        } else {
            return usdValue; // USD
        }
    }

    //define fuel formula
    private double convertFuel(String fromUnit, String toUnit, double value) {
        if (fromUnit.equals(toUnit)) {
            return value;
        }

        if (fromUnit.equals("mpg") && toUnit.equals("km/L")) {
            return value * 0.425;
        } else if (fromUnit.equals("km/L") && toUnit.equals("mpg")) {
            return value / 0.425;
        } else if (fromUnit.equals("gallon") && toUnit.equals("liter")) {
            return value * 3.785;
        } else if (fromUnit.equals("liter") && toUnit.equals("gallon")) {
            return value / 3.785;
        } else if (fromUnit.equals("nautical mile") && toUnit.equals("kilometer")) {
            return value * 1.852;
        } else if (fromUnit.equals("kilometer") && toUnit.equals("nautical mile")) {
            return value / 1.852;
        }

        return -1;
    }

    //define temperature formula
    private double convertTemperature(String fromUnit, String toUnit, double value) {
        if (fromUnit.equals(toUnit)) {
            return value;
        }

        // Convert source to Celsius first
        double celsiusValue;

        if (fromUnit.equals("°C")) {
            celsiusValue = value;
        } else if (fromUnit.equals("°F")) {
            celsiusValue = (value - 32) / 1.8;
        } else { // Kelvin
            celsiusValue = value - 273.15;
        }

        // Convert Celsius to target
        if (toUnit.equals("°C")) {
            return celsiusValue;
        } else if (toUnit.equals("°F")) {
            return (celsiusValue * 1.8) + 32;
        } else { // Kelvin
            return celsiusValue + 273.15;
        }
    }
    private double convertValue(String category, String fromUnit, String toUnit, double value) {
        if (category.equals("Currency")) {
            return convertCurrency(fromUnit, toUnit, value);
        } else if (category.equals("Fuel")) {
            return convertFuel(fromUnit, toUnit, value);
        } else if (category.equals("Temperature")) {
            return convertTemperature(fromUnit, toUnit, value);
        }
        return value;
    }

    //check if input for currency and fuel is negative
    private boolean isInvalidNegativeValue(String category, double value) {
        return (category.equals("Currency") || category.equals("Fuel")) && value < 0;
    }

}