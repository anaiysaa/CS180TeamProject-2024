import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;

/**
 * Server
 * Sets up and runs the server by creating a database reader
 * and setting up file connections for information storage and reading.
 * Creates methods to send information to client based on inputs received
 *
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version December 6 2024
 */
public class Server implements Runnable {
    private static String USERS_DATABASE_PATH;
    private static String MESSAGES_DATABASE_PATH;
    private static DatabaseReader DB_READER = new DatabaseReader(Constant.USER_DB_FILEPATH, Constant.MESSAGE_DB_FILEPATH);
    private DataInputStream dis;
    private DataOutputStream dos;
    private User user;


    public Server(Socket socket) {
        try {
            // Set DOS and DIS to send/receive text
            this.dis = new DataInputStream(socket.getInputStream());
            this.dos = new DataOutputStream(socket.getOutputStream());
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Could not establish IO streams");
        }
    }

    public static void main(String[] args) {
        try {
            USERS_DATABASE_PATH = args[0];
            MESSAGES_DATABASE_PATH = args[1];
        } catch (Exception e) {
            USERS_DATABASE_PATH = "Files/users.txt";
            MESSAGES_DATABASE_PATH = "Files/messages.txt";
        }

        DB_READER = new DatabaseReader(USERS_DATABASE_PATH, MESSAGES_DATABASE_PATH);

        boolean running = true;
        try (ServerSocket server = new ServerSocket(9999)) {
            System.out.println("Server running on " + server.getLocalPort());
            while (running) {
                try {
                    Socket socket = server.accept();
                    System.out.println("New connection");

                    // Each time there is a new client connection, start a new handler
                    Thread thread = new Thread(new Server(socket));
                    thread.start();
                } catch (IOException e) {
                    System.out.println("Could not connect to incoming client");
                }
            }
        } catch (IOException e) {
            System.out.println("Could not listen on port: 9999");
            running = false;
        }
    }

