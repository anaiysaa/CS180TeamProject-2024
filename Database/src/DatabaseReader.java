import java.util.ArrayList;
import java.io.*;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The database for our project that holds methods for reading and writing files
 * as well as interface. We also included a to string method for organization purpose.
 *
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Chase Koester, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version November 3 2024
 */
public class DatabaseReader implements DatabaseReaderInterface {
    private String usersDatabasePath;
    private String messageDatabasePath;
    private ArrayList<Message> messages;
    private ArrayList<User> users;
    private AtomicInteger messageId;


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
            this.messageDatabasePath = messageDatabasePath;
        }

        if (messageId == null) {
            this.messageId = new AtomicInteger(0);
        }
    }

    public ArrayList<User> readUsers() {
        users = new ArrayList<>();
        // username;name;image;password;blockedUsers;friends
        try (BufferedReader bf = new BufferedReader(new FileReader(this.usersDatabasePath))) {
            String line;
            while ((line = bf.readLine()) != null) {
                String [] data = line.split(";");
                String username = data[0];
                String password = data[1];

                User user;
                if (data.length == 2) {
                    //in case user doesn't have any friends, blocked, or profile picture yet
                    user = new User(username, password);
                } else {
                    String image = data[2];
                    String friends = data[3];
                    String blockedUsers = data[4];
                    user = new User(username, password, image, toStringArray(friends), toStringArray(blockedUsers));
                }

                users.add(user);
            }

        } catch (Exception e) {
            return null;
        }
        return users;
    }
    public void writeUsers() {
        try(PrintWriter pw = new PrintWriter(new FileOutputStream(this.usersDatabasePath))){
            for (int i = 0; i < users.size(); i++ ){
                User myUser = users.get(i);
                String userString = myUser.getUsername() + ";" + myUser.getPassword() + ";" + myUser.getImage() +
                ";" + Arrays.toString(myUser.getBlocked()) + ";" + Arrays.toString(myUser.getFriends());
                pw.println(userString);
                pw.flush();
            }

        } catch (IOException e){
            System.out.println("Error writing users");
        }
    }

    public void writeUsers(ArrayList<User> newUsers){
        this.users.addAll(newUsers);
        writeUsers();
    }

    public void writeUsers(User newUser){
        this.users.add(newUser);
        writeUsers();
    }

    public void writeMessages(ArrayList<Message> newMessages){
        this.messages.addAll(newMessages);
        writeMessages();
    }

    public void writeMessages(Message newMessage){
        this.messages.add(newMessage);
        writeMessages();
    }

    @Override
    public ArrayList<Message> readMessages() {
        messages = new ArrayList<>();

        try(BufferedReader bf = new BufferedReader(new FileReader(this.messageDatabasePath))){
            String line;

            while ((line = bf.readLine()) != null) {
                //int id;int sender;int receiver;String message
                String[] messageData = line.split(";");
                System.out.println(messageData[0]);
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
                pw.flush();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean createUser(String username, String password) {
        User newUser = new User(username, password);
        if (this.users == null)
            this.users = new ArrayList<>();
        this.users.add(newUser);
        writeUsers();
        return readUsers().contains(newUser);
    }

    public boolean addUser(String username, String password, String image, String[] friends, String[] blocked) {
        User newUser = new User (username, password, image, friends, blocked);
        users.add(newUser);
        writeUsers();
        return true;
    }

    public boolean addUser(String username, String password, String image) {
        User newUser = new User(username, password);
        newUser.setImage(image);
        users.add(newUser);

        writeUsers();
        return true;
    }

    public boolean addUser(String username, String password) {
        User newUser = new User(username, password);
        users.add(newUser);
        writeUsers();
        return true;
    }

    public boolean addMessage(int id, String sender, String receiver, String message){
        Message newMessage = new Message(id, sender, receiver, message);
        if (this.messages == null)
            this.messages = new ArrayList<>();
        messages.add(newMessage);
        writeMessages();
        return true;
    }

    public boolean deleteMessage(int messageId){
        for (Message message : messages) {
            if (message.getId() == messageId) {
                messages.remove(message);
            }
        }
        writeMessages();
        return true;
    }

    public boolean addMessage(String sender, String receiver, String message) {
        if (this.messages == null)
            this.messages = new ArrayList<>();
        Message lastMessage = messages.getLast(); //gets last ID
        int id = lastMessage.getId() + 1;
        Message newMessage = new Message(id, sender, receiver, message);
        messages.add(newMessage);
        writeMessages();
        return true;
    }

    public boolean createMessage(String sender, String receiver, String message) {
        Message newMessage = new Message(sender, receiver, message);
        if (this.messages == null)
            this.messages = new ArrayList<>();
        this.messages.add(newMessage);
        writeMessages();
        return readMessages().contains(newMessage);
    }

    private String[] toStringArray(String data) {
        return data.replace("[", "").replace("]", "").split(",");
    }

    public String getUsersDatabasePath() {
        return usersDatabasePath;
    }

    public String getMessageDatabasePath() {
        return messageDatabasePath;
    }

}
