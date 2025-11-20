package codegen;

import irt.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Generates 24-bit machine code instructions for the calculator architecture.
 * 
 * This class traverses the IRT (Intermediate Representation Tree) and generates
 * machine code. The IRT classes are kept as pure data structures - all code
 * generation logic is contained here.
 * 
 * Instruction Format (24 bits):
 * - M1: bits 23-22 (2 bits) - always 11
 * - D1: bits 21-19 (3 bits) - destination register selector (000-111, R0-R7)
 * - M2: bits 18-16 (3 bits) - first operand register (000-111, R0-R7)
 * - M3: bits 15-13 (3 bits) - second operand register (000-111, R0-R7)
 * - M4: bits 12-10 (3 bits) - operation selector
 *   - 000 = immediate number
 *   - 001 = sum (+)
 *   - 010 = sub (-)
 *   - 011 = mult (*)
 *   - 100 = div (/)
 * - Number: bits 9-0 (10 bits) - immediate value
 */
public class MachineCodeGenerator {
    private List<String> instructions; // List of hex instruction strings
    private int nextRegister; // Next available register (0-7)
    private Map<String, Integer> tempToRegister; // Maps temp variables to registers
    private int tempCounter; // Counter for unique temporary names
    private boolean[] registerUsed; // Tracks which registers are currently in use
    
    // M4 operation codes (bits 12-10)
    private static final int OP_IMMEDIATE = 0; // 000 - immediate number
    private static final int OP_ADD = 1;       // 001 - sum
    private static final int OP_SUB = 2;       // 010 - sub
    private static final int OP_MUL = 3;       // 011 - mult
    private static final int OP_DIV = 4;       // 100 - div
    
    // M1 value (always 11)
    private static final int M1_VALUE = 3; // 11 (binary)
    
    public MachineCodeGenerator() {
        instructions = new ArrayList<>();
        nextRegister = 0;
        tempToRegister = new HashMap<>();
        tempCounter = 0;
        registerUsed = new boolean[8]; // 8 registers R0-R7
    }
    
    /**
     * Allocates a register for a temporary variable.
     * Returns the register number (0-7).
     * Tries to reuse registers that are no longer in use.
     */
    public int allocateRegister(String temp) {
        // First, try to find an unused register
        for (int i = 0; i < 8; i++) {
            if (!registerUsed[i]) {
                registerUsed[i] = true;
                tempToRegister.put(temp, i);
                return i;
            }
        }
        
        // If all registers are used, allocate the next one
        if (nextRegister >= 8) {
            throw new RuntimeException("Out of registers! Only 8 registers (R0-R7) available.");
        }
        
        int reg = nextRegister++;
        registerUsed[reg] = true;
        tempToRegister.put(temp, reg);
        return reg;
    }
    
    /**
     * Marks a register as free (no longer in use).
     * This allows the register to be reused.
     */
    private void freeRegister(int reg) {
        if (reg >= 0 && reg < 8) {
            registerUsed[reg] = false;
        }
    }
    
    /**
     * Allocates a new unique register for an immediate value.
     * Each immediate value gets its own register, even if the value is the same.
     */
    private int allocateRegisterForImmediate() {
        String uniqueKey = "imm_" + tempCounter++;
        return allocateRegister(uniqueKey);
    }
    
    /**
     * Gets the register assigned to a temporary variable.
     */
    public int getRegister(String temp) {
        Integer reg = tempToRegister.get(temp);
        if (reg == null) {
            throw new RuntimeException("No register allocated for temp: " + temp);
        }
        return reg;
    }
    
    /**
     * Generates an instruction to load an immediate value into a register.
     * Format: M1=11, D1=register, M2=xxx, M3=xxx, M4=000, Number=value
     * Example: Load 5 to R2 -> d00005
     */
    public void emitLoadImmediate(int value, int destRegister) {
        // Check immediate value fits in 10 bits
        if (value < 0 || value > 1023) {
            throw new RuntimeException("Immediate value " + value + " out of range (0-1023)");
        }
        
        // Build 24-bit instruction
        int instruction = 0;
        
        // M1: bits 23-22 = 11
        instruction |= (M1_VALUE << 22);
        
        // D1: bits 21-19 = destination register
        instruction |= (destRegister << 19);
        
        // M2: bits 18-16 = 000 (don't care for immediate load)
        // M3: bits 15-13 = 000 (don't care for immediate load)
        
        // M4: bits 12-10 = 000 (immediate number)
        instruction |= (OP_IMMEDIATE << 10);
        
        // Number: bits 9-0 = immediate value
        instruction |= value;
        
        instructions.add(formatInstruction(instruction));
    }
    
