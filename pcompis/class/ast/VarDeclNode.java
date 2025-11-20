package ast;

public class VarDeclNode extends DeclNode {  // CAMBIO: vuelve a extender DeclNode
    private TypeNode type;
    private String id;
    private Integer arraySize;

    public VarDeclNode(TypeNode type, String id) {
        this.type = type;
        this.id = id;
        this.arraySize = null;
    }

    public VarDeclNode(TypeNode type, String id, Integer arraySize) {
        this.type = type;
        this.id = id;
        this.arraySize = arraySize;
    }


    public TypeNode getType() {
        return type;
    }

    public String getName() {
        return id;
    }

    public Integer getArraySize() {
        return arraySize;
    }

    public boolean isArray() {
        return arraySize != null;
    }


    @Override
    public String toDot(int[] counter) {
        int myId = counter[0]++;
        StringBuilder sb = new StringBuilder();
        
        String label = arraySize != null ? 
            "VarDecl: " + id + "[" + arraySize + "]" : 
            "VarDecl: " + id;
        
        sb.append("node").append(myId).append(" [label=\"").append(label).append("\"];\n");
        
        if (type != null) {
            int typeId = counter[0];
            sb.append(type.toDot(counter));
            sb.append("node").append(myId).append(" -> node").append(typeId).append(";\n");
        }
        
        return sb.toString();
    }
}