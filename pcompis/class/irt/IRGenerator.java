package irt;

import ast.*;
import semantic.SymbolTable;
import semantic.Symbol;
import java.util.*;

public class IRGenerator {
    private SymbolTable symbolTable;
    private List<IRStmt> irCode;
    private Map<String, Temp> varMap;  // Mapeo de variables a temporales

    public IRGenerator(SymbolTable symbolTable) {
        this.symbolTable = symbolTable;
        this.irCode = new ArrayList<>();
        this.varMap = new HashMap<>();
    }

    public List<IRStmt> generate(ProgramNode program) {
        System.out.println("\n=== Generando Codigo Intermedio ===");
        
        Temp.reset();
        Label.reset();
        
        // Generar código para cada función
        for (DeclNode decl : program.getDecls().getElements()) {
            if (decl instanceof FuncDeclNode) {
                generateFunction((FuncDeclNode) decl);
            }
        }
        
        System.out.println("Codigo intermedio generado exitosamente");
        return irCode;
    }

    private void generateFunction(FuncDeclNode func) {
        // Etiqueta de inicio de función
        Label funcLabel = new Label(func.getName());
        irCode.add(new IRStmt.LabelStmt(funcLabel));
        
        // Mapear parámetros a temporales
        for (ParamNode param : func.getParams().getElements()) {
            Temp paramTemp = new Temp(param.getName());
            varMap.put(param.getName(), paramTemp);
        }
        
        // Generar código del cuerpo
        for (StmtNode stmt : func.getBody().getElements()) {
            generateStmt(stmt);
        }
        
        // Limpiar mapeo de variables locales
        varMap.clear();
    }

    private void generateStmt(StmtNode stmt) {
        if (stmt instanceof VarDeclNode) {
            generateVarDecl((VarDeclNode) stmt);
        } else if (stmt instanceof AssignNode) {
            generateAssign((AssignNode) stmt);
        } else if (stmt instanceof IfNode) {
            generateIf((IfNode) stmt);
        } else if (stmt instanceof WhileNode) {
            generateWhile((WhileNode) stmt);
        } else if (stmt instanceof ReturnNode) {
            generateReturn((ReturnNode) stmt);
        } else if (stmt instanceof ExprStmtNode) {
            generateExpr(((ExprStmtNode) stmt).getExpr());
        }
    }

    private void generateVarDecl(VarDeclNode varDecl) {
        // Crear temporal para la variable
        Temp varTemp = new Temp(varDecl.getName());
        varMap.put(varDecl.getName(), varTemp);
        
        // Para arrays, podríamos reservar espacio aquí
        if (varDecl.isArray()) {
            // Inicialización de array (simplificado)
            irCode.add(new IRStmt.Move(
                new IRExpr.TempExpr(varTemp),
                new IRExpr.Const("ARRAY[" + varDecl.getArraySize() + "]")
            ));
        }
    }

    private void generateAssign(AssignNode assign) {
        IRExpr value = generateExpr(assign.getExpr());
        
        if (assign.getIndex() != null) {
            // Asignación a array: arr[idx] = value
            IRExpr index = generateExpr(assign.getIndex());
            Temp arrTemp = varMap.get(assign.getId());
            
            // Simplificado: arr[idx] := value
            irCode.add(new IRStmt.Move(
                new IRExpr.Mem(arrTemp + "[" + index.toIR() + "]"),
                value
            ));
        } else {
            // Asignación simple: x = value
            Temp varTemp = varMap.get(assign.getId());
            if (varTemp == null) {
                varTemp = new Temp(assign.getId());
                varMap.put(assign.getId(), varTemp);
            }
            
            irCode.add(new IRStmt.Move(
                new IRExpr.TempExpr(varTemp),
                value
            ));
        }
    }

    private void generateIf(IfNode ifNode) {
        IRExpr condition = generateExpr(ifNode.getCond());
        
        Label thenLabel = new Label();
        Label elseLabel = new Label();
        Label endLabel = new Label();
        
        // Salto condicional
        if (ifNode.getElseBlock() != null) {
            irCode.add(new IRStmt.CJump(condition, thenLabel, elseLabel));
        } else {
            irCode.add(new IRStmt.CJump(condition, thenLabel, endLabel));
        }
        
        // Bloque THEN
        irCode.add(new IRStmt.LabelStmt(thenLabel));
        for (StmtNode stmt : ifNode.getThenBlock().getElements()) {
            generateStmt(stmt);
        }
        irCode.add(new IRStmt.Jump(endLabel));
        
        // Bloque ELSE (si existe)
        if (ifNode.getElseBlock() != null) {
            irCode.add(new IRStmt.LabelStmt(elseLabel));
            for (StmtNode stmt : ifNode.getElseBlock().getElements()) {
                generateStmt(stmt);
            }
        }
        
        // Etiqueta de salida
        irCode.add(new IRStmt.LabelStmt(endLabel));
    }

