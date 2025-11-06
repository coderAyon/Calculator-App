package com.example.calculator;

import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private TextView displayBox;
    private String currentNumber = "";
    private String operation = "";
    private double firstNumber = 0;
    private String currentDisplay = "";
    private boolean isNewNumber = true;
    private boolean hasHint = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_main);

        displayBox = findViewById(R.id.box);
        displayBox.setTextColor(getResources().getColor(android.R.color.black, getTheme()));
        updateDisplay();

        int[] numberIds = {R.id.bexp, R.id.btn0, R.id.btn2, R.id.btn3, R.id.btn4, R.id.btn5,
                R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9};

        for (int id : numberIds) {
            findViewById(id).setOnClickListener(this::onNumberClick);
        }

        // Operation buttons
        findViewById(R.id.btnAdd).setOnClickListener(v -> onOperationClick("+"));
        findViewById(R.id.btnSub).setOnClickListener(v -> onOperationClick("-"));
        findViewById(R.id.btnMul).setOnClickListener(v -> onOperationClick("×"));
        findViewById(R.id.btnDiv).setOnClickListener(v -> onOperationClick("÷"));

        // Other buttons
        findViewById(R.id.be).setOnClickListener(v -> onEqualsClick());
        findViewById(R.id.bc).setOnClickListener(v -> onDecimalClick());
        findViewById(R.id.backspaceButton).setOnClickListener(v -> onBackspaceClick());

        // Reset button
        findViewById(R.id.resetButton).setOnClickListener(v -> onClearClick());
    }

    private void onNumberClick(View v) {
        String digit = ((Button) v).getText().toString();

        if (isNewNumber) {
            currentNumber = digit;
            isNewNumber = false;
            hasHint = false;
        } else {
            currentNumber += digit;
        }

        // Update the display
        if (!operation.isEmpty()) {
            currentDisplay = formatNumberForDisplay(firstNumber) + operation + currentNumber;
        } else {
            currentDisplay = currentNumber;
        }
        updateDisplay();
    }

    private void onOperationClick(String op) {
        if (!isNewNumber) {
            calculate();
        }
        operation = op;
        firstNumber = Double.parseDouble(currentNumber);
        // Show the first number and operation without extra spaces
        currentDisplay = formatNumberForDisplay(firstNumber) + operation;
        isNewNumber = true;
        updateDisplay();
    }

    private void onEqualsClick() {
        if (operation.isEmpty()) return;
        // Show the full operation before calculating without extra spaces
        currentDisplay = formatNumberForDisplay(firstNumber) + operation + currentNumber + "=";
        updateDisplay();

        // Small delay to show the full operation before showing result
        displayBox.postDelayed(() -> {
            calculate();
            // Change text color to white when showing result
            displayBox.setTextColor(getResources().getColor(android.R.color.black, getTheme()));
            operation = "";
        }, 100);
    }

    private void onClearClick() {
        currentNumber = "";
        currentDisplay = "";
        firstNumber = 0;
        operation = "";
        isNewNumber = true;
        hasHint = true;
        // Reset text color to black when clearing
        displayBox.setTextColor(getResources().getColor(android.R.color.black, getTheme()));
        // Reset the text size by setting a large text size first
        displayBox.setTextSize(TypedValue.COMPLEX_UNIT_SP, 64);
        // Update display with the reset value
        updateDisplay();
    }
    
    private void onDecimalClick() {
        if (isNewNumber) {
            currentNumber = "0.";
            isNewNumber = false;
            hasHint = false;
        } else if (!currentNumber.contains(".")) {
            currentNumber += ".";
        }
        if (!operation.isEmpty()) {
            currentDisplay = formatNumberForDisplay(firstNumber) + operation + currentNumber;
        } else {
            currentDisplay = currentNumber;
        }
        updateDisplay();
    }

    private void onBackspaceClick() {
        if (currentNumber.length() > 0) {
            currentNumber = currentNumber.substring(0, currentNumber.length() - 1);
        }

        if (!operation.isEmpty()) {
            currentDisplay = formatNumberForDisplay(firstNumber) + operation + currentNumber;
        } else {
            currentDisplay = currentNumber;
        }

        updateDisplay();
    }

    private void calculate() {
        if (operation.isEmpty() || isNewNumber) return;

        double secondNumber = Double.parseDouble(currentNumber);
        double result = 0;

        switch (operation) {
            case "+":
                result = firstNumber + secondNumber;
                break;
            case "-":
                result = firstNumber - secondNumber;
                break;
            case "×":
                result = firstNumber * secondNumber;
                break;
            case "÷":
                if (secondNumber != 0) {
                    result = firstNumber / secondNumber;
                } else {
                    displayBox.setText(R.string.error);
                    return;
                }
                break;
        }

        currentNumber = formatNumber(result);
        firstNumber = result;
        isNewNumber = true;
        currentDisplay = currentNumber; // Only show the result, not the operation
        updateDisplay();
    }

    private String formatNumber(double number) {
        if (number == (long) number) {
            return String.format(Locale.US, "%d", (long) number);
        }
        return String.valueOf(number).replaceAll("0*$", "").replaceAll("\\.$", "");
    }

    private String formatNumberForDisplay(double number) {
        if (number == (long) number) {
            return String.format(Locale.US, "%d", (long) number);
        }
        return String.valueOf(number);
    }

    private void updateDisplay() {
        if (hasHint) {
            displayBox.setText("");
        } else {
            String displayText = currentDisplay.isEmpty() ? currentNumber : currentDisplay;
            displayBox.setText(displayText);
        }
        // Set text color to bright green for input
        displayBox.setTextColor(getResources().getColor(android.R.color.black, getTheme()));
    }
}
