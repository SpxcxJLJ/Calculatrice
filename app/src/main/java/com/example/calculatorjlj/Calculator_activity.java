package com.example.calculatorjlj;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Date;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class Calculator_activity extends AppCompatActivity {

    TextView inputField, resultField;
    String input = "";
    String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.calculator_layout);

        email = getIntent().getStringExtra("email");

        inputField = findViewById(R.id.inputField);
        resultField = findViewById(R.id.resultField);

        setNumberListeners();
        setOperatorListeners();
    }

    private void setNumberListeners() {
        int[] numberIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3,
                R.id.btn4, R.id.btn5, R.id.btn6,
                R.id.btn7, R.id.btn8, R.id.btn9, R.id.btnDot
        };

        View.OnClickListener listener = v -> {
            Button b = (Button) v;
            String text = b.getText().toString();

            // Empêcher plusieurs '.' dans le même nombre
            if (text.equals(".")) {
                if (input.isEmpty()) {
                    input += "0.";
                } else {
                    List<Token> tokens = tokenize(input);
                    if (!tokens.isEmpty()) {
                        Token last = tokens.get(tokens.size() - 1);
                        if (last.type == TokenType.NUMBER && last.value.contains(".")) {
                            return;
                        }
                        if (last.type == TokenType.OPERATOR || last.type == TokenType.LEFT_PAREN || last.type == TokenType.FUNCTION) {
                            input += "0.";
                        } else {
                            input += ".";
                        }
                    } else {
                        input += "0.";
                    }
                }
            } else {
                // si dernier token est un nombre ou parenthèse fermée, on concatène normalement
                input += text;
            }

            inputField.setText(formatInputForDisplay(input));
        };

        for (int id : numberIds) {
            View v = findViewById(id);
            if (v != null) v.setOnClickListener(listener);
        }
    }

    private void setOperatorListeners() {
        // Basic operators
        safeSetOnClick(R.id.btnPlus, v -> addOperator("+"));
        safeSetOnClick(R.id.btnMinus, v -> addOperator("-"));
        safeSetOnClick(R.id.btnMul, v -> addOperator("*"));
        safeSetOnClick(R.id.btnDiv, v -> addOperator("/"));

        // Scientific buttons (if present)
        safeSetOnClick(R.id.btnSin, v -> addFunction("sin"));
        safeSetOnClick(R.id.btnCos, v -> addFunction("cos"));
        safeSetOnClick(R.id.btnTan, v -> addFunction("tan"));
        safeSetOnClick(R.id.btnLog, v -> addFunction("log"));
        safeSetOnClick(R.id.btnLn, v -> addFunction("ln"));
        safeSetOnClick(R.id.btnSqrt, v -> addFunction("sqrt"));
        safeSetOnClick(R.id.btnPow, v -> addOperator("^"));
        safeSetOnClick(R.id.btnPi, v -> addConstant(Math.PI));
        safeSetOnClick(R.id.btnE, v -> addConstant(Math.E));
        safeSetOnClick(R.id.btnFact, v -> addOperator("!"));
        safeSetOnClick(R.id.btnExp, v -> addFunction("exp"));
        safeSetOnClick(R.id.btnMod, v -> addOperator("%"));
        safeSetOnClick(R.id.btnParenOpen, v -> addLeftParen());
        safeSetOnClick(R.id.btnParenClose, v -> addRightParen());

        // History (one id present per layout)
        safeSetOnClick(R.id.btnHistory, v -> {
            Intent intent = new Intent(Calculator_activity.this, Historique.class);
            intent.putExtra("email", email);
            startActivity(intent);
        });
        

        // Clear
        safeSetOnClick(R.id.btnClear, v -> {
            input = "";
            inputField.setText("");
            resultField.setText("");
        });

        // Delete (backspace)
        safeSetOnClick(R.id.btnDel, v -> {
            if (input.length() > 0) {
                input = removeLastToken(input);
                inputField.setText(formatInputForDisplay(input));
            }
        });

        // Equal
        safeSetOnClick(R.id.btnEqual, v -> {
            calculate();
            saveCalculation(email, input + " = " + resultField.getText().toString());
        });
    }

    // Helper to set listener only if view exists (prevents NPE if layout lacks some sci buttons)
    private void safeSetOnClick(int id, View.OnClickListener listener) {
        View v = findViewById(id);
        if (v != null) v.setOnClickListener(listener);
    }

    private void addConstant(double value) {
        if (!input.isEmpty()) {
            List<Token> tokens = tokenize(input);
            if (!tokens.isEmpty()) {
                Token last = tokens.get(tokens.size() - 1);
                if (last.type == TokenType.NUMBER || last.type == TokenType.RIGHT_PAREN) {
                    input += "*";
                }
            }
        }
        input += String.valueOf(value);
        inputField.setText(formatInputForDisplay(input));
    }

    private void addFunction(String name) {
        if (!input.isEmpty()) {
            List<Token> tokens = tokenize(input);
            if (!tokens.isEmpty()) {
                Token last = tokens.get(tokens.size() - 1);
                if (last.type == TokenType.NUMBER || last.type == TokenType.RIGHT_PAREN) {
                    input += "*";
                }
            }
        }
        input += name + "(";
        inputField.setText(formatInputForDisplay(input));
    }

    private void addLeftParen() {
        if (!input.isEmpty()) {
            List<Token> tokens = tokenize(input);
            if (!tokens.isEmpty()) {
                Token last = tokens.get(tokens.size() - 1);
                if (last.type == TokenType.NUMBER || last.type == TokenType.RIGHT_PAREN) {
                    input += "*";
                }
            }
        }
        input += "(";
        inputField.setText(formatInputForDisplay(input));
    }

    private void addRightParen() {
        int open = countChar(input, '(');
        int close = countChar(input, ')');
        if (open > close) {
            input += ")";
            inputField.setText(formatInputForDisplay(input));
        }
    }

    private void addOperator(String op) {
        if (input.isEmpty()) return;

        List<Token> tokens = tokenize(input);
        if (tokens.isEmpty()) return;

        Token last = tokens.get(tokens.size() - 1);

        // If last is operator (binary) and new op is binary, replace it
        if (last.type == TokenType.OPERATOR) {
            // allow factorial '!' as postfix: if new op is '!' append
            if (op.equals("!")) {
                input += op;
            } else {
                input = input.substring(0, input.length() - last.raw.length()) + op;
            }
        } else if (last.type == TokenType.FUNCTION) {
            // function token should be followed by '(' already; append operator after closing parenthesis normally
            input += op;
        } else {
            input += op;
        }

        inputField.setText(formatInputForDisplay(input));
    }

    private String removeLastToken(String s) {
        if (s == null || s.isEmpty()) return "";
        List<Token> tokens = tokenize(s);
        if (tokens.isEmpty()) return "";
        Token last = tokens.get(tokens.size() - 1);
        int cut = s.length() - last.raw.length();
        return s.substring(0, cut);
    }

    private int countChar(String s, char c) {
        int cnt = 0;
        for (char ch : s.toCharArray()) if (ch == c) cnt++;
        return cnt;
    }

    private String formatInputForDisplay(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        StringBuilder out = new StringBuilder();
        String ops = "+-*/^%!";
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            if (ops.indexOf(ch) != -1) {
                out.append(' ').append(ch).append(' ');
            } else {
                out.append(ch);
            }
        }
        return out.toString().replaceAll("\\s+", " ").trim();
    }

    private void calculate() {
        try {
            if (countChar(input, '(') != countChar(input, ')')) {
                resultField.setText("Erreur");
                Toast.makeText(this, "Parenthèses non fermées", Toast.LENGTH_SHORT).show();
                return;
            }

            List<Token> tokens = tokenize(input);
            if (tokens.isEmpty()) {
                resultField.setText("0");
                return;
            }

            List<Token> rpn = toRPN(tokens);
            double result = evalRPN(rpn);

            if (Math.abs(result - Math.round(result)) < 1e-12) {
                resultField.setText(String.valueOf((long)Math.round(result)));
            } else {
                resultField.setText(String.valueOf(result));
            }
        } catch (ArithmeticException ae) {
            resultField.setText("Erreur");
            Toast.makeText(this, "Erreur mathématique: " + ae.getMessage(), Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            resultField.setText("Erreur");
            Toast.makeText(this, "Expression invalide", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveCalculation(String email, String calc) {
        try {
            String filename = "history_" + email + ".json";

            JSONArray array;

            try {
                BufferedReader reader = new BufferedReader(new InputStreamReader(openFileInput(filename)));
                StringBuilder sb = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                reader.close();

                array = new JSONArray(sb.toString());
            } catch (Exception e) {
                array = new JSONArray();
            }

            JSONObject obj = new JSONObject();
            obj.put("calc", calc);
            obj.put("date", new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date()));

            array.put(obj);

            while (array.length() > 18) {
                array.remove(0);
            }

            FileOutputStream fos = openFileOutput(filename, MODE_PRIVATE);
            fos.write(array.toString().getBytes());
            fos.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // -------------------------
    // Expression parsing & eval
    // -------------------------

    enum TokenType { NUMBER, OPERATOR, LEFT_PAREN, RIGHT_PAREN, FUNCTION }

    static class Token {
        TokenType type;
        String value; // normalized value (e.g., "+", "sin", "3.14")
        String raw;   // raw substring from input
        Token(TokenType t, String v, String r) { type = t; value = v; raw = r; }
        public String toString() { return raw; }
    }

    private List<Token> tokenize(String s) {
        List<Token> out = new ArrayList<>();
        if (s == null || s.isEmpty()) return out;

        int i = 0;
        while (i < s.length()) {
            char c = s.charAt(i);

            if (Character.isWhitespace(c)) { i++; continue; }

            // number (including decimal)
            if ((c >= '0' && c <= '9') || c == '.') {
                int j = i;
                boolean seenDot = false;
                while (j < s.length() && ((s.charAt(j) >= '0' && s.charAt(j) <= '9') || s.charAt(j) == '.')) {
                    if (s.charAt(j) == '.') {
                        if (seenDot) break;
                        seenDot = true;
                    }
                    j++;
                }
                String num = s.substring(i, j);
                out.add(new Token(TokenType.NUMBER, num, num));
                i = j;
                continue;
            }

            // parentheses
            if (c == '(') {
                out.add(new Token(TokenType.LEFT_PAREN, "(", "("));
                i++;
                continue;
            }
            if (c == ')') {
                out.add(new Token(TokenType.RIGHT_PAREN, ")", ")"));
                i++;
                continue;
            }

            // operators and factorial
            if (c == '+' || c == '-' || c == '*' || c == '/' || c == '^' || c == '%' || c == '!') {
                String op = String.valueOf(c);
                out.add(new Token(TokenType.OPERATOR, op, op));
                i++;
                continue;
            }

            // functions or constants (letters)
            if (Character.isLetter(c)) {
                int j = i;
                while (j < s.length() && (Character.isLetter(s.charAt(j)))) j++;
                String name = s.substring(i, j).toLowerCase(Locale.ROOT);

                if (name.equals("pi")) {
                    out.add(new Token(TokenType.NUMBER, String.valueOf(Math.PI), "π"));
                } else if (name.equals("e")) {
                    out.add(new Token(TokenType.NUMBER, String.valueOf(Math.E), "e"));
                } else {
                    out.add(new Token(TokenType.FUNCTION, name, name));
                }
                i = j;
                continue;
            }

            // unknown char -> skip
            i++;
        }

        // Post-process: handle unary minus (convert to 'u-' operator)
        List<Token> processed = new ArrayList<>();
        for (int k = 0; k < out.size(); k++) {
            Token t = out.get(k);
            if (t.type == TokenType.OPERATOR && t.value.equals("-")) {
                if (k == 0) {
                    processed.add(new Token(TokenType.OPERATOR, "u-", "u-"));
                    continue;
                } else {
                    Token prev = out.get(k - 1);
                    if (prev.type == TokenType.OPERATOR || prev.type == TokenType.LEFT_PAREN || prev.type == TokenType.FUNCTION) {
                        processed.add(new Token(TokenType.OPERATOR, "u-", "u-"));
                        continue;
                    }
                }
            }
            processed.add(t);
        }

        return processed;
    }

    private List<Token> toRPN(List<Token> tokens) throws Exception {
        List<Token> output = new ArrayList<>();
        Deque<Token> stack = new ArrayDeque<>();

        Map<String, Integer> prec = new HashMap<>();
        prec.put("u-", 5);
        prec.put("!", 5);
        prec.put("^", 4);
        prec.put("*", 3);
        prec.put("/", 3);
        prec.put("%", 3);
        prec.put("+", 2);
        prec.put("-", 2);

        Map<String, Boolean> rightAssoc = new HashMap<>();
        rightAssoc.put("^", true);
        rightAssoc.put("u-", true);

        for (int i = 0; i < tokens.size(); i++) {
            Token t = tokens.get(i);
            switch (t.type) {
                case NUMBER:
                    output.add(t);
                    break;
                case FUNCTION:
                    stack.push(t);
                    break;
                case OPERATOR:
                    String op1 = t.value;
                    while (!stack.isEmpty() && (stack.peek().type == TokenType.OPERATOR || stack.peek().type == TokenType.FUNCTION)) {
                        Token top = stack.peek();
                        String op2 = top.value;
                        int p1 = prec.containsKey(op1) ? prec.get(op1) : 0;
                        int p2 = prec.containsKey(op2) ? prec.get(op2) : 0;
                        if ((rightAssoc.containsKey(op1) && rightAssoc.get(op1) && p1 < p2) ||
                                (!rightAssoc.containsKey(op1) && p1 <= p2)) {
                            output.add(stack.pop());
                        } else break;
                    }
                    stack.push(t);
                    break;
                case LEFT_PAREN:
                    stack.push(t);
                    break;
                case RIGHT_PAREN:
                    boolean foundLeft = false;
                    while (!stack.isEmpty()) {
                        Token top = stack.pop();
                        if (top.type == TokenType.LEFT_PAREN) {
                            foundLeft = true;
                            break;
                        } else {
                            output.add(top);
                        }
                    }
                    if (!foundLeft) throw new Exception("Parenthèse manquante");
                    if (!stack.isEmpty() && stack.peek().type == TokenType.FUNCTION) {
                        output.add(stack.pop());
                    }
                    break;
            }
        }

        while (!stack.isEmpty()) {
            Token top = stack.pop();
            if (top.type == TokenType.LEFT_PAREN || top.type == TokenType.RIGHT_PAREN) throw new Exception("Parenthèse manquante");
            output.add(top);
        }

        return output;
    }

    private double evalRPN(List<Token> rpn) throws Exception {
        Deque<Double> st = new ArrayDeque<>();

        for (Token t : rpn) {
            if (t.type == TokenType.NUMBER) {
                st.push(Double.parseDouble(t.value));
            } else if (t.type == TokenType.OPERATOR) {
                String op = t.value;
                if (op.equals("u-")) {
                    if (st.isEmpty()) throw new Exception("Syntaxe");
                    double a = st.pop();
                    st.push(-a);
                } else if (op.equals("!")) {
                    if (st.isEmpty()) throw new Exception("Syntaxe");
                    double a = st.pop();
                    if (a < 0) throw new ArithmeticException("Factorielle négative");
                    long n = Math.round(a);
                    if (Math.abs(a - n) > 1e-9) throw new ArithmeticException("Factorielle non entière");
                    st.push((double) factorial(n));
                } else {
                    if (st.size() < 2) throw new Exception("Syntaxe");
                    double b = st.pop();
                    double a = st.pop();
                    switch (op) {
                        case "+":
                            st.push(a + b);
                            break;
                        case "-":
                            st.push(a - b);
                            break;
                        case "*":
                            st.push(a * b);
                            break;
                        case "/":
                            if (Math.abs(b) < 1e-12) throw new ArithmeticException("Division par zéro");
                            st.push(a / b);
                            break;
                        case "^":
                            st.push(Math.pow(a, b));
                            break;
                        case "%":
                            if (Math.abs(b) < 1e-12) throw new ArithmeticException("Modulo par zéro");
                            st.push(a % b);
                            break;
                        default:
                            throw new Exception("Opérateur inconnu: " + op);
                    }
                }
            } else if (t.type == TokenType.FUNCTION) {
                String fn = t.value;
                if (st.isEmpty()) throw new Exception("Syntaxe");
                double a = st.pop();
                switch (fn) {
                    case "sin":
                        st.push(Math.sin(a));
                        break;
                    case "cos":
                        st.push(Math.cos(a));
                        break;
                    case "tan":
                        st.push(Math.tan(a));
                        break;
                    case "log":
                        if (a <= 0) throw new ArithmeticException("Logarithme invalide");
                        st.push(Math.log10(a));
                        break;
                    case "ln":
                        if (a <= 0) throw new ArithmeticException("Logarithme invalide");
                        st.push(Math.log(a));
                        break;
                    case "sqrt":
                        if (a < 0) throw new ArithmeticException("Racine négative");
                        st.push(Math.sqrt(a));
                        break;
                    case "exp":
                        st.push(Math.exp(a));
                        break;
                    default:
                        throw new Exception("Fonction inconnue: " + fn);
                }
            } else {
                throw new Exception("Token inattendu");
            }
        }

        if (st.size() != 1) throw new Exception("Syntaxe");
        return st.pop();
    }

    private long factorial(long n) {
        if (n < 0) throw new ArithmeticException("Factorielle négative");
        if (n > 20) throw new ArithmeticException("Factorielle trop grande");
        long res = 1;
        for (long i = 2; i <= n; i++) res *= i;
        return res;
    }
}
