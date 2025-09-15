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
            File file = new File(filename);
            Scanner scanner = new Scanner(file);


            int braceDepth = 0; // Track open/close braces across lines


            System.out.println("Lexeme\t\tToken");
            System.out.println();


            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();


                // Preprocess: insert spaces around symbols
                line = line.replace("(", " ( ")
                        .replace(")", " ) ")
                        .replace("{", " { ")
                        .replace("}", " } ")
                        .replace(";", " ; ")
                        .replace("+", " + ")
                        .replace("=", " = ");


                // Keep "<=" together
                line = line.replace("<  =", "<=");


                // Tokenize by whitespace
                String[] parts = line.split("\\s+");


                // Count braces across the whole file
                for (String word : parts) {
                    if (word.equals("{")) braceDepth++;
                    if (word.equals("}")) braceDepth--;
                }


                // Check for function start if line begins with "void"
                if (parts.length > 0 && parts[0].equals("void")) {
                    checkFunctionStart(parts);
                }


                // Lexical classification
                for (String word : parts) {
                    if (word.isBlank()) continue;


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




            // After scanning entire file, check brace balance
            if (braceDepth != 0) {
                System.out.println("ERROR: Unbalanced braces in function(s).");
            }


        } catch (FileNotFoundException e) {
            System.out.println("File not found!");
        }
    }


    private void checkFunctionStart(String[] tokens) {
        // Must start with "void"
        if (!tokens[0].equals("void")) {
            System.out.println("ERROR: Function must start with 'void'.");
            return;
        }


        // Must have at least "void name ( ) {"
        if (tokens.length < 5) {
            System.out.println("ERROR: Incomplete function declaration.");
            return;
        }


        // Check function name
        if (!tokens[1].matches("[a-zA-Z]+[a-zA-Z0-9]*")) {
            System.out.println("ERROR: Missing or invalid function name.");
        }


        // Find the closing parenthesis
        int closingParenIndex = -1;
        for (int i = 2; i < tokens.length; i++) {
            if (tokens[i].equals(")")) {
                closingParenIndex = i;
                break;
            }
        }


        if (closingParenIndex == -1) {
            System.out.println("ERROR: Missing closing ')' in function header.");
        } else if (closingParenIndex != 3) {
            // Parameters must be empty
            System.out.println("ERROR: Function parameters must be empty ().");
        }


        // Look for opening brace after the ")"
        boolean hasOpeningBrace = false;
        for (int i = closingParenIndex + 1; i < tokens.length; i++) {
            if (tokens[i].equals("{")) {
                hasOpeningBrace = true;
                break;
            }
        }
        if (!hasOpeningBrace) {
            System.out.println("ERROR: Missing opening '{' after function header.");
        }
    }
}
