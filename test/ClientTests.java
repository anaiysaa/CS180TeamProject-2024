import org.junit.jupiter.api.*;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Arrays;

import static java.lang.Thread.sleep;
import static org.junit.jupiter.api.Assertions.*;

/**
 * ClientTests
 * Tests server connection and all client/server
 * methods to send data across. Ensures that data is being written
 * to the proper files
 *
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version December 6 2024
 */

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ClientTests {

    private static final int SERVER_PORT = 9999;
    private static final DatabaseReader DB_READER = new DatabaseReader("Files/test_users.txt", "Files/test_messages.txt");
    private static final String userPath = "Files/test_users.txt";
    private static final String messagePath = "Files/test_messages.txt";
    private static Thread serverThread;
    private final Client c = new Client();

    @BeforeAll
    static void startServer() {
        serverThread = new Thread(() -> {
            Server.main(new String[]{userPath, messagePath});
        });
        serverThread.start();

        try {
            sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @BeforeAll
    static void resetTestFiles() {
        try {
            // Clear the user test file
            Files.write(Paths.get(userPath), new byte[0], StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.CREATE);
            System.out.println("User file cleared");

            // Clear the message test file
            Files.write(Paths.get(messagePath), new byte[0], StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.CREATE);
            System.out.println("Message file cleared");
        } catch (IOException e) {
            e.printStackTrace();
            fail("Failed to reset test files: " + e.getMessage());
        }

    }

    @AfterAll
    static void stopServer() {
        serverThread.interrupt();
    }

    @Test
    @Order(1)
    void testUserRegistration() {
        DatabaseReader db = new DatabaseReader(userPath, messagePath);
        User user = new User("JohnDoe", "123456", "None");
        //db.addUser(user);
        assertTrue(c.register(user.getUsername(), user.getPassword()), "Register should pass");

        assertTrue(c.login(user.getUsername(), user.getPassword()), "Login should pass");

        assertEquals(c.getUser(), user, "Client's getUser method should return the same user");
        assertEquals(c.searchUser("JohnDoe").get(0), user);
    }

    @Test
    @Order(2)
    void testUserRegistrationPhoto() throws IOException {
        byte[] testPhotoBytes = Files.readAllBytes(Paths.get("Files/defaultProfilePicture.jpg"));
        User user = new User("JohnDoeII", "123456", testPhotoBytes);
        //DB_READER.addUser(user);
        assertTrue(c.register(user.getUsername(), user.getPassword(), testPhotoBytes), "Register should pass");

        assertTrue(c.login(user.getUsername(), user.getPassword()), "Login should pass");
        assertEquals(c.getUser().getImage(), user.getImage(), "Client's getUser method should return the same user");
    }

    @Test
    @Order(3)
    void testClientMessageCreation() {
        User user = new User("JohnDoe", "123456");
        assertTrue(c.login(user.getUsername(), user.getPassword()), "Login should pass");

        Message m = new Message("JohnDoe", "Jimmy", "Hey! How are you?");
        System.out.println("Creates message");
        c.sendMessage("JohnDoe", "Jimmy", "Hey! How are you?", null);
        System.out.println("Sent message");

        ArrayList<Message> messages = c.getMessages()[0];
        assertEquals(m, messages.get(0));
    }

    @Test
    @Order(4)
    void testMessageCreation() throws IOException {
        c.sendMessage("sender", "receiver", "Hello, this is a test message.", null);

        try {
            sleep(500);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        ArrayList<Message> messages = DB_READER.readMessages();
        Message exMessage = new Message("sender", "receiver",
                "Hello, this is a test message.", "None");
        assertTrue(messages.contains(exMessage), "Message should exist in the database");
    }

    @Test
    @Order(5)
    void testDeleteMessage() {
        DB_READER.readUsers();

        Message m = new Message("JohnDoe", "Jimmy", "Hello World");
        DB_READER.addMessage(m);

        ArrayList<Message> messages = DB_READER.readMessages();
        assertTrue(messages.contains(m), "Message should be equal");

        int id = messages.getLast().getId();

        assertNotEquals(0, messages.size(), "Messages should exist");

        assertTrue(c.deleteMessage(id), "Delete should work");
        try {
            sleep(500);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        messages = DB_READER.readMessages();
        assertNotEquals(messages.get(0), m);
    }

    @Test
    @Order(6)
    void testSetProfilePicture() throws IOException {
        c.login("JohnDoe", "123456");
        byte[] testPhotoBytes = Files.readAllBytes(Paths.get("Files/defaultProfilePicture.jpg"));
        c.setProfilePicture(testPhotoBytes);
        User user = c.getUser();
        byte[] profilePhoto = c.decodePhoto(user.getImage());
        assertEquals(Arrays.toString(testPhotoBytes), Arrays.toString(profilePhoto), "Photo bytes should match");

        try {
            Files.write(Paths.get("Files/testImagePrintout.jpg"), profilePhoto, StandardOpenOption.CREATE);
            System.out.println("Image written successfully");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    private void createTestUser(String username, String password) {
        ArrayList<User> users = DB_READER.readUsers();
        if (users == null) {
            users = new ArrayList<>();
        }
        User newUser = new User(username, password);
        if (!users.contains(newUser)) {
            users.add(newUser);
            DB_READER.writeUsers(users);
        }
    }
}
