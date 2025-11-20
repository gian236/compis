package irt;

import java.util.List;

public abstract class IRStmt extends IRNode {
    
    // Movimiento (asignación)
    public static class Move extends IRStmt {
        private IRExpr dest;
        private IRExpr src;
        
        public Move(IRExpr dest, IRExpr src) {
            this.dest = dest;
            this.src = src;
        }
        
        @Override
        public String toIR() {
            return dest.toIR() + " := " + src.toIR();
        }
    }
    
    // Etiqueta
    public static class LabelStmt extends IRStmt {
        private Label label;
        
        public LabelStmt(Label label) {
            this.label = label;
        }
        
        public Label getLabel() {
            return label;
        }
        
        @Override
        public String toIR() {
            return label.toString() + ":";
        }
    }
    
    // Salto incondicional
    public static class Jump extends IRStmt {
        private Label target;
        
        public Jump(Label target) {
            this.target = target;
        }
        
        @Override
        public String toIR() {
            return "GOTO " + target.toString();
        }
    }
    
    // Salto condicional
    public static class CJump extends IRStmt {
        private IRExpr condition;
        private Label trueLabel;
        private Label falseLabel;
        
        public CJump(IRExpr condition, Label trueLabel, Label falseLabel) {
            this.condition = condition;
            this.trueLabel = trueLabel;
            this.falseLabel = falseLabel;
        }
        
        @Override
        public String toIR() {
            return "IF " + condition.toIR() + " GOTO " + trueLabel + " ELSE GOTO " + falseLabel;
        }
    }
    
    // Secuencia de statements
    public static class Seq extends IRStmt {
        private List<IRStmt> stmts;
        
        public Seq(List<IRStmt> stmts) {
            this.stmts = stmts;
        }
        
        public List<IRStmt> getStmts() {
            return stmts;
        }
        
        @Override
        public String toIR() {
            StringBuilder sb = new StringBuilder();
            for (IRStmt stmt : stmts) {
                sb.append(stmt.toIR()).append("\n");
            }
            return sb.toString();
        }
    }
    
    // Expression statement (evaluar sin guardar resultado)
    public static class Exp extends IRStmt {
        private IRExpr expr;
        
        public Exp(IRExpr expr) {
            this.expr = expr;
        }
        
        @Override
        public String toIR() {
            return expr.toIR();
        }
    }
    
    // Return
    public static class Return extends IRStmt {
        private IRExpr value;
        
        public Return(IRExpr value) {
            this.value = value;
        }
        
        @Override
        public String toIR() {
            if (value != null) {
                return "RETURN " + value.toIR();
            }
            return "RETURN";
        }
    }
}