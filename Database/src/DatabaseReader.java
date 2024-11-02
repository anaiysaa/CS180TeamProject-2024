import java.util.ArrayList;
import java.io.*;
import java.util.Arrays;
/**
 * The database for our project that holds methods for reading and writing files
 * as well as interface. We also included a to string method for organization purpose.
 *
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Dewswal, Chase Koester, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version November 3 2024
 */
public class DatabaseReader implements DatabaseReaderInterface {
    private String usersDatabasePath;
    private String messageDatabasePath;
    private ArrayList<Message> messages;
    private ArrayList<User> users;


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
        users = new ArrayList<>();
        //String username;String password;String image;String[] friends;String[] blocked
        try (BufferedReader bf = new BufferedReader(new FileReader(this.usersDatabasePath))) {
            String line;
            while ((line = bf.readLine()) != null) {
                String [] data = line.split(",");

                String userName = line.split(";")[1];
                String password = line.split(";")[2];

                User user;
                if (data.length <= 2){
                    //in case user doesn't have any friends, blocked, or profile picture yet
                    user = new User(userName, password);
                } else {
                    String image = line.split(";")[3];
                    String friendsData = line.split(";")[4];
                    String blockedData = line.split(";")[5];

                    user = new User(userName, password, image, toStringArray(friendsData), toStringArray(blockedData));
                }

                users.add(user);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return users;
    }
    public void writeUsers(){
        try(PrintWriter pw = new PrintWriter(new FileOutputStream(this.usersDatabasePath))){
            for(int i = 0; i < users.size(); i++ ){
                User myUser = users.get(i);
                String userString = myUser.getUsername() + ";" + myUser.getPassword() + ";" + myUser.getImage() +
                ";" + Arrays.toString(myUser.getBlocked()) + ";" + Arrays.toString(myUser.getFriends());
                pw.println(userString);
            }

        } catch (IOException e){
            e.printStackTrace();
        }
    }

    @Override
    public ArrayList<Message> readMessages() {
        messages = new ArrayList<>();

        try(BufferedReader bf = new BufferedReader(new FileReader(this.messageDatabasePath))){
            String line;

            while ((line = bf.readLine()) != null) {
                //int id;int sender;int reciever;String message
                String[] messageData = line.split(";");
                int id = Integer.parseInt(messageData[0]);
                String sender = messageData[1];
                String receiver = messageData[2];
                String message = messageData[3];
                messages.add(new Message(id, sender, receiver, message));
            }

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
        return messages;
    }
    
    public void writeMessages() {
        try (PrintWriter pw = new PrintWriter(new FileOutputStream(this.messageDatabasePath))) {
            for (Message message : messages) {
                String messageString = message.getId() + ";" + message.getSender() + ";" 
                                       + message.getReceiver() + ";" + message.getMessage();
                pw.println(messageString);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String[] toStringArray(String data) {
        return data.replace("[", "").replace("]", "").split(", ");
    }

}
