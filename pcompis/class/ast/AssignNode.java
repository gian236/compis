package ast;

public class AssignNode extends StmtNode {
    private String id;
    private ExprNode index;
    private ExprNode expr;
    
    public AssignNode(String id, ExprNode expr) { 
        this.id = id; 
        this.expr = expr; 
    }
    
    public AssignNode(String id, ExprNode index, ExprNode expr) { 
        this(id, expr); 
        this.index = index; 
    }


    public String getId() {
        return id;
    }

    public ExprNode getIndex() {
        return index;
    }

    public ExprNode getExpr() {
        return expr;
    }

    @Override
    public String toDot(int[] counter) {
        int myId = counter[0]++;
        String label = (index == null) ? "Assign: " + this.id : "AssignArr: " + this.id;
        StringBuilder sb = new StringBuilder();
        sb.append("node").append(myId).append(" [label=\"").append(label).append("\"];\n");
        
        // Index (si es array)
        if (index != null) {
            int indexId = counter[0]; // Capturar ID ANTES
            sb.append(index.toDot(counter)); 
            sb.append("node").append(myId).append(" -> node").append(indexId).append(";\n"); 
        }
        
        // Expression
        if (expr != null) {
            int exprId = counter[0]; // Capturar ID ANTES
            sb.append(expr.toDot(counter));
            sb.append("node").append(myId).append(" -> node").append(exprId).append(";\n");
        }
        
        return sb.toString();
    }
}