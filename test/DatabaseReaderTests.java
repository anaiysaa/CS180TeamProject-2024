import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Database reader test cases
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Chase Koester, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version November 3 2024
 */

public class DatabaseReaderTests {
    private DatabaseReader dbReader;
    private final String usersTestFile = "Files/test_users.txt";
    private final String messagesTestFile = "Files/test_messages.txt";

    @BeforeEach
    void setUp() throws IOException {
        dbReader = new DatabaseReader(usersTestFile, messagesTestFile);

        //test data setup
        //usernames
        //String username;String password;String image;String[] friends;String[] blocked
        //String username;String password
        try (PrintWriter writer = new PrintWriter(new FileWriter(usersTestFile))) {
            writer.println("JSmith123;123456;/Images/image1.png;[AliceJ,CWhite99,DGreen456];" +
                    "[BBrown321,FBlack22];false");
            writer.println("JDoe456;password;true");
            writer.flush();
        }

        //messages
        //int id;int sender;int receiver;String message
        try (PrintWriter writer = new PrintWriter(new FileWriter(messagesTestFile))) {
            writer.println("1;JSmith123;JDoe456;Hello!");
            writer.println("2;JDoe456;JSmith123;Hey there!");
        }
    }

    @Test
    void testConstructorDefaults() {
        DatabaseReader defaultDbReader = new DatabaseReader(null, null);
        assertEquals("Database/Files/users.txt", defaultDbReader.getUsersDatabasePath(),
                "Default users path should be 'Database/Files/users.txt'");
        assertEquals("Database/Files/messages.txt", defaultDbReader.getMessageDatabasePath(),
                "Default messages path should be 'Database/Files/messages.txt'");
    }

    @Test
    void testReadUsers() {
        ArrayList<User> users = dbReader.readUsers();
        System.out.println(users.toString());

        assertNotNull(users, "Users list should not be null");
        assertEquals(2, users.size(), "Users list should contain 2 users");

        User firstUser = users.getFirst();
        assertEquals("JSmith123", firstUser.getUsername(),
                "First user username should be 'JSmith123'");
        assertArrayEquals(new String[]{"AliceJ", "CWhite99", "DGreen456"}, firstUser.getFriends(),
                "First user's friends list should match");
        assertEquals("123456", firstUser.getPassword(), "First user password should be '123456'");
        assertArrayEquals(new String[]{"BBrown321", "FBlack22"}, firstUser.getBlocked(),
                "First user's blocked list should match");
        User secondUser = users.get(1);
        assertEquals("JDoe456", secondUser.getUsername(),
                "Second user username should be 'JDoe456'");
    }

    @Test
    void testWriteUsers() throws IOException {
        dbReader.readUsers();
        System.out.println(dbReader.getUsers().toString());
        dbReader.writeUsers();

        try (BufferedReader reader = new BufferedReader(new FileReader(usersTestFile))) {
            String line = reader.readLine();
            assertEquals("JSmith123;123456;/Images/image1.png;[AliceJ, CWhite99, DGreen456];" +
                    "[BBrown321, FBlack22];false", line, "Written user data should match the expected format");
            line = reader.readLine();
            assertEquals("JDoe456;password;null;[];[];true", line,
                    "Written user data should match the expected format");
            //output when only username and password is made^
        }
    }

    @Test
    void testReadMessages() {
        ArrayList<Message> messages = dbReader.readMessages();

        assertNotNull(messages, "Messages list should not be null");
        assertEquals(2, messages.size(), "Messages list should contain 2 messages");

        Message firstMessage = messages.getFirst();
        assertEquals("JSmith123", firstMessage.getSender(), "Message sender should be 'JSmith123'");
        assertEquals("JDoe456", firstMessage.getReceiver(), "Message receiver should be 'JDoe456'");
        assertEquals("Hello!", firstMessage.getMessage(), "First message content should be 'Hello!'");

        Message secondMessage = messages.get(1);
        assertEquals(2, secondMessage.getId(), "Second message ID should be 2");
    }

