package ast;

public class IfNode extends StmtNode {
    private ExprNode cond;
    private ListNode<StmtNode> thenBlock, elseBlock;
    
    public IfNode(ExprNode cond, ListNode<StmtNode> thenB, ListNode<StmtNode> elseB) { 
        this.cond = cond; 
        this.thenBlock = thenB; 
        this.elseBlock = elseB; 
    }


    public ExprNode getCond() {
        return cond;
    }

    public ListNode<StmtNode> getThenBlock() {
        return thenBlock;
    }

    public ListNode<StmtNode> getElseBlock() {
        return elseBlock;
    }



    @Override
    public String toDot(int[] counter) {
        int myId = counter[0]++;
        StringBuilder sb = new StringBuilder();
        sb.append("node").append(myId).append(" [label=\"If\"];\n");
        
        // Condición
        if (cond != null) {
            int condId = counter[0];
            sb.append(cond.toDot(counter));
            sb.append("node").append(myId).append(" -> node").append(condId).append(" [label=\"cond\"];\n");
        }
        
        // Then block
        if (thenBlock != null && !thenBlock.getElements().isEmpty()) {
            int thenId = counter[0]++;
            sb.append("node").append(thenId).append(" [label=\"then\"];\n");
            sb.append("node").append(myId).append(" -> node").append(thenId).append(";\n");
            
            for (StmtNode stmt : thenBlock.getElements()) {
                if (stmt != null) {
                    int stmtId = counter[0];
                    sb.append(stmt.toDot(counter));
                    sb.append("node").append(thenId).append(" -> node").append(stmtId).append(";\n");
                }
            }
        }
        
        // Else block
        if (elseBlock != null && !elseBlock.getElements().isEmpty()) {
            int elseId = counter[0]++;
            sb.append("node").append(elseId).append(" [label=\"else\"];\n");
            sb.append("node").append(myId).append(" -> node").append(elseId).append(";\n");
            
            for (StmtNode stmt : elseBlock.getElements()) {
                if (stmt != null) {
                    int stmtId = counter[0];
                    sb.append(stmt.toDot(counter));
                    sb.append("node").append(elseId).append(" -> node").append(stmtId).append(";\n");
                }
            }
        }
        
        return sb.toString();
    }
}