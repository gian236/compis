package irt;

public class IRTInt extends IRTExpr {
    public int value;

    public IRTInt(int value) {
        this.value = value;
    }

    @Override
    public void generateCode(CodeGenerator gen) {
        String temp = gen.newTemp();
        gen.emit(temp + " = " + value);
        gen.setLastTemp(temp);
    }
}

