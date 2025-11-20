package ast;

public class ExprStmtNode extends StmtNode {
    private ExprNode expr;

    public ExprStmtNode(ExprNode expr) {
        this.expr = expr;
    }

    public ExprNode getExpr() {
        return expr;
    }


    @Override
    public String toDot(int[] counter) {
        int myId = counter[0]++;
        StringBuilder sb = new StringBuilder();
        sb.append("node").append(myId).append(" [label=\"ExprStmt\"];\n");
        
        if (expr != null) {
            int exprId = counter[0];
            sb.append(expr.toDot(counter));
            sb.append("node").append(myId).append(" -> node").append(exprId).append(";\n");
        }
        
        return sb.toString();
    }
}