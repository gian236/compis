package ast;

public class IdNode extends ExprNode {
    private String name;

    public IdNode(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toDot(int[] counter) {
        int myId = counter[0]++;
        StringBuilder sb = new StringBuilder();
        // CORRECCIÓN: usar this.name
        sb.append("node").append(myId).append(" [label=\"ID: ").append(this.name).append("\"];\n");
        return sb.toString();
    }
}