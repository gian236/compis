package ast;

public class IntNode extends ExprNode {
    private int value;

    public IntNode(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    @Override
    public String toDot(int[] counter) {
        int myId = counter[0]++;
        StringBuilder sb = new StringBuilder();
        sb.append("node").append(myId).append(" [label=\"Int: ").append(value).append("\"];\n");
        return sb.toString();
    }
}