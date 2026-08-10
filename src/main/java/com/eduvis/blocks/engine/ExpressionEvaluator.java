package com.eduvis.blocks.engine;

import java.util.Map;

public final class ExpressionEvaluator {

    private final String source;
    private final Map<String, Object> environment;
    private int position;

    public ExpressionEvaluator(String source, Map<String, Object> environment) {
        this.source = source == null ? "" : source.trim();
        this.environment = environment;
        this.position = 0;
    }

    public Object evaluate() {
        if (source.isEmpty()) {
            throw new ExecutionException("Empty expression cannot be evaluated.");
        }
        Object result = parseComparison();
        skipWhitespace();
        if (position < source.length()) {
            throw new ExecutionException(
                    "Unexpected trailing characters in expression: '" + source.substring(position) + "'");
        }
        return result;
    }

    private Object parseComparison() {
        Object left = parseAdditive();
        skipWhitespace();
        String op = peekOperator("<=", ">=", "==", "!=", "<", ">");
        if (op == null) {
            return left;
        }
        position += op.length();
        Object right = parseAdditive();
        return applyComparison(op, left, right);
    }

    private Object parseAdditive() {
        Object left = parseTerm();
        while (true) {
            skipWhitespace();
            char c = peekChar();
            if (c == '+' || c == '-') {
                position++;
                Object right = parseTerm();
                left = applyArithmetic(c, left, right);
            } else {
                break;
            }
        }
        return left;
    }

    private Object parseTerm() {
        Object left = parseFactor();
        while (true) {
            skipWhitespace();
            char c = peekChar();
            if (c == '*' || c == '/') {
                position++;
                Object right = parseFactor();
                left = applyArithmetic(c, left, right);
            } else {
                break;
            }
        }
        return left;
    }

    private Object parseFactor() {
        skipWhitespace();
        char c = peekChar();

        if (c == '-') {
            position++;
            Object value = parseFactor();
            if (!(value instanceof Integer)) {
                throw new ExecutionException("Unary '-' requires a numeric operand.");
            }
            return -((Integer) value);
        }
        if (c == '(') {
            position++;
            Object value = parseComparison();
            skipWhitespace();
            expectChar(')');
            return value;
        }
        if (c == '"' || c == '\'') {
            return parseStringLiteral(c);
        }
        if (Character.isDigit(c)) {
            return parseNumberLiteral();
        }
        if (Character.isLetter(c) || c == '_') {
            return parseIdentifier();
        }
        throw new ExecutionException("Unexpected character '" + c + "' in expression: " + source);
    }

    private Object parseStringLiteral(char quoteChar) {
        position++;
        StringBuilder sb = new StringBuilder();
        while (position < source.length() && source.charAt(position) != quoteChar) {
            sb.append(source.charAt(position));
            position++;
        }
        expectChar(quoteChar);
        return sb.toString();
    }

    private Object parseNumberLiteral() {
        int start = position;
        while (position < source.length() && Character.isDigit(source.charAt(position))) {
            position++;
        }
        return Integer.parseInt(source.substring(start, position));
    }

    private Object parseIdentifier() {
        int start = position;
        while (position < source.length()
                && (Character.isLetterOrDigit(source.charAt(position)) || source.charAt(position) == '_')) {
            position++;
        }
        String name = source.substring(start, position);
        if ("True".equals(name)) return Boolean.TRUE;
        if ("False".equals(name)) return Boolean.FALSE;
        if (!environment.containsKey(name)) {
            throw new ExecutionException("Variable '" + name + "' is not defined yet.");
        }
        return environment.get(name);
    }

    private String peekOperator(String... candidates) {
        for (String candidate : candidates) {
            if (source.regionMatches(position, candidate, 0, candidate.length())) {
                return candidate;
            }
        }
        return null;
    }

    private char peekChar() {
        return position < source.length() ? source.charAt(position) : '\0';
    }

    private void expectChar(char expected) {
        if (position >= source.length() || source.charAt(position) != expected) {
            throw new ExecutionException("Expected '" + expected + "' in expression: " + source);
        }
        position++;
    }

    private void skipWhitespace() {
        while (position < source.length() && Character.isWhitespace(source.charAt(position))) {
            position++;
        }
    }

    private Object applyArithmetic(char op, Object left, Object right) {
        if (left instanceof Integer && right instanceof Integer) {
            int l = (Integer) left;
            int r = (Integer) right;
            return switch (op) {
                case '+' -> l + r;
                case '-' -> l - r;
                case '*' -> l * r;
                case '/' -> {
                    if (r == 0) throw new ExecutionException("Division by zero.");
                    yield l / r;
                }
                default -> throw new ExecutionException("Unknown operator: " + op);
            };
        }

        if (op == '+' && (left instanceof String || right instanceof String)) {
            return String.valueOf(left) + right;
        }
        throw new ExecutionException(
                "Cannot apply operator '" + op + "' to " + left + " and " + right);
    }

    private Boolean applyComparison(String op, Object left, Object right) {
        int cmp;
        if (left instanceof Integer && right instanceof Integer) {
            cmp = Integer.compare((Integer) left, (Integer) right);
        } else {
            cmp = String.valueOf(left).compareTo(String.valueOf(right));
        }
        return switch (op) {
            case "<" -> cmp < 0;
            case ">" -> cmp > 0;
            case "<=" -> cmp <= 0;
            case ">=" -> cmp >= 0;
            case "==" -> left.equals(right);
            case "!=" -> !left.equals(right);
            default -> throw new ExecutionException("Unknown comparison operator: " + op);
        };
    }
}
