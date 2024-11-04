import org.junit.jupiter.api.*;
import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;
/**
 * Client tests to ensure that Client.java works and includes login, register and sending messages
 * <p>
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Chase Koester, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version November 3 2024
 */
public class ClientTests {

    private static Thread serverThread;
    private static final int SERVER_PORT = 8888;

    private static final String USERS_DATABASE_PATH = "Database/Files/users.txt";
    private static final String MESSAGES_DATABASE_PATH = "Database/Files/messages.txt";

    @BeforeAll
    static void startServer() {
        serverThread = new Thread(() -> {
            Main.main(new String[0]);
        });
        serverThread.start();

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @AfterAll
    static void stopServer() {
        serverThread.interrupt();
    }

    @Test
    void testUserRegistration() throws IOException {
        Socket socket = new Socket("localhost", SERVER_PORT);

        DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
        DataInputStream dis = new DataInputStream(socket.getInputStream());

        dos.writeUTF("register");
        dos.writeUTF("testuser");
        dos.writeUTF("password123");

        boolean registrationSuccess = dis.readBoolean();
        assertTrue(registrationSuccess, "User registration should succeed");

        DatabaseReader dbReader = new DatabaseReader(USERS_DATABASE_PATH, MESSAGES_DATABASE_PATH);
        ArrayList<User> users = dbReader.readUsers();
        User expectedUser = new User("testuser", "password123");
        assertTrue(users.contains(expectedUser), "User should exist in the database");

        socket.close();
    }

    @Test
    void testMessageCreation() throws IOException {
        createTestUser("sender", "password");
        createTestUser("receiver", "password");

        Socket socket = new Socket("localhost", SERVER_PORT);

        DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
        DataInputStream dis = new DataInputStream(socket.getInputStream());

        dos.writeUTF("login");
        dos.writeUTF("sender");
        dos.writeUTF("password");

        boolean loginSuccess = dis.readBoolean();
        assertTrue(loginSuccess, "User login should succeed");

        dos.writeUTF("sendMessage");
        dos.writeUTF("sender");
        dos.writeUTF("receiver");
        dos.writeUTF("Hello, this is a test message.");

        DatabaseReader dbReader = new DatabaseReader(USERS_DATABASE_PATH, MESSAGES_DATABASE_PATH);
        ArrayList<Message> messages = dbReader.readMessages();
        Message expectedMessage = new Message("sender", "receiver", "Hello, this is a test message.");
        assertTrue(messages.contains(expectedMessage), "Message should exist in the database");

        socket.close();
    }

    private void createTestUser(String username, String password) {
        DatabaseReader dbReader = new DatabaseReader(USERS_DATABASE_PATH, MESSAGES_DATABASE_PATH);
        ArrayList<User> users = dbReader.readUsers();
        if (users == null) {
            users = new ArrayList<>();
        }
        User newUser = new User(username, password);
        if (!users.contains(newUser)) {
            users.add(newUser);
            dbReader.writeUsers(users);
        }
    }
}