    @Test
    void testWriteMessages() throws IOException {
        dbReader.readMessages();
        dbReader.writeMessages();

        try (BufferedReader reader = new BufferedReader(new FileReader(messagesTestFile))) {
            String line = reader.readLine();
            assertEquals("1;JSmith123;JDoe456;Hello!", line,
                    "Written message data should match the expected format");
            line = reader.readLine();
            assertEquals("2;JDoe456;JSmith123;Hey there!", line,
                    "Written message data should match the expected format");
        }
    }

    @Test
    void testAddUser() throws IOException {
        dbReader.readUsers();
        dbReader.addUser("AnaJones", "32918");
        dbReader.addUser("Christina", "randomPassword", "testerImageFile");
        dbReader.addUser("Gojo", "1800Test", "ImageFilePath",
                new String[]{"Christina", "AnaJones"}, new String[]{"Geto"});
        dbReader.writeUsers();

        try (BufferedReader reader = new BufferedReader(new FileReader(usersTestFile))) {
            String line = reader.readLine();
            assertEquals("JSmith123;123456;/Images/image1.png;[AliceJ, CWhite99, DGreen456];" +
                    "[BBrown321, FBlack22];false", line, "Written user data should match the expected format");
            line = reader.readLine();
            assertEquals("JDoe456;password;null;[];[];true", line,
                    "Written user data should match the expected format");
            line = reader.readLine();
            assertEquals("AnaJones;32918;null;[];[];true", line,
                    "Written user data should match the expected format");
            line = reader.readLine();
            assertEquals("Christina;randomPassword;null;[];[];true", line,
                    "Written user data should match the expected format");
            line = reader.readLine();
            assertEquals("Gojo;1800Test;ImageFilePath;[Christina, AnaJones];[Geto];false", line,
                    "Written user data should match the expected format");

        }

    }

    @Test
    void testAddMessage() throws IOException {
        dbReader.readMessages();
        dbReader.writeMessages();
        dbReader.addMessage("JDoe456", "JSmith123", "wyd?");
        dbReader.addMessage("JSmith123", "JDoe456", "working on my cs180 homework rn :/");
        dbReader.addMessage("JDoe456", "JSmith123", "its due in like 30 min...");
        dbReader.addMessage("JSmith123", "JDoe456", "I know...");
        try (BufferedReader reader = new BufferedReader(new FileReader(messagesTestFile))) {
            String line = reader.readLine();
            assertEquals("1;JSmith123;JDoe456;Hello!", line,
                    "Written message data should match the expected format");
            line = reader.readLine();
            assertEquals("2;JDoe456;JSmith123;Hey there!", line,
                    "Written message data should match the expected format");
            line = reader.readLine();
            assertEquals("3;JDoe456;JSmith123;wyd?", line,
                    "Written message data should match the expected format");
            line = reader.readLine();
            assertEquals("4;JSmith123;JDoe456;working on my cs180 homework rn :/", line,
                    "Written message data should match the expected format");
            line = reader.readLine();
            assertEquals("5;JDoe456;JSmith123;its due in like 30 min...", line,
                    "Written message data should match the expected format");
            line = reader.readLine();
            assertEquals("6;JSmith123;JDoe456;I know...", line,
                    "Written message data should match the expected format");
        }
    }

    @Test
    void testDeleteMessages() throws IOException {
        dbReader.readMessages();
        dbReader.writeMessages();
        dbReader.deleteMessage(1);
        boolean deleted = true;
        try (BufferedReader reader = new BufferedReader(new FileReader(messagesTestFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] split = line.split(";");
                if (split[0].equals("1")) {
                    deleted = false;
                }
            }

            assertTrue(deleted, "Message with id 1 should not exist after deletion");
        }
    }


    public static void main(String[] args) throws IOException {
        DatabaseReaderTests test = new DatabaseReaderTests();
        test.setUp();
        test.testConstructorDefaults();
        test.testReadUsers();
        test.testReadMessages();
        test.testWriteMessages();
        test.testWriteUsers();
        test.testAddMessage();
        test.testAddUser();
        test.testDeleteMessages();
    }

}
