import java.io.*;
import java.util.*;

public class Assembler {

    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Usage: java Assembler file.asm");
            return;
        }

        String inputPath = args[0];
        if (!inputPath.endsWith(".asm")) {
            System.out.println("Input file must be a .asm file");
            return;
        }

        String outputPath = inputPath.substring(0, inputPath.lastIndexOf('.')) + ".hack";

        try {
            assemble(inputPath, outputPath);
            System.out.println("Assembly completed: " + outputPath);
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void assemble(String inputPath, String outputPath) throws IOException {
        SymbolTable symbolTable = new SymbolTable();

        // Pass 1: record labels
        Parser parser1 = new Parser(inputPath);
        int romAddress = 0;

        while (parser1.hasMoreCommands()) {
            parser1.advance();
            String type = parser1.commandType();

            if ("L_COMMAND".equals(type)) {
                String symbol = parser1.symbol();
                if (!symbolTable.contains(symbol)) {
                    symbolTable.addEntry(symbol, romAddress);
                }
            } else {
                romAddress++;
            }
        }
        parser1.close();

        // Pass 2: translate
        Parser parser2 = new Parser(inputPath);
        BufferedWriter writer = new BufferedWriter(new FileWriter(outputPath));
        int ramAddress = 16;

        while (parser2.hasMoreCommands()) {
            parser2.advance();
            String type = parser2.commandType();

            if ("A_COMMAND".equals(type)) {
                String symbol = parser2.symbol();
                int address;

                if (isNumber(symbol)) {
                    address = Integer.parseInt(symbol);
                } else {
                    if (!symbolTable.contains(symbol)) {
                        symbolTable.addEntry(symbol, ramAddress);
                        ramAddress++;
                    }
                    address = symbolTable.getAddress(symbol);
                }

                String binary = "0" + to15BitBinary(address);
                writer.write(binary);
                writer.newLine();

            } else if ("C_COMMAND".equals(type)) {
                String comp = Code.comp(parser2.comp());
                String dest = Code.dest(parser2.dest());
                String jump = Code.jump(parser2.jump());

                String binary = "111" + comp + dest + jump;
                writer.write(binary);
                writer.newLine();
            }
        }

        parser2.close();
        writer.close();
    }

    private static boolean isNumber(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
                return false;
            }
        }
        return !s.isEmpty();
    }

    private static String to15BitBinary(int value) {
        String binary = Integer.toBinaryString(value);
        while (binary.length() < 15) {
            binary = "0" + binary;
        }
        return binary;
    }
}