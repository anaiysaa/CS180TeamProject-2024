import java.io.BufferedReader;
import java.io.FileReader;
import java.io.PrintWriter;
import java.util.ArrayList;

/**
 * Constant
 * stores constants and changed ; and , use
 * to better handle all message cases
 *
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version December 6 2024
 */

public class Constant {
    public static final String SPLITTER = "␞";
    public static final String ARRAY_SPLITTER = "␟";
    public static final String USER_DB_FILEPATH = "Files/users.txt";
    public static final String MESSAGE_DB_FILEPATH = "Files/messages.txt";
    public static final String EMPTY_MESSAGE = "No Message History";

    // To replace delimiter in DB
    public static void replaceUserCharacter(String path, char oldCharacter, char newCharacter) {
        ArrayList<String> newLines = new ArrayList<>();
        try (BufferedReader bf = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = bf.readLine()) != null) {
                newLines.add(line.replace(oldCharacter, newCharacter));
            }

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

    public static void main(String[] args) { // Run to replace all characters in the DB with another character
        Constant.replaceUserCharacter(USER_DB_FILEPATH, ',', '␟');
        Constant.replaceUserCharacter(MESSAGE_DB_FILEPATH, ';', '␞');
    }
}