import java.util.ArrayList;
import java.io.*;
import java.util.Arrays;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * DatabaseReader
 * Sets up database that reads users and messages from inputted files,
 * is used by server to edit user and message data, and rewrites information
 * to files to store updated data logs
 *
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version December 6 2024
 */

public class DatabaseReader implements DatabaseReaderInterface {
    private final String usersDatabasePath;
    private final String messageDatabasePath;
    private ArrayList<Message> messages;
    private ArrayList<User> users;
    private AtomicInteger messageId;


    public DatabaseReader(String usersDatabasePath, String messageDatabasePath) {
        // If no path then defaults
        if (usersDatabasePath == null) {
            this.usersDatabasePath = Constant.USER_DB_FILEPATH;
        } else {
            this.usersDatabasePath = usersDatabasePath;
        }

        if (messageDatabasePath == null) {
            this.messageDatabasePath = Constant.MESSAGE_DB_FILEPATH;
        } else {
            this.messageDatabasePath = messageDatabasePath;
        }

        if (messageId == null) {
            this.messageId = new AtomicInteger(0);
        }
    }

    public synchronized ArrayList<User> readUsers() {
        users = new ArrayList<>();
        // username;name;image;password;blockedUsers;friends
        try (BufferedReader bf = new BufferedReader(new FileReader(this.usersDatabasePath))) {
            String line;
            while ((line = bf.readLine()) != null) {
                String[] data = line.split(Constant.SPLITTER);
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

    public synchronized void writeUsers() {
        try (PrintWriter pw = new PrintWriter(new FileOutputStream(this.usersDatabasePath))) {
            for (User myUser : users) {
                String friends = Arrays.toString(myUser.getFriends()).replace(", ", Constant.ARRAY_SPLITTER);
                if (friends.charAt(0) == Constant.ARRAY_SPLITTER.toCharArray()[0])
                    friends = friends.substring(1);
                String blocked = Arrays.toString(myUser.getBlocked()).replace(", ", Constant.ARRAY_SPLITTER);
                String userString = myUser.getUsername() + Constant.SPLITTER + myUser.getPassword() +
                        Constant.SPLITTER + myUser.getImage() +
                        Constant.SPLITTER + friends + Constant.SPLITTER + blocked;
                pw.println(userString);
                pw.flush();
            }

        } catch (IOException e) {
            System.out.println("Error writing users");
        }
    }

    public synchronized void writeUsers(ArrayList<User> newUsers) {
        this.users.addAll(newUsers);
        writeUsers();
    }

    public synchronized void writeUsers(User newUser) {
        this.users.add(newUser);
    }

    public synchronized void writeMessages(ArrayList<Message> newMessages) {
        this.messages.addAll(newMessages);
        writeMessages();
    }

    public synchronized void writeMessages(Message newMessage) {
        this.messages.add(newMessage);
        writeMessages();
    }

    @Override
    public synchronized ArrayList<Message> readMessages() {
        readUsers();
        messages = new ArrayList<>();
        int maxInteger = 0;
        try (BufferedReader bf = new BufferedReader(new FileReader(this.messageDatabasePath))) {
            String line;

            while ((line = bf.readLine()) != null) {
                //int id;int sender;int receiver;String message
                String[] messageData = line.split(Constant.SPLITTER);
                int id = Integer.parseInt(messageData[0]);
                String sender = messageData[1];
                String receiver = messageData[2];
                String message = messageData[3];
                String photo = messageData[4]; //database reading will only handle already encoded photos

                if (id > maxInteger) {
                    maxInteger = id;
                }

                //checks if message sender is blocked by receiver
                User receiverUser = null;
                for (User user : users) {
                    if (user.getUsername().equals(sender)) {
                        receiverUser = user;
                    }
                }
                if (receiverUser != null) {
                    boolean senderIsBlocked = receiverUser.isBlocked(sender);
                    if (!senderIsBlocked) { //only reads message if sender is not blocked, else ignores
                        messages.add(new Message(id, sender, receiver, message, photo));
                    }
                } else {
                    messages.add(new Message(id, sender, receiver, message, photo));
                }
            }

            messageId.set(maxInteger);  //update next message id

        } catch (IOException e) {
            return null;
        }
        return messages;
    }

    public synchronized void writeMessages() {
        try (PrintWriter pw = new PrintWriter(new FileOutputStream(this.messageDatabasePath))) {
            for (Message message : messages) {
                String messageString = message.getId() + Constant.SPLITTER + message.getSender() + Constant.SPLITTER
                        + message.getReceiver() + Constant.SPLITTER + message.getMessage() + Constant.SPLITTER +
                        message.getPhoto();
                pw.println(messageString);
                pw.flush();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public synchronized boolean addUser(User user) {
        if (this.users == null) {
            this.users = new ArrayList<>();
        }
        this.users.add(user);
        writeUsers();
        return true;
    }

    public synchronized boolean addUser(ArrayList<User> newUsers) {
        if (this.users == null) {
            this.users = new ArrayList<>();
        }
        this.users.addAll(newUsers);
        writeUsers();
        return true;
    }

    public synchronized boolean addUser(String username, String password, String image, String[] friends,
                                        String[] blocked) {
        User newUser = new User(username, password, image, friends, blocked);
        if (users == null) {
            users = new ArrayList<>();
        }
        users.add(newUser);
        writeUsers();
        return true;
    }

    public synchronized boolean addUser(String username, String password, String image) {
        return addUser(username, password, image, new String[0], new String[0]);
    }

    public synchronized boolean addUser(String username, String password) {
        User newUser = new User(username, password);
        if (users == null) {
            users = new ArrayList<>();
        }
        users.add(newUser);
        writeUsers();
        return true;
    }

    public synchronized boolean addMessage(String sender, String receiver, String message) {
        int id = messageId.incrementAndGet();
        Message newMessage = new Message(id, sender, receiver, message);
        if (this.messages == null)
            this.messages = new ArrayList<>();
        messages.add(newMessage);
        writeMessages();
        return true;
    }

    public synchronized boolean addMessage(String sender, String receiver, String message, String photo) {
        int id = messageId.incrementAndGet();
        Message newMessage = new Message(id, sender, receiver, message, photo);
        if (this.messages == null)
            this.messages = new ArrayList<>();
        messages.add(newMessage);
        writeMessages();
        return true;
    }

    public synchronized boolean addMessage(Message m) {
        if (this.messages == null)
            this.messages = new ArrayList<>();
        this.messages.add(m);
        writeMessages();
        return true;
    }

    public synchronized boolean addMessage(String sender, String receiver, String message, byte[] photoBytes) {
        int id = messageId.incrementAndGet();
        Message newMessage = new Message(id, sender, receiver, message, photoBytes);
        if (this.messages == null)
            this.messages = new ArrayList<>();
        messages.add(newMessage);
        writeMessages();
        return true;
    }

    public synchronized boolean deleteMessage(int newMessageId) {
        messages.removeIf(message -> message.getId() == newMessageId);
        writeMessages();
        return true;
    }

    public String[] toStringArray(String data) { // Works
        data = data.replace(",", Constant.ARRAY_SPLITTER);
        String[] parts = data.replace("[", "").replace("]", "").split(Constant.ARRAY_SPLITTER);
        if (parts.length == 1 && parts[0].isEmpty()) // Because of String.split() functionality
            return new String[0];
        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].strip();
        }
        return parts;
    }

    public String getUsersDatabasePath() {
        return usersDatabasePath;
    }

    public String getMessageDatabasePath() {
        return messageDatabasePath;
    }


    public ArrayList<User> getUsers() {
        return this.users;
    }

    //photo encoding decoding helper methods
    public String encodeData(byte[] photoBytes) {
        return Base64.getEncoder().encodeToString(photoBytes);
    }

    public byte[] decodePhoto(String photo) {
        return photo != null ? Base64.getDecoder().decode(photo) : null;
    }

    public boolean updateUser(User newUser) {
        users.remove(newUser);
        users.add(newUser);
        return true;
    }

    public ArrayList<Message> getMessages() {
        return this.messages;
    }
}
