package semantic;

public class SemanticError extends Exception {
    private int line;
    private int column;

    public SemanticError(String message) {
        super(message);
        this.line = -1;
        this.column = -1;
    }

    public SemanticError(String message, int line, int column) {
        super(message);
        this.line = line;
        this.column = column;
    }

    @Override
    public String toString() {
        if (line >= 0) {
            return "Error semántico en línea " + line + ", columna " + column + ": " + getMessage();
        }
        return "Error semántico: " + getMessage();
    }
}