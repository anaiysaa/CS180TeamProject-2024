import java.io.*;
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
public class Client extends Thread implements ClientInterface {
    private Socket socket;
    private DataInputStream dis;
    private DataOutputStream dos;
    private ObjectOutputStream oos;
    private ObjectInputStream ois;
    private static final String USERS_DATABASE_PATH = "users.txt";
    private static final String MESSAGES_DATABASE_PATH = "messages.txt";
    private DatabaseReader dbReader = new DatabaseReader(USERS_DATABASE_PATH, MESSAGES_DATABASE_PATH);
    private User user;


    public Client(Socket socket) {
        this.socket = socket;
        try {
            // Set DOS and DIS to send/receive text
            this.dis = new DataInputStream(socket.getInputStream());
            this.dos = new DataOutputStream(socket.getOutputStream());
            // Set OOS/OIS to send/receive objects (like User or Photo), if necessary later
            this.ois = new ObjectInputStream(dis);
            this.oos = new ObjectOutputStream(dos);
        } catch (IOException e) {
            System.out.println("Could not establish IO streams");
        }
    }

    public void run() {
        System.out.println("Thread taking over client");
        boolean running = true;

        while (running) {
            try {
                String command = dis.readUTF();

                if (command.equals("exit")) {
                    running = false;
                } else if (command.equals("login")) {
                    String username = dis.readUTF();
                    String password = dis.readUTF();
                    boolean valid = false;

                    User unconfirmedUser = new User(username, password);

                    ArrayList<User> users = dbReader.readUsers();

                    valid = users.contains(unconfirmedUser);

                    if (valid) {
                        user = unconfirmedUser;
                        dos.writeBoolean(true);
                    } else {
                        dos.writeBoolean(false);
                    }


                } else if (command.equals("register")) {
                    // Collect all information needed to make a new user
                    String username = dis.readUTF();
                    String password = dis.readUTF();
                    String photoFile = dis.readUTF();
                    boolean userRegistered = dbReader.addUser(username, password, photoFile);

                    dos.writeBoolean(userRegistered);

                } else if (command.equals("getMessages")) {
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

                        oos.writeObject(sentMessages); // First send user's sent messages to client
                        oos.writeObject(receivedMessages); // Second send user's received messages to client
                    } else {
                        oos.writeBoolean(false); // If user not validated, send false to client
                    }

                } else if (command.equals("sendMessage")) {
                    String message = dis.readUTF();
                    //int id, String sender, String receiver, String message
                    String[] dataSplit = message.split(";");
                    int id = Integer.parseInt(dataSplit[0]);
                    String sender = dataSplit[1];
                    String receiver = dataSplit[2];
                    String messageText = dataSplit[3];

                    boolean messageAdded = dbReader.addMessage(id, sender, receiver, messageText);

                } else if (command.equals("deleteMessage")) {
                    String messageID = dis.readUTF();

                } else if (command.equals("searchUser")) {
                    String query = dis.readUTF();
                    ArrayList<User> users = dbReader.readUsers();
                    ArrayList<User> matches = new ArrayList<>();
                    for (User user : users) {
                        if (user.getUsername().contains(query)) {
                            matches.add(user);
                        }
                    }
                    oos.writeObject(matches);


                } else if (command.equals("getUser")) {
                    if (user != null) {
                        oos.writeObject(user);
                    } else {
                        dos.writeBoolean(false);
                    }


                } else {
                    dos.writeUTF("Invalid command");
                }

            } catch (IOException | ClassNotFoundException e) {
                System.out.println("Could not read input");
            }
        }

        try {
            ois.close();
            oos.close();
            dis.close();
            dos.close();
        } catch (IOException e) {
            System.out.println("Could not close streams");
        }

    }
}
