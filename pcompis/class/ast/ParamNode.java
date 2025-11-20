package ast;

public class ParamNode extends ASTNode {
    private TypeNode type;
    private String id;
    public ParamNode(TypeNode type, String id){ this.type = type; this.id = id; }


    public TypeNode getType() {
        return type;
    }

    public String getName() {
        return id;
    }


    @Override
    public String toDot(int[] id){
        int myId = id[0]++;
        StringBuilder sb = new StringBuilder();
        sb.append(myId + " [label=\"Param: "+id+"\"];\n");
        sb.append(type.toDot(id));
        sb.append(myId + " -> " + (id[0]-1) + ";\n");
        return sb.toString();
    }
}
