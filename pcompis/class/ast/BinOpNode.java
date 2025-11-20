package ast;

public class BinOpNode extends ExprNode {
    private String op;
    private ExprNode left, right;

    public BinOpNode(String op, ExprNode left, ExprNode right) {
        this.op = op;
        this.left = left;
        this.right = right;
    }

    public String getOp() {
        return op;
    }

    public ExprNode getLeft() {
        return left;
    }

    public ExprNode getRight() {
        return right;
    }


    @Override
    public String toDot(int[] counter) {
        int myId = counter[0]++;
        StringBuilder sb = new StringBuilder();
        sb.append("node").append(myId).append(" [label=\"").append(op).append("\"];\n");
        
        // Left operand
        if (left != null) {
            int leftId = counter[0]; // Capturar ID ANTES
            sb.append(left.toDot(counter));
            sb.append("node").append(myId).append(" -> node").append(leftId).append(";\n");
        }
        
        // Right operand
        if (right != null) {
            int rightId = counter[0]; // Capturar ID ANTES
            sb.append(right.toDot(counter));
            sb.append("node").append(myId).append(" -> node").append(rightId).append(";\n");
        }
        
        return sb.toString();
    }
}