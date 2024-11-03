import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.*;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;
/**
 * Database reader test cases
 *
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Chase Koester, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version November 3 2024
 */

public class DatabaseReaderTests {
    private DatabaseReader dbReader;
    private final String usersTestFile = "test_users.txt";
    private final String messagesTestFile = "test_messages.txt";

    @BeforeEach
    void setUp() throws IOException {
        dbReader = new DatabaseReader(usersTestFile, messagesTestFile);

        //test data setup
        //usernames
        //String username;String password;String image;String[] friends;String[] blocked
        //String username;String password
        try (PrintWriter writer = new PrintWriter(new FileWriter(usersTestFile))) {
            writer.println("JSmith123;123456;/Images/image1.png;[AliceJ,CWhite99,DGreen456];[BBrown321,FBlack22]");
            writer.println("JDoe456;password");
        }

        //messages
        //int id;int sender;int reciever;String message
        try (PrintWriter writer = new PrintWriter(new FileWriter(messagesTestFile))) {
            writer.println("1;JSmith123;JDoe456;Hello!");
            writer.println("2;JDoe456;JSmith123;Hey there!");
        }
    }

    @Test
    void testConstructorDefaults() {
        DatabaseReader defaultDbReader = new DatabaseReader(null, null);
        assertEquals("Database/Files/users.txt", defaultDbReader.getUsersDatabasePath(), "Default users path should be 'Database/Files/users.txt'");
        assertEquals("Database/Files/messages.txt", defaultDbReader.getMessageDatabasePath(), "Default messages path should be 'Database/Files/messages.txt'");
    }

    @Test
    void testReadUsers() {
        ArrayList<User> users = dbReader.readUsers();

        assertNotNull(users, "Users list should not be null");
        assertEquals(2, users.size(), "Users list should contain 2 users");

        User firstUser = users.getFirst();
        assertEquals("JSmith123", firstUser.getUsername(), "First user username should be 'JSmith123'");
        assertArrayEquals(new String[]{"AliceJ", "CWhite99", "DGreen456"}, firstUser.getFriends(), "First user's friends list should match");
        assertEquals("123456", firstUser.getPassword(), "First user password should be '123456'");
        assertArrayEquals(new String[]{"BBrown321" ,"FBlack22"}, firstUser.getBlocked(), "First user's blocked list should match");

        User secondUser = users.get(1);
        assertEquals("JDoe456", secondUser.getUsername(), "Second user username should be 'JDoe456'");
    }

    @Test
    void testWriteUsers() throws IOException {
        dbReader.readUsers();
        dbReader.writeUsers();

        try (BufferedReader reader = new BufferedReader(new FileReader(usersTestFile))) {
            String line = reader.readLine();
            assertEquals("JSmith123;123456;/Images/image1.png;[AliceJ,CWhite99,DGreen456];[BBrown321,FBlack22]", line, "Written user data should match the expected format");
            line = reader.readLine();
            assertEquals("JDoe456;password;;[];[]", line, "Written user data should match the expected format");
            //output when only username and password is made^

        }
    }

    @Test
    void testReadMessages() {
        ArrayList<Message> messages = dbReader.readMessages();

        assertNotNull(messages, "Messages list should not be null");
        assertEquals(2, messages.size(), "Messages list should contain 2 messages");

        Message firstMessage = messages.getFirst();
        assertEquals("JSmith123", firstMessage.getSender(), "First message sender should be 'JSmith123'");
        assertEquals("JDoe456", firstMessage.getReceiver(), "First message receiver should be 'JDoe456'");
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
            assertEquals("1;JSmith123;JDoe456;Hello!", line, "Written message data should match the expected format");
            line = reader.readLine();
            assertEquals("2;JDoe456;JSmith123;Hey there!", line, "Written message data should match the expected format");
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
    }

}
