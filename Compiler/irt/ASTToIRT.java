package irt;

import ast.*;

/**
 * Converts AST nodes to IRT (Intermediate Representation Tree) nodes.
 */
public class ASTToIRT {
    
    /**
     * Converts an AST expression to an IRT expression.
     * 
     * @param expr The AST expression to convert
     * @return The corresponding IRT expression
     */
    public static IRTExpr convert(Expr expr) {
        if (expr instanceof IntNum) {
            IntNum intNum = (IntNum) expr;
            return new IRTInt(intNum.value);
        } else if (expr instanceof FloatNum) {
            FloatNum floatNum = (FloatNum) expr;
            return new IRTFloat(floatNum.value);
        } else if (expr instanceof BinOp) {
            BinOp binOp = (BinOp) expr;
            IRTExpr left = convert(binOp.left);
            IRTExpr right = convert(binOp.right);
            return new IRTBinOp(binOp.op, left, right);
        } else {
            throw new RuntimeException("Unknown expression type: " + expr.getClass().getSimpleName());
        }
    }
}

