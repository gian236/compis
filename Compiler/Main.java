/* Main.java */
package compiler;

import java.io.*;
import lexer.Lexer;
import parser.Parser;
import java_cup.runtime.Symbol;
import ast.*;
import semantic.SemanticChecker;
import semantic.SemanticException;
import irt.*;
import codegen.MachineCodeGenerator;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    public static void main(String[] args) {
        try {
            Reader reader;
            if (args.length > 0) {
                reader = new FileReader(args[0]);
            } else {
                System.out.println("Enter expression:");
                BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
                String input = br.readLine();
                reader = new StringReader(input);
            }

            // Create lexer and parser
            Lexer lexer = new Lexer(reader);
            Parser parser = new Parser(lexer);

            // Parse the input expression
            Expr ast = (Expr) parser.parse().value;

            // Perform semantic checking
            try {
                SemanticChecker.check(ast);
                System.out.println("Semantic check passed: All operations are type-compatible.");
            } catch (SemanticException e) {
                System.err.println("Semantic Error: " + e.getMessage());
                return;
            }

            // Output the AST
            System.out.println("AST:");
            printAST(ast, "");

            // Generate DOT file for visualization
            generateDot(ast, "ast.dot");
            System.out.println("Generated AST in ast.dot");

            // Convert AST to IRT
            IRTExpr irt = ASTToIRT.convert(ast);
            
            // Generate IRT code (legacy)
            CodeGenerator codeGen = new CodeGenerator();
            irt.generateCode(codeGen);
            
            // Output the IRT code
            System.out.println("\nIRT Code:");
            for (String instruction : codeGen.getCode()) {
                System.out.println("  " + instruction);
            }
            System.out.println("Result stored in: " + codeGen.getLastTemp());
            
            // Generate machine code
            MachineCodeGenerator mgen = new MachineCodeGenerator();
            int resultReg = mgen.generateCode(irt);
            
            // Output the machine code
            System.out.println("\nMachine Code (Hex):");
            for (String instruction : mgen.getInstructions()) {
                System.out.println("  " + instruction);
            }
            System.out.println("Result stored in register: R" + resultReg);
            
            // Output in file format
            System.out.println("\nMachine Code (File Format):");
            System.out.println(mgen.getInstructionsAsFileFormat());
            
            // Also write to file
            try {
                BufferedWriter writer = new BufferedWriter(new FileWriter("output.hex"));
                writer.write(mgen.getInstructionsAsFileFormat());
                writer.close();
                System.out.println("Machine code written to output.hex");
            } catch (IOException e) {
                System.err.println("Error writing output file: " + e.getMessage());
            }

            // Evaluate the expression
            double result = evaluate(ast);

            // Output the result
            System.out.println("\nResult: " + result);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Evaluate the AST recursively
    public static double evaluate(Expr expr) {
        if (expr instanceof IntNum) {
            return ((IntNum) expr).value;
        } else if (expr instanceof FloatNum) {
            return ((FloatNum) expr).value;
        } else if (expr instanceof BinOp) {
            BinOp binOp = (BinOp) expr;
            double left = evaluate(binOp.left);
            double right = evaluate(binOp.right);
            switch (binOp.op) {
                case "+":
                    return left + right;
                case "-":
                    return left - right;
                case "*":
                    return left * right;
                case "/":
                    return left / right;
                default:
                    throw new RuntimeException("Unknown operator: " + binOp.op);
            }
        } else {
            throw new RuntimeException("Unknown expression type");
        }
    }

    // Print the AST in a readable format
    public static void printAST(Expr expr, String indent) {
        if (expr instanceof IntNum) {
            IntNum num = (IntNum) expr;
            System.out.println(indent + "IntNum(" + num.value + ")");
        } else if (expr instanceof FloatNum) {
            FloatNum num = (FloatNum) expr;
            System.out.println(indent + "FloatNum(" + num.value + ")");
        } else if (expr instanceof BinOp) {
            BinOp binOp = (BinOp) expr;
            System.out.println(indent + "BinOp(" + binOp.op + ")");
            printAST(binOp.left, indent + "  ");
            printAST(binOp.right, indent + "  ");
        } else {
            System.out.println(indent + "Unknown Expr");
        }
    }

    // Generate DOT file for the AST
    public static void generateDot(Expr expr, String filename) throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter(filename));
        writer.write("digraph AST {\n");
        AtomicInteger nodeCounter = new AtomicInteger(0);
        generateDotNode(expr, writer, nodeCounter);
        writer.write("}\n");
        writer.close();
    }

    public static int generateDotNode(Expr expr, BufferedWriter writer, AtomicInteger nodeCounter) throws IOException {
        int myId = nodeCounter.getAndIncrement();
        if (expr instanceof IntNum) {
            IntNum num = (IntNum) expr;
            writer.write("  node" + myId + " [label=\"IntNum(" + num.value + ")\"];\n");
        } else if (expr instanceof FloatNum) {
            FloatNum num = (FloatNum) expr;
            writer.write("  node" + myId + " [label=\"FloatNum(" + num.value + ")\"];\n");
        } else if (expr instanceof BinOp) {
            BinOp binOp = (BinOp) expr;
            writer.write("  node" + myId + " [label=\"BinOp(" + binOp.op + ")\"];\n");
            int leftId = generateDotNode(binOp.left, writer, nodeCounter);
            int rightId = generateDotNode(binOp.right, writer, nodeCounter);
            writer.write("  node" + myId + " -> node" + leftId + ";\n");
            writer.write("  node" + myId + " -> node" + rightId + ";\n");
        }
        return myId;
    }
}
