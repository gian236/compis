package irt;

public class IRTFloat extends IRTExpr {
    public double value;

    public IRTFloat(double value) {
        this.value = value;
    }

    @Override
    public void generateCode(CodeGenerator gen) {
        String temp = gen.newTemp();
        gen.emit(temp + " = " + value);
        gen.setLastTemp(temp);
    }
}

