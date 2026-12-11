package com.n.calculator;

import android.app.Activity;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import java.math.BigDecimal;
import java.util.Locale;

public class MainActivity extends Activity {

    private static final char MINUS = '\u2212';
    private static final char TIMES = '\u00d7';
    private static final char DIVIDE = '\u00f7';

    private static final int MAX_EXPR_LENGTH = 32;

    private final StringBuilder expr = new StringBuilder();
    private boolean justEvaluated;

    private TextView expressionView;
    private TextView previewView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main);

        expressionView = findViewById(R.id.expression);
        previewView = findViewById(R.id.preview);

        if (savedInstanceState != null) {
            String saved = savedInstanceState.getString("expr", "");
            expr.append(saved);
            justEvaluated = savedInstanceState.getBoolean("justEvaluated", false);
        }
        updateDisplay();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("expr", expr.toString());
        outState.putBoolean("justEvaluated", justEvaluated);
    }

    @Override
    protected void onDestroy() {
        expressionView = null;
        previewView = null;
        expr.setLength(0);
        expr.trimToSize();
        super.onDestroy();
    }

    public void onButtonClick(View view) {
        String label = ((Button) view).getText().toString();

        if (label.length() == 1 && Character.isDigit(label.charAt(0))) {
            if (justEvaluated) {
                expr.setLength(0);
                justEvaluated = false;
            }
            if (expr.length() > 0 && expr.charAt(expr.length() - 1) == '%') {
            } else if (isLeadingZero()) {
                expr.setCharAt(expr.length() - 1, label.charAt(0));
            } else if (expr.length() < MAX_EXPR_LENGTH) {
                expr.append(label);
            }
        } else if (".".equals(label)) {
            onDot();
        } else if ("AC".equals(label)) {
            expr.setLength(0);
            justEvaluated = false;
        } else if ("⌫".equals(label)) {
            if (justEvaluated) {
                expr.setLength(0);
                justEvaluated = false;
            } else if (expr.length() > 0) {
                expr.deleteCharAt(expr.length() - 1);
            }
        } else if ("%".equals(label)) {
            if (expr.length() > 0 && expr.length() < MAX_EXPR_LENGTH
                    && Character.isDigit(expr.charAt(expr.length() - 1))) {
                expr.append('%');
                justEvaluated = false;
            }
        } else if ("±".equals(label)) {
            onToggleSign();
        } else if ("=".equals(label)) {
            onEquals();
        } else if (label.length() == 1 && isOperator(label.charAt(0))) {
            onOperator(label.charAt(0));
        }
        updateDisplay();
    }

    private boolean isLeadingZero() {
        int len = expr.length();
        if (len == 0 || expr.charAt(len - 1) != '0') {
            return false;
        }
        int start = len - 1;
        while (start > 0 && Character.isDigit(expr.charAt(start - 1))) {
            start--;
        }
        return len - start == 1 && (start == 0 || isOperator(expr.charAt(start - 1)));
    }

    private void onDot() {
        if (justEvaluated) {
            expr.setLength(0);
            justEvaluated = false;
        }
        if (expr.length() > 0 && expr.charAt(expr.length() - 1) == '%') {
            return;
        }
        int i = expr.length() - 1;
        while (i >= 0 && (Character.isDigit(expr.charAt(i)) || expr.charAt(i) == '.')) {
            if (expr.charAt(i) == '.') {
                return;
            }
            i--;
        }
        if (i == expr.length() - 1) {
            if (expr.length() + 2 <= MAX_EXPR_LENGTH) {
                expr.append("0.");
            }
        } else if (expr.length() < MAX_EXPR_LENGTH) {
            expr.append('.');
        }
    }

    private void onOperator(char op) {
        boolean wasEvaluated = justEvaluated;
        justEvaluated = false;
        if (expr.length() > 0 && expr.charAt(expr.length() - 1) == '.') {
            expr.deleteCharAt(expr.length() - 1);
        }
        if (expr.length() > 0 && expr.charAt(expr.length() - 1) == MINUS
                && isUnaryMinus(expr.length() - 1)) {
            expr.deleteCharAt(expr.length() - 1);
        }
        if (expr.length() == 0) {
            if (op == MINUS) {
                expr.append(op);
            }
            return;
        }
        char last = expr.charAt(expr.length() - 1);
        if (isOperator(last)) {
            expr.setCharAt(expr.length() - 1, op);
        } else if (wasEvaluated || expr.length() < MAX_EXPR_LENGTH) {
            expr.append(op);
        }
    }

    private void onToggleSign() {
        if (justEvaluated) {
            if (expr.length() > 0 && expr.charAt(0) == MINUS) {
                expr.deleteCharAt(0);
            } else if (expr.length() < MAX_EXPR_LENGTH) {
                expr.insert(0, MINUS);
            }
            return;
        }
        int end = expr.length();
        if (end > 0 && expr.charAt(end - 1) == '%') {
            end--;
        }
        int start = end;
        while (start > 0 && (Character.isDigit(expr.charAt(start - 1))
                || expr.charAt(start - 1) == '.')) {
            start--;
        }
        if (start == end) {
            return;
        }
        if (start > 0 && expr.charAt(start - 1) == MINUS && isUnaryMinus(start - 1)) {
            expr.deleteCharAt(start - 1);
        } else if (expr.length() < MAX_EXPR_LENGTH) {
            expr.insert(start, MINUS);
        }
    }

    private void onEquals() {
        if (expr.length() == 0 || isOperator(expr.charAt(expr.length() - 1))) {
            return;
        }
        try {
            double result = evaluate(expr.toString());
            expr.setLength(0);
            expr.append(formatResult(result));
            justEvaluated = true;
        } catch (ArithmeticException e) {
            previewView.setText("Error");
        } catch (IllegalArgumentException e) {
        }
    }

    private void updateDisplay() {
        String text = expr.length() == 0 ? "0" : expr.toString();
        expressionView.setText(text);

        int len = expr.length();
        int sizeSp = len <= 10 ? 48 : len <= 16 ? 36 : len <= 24 ? 28 : 22;
        expressionView.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);

        if (justEvaluated || len == 0 || isOperator(text.charAt(text.length() - 1))) {
            previewView.setText("");
            return;
        }
        try {
            double result = evaluate(text);
            if (hasBinaryOperatorOrPercent()) {
                previewView.setText("= " + formatResult(result));
            } else {
                previewView.setText("");
            }
        } catch (ArithmeticException e) {
            previewView.setText("Error");
        } catch (IllegalArgumentException e) {
            previewView.setText("");
        }
    }

    private boolean hasBinaryOperatorOrPercent() {
        for (int i = 0; i < expr.length(); i++) {
            char c = expr.charAt(i);
            if (c == '%') {
                return true;
            }
            if (i > 0 && isOperator(c)) {
                char prev = expr.charAt(i - 1);
                if (Character.isDigit(prev) || prev == '.' || prev == '%') {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isOperator(char c) {
        return c == '+' || c == MINUS || c == '-' || c == TIMES || c == DIVIDE;
    }

    private boolean isUnaryMinus(int index) {
        if (index == 0) {
            return true;
        }
        return isOperator(expr.charAt(index - 1));
    }

    static double evaluate(String s) {
        Parser parser = new Parser(s);
        double value = parser.parseExpression();
        if (!parser.atEnd()) {
            throw new IllegalArgumentException("unexpected trailing characters");
        }
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            throw new ArithmeticException("overflow");
        }
        return value;
    }

    static String formatResult(double value) {
        if (value == 0) {
            return "0";
        }
        String out;
        if (value == Math.rint(value) && Math.abs(value) < 1e15) {
            out = Long.toString((long) value);
        } else {
            out = String.format(Locale.US, "%.10f", value);
            while (out.contains(".") && out.endsWith("0")) {
                out = out.substring(0, out.length() - 1);
            }
            if (out.endsWith(".")) {
                out = out.substring(0, out.length() - 1);
            }
            if ((out.equals("0") || out.equals("-0")) && value != 0) {
                out = BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
            }
            if (out.equals("-0")) {
                out = "0";
            }
        }
        return out.replace('-', MINUS);
    }

    private static class Parser {
        private final String s;
        private int pos;

        Parser(String s) {
            this.s = s;
        }

        boolean atEnd() {
            return pos >= s.length();
        }

        private char peek() {
            return atEnd() ? '\0' : s.charAt(pos);
        }

        double parseExpression() {
            double value = parseTerm();
            while (peek() == '+' || peek() == MINUS || peek() == '-') {
                char op = s.charAt(pos++);
                double rhs = parseTerm();
                value = (op == '+') ? value + rhs : value - rhs;
            }
            return value;
        }

        double parseTerm() {
            double value = parseFactor();
            while (peek() == TIMES || peek() == DIVIDE || peek() == '*' || peek() == '/') {
                char op = s.charAt(pos++);
                double rhs = parseFactor();
                if (op == DIVIDE || op == '/') {
                    if (rhs == 0) {
                        throw new ArithmeticException("divide by zero");
                    }
                    value /= rhs;
                } else {
                    value *= rhs;
                }
            }
            return value;
        }

        double parseFactor() {
            if (peek() == '+' || peek() == MINUS || peek() == '-') {
                char op = s.charAt(pos++);
                double value = parseFactor();
                return op == '+' ? value : -value;
            }
            double value = parsePrimary();
            while (peek() == '%') {
                pos++;
                value /= 100.0;
            }
            return value;
        }

        double parsePrimary() {
            if (peek() == '(') {
                pos++;
                double value = parseExpression();
                if (peek() != ')') {
                    throw new IllegalArgumentException("missing )");
                }
                pos++;
                return value;
            }
            int start = pos;
            while (!atEnd() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) {
                pos++;
            }
            if (start == pos) {
                throw new IllegalArgumentException("number expected");
            }
            try {
                return Double.parseDouble(s.substring(start, pos));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("bad number");
            }
        }
    }
}
