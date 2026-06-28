package com.sen104.calculator;

import android.app.AlertDialog;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class MainActivity extends android.app.Activity {

    private static final String TAG = "MainActivity";

    private TextView txtDisplay;
    private String currentExpression = "";
    private boolean degreeMode = true;
    private boolean justEvaluated = false;

    private int blackColor, cardBlackColor, goldColor, goldDimColor, goldBrightColor, whiteColor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Activity is being created");
        setContentView(R.layout.activity_main);

        blackColor = getResources().getColor(R.color.black);
        cardBlackColor = getResources().getColor(R.color.card_black);
        goldColor = getResources().getColor(R.color.gold);
        goldDimColor = getResources().getColor(R.color.gold_dim);
        goldBrightColor = getResources().getColor(R.color.gold_bright);
        whiteColor = getResources().getColor(R.color.white);

        txtDisplay = (TextView) findViewById(R.id.txtDisplay);

        applyStyles();
        wireActionRow();
        wireScientificGrid();
        wireKeypad();
        updateDisplay();
    }

    // ================================================================
    // STYLING 
    // ================================================================
    private void applyStyles() {
        setCardBackground(R.id.cardDisplay);
        setCardBackground(R.id.cardScientific);
        setCardBackground(R.id.cardKeypad);
        txtDisplay.setTextColor(goldBrightColor);

        int[] actionIds = {R.id.btnDeg, R.id.btnStat, R.id.btnMatrix, R.id.btnDel, R.id.btnAc};
        for (int id : actionIds) styleActionButton(findButton(id));

        int[] sciIds = {R.id.btnSin, R.id.btnCos, R.id.btnTan, R.id.btnAsin, R.id.btnAcos, R.id.btnAtan,
                R.id.btnSinh, R.id.btnCosh, R.id.btnTanh, R.id.btnLog, R.id.btnLn, R.id.btnExp,
                R.id.btnSqrt, R.id.btnSquare, R.id.btnCube, R.id.btnPowerXY, R.id.btnFactorial, R.id.btnAbs,
                R.id.btnNpr, R.id.btnNcr, R.id.btnReciprocal, R.id.btnPi, R.id.btnE, R.id.btnMod};
        for (int id : sciIds) styleFunctionButton(findButton(id));

        int[] digitIds = {R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4, R.id.btn5,
                R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9, R.id.btnDot};
        for (int id : digitIds) styleFunctionButton(findButton(id));

        int[] accentIds = {R.id.btnParen, R.id.btnPercent, R.id.btnSign, R.id.btnDivide,
                R.id.btnMultiply, R.id.btnSubtract, R.id.btnAdd, R.id.btnEquals};
        for (int id : accentIds) styleAccentButton(findButton(id));
    }

    private void setCardBackground(int id) {
        View v = findViewById(id);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(cardBlackColor);
        bg.setCornerRadius(dp(14));
        v.setBackground(bg);
    }

    private void styleFunctionButton(Button button) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(blackColor);
        bg.setCornerRadius(dp(8));
        bg.setStroke(dp(1), goldColor);
        button.setBackground(bg);
        button.setTextColor(goldColor);
        button.setAllCaps(false);
        button.setTextSize(13);
        button.setStateListAnimator(null);
    }

    private void styleAccentButton(Button button) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(goldBrightColor);
        bg.setCornerRadius(dp(8));
        button.setBackground(bg);
        button.setTextColor(blackColor);
        button.setAllCaps(false);
        button.setTypeface(null, Typeface.BOLD);
        button.setTextSize(18);
        button.setStateListAnimator(null);
    }

    private void styleActionButton(Button button) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(cardBlackColor);
        bg.setCornerRadius(dp(8));
        bg.setStroke(dp(2), goldBrightColor);
        button.setBackground(bg);
        button.setTextColor(goldBrightColor);
        button.setAllCaps(false);
        button.setTypeface(null, Typeface.BOLD);
        button.setTextSize(12);
        button.setStateListAnimator(null);
    }

    private int dp(int value) {
        float density = getResources().getDisplayMetrics().density;
        return (int) (value * density);
    }

    // ================================================================
    // ACTION ROW
    // ================================================================
    private void wireActionRow() {
        final Button btnDeg = findButton(R.id.btnDeg);
        btnDeg.setOnClickListener(v -> {
            degreeMode = !degreeMode;
            btnDeg.setText(degreeMode ? "DEG" : "RAD");
        });

        findButton(R.id.btnStat).setOnClickListener(v -> showStatsDialog());
        findButton(R.id.btnMatrix).setOnClickListener(v -> showMatrixDialog());

        findButton(R.id.btnDel).setOnClickListener(v -> {
            if (!currentExpression.isEmpty()) {
                currentExpression = currentExpression.substring(0, currentExpression.length() - 1);
            }
            justEvaluated = false;
            updateDisplay();
        });

        findButton(R.id.btnAc).setOnClickListener(v -> {
            currentExpression = "";
            justEvaluated = false;
            updateDisplay();
        });
    }

    // ================================================================
    // SCIENTIFIC GRID 
    // ================================================================
    private void wireScientificGrid() {
        findButton(R.id.btnSin).setOnClickListener(v -> appendToExpression("sin("));
        findButton(R.id.btnCos).setOnClickListener(v -> appendToExpression("cos("));
        findButton(R.id.btnTan).setOnClickListener(v -> appendToExpression("tan("));
        findButton(R.id.btnAsin).setOnClickListener(v -> appendToExpression("asin("));
        findButton(R.id.btnAcos).setOnClickListener(v -> appendToExpression("acos("));
        findButton(R.id.btnAtan).setOnClickListener(v -> appendToExpression("atan("));

        findButton(R.id.btnSinh).setOnClickListener(v -> appendToExpression("sinh("));
        findButton(R.id.btnCosh).setOnClickListener(v -> appendToExpression("cosh("));
        findButton(R.id.btnTanh).setOnClickListener(v -> appendToExpression("tanh("));
        findButton(R.id.btnLog).setOnClickListener(v -> appendToExpression("log("));
        findButton(R.id.btnLn).setOnClickListener(v -> appendToExpression("ln("));
        findButton(R.id.btnExp).setOnClickListener(v -> appendToExpression("exp("));

        findButton(R.id.btnSqrt).setOnClickListener(v -> appendToExpression("sqrt("));
        findButton(R.id.btnSquare).setOnClickListener(v -> appendToExpression("^2"));
        findButton(R.id.btnCube).setOnClickListener(v -> appendToExpression("^3"));
        findButton(R.id.btnPowerXY).setOnClickListener(v -> appendToExpression("^"));
        findButton(R.id.btnFactorial).setOnClickListener(v -> appendToExpression("!"));
        findButton(R.id.btnAbs).setOnClickListener(v -> appendToExpression("abs("));

        findButton(R.id.btnNpr).setOnClickListener(v -> appendToExpression(" npr "));
        findButton(R.id.btnNcr).setOnClickListener(v -> appendToExpression(" ncr "));
        findButton(R.id.btnReciprocal).setOnClickListener(v -> appendToExpression("^(-1)"));
        findButton(R.id.btnPi).setOnClickListener(v -> appendToExpression("pi"));
        findButton(R.id.btnE).setOnClickListener(v -> appendToExpression("e"));
        findButton(R.id.btnMod).setOnClickListener(v -> appendToExpression(" mod "));
    }

    // ================================================================
    // MAIN KEYPAD
    // ================================================================
    private void wireKeypad() {
        wireDigit(R.id.btn0, "0");
        wireDigit(R.id.btn1, "1");
        wireDigit(R.id.btn2, "2");
        wireDigit(R.id.btn3, "3");
        wireDigit(R.id.btn4, "4");
        wireDigit(R.id.btn5, "5");
        wireDigit(R.id.btn6, "6");
        wireDigit(R.id.btn7, "7");
        wireDigit(R.id.btn8, "8");
        wireDigit(R.id.btn9, "9");
        wireDigit(R.id.btnDot, ".");

        findButton(R.id.btnDivide).setOnClickListener(v -> appendToExpression("/"));
        findButton(R.id.btnMultiply).setOnClickListener(v -> appendToExpression("*"));
        findButton(R.id.btnSubtract).setOnClickListener(v -> appendToExpression("-"));
        findButton(R.id.btnAdd).setOnClickListener(v -> appendToExpression("+"));
        findButton(R.id.btnPercent).setOnClickListener(v -> appendToExpression("%"));

        findButton(R.id.btnParen).setOnClickListener(v -> {
            long open = countChar(currentExpression, '(');
            long close = countChar(currentExpression, ')');
            appendToExpression(open > close ? ")" : "(");
        });

        findButton(R.id.btnSign).setOnClickListener(v -> toggleSign());

        findButton(R.id.btnEquals).setOnClickListener(v -> {
            try {
                double result = evaluateExpression(currentExpression);
                currentExpression = fmt(result);
                justEvaluated = true;
            } catch (Exception e) {
                currentExpression = "";
                txtDisplay.setText("Error");
                justEvaluated = false;
                return;
            }
            updateDisplay();
        });
    }

    private void wireDigit(int id, final String digit) {
        findButton(id).setOnClickListener(v -> {
            if (justEvaluated) {
                currentExpression = "";
                justEvaluated = false;
            }
            currentExpression += digit;
            updateDisplay();
        });
    }

    private void appendToExpression(String text) {
        justEvaluated = false;
        currentExpression += text;
        updateDisplay();
    }

    private void toggleSign() {
        if (currentExpression.isEmpty()) {
            currentExpression = "-";
            updateDisplay();
            return;
        }
        int i = currentExpression.length();
        while (i > 0 && (Character.isDigit(currentExpression.charAt(i - 1)) || currentExpression.charAt(i - 1) == '.')) {
            i--;
        }
        if (i == currentExpression.length()) {
            currentExpression += "-";
        } else if (i > 0 && currentExpression.charAt(i - 1) == '-') {
            currentExpression = currentExpression.substring(0, i - 1) + currentExpression.substring(i);
        } else {
            currentExpression = currentExpression.substring(0, i) + "-" + currentExpression.substring(i);
        }
        justEvaluated = false;
        updateDisplay();
    }

    private long countChar(String text, char c) {
        long count = 0;
        for (char ch : text.toCharArray()) if (ch == c) count++;
        return count;
    }

    private void updateDisplay() {
        txtDisplay.setText(currentExpression.isEmpty() ? "0" : currentExpression);
    }

    // ================================================================
    // EXPRESSION ENGINE
    // ================================================================
    private double evaluateExpression(String expr) {
        String balanced = autoCloseParens(expr);
        List<String> tokens = tokenize(balanced);
        if (tokens.isEmpty()) throw new IllegalArgumentException("Empty expression");
        ExpressionParser parser = new ExpressionParser(tokens, degreeMode);
        return parser.parse();
    }

    private String autoCloseParens(String expr) {
        int open = 0;
        for (char c : expr.toCharArray()) {
            if (c == '(') open++;
            else if (c == ')') open--;
        }
        StringBuilder sb = new StringBuilder(expr);
        for (int i = 0; i < open; i++) sb.append(')');
        return sb.toString();
    }

    private List<String> tokenize(String input) {
        List<String> tokens = new ArrayList<>();
        int i = 0;
        int n = input.length();
        while (i < n) {
            char c = input.charAt(i);
            if (c == ' ') {
                i++;
            } else if (Character.isDigit(c) || c == '.') {
                int start = i;
                while (i < n && (Character.isDigit(input.charAt(i)) || input.charAt(i) == '.')) i++;
                tokens.add(input.substring(start, i));
            } else if (Character.isLetter(c)) {
                int start = i;
                while (i < n && Character.isLetter(input.charAt(i))) i++;
                tokens.add(input.substring(start, i).toLowerCase(Locale.US));
            } else if ("+-*/^!%()".indexOf(c) >= 0) {
                tokens.add(String.valueOf(c));
                i++;
            } else {
                i++;
            }
        }
        return tokens;
    }

    private interface DoubleFunction {
        double apply(double value);
    }

    private class ExpressionParser {
        private final List<String> tokens;
        private int pos = 0;
        private final boolean degMode;

        ExpressionParser(List<String> tokens, boolean degMode) {
            this.tokens = tokens;
            this.degMode = degMode;
        }

        double parse() {
            double result = parseExpression();
            if (pos != tokens.size()) {
                throw new IllegalArgumentException("Unexpected token: " + tokens.get(pos));
            }
            return result;
        }

        private String peek() {
            return pos < tokens.size() ? tokens.get(pos) : null;
        }

        private double parseExpression() {
            double value = parseTerm();
            while ("+".equals(peek()) || "-".equals(peek())) {
                String op = tokens.get(pos++);
                double rhs = parseTerm();
                value = op.equals("+") ? value + rhs : value - rhs;
            }
            return value;
        }

        private double parseTerm() {
            double value = parsePower();
            while ("*".equals(peek()) || "/".equals(peek()) || "npr".equals(peek())
                    || "ncr".equals(peek()) || "mod".equals(peek())) {
                String op = tokens.get(pos++);
                double rhs = parsePower();
                if (op.equals("*")) {
                    value = value * rhs;
                } else if (op.equals("/")) {
                    if (rhs == 0) throw new ArithmeticException("Division by zero");
                    value = value / rhs;
                } else if (op.equals("npr")) {
                    value = permutation((int) Math.round(value), (int) Math.round(rhs)).doubleValue();
                } else if (op.equals("ncr")) {
                    value = combination((int) Math.round(value), (int) Math.round(rhs)).doubleValue();
                } else {
                    value = value % rhs;
                }
            }
            return value;
        }

        private double parsePower() {
            double base = parseUnary();
            if ("^".equals(peek())) {
                pos++;
                double exponent = parsePower();
                return Math.pow(base, exponent);
            }
            return base;
        }

        private double parseUnary() {
            if ("-".equals(peek())) {
                pos++;
                return -parseUnary();
            }
            if ("+".equals(peek())) {
                pos++;
                return parseUnary();
            }
            return parsePostfix();
        }

        private double parsePostfix() {
            double value = parsePrimary();
            while (true) {
                if ("!".equals(peek())) {
                    pos++;
                    long n = Math.round(value);
                    if (n < 0 || Math.abs(value - n) > 1e-9) {
                        throw new IllegalArgumentException("Factorial needs a non-negative whole number");
                    }
                    value = factorial((int) n).doubleValue();
                } else if ("%".equals(peek())) {
                    pos++;
                    value = value / 100.0;
                } else {
                    break;
                }
            }
            return value;
        }

        private final String[] functionNames = {"asin", "acos", "atan", "sinh", "cosh", "tanh",
                "sin", "cos", "tan", "log", "ln", "exp", "sqrt", "abs"};

        private double parsePrimary() {
            String token = peek();
            if (token == null) {
                throw new IllegalArgumentException("Unexpected end of expression");
            }
            if ("(".equals(token)) {
                pos++;
                double value = parseExpression();
                if (!")".equals(peek())) throw new IllegalArgumentException("Missing closing parenthesis");
                pos++;
                return value;
            }
            if ("pi".equals(token)) {
                pos++;
                return Math.PI;
            }
            if ("e".equals(token)) {
                pos++;
                return Math.E;
            }
            for (String fn : functionNames) {
                if (fn.equals(token)) {
                    pos++;
                    if (!"(".equals(peek())) throw new IllegalArgumentException("Expected '(' after " + fn);
                    pos++;
                    double arg = parseExpression();
                    if (!")".equals(peek())) throw new IllegalArgumentException("Missing closing parenthesis");
                    pos++;
                    return applyFunction(fn, arg);
                }
            }
            try {
                double value = Double.parseDouble(token);
                pos++;
                return value;
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Unexpected token: " + token);
            }
        }

        private double applyFunction(String fn, double arg) {
            if (fn.equals("sin")) return Math.sin(degMode ? Math.toRadians(arg) : arg);
            if (fn.equals("cos")) return Math.cos(degMode ? Math.toRadians(arg) : arg);
            if (fn.equals("tan")) return Math.tan(degMode ? Math.toRadians(arg) : arg);
            if (fn.equals("asin")) { double r = Math.asin(arg); return degMode ? Math.toDegrees(r) : r; }
            if (fn.equals("acos")) { double r = Math.acos(arg); return degMode ? Math.toDegrees(r) : r; }
            if (fn.equals("atan")) { double r = Math.atan(arg); return degMode ? Math.toDegrees(r) : r; }
            if (fn.equals("sinh")) return Math.sinh(arg);
            if (fn.equals("cosh")) return Math.cosh(arg);
            if (fn.equals("tanh")) return Math.tanh(arg);
            if (fn.equals("log")) return Math.log10(arg);
            if (fn.equals("ln")) return Math.log(arg);
            if (fn.equals("exp")) return Math.exp(arg);
            if (fn.equals("sqrt")) return Math.sqrt(arg);
            if (fn.equals("abs")) return Math.abs(arg);
            throw new IllegalStateException("Unknown function: " + fn);
        }
    }

    // ================================================================
    // STATISTICS 
    // ================================================================
    private interface StatFunction {
        String compute(double[] data);
    }

    private void showStatsDialog() {
        LinearLayout container = createDialogContainer();
        addDialogTitle(container, "STATISTICS");

        final EditText input = createDialogInput("e.g. 10,20,30,40", InputType.TYPE_CLASS_TEXT);
        container.addView(input);

        final TextView resultView = createDialogResultView();

        LinearLayout row1 = createDialogButtonRow();
        Button btnMean = createDialogButton("MEAN");
        Button btnMedian = createDialogButton("MEDIAN");
        row1.addView(btnMean);
        row1.addView(btnMedian);
        container.addView(row1);

        LinearLayout row2 = createDialogButtonRow();
        Button btnVariance = createDialogButton("VARIANCE");
        Button btnStdDev = createDialogButton("STD DEV");
        row2.addView(btnVariance);
        row2.addView(btnStdDev);
        container.addView(row2);

        container.addView(resultView);

        btnMean.setOnClickListener(v -> runStat(input, resultView, data -> "Mean = " + fmt(mean(data))));
        btnMedian.setOnClickListener(v -> runStat(input, resultView, data -> "Median = " + fmt(median(data))));
        btnVariance.setOnClickListener(v -> runStat(input, resultView, data -> "Variance = " + fmt(variance(data))));
        btnStdDev.setOnClickListener(v -> runStat(input, resultView, data -> "Std Dev = " + fmt(Math.sqrt(variance(data)))));

        showDialog(container);
    }

    private void runStat(EditText input, TextView resultView, StatFunction fn) {
        try {
            double[] data = parseNumberList(input.getText().toString());
            resultView.setText(fn.compute(data));
        } catch (Exception e) {
            resultView.setText("Enter numbers separated by commas");
        }
    }

    private double[] parseNumberList(String text) {
        String[] parts = text.split(",");
        double[] data = new double[parts.length];
        for (int i = 0; i < parts.length; i++) {
            data[i] = Double.parseDouble(parts[i].trim());
        }
        if (data.length == 0) throw new IllegalArgumentException("No data entered");
        return data;
    }

    private double mean(double[] data) {
        double sum = 0;
        for (double d : data) sum += d;
        return sum / data.length;
    }

    private double median(double[] data) {
        double[] sorted = data.clone();
        Arrays.sort(sorted);
        int n = sorted.length;
        if (n % 2 == 1) return sorted[n / 2];
        return (sorted[n / 2 - 1] + sorted[n / 2]) / 2.0;
    }

    private double variance(double[] data) {
        double m = mean(data);
        double sumSq = 0;
        for (double d : data) sumSq += (d - m) * (d - m);
        return sumSq / data.length;
    }

    // ================================================================
    // MATRIX 
    // ================================================================
    private void showMatrixDialog() {
        LinearLayout container = createDialogContainer();
        addDialogTitle(container, "2x2 MATRIX OPERATIONS");

        final EditText inputA = createDialogInput("Matrix A e.g. 1,2,3,4", InputType.TYPE_CLASS_TEXT);
        final EditText inputB = createDialogInput("Matrix B e.g. 5,6,7,8", InputType.TYPE_CLASS_TEXT);
        container.addView(inputA);
        container.addView(inputB);

        final TextView resultView = createDialogResultView();
        resultView.setTypeface(android.graphics.Typeface.MONOSPACE);

        LinearLayout row = createDialogButtonRow();
        Button btnAdd = createDialogButton("ADD");
        Button btnMultiply = createDialogButton("MULTIPLY");
        row.addView(btnAdd);
        row.addView(btnMultiply);
        container.addView(row);
        container.addView(resultView);

        btnAdd.setOnClickListener(v -> {
            try {
                double[][] a = parse2x2(inputA.getText().toString());
                double[][] b = parse2x2(inputB.getText().toString());
                double[][] r = new double[2][2];
                for (int i = 0; i < 2; i++)
                    for (int j = 0; j < 2; j++)
                        r[i][j] = a[i][j] + b[i][j];
                resultView.setText(formatMatrix(r));
            } catch (Exception e) {
                resultView.setText("Each matrix needs exactly 4 numbers");
            }
        });

        btnMultiply.setOnClickListener(v -> {
            try {
                double[][] a = parse2x2(inputA.getText().toString());
                double[][] b = parse2x2(inputB.getText().toString());
                double[][] r = new double[2][2];
                for (int i = 0; i < 2; i++)
                    for (int j = 0; j < 2; j++)
                        for (int k = 0; k < 2; k++)
                            r[i][j] += a[i][k] * b[k][j];
                resultView.setText(formatMatrix(r));
            } catch (Exception e) {
                resultView.setText("Each matrix needs exactly 4 numbers");
            }
        });

        showDialog(container);
    }

    private double[][] parse2x2(String text) {
        String[] parts = text.split(",");
        if (parts.length != 4) throw new IllegalArgumentException("Need exactly 4 numbers");
        double[] v = new double[4];
        for (int i = 0; i < 4; i++) v[i] = Double.parseDouble(parts[i].trim());
        return new double[][]{{v[0], v[1]}, {v[2], v[3]}};
    }

    private String formatMatrix(double[][] m) {
        return "[ " + fmt(m[0][0]) + "  " + fmt(m[0][1]) + " ]\n"
                + "[ " + fmt(m[1][0]) + "  " + fmt(m[1][1]) + " ]";
    }

    // ================================================================
    // PERMUTATION / COMBINATION / FACTORIAL 
    // ================================================================
    private BigInteger factorial(int n) {
        if (n < 0) throw new IllegalArgumentException("n must be non-negative");
        BigInteger result = BigInteger.ONE;
        for (int i = 2; i <= n; i++) result = result.multiply(BigInteger.valueOf(i));
        return result;
    }

    private BigInteger permutation(int n, int r) {
        if (r < 0 || r > n) throw new IllegalArgumentException("Require 0 <= r <= n");
        return factorial(n).divide(factorial(n - r));
    }

    private BigInteger combination(int n, int r) {
        if (r < 0 || r > n) throw new IllegalArgumentException("Require 0 <= r <= n");
        return permutation(n, r).divide(factorial(r));
    }

    // ================================================================
    // DIALOG-BUILDING HELPERS 
    // ================================================================
    private LinearLayout createDialogContainer() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(20), dp(20), dp(20), dp(20));
        layout.setBackgroundColor(blackColor);
        return layout;
    }

    private void addDialogTitle(LinearLayout container, String text) {
        TextView title = new TextView(this);
        title.setText(text);
        title.setTextColor(goldBrightColor);
        title.setTextSize(18);
        title.setTypeface(null, Typeface.BOLD);
        title.setPadding(0, 0, 0, dp(12));
        container.addView(title);
    }

    private EditText createDialogInput(String hint, int inputType) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setInputType(inputType);
        input.setTextColor(whiteColor);
        input.setHintTextColor(goldDimColor);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(cardBlackColor);
        bg.setCornerRadius(dp(8));
        bg.setStroke(dp(1), goldDimColor);
        input.setBackground(bg);
        input.setPadding(dp(10), dp(10), dp(10), dp(10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(10);
        input.setLayoutParams(lp);
        return input;
    }

    private LinearLayout createDialogButtonRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        row.setLayoutParams(lp);
        return row;
    }

    private Button createDialogButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(dp(4), dp(4), dp(4), dp(4));
        button.setLayoutParams(lp);
        styleAccentButton(button);
        button.setTextSize(14);
        return button;
    }

    private TextView createDialogResultView() {
        TextView result = new TextView(this);
        result.setText("Result appears here");
        result.setTextColor(goldBrightColor);
        result.setTextSize(16);
        result.setPadding(dp(4), dp(12), dp(4), dp(4));
        return result;
    }

    private void showDialog(View content) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(content);
        builder.setPositiveButton("CLOSE", null);
        AlertDialog dialog = builder.create();
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(blackColor));
        }
    }

    // ================================================================
    // Helpers
    // ================================================================
    private Button findButton(int id) {
        return (Button) findViewById(id);
    }

    private String fmt(double value) {
        if (Double.isNaN(value)) return "Undefined";
        if (Double.isInfinite(value)) return "Infinity";
        if (value == Math.rint(value) && Math.abs(value) < 1e15) {
            return String.valueOf((long) value);
        }
        return String.format(Locale.US, "%.6f", value).replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    // ================================================================
    // ACTIVITY LIFECYCLE
    // ================================================================
    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart: Activity is becoming visible");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume: Activity is now interactive (foreground)");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause: Activity is losing focus");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop: Activity is no longer visible");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(TAG, "onRestart: Activity is restarting after being stopped");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy: Activity is being destroyed");
    }
}	