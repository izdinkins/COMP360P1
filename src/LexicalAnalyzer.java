import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;


public class LexicalAnalyzer {


    // Define sets for Keywords, Constants, and Symbols
    static Set<String> keywords = new HashSet<>(Arrays.asList("int", "while", "void"));
    static Set<String> constants = new HashSet<>(Arrays.asList("20", "100"));
    static Set<String> symbols = new HashSet<>(Arrays.asList("(", ")", "{", "}", "=", ";", "+", "<="));


    public void readFile(String filename) {
        try {
            // Read in the file
            File file = new File(filename);
            Scanner scanner = new Scanner(file);


            System.out.println("Lexeme\t\tToken");
            System.out.println();


            // Read the file line by line
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();


                // Insert spaces around symbols so they don't stick to words
                line = line.replace("(", " ( ")
                        .replace(")", " ) ")
                        .replace("{", " { ")
                        .replace("}", " } ")
                        .replace(";", " ; ")
                        .replace("+", " + ")
                        .replace("=", " = ");


                // Special case: keep "<=" together
                line = line.replace("<  =", "<=");


                // Split line by whitespace
                String[] parts = line.split("\\s+");


                // For each word in the array (and skip empty words)
                for (String word : parts) {
                    if (word.isBlank()) continue; // skip empty pieces


                    if (keywords.contains(word)) {
                        System.out.printf("%-10s %s%n", word, "KEYWORD");
                    } else if (constants.contains(word)) {
                        System.out.printf("%-10s %s%n", word, "CONST");
                    } else if (symbols.contains(word)) {
                        System.out.printf("%-10s %s%n", word, "SYMBOL");
                    } else if (word.matches("[a-zA-Z]+[a-zA-Z0-9]*")) {
                        System.out.printf("%-10s %s%n", word, "IDENT");
                    } else {
                        System.out.printf("%-10s %s%n", word, "UNKNOWN");
                    }


                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("File not found!");
        }
    }
}

