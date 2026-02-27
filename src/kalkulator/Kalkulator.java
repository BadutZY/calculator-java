package kalkulator;

import java.awt.*;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import javax.swing.*;

public class Kalkulator extends JFrame {

    private JTextField display;
    private String expression = "";

    public Kalkulator() {
        setTitle("Kalkulator By Rizky Maulana Putra (BadutZY)");
        setSize(400, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        getContentPane().setBackground(new Color(30, 30, 30));

        display = new JTextField();
        display.setFont(new Font("Segoe UI", Font.BOLD, 40));
        display.setBackground(new Color(45, 45, 45));
        display.setForeground(Color.WHITE);
        display.setHorizontalAlignment(SwingConstants.RIGHT);
        display.setEditable(false);
        display.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20));
        
        setAppIcon();

        add(display, BorderLayout.NORTH);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(5, 4, 15, 15));
        panel.setBackground(new Color(30, 30, 30));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 20, 10));

        String[] buttons = {
                "AC", "←", "%", "/",
                "7", "8", "9", "x",
                "4", "5", "6", "-",
                "1", "2", "3", "+",
                "0", ".", "=", ""
        };

        for (String text : buttons) {
            if (text.equals("")) {
                panel.add(new JLabel());
                continue;
            }
            JButton btn = createButton(text);
            panel.add(btn);
        }

        add(panel, BorderLayout.CENTER);
    }
    
    private void setAppIcon() {
        setIconImage(new ImageIcon(
                getClass().getResource("/kalkulator/images/icon.png")
        ).getImage());
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 22));
        button.setForeground(Color.WHITE);

        if (text.equals("=")) {
            button.setBackground(new Color(0, 150, 136));
        } else if ("+-x/%".contains(text)) {
            button.setBackground(new Color(255, 152, 0));
        } else if (text.equals("AC") || text.equals("←")) {
            button.setBackground(new Color(244, 67, 54));
        } else {
            button.setBackground(new Color(60, 60, 60));
        }

        button.addActionListener(e -> handleInput(text));

        return button;
    }

    private void handleInput(String text) {

        if (text.equals("AC")) {
            expression = "";
            display.setText("");
        }

        else if (text.equals("←")) {
            if (!expression.isEmpty()) {
                expression = expression.substring(0, expression.length() - 1);
                updateDisplay();
            }
        }

        else if (text.equals("=")) {
            try {
                String result = evaluate(expression);
                display.setText(result);

                // Kembalikan ke format internal (hapus titik ribuan, ubah koma jadi titik)
                expression = result.replace(".", "").replace(",", ".");
            } catch (Exception ex) {
                display.setText("Error");
                expression = "";
            }
        }

        else {
            expression += text;
            updateDisplay();
        }
    }

    // ===== UPDATE DISPLAY DENGAN FORMAT RIBUAN REAL-TIME =====
    private void updateDisplay() {

        String formatted = "";
        String currentNumber = "";

        for (int i = 0; i < expression.length(); i++) {
            char c = expression.charAt(i);

            if (Character.isDigit(c) || c == '.') {
                currentNumber += c;
            } else {
                if (!currentNumber.isEmpty()) {
                    formatted += formatNumberString(currentNumber);
                    currentNumber = "";
                }
                formatted += c;
            }
        }

        if (!currentNumber.isEmpty()) {
            formatted += formatNumberString(currentNumber);
        }

        display.setText(formatted);
    }

    private String formatNumberString(String number) {

        try {
            if (number.contains(".")) {
                String[] parts = number.split("\\.");
                String integerPart = parts[0];
                String decimalPart = parts[1];

                return formatInteger(integerPart) + "," + decimalPart;
            } else {
                return formatInteger(number);
            }
        } catch (Exception e) {
            return number;
        }
    }

    private String formatInteger(String number) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        DecimalFormat df = new DecimalFormat("#,##0", symbols);

        return df.format(Long.parseLong(number));
    }

    // ===== EVALUATION =====
    private String evaluate(String expressionInput) {

        final String expr = expressionInput.replace("x", "*");

        double result = new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < expr.length()) ? expr.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                return parseExpression();
            }

            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if (eat('*')) x *= parseFactor();
                    else if (eat('/')) x /= parseFactor();
                    else return x;
                }
            }

            double parseFactor() {

                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();

                double x;
                int startPos = this.pos;

                while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();

                x = Double.parseDouble(expr.substring(startPos, this.pos));

                return x;
            }

        }.parse();

        return formatIndonesia(result);
    }

    private String formatIndonesia(double number) {

        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');

        DecimalFormat df = new DecimalFormat("#,##0.########", symbols);

        return df.format(number);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Kalkulator().setVisible(true));
    }
}