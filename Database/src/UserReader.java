import java.util.ArrayList;
import java.io.*;

public class UserReader {
    private String usersDatabasePath;
    public UserReader(String usersDatabasePath) {
        if (usersDatabasePath == null) {
            this.usersDatabasePath = "Database/Files/users.txt";
        } else {
            this.usersDatabasePath = usersDatabasePath;
        }
    }

    public ArrayList<User> readUsers() {

        ArrayList<User> users = new ArrayList<>(); //Dummy until we implement the user class
        try (BufferedReader bf = new BufferedReader(new FileReader(this.usersDatabasePath))) {
            String line = bf.readLine();

            int id = Integer.parseInt(line.split(";")[0]);
            String name = line.split(";")[1];
            String image = line.split(";")[2];
            String userName = line.split(";")[3];
            String password = line.split(";")[4];
//            blockedUsers and friends depends on how we implement User.java (or equivalent)
            User user = new User(name, image, userName, password); // Will also contain blockedUsers and friends
        } catch(Exception e) {
            e.printStackTrace();
            return null;
        }
        return users;
    }

}