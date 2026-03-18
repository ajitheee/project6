import java.io.*;
import java.util.*;

public class Parser {
    private final List<String> commands;
    private int currentIndex;
    private String currentCommand;

    public Parser(String filePath) throws IOException {
        commands = new ArrayList<>();
        currentIndex = -1;
        currentCommand = null;

        BufferedReader reader = new BufferedReader(new FileReader(filePath));
        String line;

        while ((line = reader.readLine()) != null) {
            line = removeComments(line).trim();
            if (!line.isEmpty()) {
                commands.add(line);
            }
        }
        reader.close();
    }

    public boolean hasMoreCommands() {
        return currentIndex + 1 < commands.size();
    }

    public void advance() {
        currentIndex++;
        currentCommand = commands.get(currentIndex);
    }

    public String commandType() {
        if (currentCommand.startsWith("@")) {
            return "A_COMMAND";
        } else if (currentCommand.startsWith("(") && currentCommand.endsWith(")")) {
            return "L_COMMAND";
        } else {
            return "C_COMMAND";
        }
    }

    public String symbol() {
        if ("A_COMMAND".equals(commandType())) {
            return currentCommand.substring(1);
        } else if ("L_COMMAND".equals(commandType())) {
            return currentCommand.substring(1, currentCommand.length() - 1);
        }
        return null;
    }

    public String dest() {
        if (!"C_COMMAND".equals(commandType())) {
            return null;
        }

        int eqIndex = currentCommand.indexOf('=');
        if (eqIndex != -1) {
            return currentCommand.substring(0, eqIndex);
        }
        return "null";
    }

    public String comp() {
        if (!"C_COMMAND".equals(commandType())) {
            return null;
        }

        int eqIndex = currentCommand.indexOf('=');
        int semiIndex = currentCommand.indexOf(';');

        int start = (eqIndex == -1) ? 0 : eqIndex + 1;
        int end = (semiIndex == -1) ? currentCommand.length() : semiIndex;

        return currentCommand.substring(start, end);
    }

    public String jump() {
        if (!"C_COMMAND".equals(commandType())) {
            return null;
        }

        int semiIndex = currentCommand.indexOf(';');
        if (semiIndex != -1) {
            return currentCommand.substring(semiIndex + 1);
        }
        return "null";
    }

    public void close() {
        // nothing needed
    }

    private String removeComments(String line) {
        int commentIndex = line.indexOf("//");
        if (commentIndex != -1) {
            return line.substring(0, commentIndex);
        }
        return line;
    }
}