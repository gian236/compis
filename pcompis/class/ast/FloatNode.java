package ast;

public class FloatNode extends ExprNode {
    private float value;

    public FloatNode(float value) {
        this.value = value;
    }

    public float getValue() {
        return value;
    }

    @Override
    public String toDot(int[] counter) {
        int myId = counter[0]++;
        StringBuilder sb = new StringBuilder();
        sb.append("node").append(myId).append(" [label=\"Float: ").append(value).append("\"];\n");
        return sb.toString();
    }
}