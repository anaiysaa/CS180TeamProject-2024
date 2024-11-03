import org.junit.jupiter.api.*;
import java.io.*;
import java.net.Socket;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

class ClientTest {

    private static Thread serverThread;
    private static final int SERVER_PORT = 8888;

    private static final String USERS_DATABASE_PATH = "Database/Files/users.txt";
    private static final String MESSAGES_DATABASE_PATH = "Database/Files/messages.txt";

    @BeforeAll
    static void startServer() {
        // Start the server in a new thread
        serverThread = new Thread(() -> {
            Main.main(new String[0]);
        });
        serverThread.start();

        // Wait briefly to ensure the server is up
        try {
            Thread.sleep(1000); // Adjust if necessary
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @AfterAll
    static void stopServer() {
        // Interrupt the server thread to stop the server
        serverThread.interrupt();
    }

    @BeforeEach
    void setUp() {
        // Clean up database files before each test
//        new File(USERS_DATABASE_PATH).delete();
//        new File(MESSAGES_DATABASE_PATH).delete();
    }

    @AfterEach
    void tearDown() {
        // Clean up database files after each test
//        new File(USERS_DATABASE_PATH).delete();
//        new File(MESSAGES_DATABASE_PATH).delete();
    }

    @Test
    void testUserRegistration() throws IOException {
        // Connect to the server
        Socket socket = new Socket("localhost", SERVER_PORT);

        DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
        DataInputStream dis = new DataInputStream(socket.getInputStream());

        // Send registration command
        dos.writeUTF("register");
        dos.writeUTF("testuser");
        dos.writeUTF("password123");
        // Since the photo is not used, we can skip it or send a placeholder
        // dos.writeUTF("photo_placeholder"); // Uncomment if needed

        // Read the response from the server
        boolean registrationSuccess = dis.readBoolean();
        assertTrue(registrationSuccess, "User registration should succeed");

        // Verify the user exists in the database
        DatabaseReader dbReader = new DatabaseReader(USERS_DATABASE_PATH, MESSAGES_DATABASE_PATH);
        ArrayList<User> users = dbReader.readUsers();
        User expectedUser = new User("testuser", "password123");
        assertTrue(users.contains(expectedUser), "User should exist in the database");

        // Close the connection
        socket.close();
    }

    @Test
    void testMessageCreation() throws IOException {
        // Ensure sender and receiver users exist
        createTestUser("sender", "password");
        createTestUser("receiver", "password");



        // Connect to the server
        Socket socket = new Socket("localhost", SERVER_PORT);

        DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
        DataInputStream dis = new DataInputStream(socket.getInputStream());

        // Simulate user login
        dos.writeUTF("login");
        dos.writeUTF("sender");
        dos.writeUTF("password");

        // Read login response
        boolean loginSuccess = dis.readBoolean();
        assertTrue(loginSuccess, "User login should succeed");

        // Simulate sending a message
        dos.writeUTF("sendMessage");
        dos.writeUTF("sender");
        dos.writeUTF("receiver");
        dos.writeUTF("Hello, this is a test message.");

        // Since the server doesn't send a response for sendMessage, we can proceed

        // Verify the message exists in the database
        DatabaseReader dbReader = new DatabaseReader(USERS_DATABASE_PATH, MESSAGES_DATABASE_PATH);
        ArrayList<Message> messages = dbReader.readMessages();
        Message expectedMessage = new Message("sender", "receiver", "Hello, this is a test message.");
        assertTrue(messages.contains(expectedMessage), "Message should exist in the database");

        // Close the connection
        socket.close();
    }

    // Helper method to create a test user directly in the database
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
