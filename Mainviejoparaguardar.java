/* Main.java */
package compiler;

import java.io.*;
import lexer.Lexer;

public class Main {
    public static void main(String[] args) {
        try {
            // Read input from command line argument or standard input
            Reader reader;
            if (args.length > 0) {
                reader = new FileReader(args[0]);
            } else {
                System.out.println("Enter expression:");
                BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
                String input = br.readLine();
                reader = new StringReader(input);
            }

            Lexer lexer = new Lexer(reader);
            int token;
            while ((token = lexer.yylex()) != -1) {
                // Tokens are printed by the lexer action code
                // No additional processing needed here
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}