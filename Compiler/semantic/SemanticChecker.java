package semantic;

import ast.*;

public class SemanticChecker {
    
    /**
     * Checks the semantic correctness of an expression AST.
     * Ensures that binary operations are only performed between compatible types
     * (int with int, float with float).
     * 
     * @param expr The expression to check
     * @throws SemanticException if a type mismatch is found
     */
    public static void check(Expr expr) throws SemanticException {
        checkExpression(expr);
    }
    
    /**
     * Recursively checks an expression and returns its type.
     * 
     * @param expr The expression to check
     * @return The type of the expression
     * @throws SemanticException if a type mismatch is found
     */
    private static Type checkExpression(Expr expr) throws SemanticException {
        if (expr instanceof IntNum) {
            return Type.INT;
        } else if (expr instanceof FloatNum) {
            return Type.FLOAT;
        } else if (expr instanceof BinOp) {
            BinOp binOp = (BinOp) expr;
            
            // Check left and right operands recursively
            Type leftType = checkExpression(binOp.left);
            Type rightType = checkExpression(binOp.right);
            
            // Ensure both operands have the same type
            if (leftType != rightType) {
                throw new SemanticException(
                    "Type mismatch: Cannot perform operation '" + binOp.op + 
                    "' between " + leftType + " and " + rightType + 
                    ". Operations must be between elements of the same type."
                );
            }
            
            // Return the type of the result (same as operands)
            return leftType;
        } else {
            throw new SemanticException("Unknown expression type: " + expr.getClass().getSimpleName());
        }
    }
}