    private void generateWhile(WhileNode whileNode) {
        Label startLabel = new Label();
        Label bodyLabel = new Label();
        Label endLabel = new Label();
        
        // Inicio del loop
        irCode.add(new IRStmt.LabelStmt(startLabel));
        
        // Evaluar condición
        IRExpr condition = generateExpr(whileNode.getCond());
        irCode.add(new IRStmt.CJump(condition, bodyLabel, endLabel));
        
        // Cuerpo del while
        irCode.add(new IRStmt.LabelStmt(bodyLabel));
        for (StmtNode stmt : whileNode.getBody().getElements()) {
            generateStmt(stmt);
        }
        
        // Volver a evaluar condición
        irCode.add(new IRStmt.Jump(startLabel));
        
        // Salida del loop
        irCode.add(new IRStmt.LabelStmt(endLabel));
    }

    private void generateReturn(ReturnNode returnNode) {
        if (returnNode.getExpr() != null) {
            IRExpr value = generateExpr(returnNode.getExpr());
            irCode.add(new IRStmt.Return(value));
        } else {
            irCode.add(new IRStmt.Return(null));
        }
    }

    private IRExpr generateExpr(ExprNode expr) {
        if (expr instanceof IntNode) {
            return new IRExpr.Const(((IntNode) expr).getValue());
        } else if (expr instanceof FloatNode) {
            return new IRExpr.Const(((FloatNode) expr).getValue());
        } else if (expr instanceof StringNode) {
            return new IRExpr.Const("\"" + ((StringNode) expr).getValue() + "\"");
        } else if (expr instanceof IdNode) {
            String varName = ((IdNode) expr).getName();
            Temp varTemp = varMap.get(varName);
            if (varTemp == null) {
                varTemp = new Temp(varName);
                varMap.put(varName, varTemp);
            }
            return new IRExpr.TempExpr(varTemp);
        } else if (expr instanceof ArrayAccessNode) {
            ArrayAccessNode arrayAccess = (ArrayAccessNode) expr;
            IRExpr index = generateExpr(arrayAccess.getIndex());
            Temp arrTemp = varMap.get(arrayAccess.getId());
            return new IRExpr.Mem(arrTemp + "[" + index.toIR() + "]");
        } else if (expr instanceof BinOpNode) {
            BinOpNode binOp = (BinOpNode) expr;
            IRExpr left = generateExpr(binOp.getLeft());
            IRExpr right = generateExpr(binOp.getRight());
            
            // Crear temporal para el resultado
            Temp resultTemp = new Temp();
            irCode.add(new IRStmt.Move(
                new IRExpr.TempExpr(resultTemp),
                new IRExpr.BinOp(binOp.getOp(), left, right)
            ));
            
            return new IRExpr.TempExpr(resultTemp);
        } else if (expr instanceof UnaryOpNode) {
            UnaryOpNode unaryOp = (UnaryOpNode) expr;
            IRExpr operand = generateExpr(unaryOp.getOperand());
            
            Temp resultTemp = new Temp();
            irCode.add(new IRStmt.Move(
                new IRExpr.TempExpr(resultTemp),
                new IRExpr.UnaryOp(unaryOp.getOp(), operand)
            ));
            
            return new IRExpr.TempExpr(resultTemp);
        } else if (expr instanceof FuncCallNode) {
            FuncCallNode funcCall = (FuncCallNode) expr;
            List<IRExpr> args = new ArrayList<>();
            
            for (ExprNode arg : funcCall.getArgs().getElements()) {
                args.add(generateExpr(arg));
            }
            
            Temp resultTemp = new Temp();
            irCode.add(new IRStmt.Move(
                new IRExpr.TempExpr(resultTemp),
                new IRExpr.Call(funcCall.getName(), args)
            ));
            
            return new IRExpr.TempExpr(resultTemp);
        }
        
        return new IRExpr.Const(0);
    }

    public void printIR() {
        System.out.println("\n=== Codigo Intermedio (IRT) ===");
        for (IRStmt stmt : irCode) {
            System.out.println(stmt.toIR());
        }
        System.out.println("================================\n");
    }
}