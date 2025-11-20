package ast;

public class FuncDeclNode extends DeclNode {
    private TypeNode type;
    private String name;
    private ListNode<ParamNode> params;
    private ListNode<StmtNode> body;

    public FuncDeclNode(TypeNode type, String name, ListNode<ParamNode> params, ListNode<StmtNode> body) {
        this.type = type;
        this.name = name;
        this.params = params;
        this.body = body;
    }

    public TypeNode getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public ListNode<ParamNode> getParams() {
        return params;
    }

    public ListNode<StmtNode> getBody() {
        return body;
    }

    @Override
    public String toDot(int[] counter) {
        int myId = counter[0]++;
        StringBuilder sb = new StringBuilder();
        
        sb.append("node").append(myId).append(" [label=\"Func: ").append(this.name).append("\"];\n");
        
        // Tipo de retorno
        if (type != null) {
            int typeId = counter[0];
            sb.append(type.toDot(counter));
            sb.append("node").append(myId).append(" -> node").append(typeId).append(";\n");
        }
        
        // Parámetros
        if (params != null && !params.getElements().isEmpty()) {
            int paramsId = counter[0]++;
            sb.append("node").append(paramsId).append(" [label=\"params\"];\n");
            sb.append("node").append(myId).append(" -> node").append(paramsId).append(";\n");
            
            for (ParamNode param : params.getElements()) {
                if (param != null) {
                    int paramId = counter[0];
                    sb.append(param.toDot(counter));
                    sb.append("node").append(paramsId).append(" -> node").append(paramId).append(";\n");
                }
            }
        }
        
        // Cuerpo - CORRECCIÓN: conectar cada statement al nodo body
        if (body != null && !body.getElements().isEmpty()) {
            int bodyId = counter[0]++;
            sb.append("node").append(bodyId).append(" [label=\"body\"];\n");
            sb.append("node").append(myId).append(" -> node").append(bodyId).append(";\n");
            
            for (StmtNode stmt : body.getElements()) {
                if (stmt != null) {
                    int stmtId = counter[0];
                    sb.append(stmt.toDot(counter));
                    sb.append("node").append(bodyId).append(" -> node").append(stmtId).append(";\n");
                }
            }
        }
        
        return sb.toString();
    }
}