    public void run() {
        System.out.println("Thread taking over client");
        boolean running = true;

        while (running) {
            try {
                String command = dis.readUTF();

                switch (command) {
                    case "exit" -> {
                        DB_READER.writeUsers();
                        DB_READER.writeMessages();
                        System.out.println("Disconnecting Client");
                        running = false;
                    }
                    case "login" -> {
                        String username = dis.readUTF();
                        String password = dis.readUTF();
                        boolean valid;

                        User unconfirmedUser = new User(username, password);

                        DB_READER.readUsers();
                        ArrayList<User> users = DB_READER.getUsers();

                        valid = users.contains(unconfirmedUser);

                        if (valid) {
                            int index = users.indexOf(unconfirmedUser);
                            user = users.get(index);
                            dos.writeBoolean(true);
                        } else {
                            dos.writeBoolean(false);
                        }
                        dos.flush();
                    }
                    case "register" -> {
                        // Collect all information needed to make a new user
                        String username = dis.readUTF();
                        String password = dis.readUTF();
                        boolean settingProfilePhoto = dis.readBoolean();
                        User newUser;
                        newUser = new User(username, password);
                        if (settingProfilePhoto) {
                            System.out.println("Setting profile picture");
                            int length = dis.readInt();
                            System.out.println("got length");
                            byte[] profilePhoto = new byte[length];
                            dis.readFully(profilePhoto);
                            System.out.println("received byte");
                            newUser.setImage(profilePhoto);
                        }
                        this.user = newUser;

                        boolean userRegistered;

                        DB_READER.readUsers();
                        ArrayList<User> users = DB_READER.getUsers();
                        ArrayList<String> usernames = new ArrayList<>();

                        for (User user : users) {
                            usernames.add(user.getUsername());
                        }

                        if (usernames.contains(username)) {
                            dos.writeBoolean(false);
                            dos.flush();
                        } else {

                            if (users == null || !users.contains(user))
                                userRegistered = DB_READER.addUser(user);
                            else
                                userRegistered = false;

                            dos.writeBoolean(userRegistered);
                            dos.flush();
                        }
                    }
                    case "getMessages" -> {
                        if (user != null) { // Only get messages if user validated
                            ArrayList<Message> allMessages = DB_READER.readMessages();
                            StringBuilder sMessages = new StringBuilder();
                            StringBuilder rMessages = new StringBuilder();
                            for (Message message : allMessages) {
                                if (message.getSender().equals(user.getUsername())) {
                                    sMessages.append(message).append("␝");
                                } else if (message.getReceiver().equals(user.getUsername())) {
                                    rMessages.append(message).append("␝");
                                }
                            }
                            dos.writeUTF(sMessages.toString()); // First send user sent messages to client
                            dos.writeUTF(rMessages.toString()); // Second send user received messages to client

                            dos.flush();
                        } else {
                            dos.writeUTF("false"); // If user not validated, send false to client
                            dos.flush();
                        }
                    }
                    case "sendMessage" -> {
                        String message = dis.readUTF();
                        //String sender, String receiver, String message
                        String[] dataSplit = message.split("␞");
                        String sender = dataSplit[0];
                        String receiver = dataSplit[1];
                        String messageText = dataSplit[2];
                        boolean messageAdded;
                        int length = dis.readInt();
                        if (length == -1) {
                            messageAdded = DB_READER.addMessage(sender, receiver, messageText);
                        } else {
                            byte[] image = new byte[length];
                            image = dis.readNBytes(length);
                            System.out.println("received photo bytes");
                            messageAdded = DB_READER.addMessage(sender, receiver, messageText, image);
                        }

                        dos.writeBoolean(messageAdded);
                        dos.flush();
                    }
                    case "deleteMessage" -> {
                        int messageID = dis.readInt();
                        boolean successful = DB_READER.deleteMessage(messageID);
                        dos.writeBoolean(successful);
                        dos.flush();
                    }
                    case "searchUser" -> {
                        String query = dis.readUTF();
                        ArrayList<User> users = DB_READER.readUsers();
                        ArrayList<User> matches = new ArrayList<>();
                        String finalString = "[";

                        //changes query and username to lowercase to display all matching letters regardless of
                        // lower/uppercase
                        for (User user : users) {
                            if (user.getUsername().toLowerCase().contains(query.toLowerCase())) {
                                finalString += (user + "␝");
                                matches.add(user);
                            }
                        }
                        try {
                            dos.writeUTF(finalString.substring(0, finalString.length() - 1) + "]");
                        } catch (StringIndexOutOfBoundsException e) {
                            dos.writeUTF("[]");
                        }
                        dos.flush();
                    }
                    case "getUser" -> {
                        if (user != null) {
                            this.user = getUser(DB_READER.getUsers(), this.user.getUsername());
                            dos.writeUTF(this.user.toString());
                        } else {
                            dos.writeBoolean(false);
                        }
                        dos.flush();
                    }
                    case "setProfilePicture" -> {
                        System.out.println("Setting profile picture");
                        int length = dis.readInt();
                        System.out.println("got length");
                        byte[] profilePhoto = new byte[length];
                        dis.readFully(profilePhoto);
                        user.setImage(profilePhoto);
                        dos.writeBoolean(true);
                        dos.flush();
                        DB_READER.writeUsers();
                    }
                    case "updateFriend" -> {
                        boolean add = dis.readBoolean();
                        String friend = dis.readUTF();
                        if (add) {
                            user.addFriend(friend);
                        } else {
                            user.removeFriend(friend);
                        }
                        DB_READER.updateUser(user);
                        DB_READER.writeUsers();
//                        dos.writeBoolean(true);
//                        dos.flush();
                    }
                    case "updateBlocked" -> {
                        boolean add = dis.readBoolean();
                        String blocked = dis.readUTF();
                        if (add) {
                            user.addBlocked(blocked);
                        } else {
                            user.removeBlocked(blocked);
                        }
                        DB_READER.updateUser(user);
                        DB_READER.writeUsers();
//                        dos.writeBoolean(true);
//                        dos.flush();
                    }
                    case "logout" -> {
                        user = null;
                    }
                    default -> {
                        System.out.println("Invalid Command: " + command);
                        dos.writeUTF("Invalid command");
                        dos.flush();
                    }
                }
            } catch (EOFException e2) {
                running = false;
                System.out.println("End of client");
            } catch (IOException e) {
                e.printStackTrace();
                System.out.println("Could not read input");
            }
        }

        try {
            dis.close();
            dos.close();
        } catch (IOException e) {
            System.out.println("Could not close streams");
        }
    }

    private User getUser(ArrayList<User> users, String username) {
        for (User u : users) {
            if (u.getUsername().equals(username))
                return u;
        }
        throw new RuntimeException("Could not find user");
    }
}

