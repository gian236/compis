package compiler;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import parser.Parser;
import scanner.Scanner;
import ast.ProgramNode;
import semantic.SemanticAnalyzer;
import irt.IRGenerator;
import irt.IRStmt;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Uso: java compiler.Main <archivo.minic>");
            System.exit(1);
        }

        String filename = args[0];

        try {
            // Crear scanner (JFlex)
            Scanner scanner = new Scanner(new FileReader(filename));

            // Crear parser (JavaCUP)
            Parser parser = new Parser(scanner);

            System.out.println("=== Analizando " + filename + " ===");

            // Parsear y obtener AST
            ProgramNode ast = (ProgramNode) parser.parse().value;

            System.out.println("=== Analisis completado ===");

            // Exportar AST a archivo DOT
            String dotFilename = filename + ".dot";
            exportASTtoDot(ast, dotFilename);
            System.out.println("AST exportado a " + dotFilename);

            // Análisis Semántico
            SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer();
            boolean semanticOk = semanticAnalyzer.analyze(ast);

            if (!semanticOk) {
                System.err.println("\n Compilacion fallida: errores semanticos");
                System.exit(1);
            }

            // NUEVO: Generación de Código Intermedio
            IRGenerator irGenerator = new IRGenerator(semanticAnalyzer.getSymbolTable());
            List<IRStmt> irCode = irGenerator.generate(ast);
            irGenerator.printIR();
            
            // Exportar IRT a archivo
            exportIRToFile(irCode, filename + ".ir");

            System.out.println("\n Compilacion exitosa");

        } catch (IOException e) {
            System.err.println("Error al leer el archivo: " + filename);
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Error durante el analisis: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void exportASTtoDot(ProgramNode ast, String filename) {
        try (FileWriter writer = new FileWriter(filename)) {
            int[] counter = {0};
            writer.write("digraph AST {\n");
            writer.write("node [shape=box];\n");
            writer.write(ast.toDot(counter));
            writer.write("}\n");
        } catch (IOException e) {
            System.err.println("Error al escribir archivo DOT: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void exportIRToFile(List<IRStmt> irCode, String filename) {
        try (FileWriter writer = new FileWriter(filename)) {
            for (IRStmt stmt : irCode) {
                writer.write(stmt.toIR() + "\n");
            }
            System.out.println("Codigo intermedio exportado a " + filename);
        } catch (IOException e) {
            System.err.println("Error al exportar IR: " + e.getMessage());
        }
    }
}