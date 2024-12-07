import java.io.BufferedReader;
import java.io.FileReader;
import java.io.PrintWriter;
import java.util.ArrayList;

public class Constant {
    public static final String SPLITTER = "␞";
    public static final String ARRAY_SPLITTER = "␞";
    public static final String USER_DB_FILEPATH = "Files/users.txt";
    public static final String MESSAGE_DB_FILEPATH = "Files/messages.txt";

    public static void replaceUserCharacter(String path, char oldCharacter, char newCharacter) {
        ArrayList<String> newLines = new ArrayList<>();
        try (BufferedReader bf = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = bf.readLine()) != null) {
                System.out.println(line);
                newLines.add(line.replace(oldCharacter, newCharacter));
            }
            System.out.println(newLines);

        } catch (Exception e) {
            e.printStackTrace();
        }
        try (PrintWriter pw = new PrintWriter(path)) {
            for (String l : newLines) {
                pw.write(l + "\n");
                pw.flush();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public static void main(String[] args) {
        Constant.replaceUserCharacter(USER_DB_FILEPATH, '~', '␞');
        Constant.replaceUserCharacter(MESSAGE_DB_FILEPATH, '~', '␞');
    }
}