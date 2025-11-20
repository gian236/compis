package ast;

public class ProgramNode extends ASTNode {
    private ListNode<DeclNode> decls;

    public ProgramNode(ListNode<DeclNode> decls) {
        this.decls = decls;
    }

    
    public ListNode<DeclNode> getDecls() {
        return decls;
    }

    @Override
    public String toDot(int[] counter) {
        int myId = counter[0]++;
        StringBuilder sb = new StringBuilder();
        sb.append("node").append(myId).append(" [label=\"Program\"];\n");
        
        if (decls != null) {
            for (DeclNode d : decls.getElements()) {
                if (d != null) {
                    int declId = counter[0]; // Capturar ID ANTES
                    sb.append(d.toDot(counter));
                    sb.append("node").append(myId).append(" -> node").append(declId).append(";\n");
                }
            }
        }
        
        return sb.toString();
    }
}