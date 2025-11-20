package irt;

public class Label {
    private static int counter = 0;
    private String name;

    public Label() {
        this.name = "L" + counter++;
    }

    public Label(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }

    public static void reset() {
        counter = 0;
    }
}