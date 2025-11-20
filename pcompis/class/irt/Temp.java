package irt;

public class Temp {
    private static int counter = 0;
    private String name;

    public Temp() {
        this.name = "t" + counter++;
    }

    public Temp(String name) {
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