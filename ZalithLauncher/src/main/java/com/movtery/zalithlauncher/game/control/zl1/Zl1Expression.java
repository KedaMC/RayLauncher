package com.movtery.zalithlauncher.game.control.zl1;

/**
 * Small arithmetic evaluator for the dynamic position expressions of Zalith Launcher 1 layouts
 * (replacement for the exp4j fork it used). Supports + - * / % ^, parentheses, unary minus,
 * the functions dp/px and the usual math functions.
 */
final class Zl1Expression {
    private final String src;
    private int pos = 0;

    private Zl1Expression(String src) {
        this.src = src;
    }

    /** Evaluates the expression, returns 0 when it cannot be parsed. */
    static float evaluate(String expression) {
        if (expression == null) return 0f;
        try {
            Zl1Expression e = new Zl1Expression(expression);
            double v = e.parseExpression();
            e.skipSpaces();
            if (e.pos != e.src.length()) return 0f;
            if (Double.isNaN(v) || Double.isInfinite(v)) return 0f;
            return (float) v;
        } catch (RuntimeException ex) {
            return 0f;
        }
    }

    private void skipSpaces() {
        while (pos < src.length() && Character.isWhitespace(src.charAt(pos))) pos++;
    }

    private boolean eat(char c) {
        skipSpaces();
        if (pos < src.length() && src.charAt(pos) == c) {
            pos++;
            return true;
        }
        return false;
    }

    private double parseExpression() {
        double v = parseTerm();
        while (true) {
            if (eat('+')) v += parseTerm();
            else if (eat('-')) v -= parseTerm();
            else return v;
        }
    }

    private double parseTerm() {
        double v = parseUnary();
        while (true) {
            if (eat('*')) v *= parseUnary();
            else if (eat('/')) v /= parseUnary();
            else if (eat('%')) v %= parseUnary();
            else return v;
        }
    }

    private double parseUnary() {
        if (eat('-')) return -parseUnary();
        if (eat('+')) return parseUnary();
        return parsePower();
    }

    private double parsePower() {
        double base = parseAtom();
        if (eat('^')) return Math.pow(base, parseUnary());
        return base;
    }

    private double parseAtom() {
        skipSpaces();
        if (eat('(')) {
            double v = parseExpression();
            if (!eat(')')) throw new IllegalStateException("Missing )");
            return v;
        }
        int start = pos;
        if (pos < src.length() && (Character.isDigit(src.charAt(pos)) || src.charAt(pos) == '.')) {
            while (pos < src.length() && (Character.isDigit(src.charAt(pos)) || src.charAt(pos) == '.')) pos++;
            if (pos < src.length() && (src.charAt(pos) == 'e' || src.charAt(pos) == 'E')) {
                int save = pos;
                pos++;
                if (pos < src.length() && (src.charAt(pos) == '+' || src.charAt(pos) == '-')) pos++;
                if (pos < src.length() && Character.isDigit(src.charAt(pos))) {
                    while (pos < src.length() && Character.isDigit(src.charAt(pos))) pos++;
                } else {
                    pos = save;
                }
            }
            return Double.parseDouble(src.substring(start, pos));
        }
        if (pos < src.length() && Character.isLetter(src.charAt(pos))) {
            while (pos < src.length() && (Character.isLetterOrDigit(src.charAt(pos)) || src.charAt(pos) == '_')) pos++;
            String name = src.substring(start, pos).toLowerCase();
            if (eat('(')) {
                double a = parseExpression();
                double b = 0;
                boolean two = false;
                if (eat(',')) {
                    b = parseExpression();
                    two = true;
                }
                if (!eat(')')) throw new IllegalStateException("Missing )");
                return callFunction(name, a, b, two);
            }
            switch (name) {
                case "pi": return Math.PI;
                case "e": return Math.E;
                default: throw new IllegalStateException("Unknown symbol " + name);
            }
        }
        throw new IllegalStateException("Unexpected character at " + pos);
    }

    private double callFunction(String name, double a, double b, boolean two) {
        switch (name) {
            //Same (swapped) naming as the exp4j functions Zalith Launcher 1 registered
            case "dp": return Zl1Environment.pxToDp((float) a);
            case "px": return Zl1Environment.dpToPx((float) a);
            case "abs": return Math.abs(a);
            case "sqrt": return Math.sqrt(a);
            case "cbrt": return Math.cbrt(a);
            case "floor": return Math.floor(a);
            case "ceil": return Math.ceil(a);
            case "round": return Math.round(a);
            case "sin": return Math.sin(a);
            case "cos": return Math.cos(a);
            case "tan": return Math.tan(a);
            case "log": return Math.log(a);
            case "log10": return Math.log10(a);
            case "exp": return Math.exp(a);
            case "signum": return Math.signum(a);
            case "min": if (two) return Math.min(a, b); break;
            case "max": if (two) return Math.max(a, b); break;
            case "pow": if (two) return Math.pow(a, b); break;
            default: break;
        }
        throw new IllegalStateException("Unknown function " + name);
    }
}