    /**
     * Generates an instruction for a binary operation.
     * Format: M1=11, D1=dest, M2=op1, M3=op2, M4=operation, Number=xxxx
     * Example: R2 = R0 + R1 -> d02400
     */
    public void emitBinaryOperation(String op, int op1Register, int op2Register, int destRegister) {
        int opCode = getOperationCode(op);
        
        // Build 24-bit instruction
        int instruction = 0;
        
        // M1: bits 23-22 = 11
        instruction |= (M1_VALUE << 22);
        
        // D1: bits 21-19 = destination register
        instruction |= (destRegister << 19);
        
        // M2: bits 18-16 = first operand register
        instruction |= (op1Register << 16);
        
        // M3: bits 15-13 = second operand register
        instruction |= (op2Register << 13);
        
        // M4: bits 12-10 = operation code
        instruction |= (opCode << 10);
        
        // Number: bits 9-0 = 0000000000 (don't care)
        
        instructions.add(formatInstruction(instruction));
    }
    
    /**
     * Maps operator string to operation code.
     */
    private int getOperationCode(String op) {
        switch (op) {
            case "+":
                return OP_ADD;
            case "-":
                return OP_SUB;
            case "*":
                return OP_MUL;
            case "/":
                return OP_DIV;
            default:
                throw new RuntimeException("Unknown operator: " + op);
        }
    }
    
    /**
     * Formats a 24-bit instruction as a 6-character hex string.
     */
    private String formatInstruction(int instruction) {
        // Ensure we only use the lower 24 bits
        instruction &= 0xFFFFFF;
        return String.format("%06x", instruction);
    }
    
    /**
     * Returns the list of generated instructions.
     */
    public List<String> getInstructions() {
        return instructions;
    }
    
    /**
     * Returns the instructions in the file format:
     * v2.0 raw
     * 000000 instruction1 instruction2 ...
     * 
     * @return Formatted string with all instructions
     */
    public String getInstructionsAsFileFormat() {
        StringBuilder sb = new StringBuilder();
        sb.append("v2.0 raw\n");
        sb.append("000000");
        for (String instruction : instructions) {
            sb.append(" ").append(instruction);
        }
        sb.append("\n");
        return sb.toString();
    }
    
    /**
     * Returns the register number for the last computed value.
     */
    public int getLastRegister() {
        if (nextRegister == 0) {
            throw new RuntimeException("No registers allocated yet");
        }
        return nextRegister - 1;
    }
    
    /**
     * Resets the code generator (for testing or reuse).
     */
    public void reset() {
        instructions.clear();
        nextRegister = 0;
        tempToRegister.clear();
        tempCounter = 0;
        registerUsed = new boolean[8];
    }
    
    /**
     * Generates machine code for an IRT expression.
     * This is the main entry point for code generation.
     * 
     * @param expr The IRT expression to generate code for
     * @return The register number containing the result
     */
    public int generateCode(IRTExpr expr) {
        return generateCodeRecursive(expr);
    }
    
    /**
     * Recursively generates machine code for an IRT expression.
     * This method traverses the IRT tree and generates instructions.
     * 
     * @param expr The IRT expression to generate code for
     * @return The register number containing the result
     */
    private int generateCodeRecursive(IRTExpr expr) {
        if (expr instanceof IRTInt) {
            IRTInt intExpr = (IRTInt) expr;
            int reg = allocateRegisterForImmediate();
            emitLoadImmediate(intExpr.value, reg);
            return reg;
        } else if (expr instanceof IRTFloat) {
            IRTFloat floatExpr = (IRTFloat) expr;
            // Architecture may only support integers, so truncate to int
            int intValue = (int) floatExpr.value;
            int reg = allocateRegisterForImmediate();
            emitLoadImmediate(intValue, reg);
            return reg;
        } else if (expr instanceof IRTBinOp) {
            IRTBinOp binOp = (IRTBinOp) expr;
            // Generate code for left operand
            int leftReg = generateCodeRecursive(binOp.left);
            // Generate code for right operand
            int rightReg = generateCodeRecursive(binOp.right);
            // Allocate register for result
            int resultReg = allocateRegister("result_" + tempCounter++);
            // Emit binary operation instruction
            emitBinaryOperation(binOp.op, leftReg, rightReg, resultReg);
            // Free the operand registers since they're no longer needed
            // (their values have been consumed in the operation)
            freeRegister(leftReg);
            freeRegister(rightReg);
            return resultReg;
        } else {
            throw new RuntimeException("Unknown IRT expression type: " + expr.getClass().getSimpleName());
        }
    }
}

