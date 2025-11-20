package ast;

public class FuncCallNode extends ExprNode {
    private String id;
    private ListNode<ExprNode> args;
    
    public FuncCallNode(String id, ListNode<ExprNode> args) { 
        this.id = id; 
        this.args = args; 
    }
    
    // GETTER CORREGIDO
    public String getName() {
        return id;  // Cambiar 'name' por 'id'
    }

    public ListNode<ExprNode> getArgs() {
        return args;
    }
    
    @Override
    public String toDot(int[] counter) {  // Renombrar parámetro de 'id' a 'counter'
        int myId = counter[0]++;
        StringBuilder sb = new StringBuilder();
        
        // Usar this.id para referirse al nombre de la función
        sb.append("node").append(myId).append(" [label=\"Call: ").append(this.id).append("\"];\n");
        
        if (args != null && !args.getElements().isEmpty()) {
            int argsId = counter[0]++;
            sb.append("node").append(argsId).append(" [label=\"args\"];\n");
            sb.append("node").append(myId).append(" -> node").append(argsId).append(";\n");
            
            for (ExprNode arg : args.getElements()) {
                if (arg != null) {
                    int argId = counter[0];
                    sb.append(arg.toDot(counter));
                    sb.append("node").append(argsId).append(" -> node").append(argId).append(";\n");
                }
            }
        }
        
        return sb.toString();
    }
}