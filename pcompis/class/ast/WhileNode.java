package ast;

public class WhileNode extends StmtNode {
    private ExprNode cond;
    private ListNode<StmtNode> body;
    
    public WhileNode(ExprNode cond, ListNode<StmtNode> body) { 
        this.cond = cond; 
        this.body = body; 
    }



    public ExprNode getCond() {
        return cond;
    }

    public ListNode<StmtNode> getBody() {
        return body;
    }


    @Override
    public String toDot(int[] counter) {
        int myId = counter[0]++;
        StringBuilder sb = new StringBuilder();
        sb.append("node").append(myId).append(" [label=\"While\"];\n");
        
        // Condición
        if (cond != null) {
            int condId = counter[0];
            sb.append(cond.toDot(counter));
            sb.append("node").append(myId).append(" -> node").append(condId).append(" [label=\"cond\"];\n");
        }
        
        // Body
        if (body != null && !body.getElements().isEmpty()) {
            int bodyId = counter[0]++;
            sb.append("node").append(bodyId).append(" [label=\"body\"];\n");
            sb.append("node").append(myId).append(" -> node").append(bodyId).append(";\n");
            
            for (StmtNode stmt : body.getElements()) {
                if (stmt != null) {
                    int stmtId = counter[0];
                    sb.append(stmt.toDot(counter));
                    sb.append("node").append(bodyId).append(" -> node").append(stmtId).append(";\n");
                }
            }
        }
        
        return sb.toString();
    }
}