package irt;

public abstract class IRExpr extends IRNode {
    
    // Constante
    public static class Const extends IRExpr {
        private Object value;
        
        public Const(Object value) {
            this.value = value;
        }
        
        @Override
        public String toIR() {
            return value.toString();
        }
    }
    
    // Variable temporal
    public static class TempExpr extends IRExpr {
        private Temp temp;
        
        public TempExpr(Temp temp) {
            this.temp = temp;
        }
        
        public Temp getTemp() {
            return temp;
        }
        
        @Override
        public String toIR() {
            return temp.toString();
        }
    }
    
    // Operación binaria
    public static class BinOp extends IRExpr {
        private String op;
        private IRExpr left;
        private IRExpr right;
        
        public BinOp(String op, IRExpr left, IRExpr right) {
            this.op = op;
            this.left = left;
            this.right = right;
        }
        
        @Override
        public String toIR() {
            return "(" + left.toIR() + " " + op + " " + right.toIR() + ")";
        }
    }
    
    // Operación unaria
    public static class UnaryOp extends IRExpr {
        private String op;
        private IRExpr operand;
        
        public UnaryOp(String op, IRExpr operand) {
            this.op = op;
            this.operand = operand;
        }
        
        @Override
        public String toIR() {
            return "(" + op + " " + operand.toIR() + ")";
        }
    }
    
    // Acceso a memoria (para variables y arrays)
    public static class Mem extends IRExpr {
        private String location;
        
        public Mem(String location) {
            this.location = location;
        }
        
        @Override
        public String toIR() {
            return "MEM[" + location + "]";
        }
    }
    
    // Llamada a función
    public static class Call extends IRExpr {
        private String funcName;
        private java.util.List<IRExpr> args;
        
        public Call(String funcName, java.util.List<IRExpr> args) {
            this.funcName = funcName;
            this.args = args;
        }
        
        @Override
        public String toIR() {
            StringBuilder sb = new StringBuilder();
            sb.append("CALL ").append(funcName).append("(");
            for (int i = 0; i < args.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(args.get(i).toIR());
            }
            sb.append(")");
            return sb.toString();
        }
    }
}