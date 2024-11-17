import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

/**
 * Client object handles any new connections to server after Main.java establishes socket. It
 * contains edge cases in case a problem arises.
 * <p>
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Chase Koester, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version November 3 2024
 */
public class Server implements Runnable {
    private DataInputStream dis;
    private DataOutputStream dos;
    private ObjectInputStream ois;
    private static final String USERS_DATABASE_PATH = "Files/users.txt";
    private static final String MESSAGES_DATABASE_PATH = "Files/messages.txt";
    private static final DatabaseReader dbReader = new DatabaseReader(USERS_DATABASE_PATH, MESSAGES_DATABASE_PATH);
    private User user;
    private final Object gatekeep = new Object();


    public Server(Socket socket) {
        try {
            // Set DOS and DIS to send/receive text
            this.dis = new DataInputStream(socket.getInputStream());
            this.dos = new DataOutputStream(socket.getOutputStream());
            this.ois = new ObjectInputStream(socket.getInputStream());
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Could not establish IO streams");
        }
    }

    public void run() {
        System.out.println("Thread taking over client");
        boolean running = true;

        while (running) {
            try {
                String command = dis.readUTF();

                switch (command) {
                    case "exit" -> running = false;
                    case "login" -> {
                        String username = dis.readUTF();
                        String password = dis.readUTF();
                        boolean valid;

                        User unconfirmedUser = new User(username, password);

                        ArrayList<User> users = dbReader.readUsers();

                        valid = users.contains(unconfirmedUser);

                        if (valid) {
                            user = unconfirmedUser;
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
                        byte[] profilePhoto;
                        User newUser;
                        if (settingProfilePhoto) {
                            profilePhoto =(byte[]) ois.readObject();
                            newUser = new User(username, password, profilePhoto);

                        } else {
                            newUser = new User(username, password);
                        }

                        boolean userRegistered = dbReader.addUser(newUser);

                        dos.writeBoolean(userRegistered);
                        dos.flush();
                    }
                    case "getMessages" -> {
                        if (user != null) { // Only get messages if user validated
                            ArrayList<Message> allMessages = dbReader.readMessages();
                            ArrayList<Message> sentMessages = new ArrayList<>();
                            ArrayList<Message> receivedMessages = new ArrayList<>();

                            for (Message message : allMessages) {
                                if (message.getSender().equals(user.getUsername())) {
                                    sentMessages.add(message);
                                } else if (message.getReceiver().equals(user.getUsername())) {
                                    receivedMessages.add(message);
                                }
                            }

                            dos.writeUTF(sentMessages.toString()); // First send user sent messages to client
                            dos.writeUTF(receivedMessages.toString()); // Second send user received messages to client
                            dos.flush();
                        } else {
                            dos.writeUTF("false"); // If user not validated, send false to client
                            dos.flush();
                        }
                    }
                    case "sendMessage" -> {
                        String message = dis.readUTF();
                        //int id, String sender, String receiver, String message, String photo
                        String[] dataSplit = message.split(";");
                        String sender = dataSplit[1];
                        String receiver = dataSplit[2];
                        String messageText = dataSplit[3];
                        String photo = dataSplit[4];

                        boolean messageAdded = dbReader.addMessage(sender, receiver, messageText, photo);

                        dos.writeBoolean(messageAdded);
                        dos.flush();
                    }
                    case "deleteMessage" -> {
                        int messageID = dis.readInt();
                        boolean successful = dbReader.deleteMessage(messageID);
                        dos.writeBoolean(successful);
                        dos.flush();
                    }
                    case "searchUser" -> {
                        String query = dis.readUTF();
                        ArrayList<User> users = dbReader.readUsers();
                        ArrayList<User> matches = new ArrayList<>();
                        for (User user : users) {
                            if (user.getUsername().contains(query)) {
                                matches.add(user);
                            }
                        }
                        dos.writeUTF(matches.toString());
                        dos.flush();


                    }
                    case "getUser" -> {
                        if (user != null) {
                            dos.writeUTF(user.toString());
                        } else {
                            dos.writeBoolean(false);
                        }
                        dos.flush();
                    }
                    default -> {
                        dos.writeUTF("Invalid command");
                        dos.flush();
                    }
                }
            } catch (EOFException e2) {
                running = false;
                System.out.println("End of client");
            } catch (IOException e) {
                System.out.println("Could not read input");
            } catch (ClassNotFoundException e) {
                System.out.println("Class not found");
            }
        }

        try {
            dis.close();
            dos.close();
        } catch (IOException e) {
            System.out.println("Could not close streams");
        }
    }

    public static void main(String[] args) {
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
}

