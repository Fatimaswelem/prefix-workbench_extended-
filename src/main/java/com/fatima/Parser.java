package com.fatima;

import java.util.*;

public class Parser {
    private final List<Token> tokens;
    private final Set<String> globalVariables;
    private int current = 0;
    
    // PART III: Recursion Depth Management
    private int recursionDepth = 0;
    private static final int MAX_DEPTH = 100; 

    public Parser(List<Token> tokens, Set<String> globalVariables) {
        this.tokens = tokens;
        this.globalVariables = globalVariables;
    }

    public List<Node> parse() {
        List<Node> nodes = new ArrayList<>();
        while (!isAtEnd()) {
            nodes.add(expression());
        }
        return nodes;
    }

    private Node expression() {
        recursionDepth++;
        if (recursionDepth > MAX_DEPTH) {
            throw new RuntimeException("Syntax Error: Expression nesting too deep (StackOverflow Protection).");
        }
        
        try {
            if (match(TokenType.LPAREN)) return list();
            return atom();
        } finally {
            recursionDepth--; // Clean up depth on exit
        }
    }

    private Node atom() {
        if (match(TokenType.NUMBER, TokenType.TRUE, TokenType.FALSE)) {
            return new LiteralNode(previous().literal);
        }
        if (match(TokenType.IDENTIFIER)) {
            String name = previous().lexeme;
            if (!globalVariables.contains(name)) {
                System.out.println("[Warning] Variable '" + name + "' used before definition.");
            }
            return new IdNode(name);
        }
        throw error(peek(), "Expected expression.");
    }

    private Node list() {
        if (check(TokenType.RPAREN)) {
            throw error(peek(), "Empty list '()' is not a valid form.");
        }

        if (match(TokenType.LET)) {
            Token idToken = advance(); 
            // PART III: Keyword Reservation
            if (idToken.type != TokenType.IDENTIFIER) {
                throw error(idToken, "Keyword Reservation Error: Cannot use '" + idToken.lexeme + "' as a variable name.");
            }
            
            globalVariables.add(idToken.lexeme);
            Node value = expression();
            consume(TokenType.RPAREN, "Expect ')' after let binding.");
            return new LetNode(idToken.lexeme, value);
        }

        Token op = advance(); 
        List<Node> args = new ArrayList<>();
        while (!check(TokenType.RPAREN) && !isAtEnd()) {
            args.add(expression());
        }
        consume(TokenType.RPAREN, "Expect ')' after arguments.");

        validateSemantics(op, args);
        return new ApplicationNode(op.lexeme, args);
    }

    private void validateSemantics(Token op, List<Node> args) {
        // Logic for Division-by-Zero and Type Checking...
        // (Keep the same logic from Part II here)
        switch (op.type) {
            case NOT:
                if (args.size() != 1) throw error(op, "'not' requires 1 argument.");
                break;
            case SLASH:
                if (args.size() < 2) throw error(op, "'/' requires at least 2 arguments.");
                for (int i = 1; i < args.size(); i++) {
                    if (args.get(i) instanceof LiteralNode) {
                        Object val = ((LiteralNode) args.get(i)).value;
                        if (val instanceof Number && ((Number) val).doubleValue() == 0) {
                            throw error(op, "Arithmetic Error: Division by zero.");
                        }
                    }
                }
                break;
            // ... add other cases as needed
        }
    }

    private Token consume(TokenType type, String message) {
        if (check(type)) return advance();
        throw error(peek(), message);
    }

    private boolean match(TokenType... types) {
        for (TokenType type : types) {
            if (check(type)) { advance(); return true; }
        }
        return false;
    }

    private boolean check(TokenType type) { return !isAtEnd() && peek().type == type; }
    private Token advance() { if (!isAtEnd()) current++; return previous(); }
    private boolean isAtEnd() { return peek().type == TokenType.EOF; }
    private Token peek() { return tokens.get(current); }
    private Token previous() { return tokens.get(current - 1); }

    private RuntimeException error(Token token, String message) {
        return new RuntimeException("[Line " + token.line + "] " + message);
    }
}