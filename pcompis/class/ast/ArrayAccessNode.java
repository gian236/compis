package ast;

public class ArrayAccessNode extends ExprNode {
    private String id; private ExprNode index;
    public ArrayAccessNode(String id, ExprNode index){ this.id=id; this.index=index; }
    
    public String getId() {
        return id;
    }

    public ExprNode getIndex() {
        return index;
    }
    
    @Override
    public String toDot(int[] id){
        int myId=id[0]++; StringBuilder sb=new StringBuilder();
        sb.append(myId+" [label=\"ArrayAccess: "+id+"\"];\n");
        sb.append(index.toDot(id)); sb.append(myId+" -> "+(id[0]-1)+";\n");
        return sb.toString();
    }
}
