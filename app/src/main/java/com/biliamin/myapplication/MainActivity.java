package com.biliamin.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView tvFormula, tvResult;
    private StringBuilder currentInput = new StringBuilder();
    private Double firstValue = null;
    private String pendingOperator = null;
    private boolean isNewOp = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvFormula = findViewById(R.id.tvFormula);
        tvResult = findViewById(R.id.tvResult);

        setupNumberButtons();
        setupOperatorButtons();
        setupScientificButtons();
        setupControlButtons();
    }

    private void setupNumberButtons() {
        int[] ids = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9, R.id.btnDot
        };
        View.OnClickListener listener = v -> {
            if (isNewOp) {
                currentInput.setLength(0);
                isNewOp = false;
            }
            Button b = (Button) v;
            String text = b.getText().toString();
            if (text.equals(".") && currentInput.toString().contains(".")) return;
            currentInput.append(text);
            tvResult.setText(currentInput.toString());
        };
        for (int id : ids) findViewById(id).setOnClickListener(listener);
    }

    private void setupOperatorButtons() {
        findViewById(R.id.btnAdd).setOnClickListener(v -> setOperator("+"));
        findViewById(R.id.btnSubtract).setOnClickListener(v -> setOperator("-"));
        findViewById(R.id.btnMultiply).setOnClickListener(v -> setOperator("×"));
        findViewById(R.id.btnDivide).setOnClickListener(v -> setOperator("÷"));
        
        findViewById(R.id.btnEqual).setOnClickListener(v -> performCalculation());
    }

    private void setOperator(String op) {
        if (currentInput.length() > 0) {
            if (firstValue == null) {
                firstValue = Double.parseDouble(currentInput.toString());
            } else if (pendingOperator != null) {
                performCalculation();
                firstValue = Double.parseDouble(tvResult.getText().toString());
            }
            pendingOperator = op;
            tvFormula.setText(formatValue(firstValue) + " " + op);
            isNewOp = true;
        }
    }

    private void performCalculation() {
        if (firstValue == null || pendingOperator == null || currentInput.length() == 0) return;

        double secondValue = Double.parseDouble(currentInput.toString());
        double result = 0;

        switch (pendingOperator) {
            case "+": result = firstValue + secondValue; break;
            case "-": result = firstValue - secondValue; break;
            case "×": result = firstValue * secondValue; break;
            case "÷":
                if (secondValue == 0) {
                    Toast.makeText(this, R.string.error_divide_by_zero, Toast.LENGTH_SHORT).show();
                    return;
                }
                result = firstValue / secondValue;
                break;
        }

        tvFormula.setText(formatValue(firstValue) + " " + pendingOperator + " " + formatValue(secondValue));
        tvResult.setText(formatValue(result));
        firstValue = null;
        pendingOperator = null;
        currentInput.setLength(0);
        currentInput.append(tvResult.getText());
        isNewOp = true;
    }

    private void setupScientificButtons() {
        findViewById(R.id.btnSin).setOnClickListener(v -> applyUnary(val -> Math.sin(Math.toRadians(val))));
        findViewById(R.id.btnCos).setOnClickListener(v -> applyUnary(val -> Math.cos(Math.toRadians(val))));
        findViewById(R.id.btnTan).setOnClickListener(v -> applyUnary(val -> Math.tan(Math.toRadians(val))));
        findViewById(R.id.btnSqrt).setOnClickListener(v -> applyUnary(Math::sqrt));
        findViewById(R.id.btnSquare).setOnClickListener(v -> applyUnary(val -> Math.pow(val, 2)));
        findViewById(R.id.btnCube).setOnClickListener(v -> applyUnary(val -> Math.pow(val, 3)));
        findViewById(R.id.btnPi).setOnClickListener(v -> {
            currentInput.setLength(0);
            currentInput.append(Math.PI);
            tvResult.setText(formatValue(Math.PI));
            isNewOp = false;
        });
    }

    private void applyUnary(UnaryOp op) {
        if (currentInput.length() > 0) {
            double val = Double.parseDouble(currentInput.toString());
            double res = op.apply(val);
            tvResult.setText(formatValue(res));
            currentInput.setLength(0);
            currentInput.append(tvResult.getText());
            isNewOp = true;
        }
    }

    private interface UnaryOp {
        double apply(double val);
    }

    private void setupControlButtons() {
        findViewById(R.id.btnAC).setOnClickListener(v -> {
            currentInput.setLength(0);
            firstValue = null;
            pendingOperator = null;
            tvFormula.setText("");
            tvResult.setText(R.string.zero);
            isNewOp = true;
        });

        findViewById(R.id.btnBackspace).setOnClickListener(v -> {
            if (currentInput.length() > 0) {
                currentInput.deleteCharAt(currentInput.length() - 1);
                if (currentInput.length() == 0) {
                    tvResult.setText(R.string.zero);
                } else {
                    tvResult.setText(currentInput.toString());
                }
            }
        });
    }

    private String formatValue(double val) {
        if (Double.isNaN(val)) return getString(R.string.error);
        if (val == (long) val) {
            return String.format(Locale.US, "%d", (long) val);
        } else {
            return String.format(Locale.US, "%s", val);
        }
    }
}