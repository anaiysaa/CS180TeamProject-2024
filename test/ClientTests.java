import org.junit.jupiter.api.*;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Paths;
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
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ClientTests {

    private static Thread serverThread;
    private static final int SERVER_PORT = 9999;
    private final Client c = new Client();
    private static final DatabaseReader dbReader = new DatabaseReader(null, null);

    @BeforeAll
    static void startServer() {
        serverThread = new Thread(() -> {
            Server.main(new String[0]);
        });
        serverThread.start();

        try {
            sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @AfterAll
    static void stopServer() {
        serverThread.interrupt();
    }

    @Test
    @Order(1)
    void testUserRegistration() {
        DatabaseReader db = new DatabaseReader(null, null);
        User user = new User("JohnDoe", "123456", "None");
        db.addUser(user);
        assertTrue(c.register(user.getUsername(), user.getPassword()), "Register should pass");

        assertTrue(c.login(user.getUsername(), user.getPassword()), "Login should pass");

        assertEquals(c.getUser(), user, "Client's getUser method should return the same user");
        assertEquals(c.searchUser("JohnDoe").getFirst(), user);
    }

    @Test
    @Order(2)
    void testUserRegistrationPhoto() throws IOException, ClassNotFoundException {
        DatabaseReader db = new DatabaseReader(null, null);
        byte[] testPhotoBytes = Files.readAllBytes(Paths.get("Files/sample_message_pic.jpg"));
        User user = new User("JohnDoe", "123456", testPhotoBytes);
        db.addUser(user);
        assertTrue(c.register(user.getUsername(), user.getPassword(), testPhotoBytes), "Register should pass");
        assertTrue(c.login(user.getUsername(), user.getPassword()), "Login should pass");
        assertEquals(c.getPhoto(), testPhotoBytes, "Client's getPhoto method should return the same photo");
    }

    @Test
    @Order(3)
    void testClientMessageCreation() {
        User user = new User("JohnDoe", "123456");
        assertTrue(c.login(user.getUsername(), user.getPassword()), "Login should pass");

        Message m = new Message("JohnDoe", "Jimmy", "Hey! How are you?");
        System.out.println("Creates message");
        c.sendMessage(m);
        System.out.println("Sent message");

        ArrayList<Message> messages = c.getMessages()[0];
        assertEquals(m, messages.getFirst());
    }

    @Test
    @Order(4)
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
        dos.writeUTF("1;sender;receiver;Hello, this is a test message.;None");
        dos.flush();
        try {
            sleep(500);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        ArrayList<Message> messages = dbReader.readMessages();
        System.out.println(messages.toString());
        Message exMessage = new Message("sender", "receiver",
                "Hello, this is a test message.", "None");
        assertTrue(messages.contains(exMessage), "Message should exist in the database");

        socket.close();
    }

    @Test
    @Order(5)
    void testDeleteMessage() {
        dbReader.readUsers();

        Message m = new Message("JohnDoe", "Jimmy", "Hello World");
        dbReader.addMessage(m);

        ArrayList<Message> messages = dbReader.readMessages();
        System.out.println(messages);
        assertTrue(messages.contains(m), "Message should be equal");

        int id = messages.getLast().getId();

        assertNotEquals(0, messages.size(), "Messages should exist");

        assertTrue(c.deleteMessage(id), "Delete should work");
        try {
            sleep(500);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        messages = dbReader.readMessages();
        assertNotEquals(messages.getFirst(), m);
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
