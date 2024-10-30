import java.util.ArrayList;
import java.io.*;

public class DatabaseReader implements DatabaseReaderInterface {
    private String usersDatabasePath;
    private String messageDatabasePath;


    public DatabaseReader(String usersDatabasePath, String messageDatabasePath) {
        // If no path then defaults
        if (usersDatabasePath == null) {
            this.usersDatabasePath = "Database/Files/users.txt";
        } else {
            this.usersDatabasePath = usersDatabasePath;
        }

        if (messageDatabasePath == null) {
            this.messageDatabasePath = "Database/Files/messages.txt";
        } else {
            this.messageDatabasePath = usersDatabasePath;
        }
    }

    public ArrayList<User> readUsers() {
        ArrayList<User> users = new ArrayList<>();

        try (BufferedReader bf = new BufferedReader(new FileReader(this.usersDatabasePath))) {
            String line = bf.readLine();

            int id = Integer.parseInt(line.split(";")[0]);
            String image = line.split(";")[1];

            String userName = line.split(";")[2];
            String password = line.split(";")[3];
            String friendsData = line.split(";")[4];
            String blockedData = line.split(";")[5];

            User user = new User(id, userName, image, password, stringToIntArray(friendsData), stringToIntArray(blockedData));
            users.add(user);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return users;
    }

    @Override
    public ArrayList<Message> readMessages() {
        return null;
    }

    private int[] stringToIntArray(String data) {
        String[] trimmedData = data.replace("[", "").replace("]", "").split(", ");
        int[] integerData = new int[trimmedData.length];

        for (int i = 0; i < trimmedData.length; i++) {
            integerData[i] = Integer.parseInt(trimmedData[i]);
        }

        return integerData;
    }

}