package semantic;

import ast.*;
import java.util.*;

public class SemanticAnalyzer {
    private SymbolTable symbolTable;
    private List<String> errors;
    private String currentFunction;  // Para verificar tipos de return
    private boolean hasReturn;  // NUEVO: para verificar que funciones tengan return

    public SemanticAnalyzer() {
        symbolTable = new SymbolTable();
        errors = new ArrayList<>();
        currentFunction = null;
        hasReturn = false;  // NUEVO
    }

    public boolean analyze(ProgramNode program) {
        System.out.println("\n=== Iniciando Analisis Semantico ===");
        
        try {
            analyzeProgram(program);
            
            if (errors.isEmpty()) {
                System.out.println("Analisis semantico completado sin errores");
                symbolTable.printTable();
                return true;
            } else {
                System.err.println("Se encontraron " + errors.size() + " errores semanticos:");
                for (String error : errors) {
                    System.err.println("  " + error);
                }
                return false;
            }
        } catch (Exception e) {
            System.err.println("Error durante analisis semantico: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private void analyzeProgram(ProgramNode program) {
        // Primera pasada: declarar todas las funciones globales
        for (DeclNode decl : program.getDecls().getElements()) {
            if (decl instanceof FuncDeclNode) {
                declareFunctionSignature((FuncDeclNode) decl);
            } else if (decl instanceof VarDeclNode) {
                analyzeVarDecl((VarDeclNode) decl);
            }
        }

        // Segunda pasada: analizar cuerpos de funciones
        for (DeclNode decl : program.getDecls().getElements()) {
            if (decl instanceof FuncDeclNode) {
                analyzeFuncDecl((FuncDeclNode) decl);
            }
        }

        // Verificar que existe main
        Symbol main = symbolTable.lookup("main");
        if (main == null || !main.getKind().equals("func")) {
            errors.add("No se encontro la funcion 'main'");
        }
    }

    private void declareFunctionSignature(FuncDeclNode func) {
        String funcName = func.getName();
        String returnType = func.getType().getTypeName();

        // Verificar que no esté ya declarada
        if (symbolTable.lookupCurrent(funcName) != null) {
            errors.add("Funcion '" + funcName + "' ya declarada");
            return;
        }

        // Declarar la función
        Symbol funcSymbol = new Symbol(funcName, returnType, "func", symbolTable.getCurrentScope());
        symbolTable.declare(funcSymbol);
    }

    private void analyzeFuncDecl(FuncDeclNode func) {
        currentFunction = func.getName();
        hasReturn = false;  // NUEVO: resetear al inicio de cada función
        symbolTable.enterScope();

        // Declarar parámetros
        for (ParamNode param : func.getParams().getElements()) {
            analyzeParam(param);
        }

        // Analizar cuerpo
        for (StmtNode stmt : func.getBody().getElements()) {
            analyzeStmt(stmt);
        }

        // NUEVO: Verificar que funciones no-void tengan return
        String returnType = func.getType().getTypeName();
        if (!returnType.equals("void") && !hasReturn) {
            errors.add("Funcion '" + currentFunction + "' de tipo '" + returnType + 
                      "' debe tener al menos un return");
        }

        symbolTable.exitScope();
        currentFunction = null;
    }

    private void analyzeParam(ParamNode param) {
        String paramName = param.getName();
        String paramType = param.getType().getTypeName();

        if (symbolTable.lookupCurrent(paramName) != null) {
            errors.add("Parametro '" + paramName + "' duplicado");
            return;
        }

        Symbol paramSymbol = new Symbol(paramName, paramType, "param", symbolTable.getCurrentScope());
        symbolTable.declare(paramSymbol);
    }

    private void analyzeVarDecl(VarDeclNode varDecl) {
        String varName = varDecl.getName();
        String varType = varDecl.getType().getTypeName();

        if (symbolTable.lookupCurrent(varName) != null) {
            errors.add("Variable '" + varName + "' ya declarada en este scope");
            return;
        }

        Symbol varSymbol;
        if (varDecl.isArray()) {
            varSymbol = new Symbol(varName, varType, "array", symbolTable.getCurrentScope(), varDecl.getArraySize());
        } else {
            varSymbol = new Symbol(varName, varType, "var", symbolTable.getCurrentScope());
        }
        
        symbolTable.declare(varSymbol);
    }

    private void analyzeStmt(StmtNode stmt) {
        if (stmt instanceof VarDeclNode) {
            analyzeVarDecl((VarDeclNode) stmt);
        } else if (stmt instanceof AssignNode) {
            analyzeAssign((AssignNode) stmt);
        } else if (stmt instanceof IfNode) {
            analyzeIf((IfNode) stmt);
        } else if (stmt instanceof WhileNode) {
            analyzeWhile((WhileNode) stmt);
        } else if (stmt instanceof ReturnNode) {
            analyzeReturn((ReturnNode) stmt);
        } else if (stmt instanceof ExprStmtNode) {
            analyzeExpr(((ExprStmtNode) stmt).getExpr());
        }
    }

    private void analyzeAssign(AssignNode assign) {
        String varName = assign.getId();
        Symbol var = symbolTable.lookup(varName);

        if (var == null) {
            errors.add("Variable '" + varName + "' no declarada");
            return;
        }

        // Verificar si es asignación a array
        if (assign.getIndex() != null) {
            if (!var.isArray()) {
                errors.add("'" + varName + "' no es un array");
            }
            String indexType = analyzeExpr(assign.getIndex());
            if (!indexType.equals("int")) {
                errors.add("indice de array debe ser int, se encontro " + indexType);
            }
        } else {
            if (var.isArray()) {
                errors.add("'" + varName + "' es un array, necesita indice");
            }
        }

        // Verificar tipo de la expresión
        String exprType = analyzeExpr(assign.getExpr());
        if (!isCompatible(var.getType(), exprType)) {
            errors.add("Tipo incompatible en asignacion: " + var.getType() + " = " + exprType);
        }
    }

    private void analyzeIf(IfNode ifNode) {
        String condType = analyzeExpr(ifNode.getCond());
        if (!condType.equals("int") && !condType.equals("bool")) {
            errors.add("Condicion de if debe ser booleana o entera");
        }

        // Crear scope para el bloque then
        symbolTable.enterScope();
        for (StmtNode stmt : ifNode.getThenBlock().getElements()) {
            analyzeStmt(stmt);
        }
        symbolTable.exitScope();

        // Crear scope para el bloque else si existe
        if (ifNode.getElseBlock() != null) {
            symbolTable.enterScope();
            for (StmtNode stmt : ifNode.getElseBlock().getElements()) {
                analyzeStmt(stmt);
            }
            symbolTable.exitScope();
        }
    }

    private void analyzeWhile(WhileNode whileNode) {
        String condType = analyzeExpr(whileNode.getCond());
        if (!condType.equals("int") && !condType.equals("bool")) {
            errors.add("Condicion de while debe ser booleana o entera");
        }

        // Crear scope para el cuerpo del while
        symbolTable.enterScope();
        for (StmtNode stmt : whileNode.getBody().getElements()) {
            analyzeStmt(stmt);
        }
        symbolTable.exitScope();
    }

    private void analyzeReturn(ReturnNode returnNode) {
        hasReturn = true;  // NUEVO: marcar que se encontró un return
        
        Symbol func = symbolTable.lookup(currentFunction);
        if (func == null) return;

        String expectedType = func.getType();
        
        if (returnNode.getExpr() == null) {
            if (!expectedType.equals("void")) {
                errors.add("Funcion '" + currentFunction + "' debe retornar " + expectedType);
            }
        } else {
            String returnType = analyzeExpr(returnNode.getExpr());
            if (!isCompatible(expectedType, returnType)) {
                errors.add("Tipo de retorno incompatible: esperado " + expectedType + ", encontrado " + returnType);
            }
        }
    }

    private String analyzeExpr(ExprNode expr) {
        if (expr instanceof IntNode) {
            return "int";
        } else if (expr instanceof FloatNode) {
            return "float";
        } else if (expr instanceof StringNode) {
            return "string";
        } else if (expr instanceof IdNode) {
            String varName = ((IdNode) expr).getName();
            Symbol var = symbolTable.lookup(varName);
            if (var == null) {
                errors.add("Variable '" + varName + "' no declarada");
                return "error";
            }
            return var.getType();
        } else if (expr instanceof ArrayAccessNode) {
            return analyzeArrayAccess((ArrayAccessNode) expr);
        } else if (expr instanceof BinOpNode) {
            return analyzeBinOp((BinOpNode) expr);
        } else if (expr instanceof UnaryOpNode) {
            return analyzeUnaryOp((UnaryOpNode) expr);
        } else if (expr instanceof FuncCallNode) {
            return analyzeFuncCall((FuncCallNode) expr);
        }
        return "error";
    }

    private String analyzeArrayAccess(ArrayAccessNode arrayAccess) {
        String arrayName = arrayAccess.getId();
        Symbol array = symbolTable.lookup(arrayName);

        if (array == null) {
            errors.add("Array '" + arrayName + "' no declarado");
            return "error";
        }

        if (!array.isArray()) {
            errors.add("'" + arrayName + "' no es un array");
            return "error";
        }

        String indexType = analyzeExpr(arrayAccess.getIndex());
        if (!indexType.equals("int")) {
            errors.add("indice de array debe ser int");
        }

        return array.getType();
    }

    private String analyzeBinOp(BinOpNode binOp) {
        String leftType = analyzeExpr(binOp.getLeft());
        String rightType = analyzeExpr(binOp.getRight());
        String op = binOp.getOp();

        // Operadores aritméticos: +, -, *, /, %
        if (op.equals("+") || op.equals("-") || op.equals("*") || op.equals("/") || op.equals("%")) {
            if (leftType.equals("float") || rightType.equals("float")) {
                return "float";
            }
            if (leftType.equals("int") && rightType.equals("int")) {
                return "int";
            }
            errors.add("Operador " + op + " requiere operandos numericos");
            return "error";
        }

        // Operadores relacionales: ==, !=, <, >, <=, >=
        if (op.equals("==") || op.equals("!=") || op.equals("<") || 
            op.equals(">") || op.equals("<=") || op.equals(">=")) {
            if (!isCompatible(leftType, rightType)) {
                errors.add("Tipos incompatibles en comparacion: " + leftType + " y " + rightType);
            }
            return "int";  // Resultado booleano (representado como int)
        }

        // Operadores lógicos: &&, ||
        if (op.equals("&&") || op.equals("||")) {
            return "int";
        }

        return "error";
    }

    private String analyzeUnaryOp(UnaryOpNode unaryOp) {
        String operandType = analyzeExpr(unaryOp.getOperand());
        String op = unaryOp.getOp();

        if (op.equals("!")) {
            return "int";
        }
        if (op.equals("-")) {
            if (operandType.equals("int") || operandType.equals("float")) {
                return operandType;
            }
            errors.add("Operador unario - requiere operando numerico");
        }

        return "error";
    }

    private String analyzeFuncCall(FuncCallNode funcCall) {
        String funcName = funcCall.getName();
        Symbol func = symbolTable.lookup(funcName);

        if (func == null || !func.getKind().equals("func")) {
            errors.add("Funcion '" + funcName + "' no declarada");
            return "error";
        }

        return func.getType();
    }

    private boolean isCompatible(String expected, String actual) {
        if (expected.equals(actual)) return true;
        if (expected.equals("float") && actual.equals("int")) return true;  // Promoción implícita
        return false;
    }

    public SymbolTable getSymbolTable() {
        return symbolTable;
    }

    public List<String> getErrors() {
        return errors;
    }
}