package compiler;
import scanner.Scanner;
import java.io.FileReader;

public class Main {
    public static void main(String[] args) throws Exception {
        if(args.length == 0) {
            System.out.println("Uso: java compiler.Main archivo.minic");
            return;
        }1

        Scanner scanner = new Scanner(new FileReader(args[0]));
        String token;

        while ((token = scanner.nextToken()) != null) {
            System.out.println(token);
        }
    }
}
