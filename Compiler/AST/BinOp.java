package ast;

public class BinOp extends Expr {
    public String op;    // Operator: "+", "-", "*", "/"
    public Expr left;    // Left operand
    public Expr right;   // Right operand

    public BinOp(String op, Expr left, Expr right) {
        this.op = op;
        this.left = left;
        this.right = right;
    }
}
