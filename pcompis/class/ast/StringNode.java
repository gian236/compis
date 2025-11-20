package ast;

public class StringNode extends ExprNode {
    private String value;

    public StringNode(String value) {
        this.value = value;
    }


    public String getValue() {
        return value;
    }

    @Override
    public String toDot(int[] counter) {
        int myId = counter[0]++;
        StringBuilder sb = new StringBuilder();
        // Escapar comillas en el string
        String escaped = value.replace("\"", "\\\"");
        sb.append("node").append(myId).append(" [label=\"String: ").append(escaped).append("\"];\n");
        return sb.toString();
    }
}