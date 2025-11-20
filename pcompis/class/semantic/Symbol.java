package semantic;

public class Symbol {
    private String name;
    private String type;  // "int", "float", "void"
    private String kind;  // "var", "func", "param", "array"
    private Integer arraySize;  // null si no es array
    private int scope;  // nivel de scope (0 = global, 1+ = local)

    public Symbol(String name, String type, String kind, int scope) {
        this.name = name;
        this.type = type;
        this.kind = kind;
        this.scope = scope;
        this.arraySize = null;
    }

    public Symbol(String name, String type, String kind, int scope, Integer arraySize) {
        this.name = name;
        this.type = type;
        this.kind = kind;
        this.scope = scope;
        this.arraySize = arraySize;
    }

    public String getName() { return name; }
    public String getType() { return type; }
    public String getKind() { return kind; }
    public int getScope() { return scope; }
    public Integer getArraySize() { return arraySize; }
    public boolean isArray() { return arraySize != null; }

    @Override
    public String toString() {
        String info = name + " : " + type + " (" + kind;
        if (isArray()) info += "[" + arraySize + "]";
        info += ", scope=" + scope + ")";
        return info;
    }
}