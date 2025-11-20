package ast;

public class TypeNode extends ASTNode {
    private String type;

    public TypeNode(String type) {
        this.type = type;
    }


    public String getTypeName() {
        return type;
    }

    @Override
    public String toDot(int[] counter) {
        int myId = counter[0]++;
        StringBuilder sb = new StringBuilder();
        sb.append("node").append(myId).append(" [label=\"Type: ").append(type).append("\"];\n");
        return sb.toString();
    }
}