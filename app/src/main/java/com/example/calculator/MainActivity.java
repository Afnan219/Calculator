package com.example.calculator;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private TextView txtDisplay;
    private double operand = 0.0;
    private String pendingOperator = "";
    private boolean userIsInMiddleOfTyping = false;
    private boolean dotUsedInCurrentNumber = false;
    private final DecimalFormat decimalFormat = new DecimalFormat("##########.##########");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtDisplay = findViewById(R.id.txtDisplay);

        // number and dot buttons
        int[] numberButtons = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9, R.id.btnDot
        };
        for (int id : numberButtons) {
            findViewById(id).setOnClickListener(this);
        }

        // operator and function buttons
        int[] opButtons = {
                R.id.btnAdd, R.id.btnSubtract, R.id.btnMultiply, R.id.btnDivide,
                R.id.btnEquals, R.id.btnClear, R.id.btnBack, R.id.btnSign, R.id.btnSqrt
        };
        for (int id : opButtons) {
            findViewById(id).setOnClickListener(this);
        }

        resetAll();
    }

    private void resetAll() {
        operand = 0.0;
        pendingOperator = "";
        userIsInMiddleOfTyping = false;
        dotUsedInCurrentNumber = false;
        txtDisplay.setText("0");
    }

    private double getDisplayValue() {
        String s = txtDisplay.getText().toString();
        if (s.equals("Error") || s.isEmpty()) return 0.0;
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    @SuppressLint("SetTextI18n")
    private void setDisplayValue(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            txtDisplay.setText("Error");
            resetAll();
            return;
        }
        String s = decimalFormat.format(value);
        txtDisplay.setText(s);
        userIsInMiddleOfTyping = false;
        dotUsedInCurrentNumber = s.contains(".");
    }

    @SuppressLint("SetTextI18n")
    private void performPendingOperation(double secondOperand) {
        switch (pendingOperator) {
            case "+":
                operand += secondOperand;
                break;
            case "-":
                operand -= secondOperand;
                break;
            case "*":
                operand *= secondOperand;
                break;
            case "/":
                if (secondOperand == 0.0) {
                    txtDisplay.setText("Error");
                    resetAll();
                    return;
                } else {
                    operand /= secondOperand;
                }
                break;
            default:
                operand = secondOperand;
                break;
        }
        setDisplayValue(operand);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.btn0 || id == R.id.btn1 || id == R.id.btn2 ||
                id == R.id.btn3 || id == R.id.btn4 || id == R.id.btn5 ||
                id == R.id.btn6 || id == R.id.btn7 || id == R.id.btn8 ||
                id == R.id.btn9) {
            Button b = (Button) v;
            appendDigit(b.getText().toString());
            return;
        }

        if (id == R.id.btnDot) {
            appendDot();
            return;
        }

        if (id == R.id.btnAdd) {
            processOperator("+");
            return;
        }

        if (id == R.id.btnSubtract) {
            processOperator("-");
            return;
        }

        if (id == R.id.btnMultiply) {
            processOperator("*");
            return;
        }

        if (id == R.id.btnDivide) {
            processOperator("/");
            return;
        }

        if (id == R.id.btnEquals) {
            processEquals();
            return;
        }

        if (id == R.id.btnClear) {
            resetAll();
            return;
        }

        if (id == R.id.btnBack) {
            backspace();
            return;
        }

        if (id == R.id.btnSign) {
            toggleSign();
            return;
        }

        if (id == R.id.btnSqrt) {
            applySqrt();
        }
    }

    private void appendDigit(String digit) {
        if (!userIsInMiddleOfTyping || txtDisplay.getText().toString().equals("0")) {
            txtDisplay.setText(digit);
            userIsInMiddleOfTyping = true;
        } else {
            txtDisplay.append(digit);
        }
    }

    private void appendDot() {
        if (!dotUsedInCurrentNumber) {
            if (!userIsInMiddleOfTyping) {
                txtDisplay.setText("0.");
            } else {
                txtDisplay.append(".");
            }
            userIsInMiddleOfTyping = true;
            dotUsedInCurrentNumber = true;
        }
    }

    private void processOperator(String operator) {
        double value = getDisplayValue();
        if (!pendingOperator.isEmpty() && userIsInMiddleOfTyping) {
            performPendingOperation(value);
        } else {
            operand = value;
        }
        pendingOperator = operator;
        userIsInMiddleOfTyping = false;
        dotUsedInCurrentNumber = false;
    }

    private void processEquals() {
        double value = getDisplayValue();
        performPendingOperation(value);
        pendingOperator = "";
    }

    private void backspace() {
        String text = txtDisplay.getText().toString();
        if (text.equals("Error")) {
            resetAll();
            return;
        }
        if (text.length() <= 1) {
            txtDisplay.setText("0");
            userIsInMiddleOfTyping = false;
            dotUsedInCurrentNumber = false;
        } else {
            txtDisplay.setText(text.substring(0, text.length() - 1));
            if (!txtDisplay.getText().toString().contains(".")) {
                dotUsedInCurrentNumber = false;
            }
        }
    }

    @SuppressLint("SetTextI18n")
    private void toggleSign() {
        String text = txtDisplay.getText().toString();
        if (text.equals("0") || text.equals("Error")) return;
        if (text.startsWith("-")) {
            txtDisplay.setText(text.substring(1));
        } else {
            txtDisplay.setText("-" + text);
        }
    }

    @SuppressLint("SetTextI18n")
    private void applySqrt() {
        double val = getDisplayValue();
        if (val < 0) {
            txtDisplay.setText("Error");
            resetAll();
            return;
        }
        setDisplayValue(Math.sqrt(val));
    }
}
