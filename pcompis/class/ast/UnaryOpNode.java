package ast;

public class UnaryOpNode extends ExprNode {
    private String op;
    private ExprNode operand;

    public UnaryOpNode(String op, ExprNode operand) {
        this.op = op;
        this.operand = operand;
    }

    public String getOp() {
        return op;
    }

    public ExprNode getOperand() {
        return operand;
    }


    @Override
    public String toDot(int[] counter) {
        int myId = counter[0]++;
        StringBuilder sb = new StringBuilder();
        sb.append("node").append(myId).append(" [label=\"").append(op).append("\"];\n");
        
        if (operand != null) {
            int operandId = counter[0];
            sb.append(operand.toDot(counter));
            sb.append("node").append(myId).append(" -> node").append(operandId).append(";\n");
        }
        
        return sb.toString();
    }
}