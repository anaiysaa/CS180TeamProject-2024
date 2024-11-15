import org.junit.jupiter.api.*;

import java.io.*;
import java.net.Socket;
import java.util.ArrayList;

import static java.lang.Thread.sleep;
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

    private static final DatabaseReader dbReader = new DatabaseReader(null, null);

    @BeforeAll
    static void startServer() {
        serverThread = new Thread(() -> {
            Server.main(new String[0]);
        });
        serverThread.start();

        try {
            sleep(1000);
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
        try {
            sleep(1000);
        } catch (Exception _) {
        }
        Socket socket = new Socket("localhost", SERVER_PORT);

        DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
        DataInputStream dis = new DataInputStream(socket.getInputStream());
        System.out.println("Here1");
        dos.writeUTF("register");
        dos.writeUTF("testuser");
        dos.writeUTF("password123");
        System.out.println("Here2");
        boolean registrationSuccess = dis.readBoolean();
        assertTrue(registrationSuccess, "User registration should succeed");
        System.out.println("Here3");

        ArrayList<User> users = dbReader.readUsers();
        User expectedUser = new User("testuser", "password123");
        assertTrue(users.contains(expectedUser), "User should exist in the database");
        System.out.println("Here4");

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
        dos.writeUTF("1;sender;receiver;Hello, this is a test message.");
        dos.flush();

        ArrayList<Message> messages = dbReader.readMessages();
        System.out.println(messages.toString());
        Message expectedMessage = new Message("sender", "receiver", "Hello, this is a test message.");
        assertTrue(messages.contains(expectedMessage), "Message should exist in the database");

        socket.close();
    }

    private void createTestUser(String username, String password) {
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
