package com.fatima;

import java.util.List;
import java.util.Set;
import java.util.HashSet;

/**
 * Prefix Expression Workbench - Extended Version
 * Integrated with Semantic Guardrails and Expert-Level Design Considerations.
 */
public class App {
    private static final int UI_WIDTH = 50;
    
    // PART III: Variable Shadowing/Redefinition & Scope Persistence
    // Maintaining this set here allows the REPL to remember variables across lines. [cite: 184]
    private static final Set<String> sessionVariables = new HashSet<>();

    public static void main(String[] args) {
        System.out.println("=== PREFIX EXPRESSION WORKBENCH (EXTENDED VERSION) ===");

        // --- PART 1: SYSTEM AUDIT (Expert Guardrails) ---
        runBatchTests();

        // --- PART 2: INTERACTIVE REPL ---
        startREPL();
    }

    private static void startREPL() {
        java.util.Scanner console = new java.util.Scanner(System.in);
        System.out.println("\n" + "=".repeat(UI_WIDTH));
        System.out.println("REPL MODE ACTIVE: Type any expression to test.");
        System.out.println("Type 'exit' or 'quit' to end session.");
        System.out.println("=".repeat(UI_WIDTH));

        while (true) {
            System.out.print("\nprefix > ");
            if (!console.hasNextLine()) break;
            
            String userInput = console.nextLine().trim();

            if (userInput.equalsIgnoreCase("exit") || userInput.equalsIgnoreCase("quit")) {
                System.out.println("Closing Workbench. Happy Compiling!");
                break;
            }

            if (userInput.isEmpty()) continue;

            // Process REPL input using the same logic as batch tests
            runDemo("REPL Input", userInput);
        }
        console.close();
    }

    private static void runBatchTests() {
        // Demonstrate Argument Count Validation [cite: 183]
        runDemo("Variadic Arguments Test", "(+ 10 20 30 40)");

        // Demonstrate Semantic Guard: Division by Zero
        runDemo("Semantic Error: Div by Zero", "(/ 10 0)");

        // Demonstrate Keyword Reservation Error [cite: 213]
        runDemo("Keyword Reservation Test", "(let and 10)");

        // Demonstrate Integer Overflow Awareness (Max: 2,147,483,647)
        runDemo("Overflow Error Test", "(+ 999999999999 1)");
    }

    private static void runDemo(String testLabel, String source) {
        System.out.println("\n" + "=".repeat(UI_WIDTH));
        System.out.println(String.format("%-" + UI_WIDTH + "s", "LABEL:  " + testLabel));
        System.out.println(String.format("%-" + UI_WIDTH + "s", "SOURCE: " + source));
        System.out.println("=".repeat(UI_WIDTH));

        try {
            // 1. Lexical Analysis (Scanner)
            System.out.println("\n[1] SCANNER (Token Stream): [cite: 226]");
            System.out.printf("%-18s | %-15s | %s%n", "TYPE", "LEXEME", "LITERAL");
            System.out.println("-".repeat(UI_WIDTH));
            
            Scanner scanner = new Scanner(source);
            List<Token> tokens = scanner.scanTokens();
            
            for (Token token : tokens) {
                if (token.type != TokenType.EOF) {
                    System.out.println(token);
                }
            }

            // 2. Syntax & Semantic Analysis (Parser)
            System.out.println("\n[2] PARSER (Visual AST Structure): [cite: 228]");
            System.out.println("-".repeat(UI_WIDTH));
            
            // Passing sessionVariables ensures Part III: Variable Shadowing/Redefinition logic.
            Parser parser = new Parser(tokens, sessionVariables);
            List<Node> astRootNodes = parser.parse();

            if (astRootNodes.isEmpty()) {
                System.out.println("(No expressions parsed)");
            } else {
                for (Node node : astRootNodes) {
                    // Pretty AST Printing [cite: 186]
                    node.prettyPrint("", true);
                }
            }

        } catch (RuntimeException e) {
            // Milestone 4: Fails gracefully on malformed input [cite: 230]
            System.err.println("\n" + "!".repeat(UI_WIDTH));
            System.err.println(">>> FRONT-END ERROR: " + e.getMessage());
            System.err.println("!".repeat(UI_WIDTH));
        }
    }
}