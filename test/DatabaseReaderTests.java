import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DatabaseReaderTests
 * Tests all database storage and reading methods. Makes sure user and message
 * data is being written to and stored in files properly. Also ensures photo encoding
 * and decoding methods don't lose data.
 *
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version December 6 2024
 */

public class DatabaseReaderTests {
    private DatabaseReader dbReader;
    private final String usersTestFile = "Files/test_users.txt";
    private final String messagesTestFile = "Files/test_messages.txt";

    @BeforeEach
    void setUp() throws IOException {
        dbReader = new DatabaseReader(usersTestFile, messagesTestFile);
        byte[] testPhotoBytes = Files.readAllBytes(Paths.get("Files/defaultProfilePicture.jpg"));
        String testProfilePic = dbReader.encodeData(testPhotoBytes);

        //test data setup
        //usernames
        //String username␞String password␞String image␞String[] friends␞String[] blocked
        //String username␞String password
        try (PrintWriter writer = new PrintWriter(new FileWriter(usersTestFile))) {
            writer.println("JSmith123␞123456␞" + testProfilePic + "␞[AliceJ,CWhite99,DGreen456]␞" +
                    "[BBrown321,FBlack22]");
            writer.println("JDoe456␞password");
            writer.flush();
        }

        //messages
        //int id;int sender;int reciever;String message
        try (PrintWriter writer = new PrintWriter(new FileWriter(messagesTestFile))) {
            writer.println("1␞JSmith123␞JDoe456␞Hello!␞None␞");
            writer.println("2␞JDoe456␞JSmith123␞Hey there!␞None␞");
        }
    }

    @Test
    void testConstructorDefaults() {
        DatabaseReader defaultDbReader = new DatabaseReader(null, null);
        assertEquals("Files/users.txt", defaultDbReader.getUsersDatabasePath(),
                "Default users path should be 'Files/users.txt'");
        assertEquals("Files/messages.txt", defaultDbReader.getMessageDatabasePath(),
                "Default messages path should be 'Files/messages.txt'");
    }

    @Test
    void testReadUsers() {
        ArrayList<User> users = dbReader.readUsers();

        assertNotNull(users, "Users list should not be null");
        assertEquals(2, users.size(), "Users list should contain 2 users");

        User firstUser = users.get(0);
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
        dbReader.writeUsers();

        try (BufferedReader reader = new BufferedReader(new FileReader(usersTestFile))) {
            String line = reader.readLine();
            byte[] testPhotoBytes = Files.readAllBytes(Paths.get("Files/defaultProfilePicture.jpg"));
            String testProfilePic = dbReader.encodeData(testPhotoBytes);
            assertEquals("JSmith123␞123456␞" + testProfilePic +
                            "␞[AliceJ␟CWhite99␟DGreen456]␞[BBrown321␟FBlack22]", line,
                    "Written user data should match the expected format");

            line = reader.readLine();
            assertEquals("JDoe456␞password␞None␞[]␞[]", line,
                    "Written user data should match the expected format");
            //output when only username and password is made^
        }
    }

    @Test
    void testReadMessages() {
        ArrayList<Message> messages = dbReader.readMessages();

        assertNotNull(messages, "Messages list should not be null");
        assertEquals(2, messages.size(), "Messages list should contain 2 messages");

        Message firstMessage = messages.get(0);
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
            assertEquals("1␞JSmith123␞JDoe456␞Hello!␞None", line,
                    "Written message data should match the expected format");
            line = reader.readLine();
            assertEquals("2␞JDoe456␞JSmith123␞Hey there!␞None", line,
                    "Written message data should match the expected format");
        }
    }

    @Test
    void testAddUser() throws IOException {
        dbReader.readUsers();
        dbReader.addUser("AnaJones", "32918");
        dbReader.addUser("Christina", "randomPassword");
        dbReader.addUser("Gojo", "1800Test", "None", new String[]{"Christina", "AnaJones"},
                new String[]{"Geto"});
        dbReader.writeUsers();

        try (BufferedReader reader = new BufferedReader(new FileReader(usersTestFile))) {
            String line = reader.readLine();
            byte[] testPhotoBytes = Files.readAllBytes(Paths.get("Files/defaultProfilePicture.jpg"));
            String testProfilePic = dbReader.encodeData(testPhotoBytes);
            assertEquals("JSmith123␞123456␞" + testProfilePic +
                            "␞[AliceJ␟CWhite99␟DGreen456]␞[BBrown321␟FBlack22]", line,
                    "Written user data should match the expected format");
            line = reader.readLine();
            assertEquals("JDoe456␞password␞None␞[]␞[]", line,
                    "Written user data should match the expected format");
            line = reader.readLine();
            assertEquals("AnaJones␞32918␞None␞[]␞[]", line,
                    "Written user data should match the expected format");
            line = reader.readLine();
            assertEquals("Christina␞randomPassword␞None␞[]␞[]", line,
                    "Written user data should match the expected format");
            line = reader.readLine();
            assertEquals("Gojo␞1800Test␞None␞[Christina␟AnaJones]␞[Geto]", line,
                    "Written user data should match the expected format");

        }

    }

    @Test
    void testAddMessage() throws IOException {
        dbReader.readMessages();
        dbReader.writeMessages();
        dbReader.addMessage("JDoe456", "JSmith123", "wyd?");
        dbReader.addMessage("JSmith123", "JDoe456", "working on my cs180 homework rn :/");
        dbReader.addMessage("JDoe456", "JSmith123", "its due in like 30 min...", "None");
        dbReader.addMessage("JSmith123", "JDoe456", "I know...");
        byte[] testPhotoMessageBytes = Files.readAllBytes(Paths.get("Files/sample_message_pic.jpg"));
        String testPhotoMessage = dbReader.encodeData(testPhotoMessageBytes);
        dbReader.addMessage("JSmith123", "AliceJ", "I love dogs!", testPhotoMessageBytes);
        try (BufferedReader reader = new BufferedReader(new FileReader(messagesTestFile))) {
            String line = reader.readLine();
            assertEquals("1␞JSmith123␞JDoe456␞Hello!␞None", line,
                    "Written message data should match the expected format");
            line = reader.readLine();
            assertEquals("2␞JDoe456␞JSmith123␞Hey there!␞None", line,
                    "Written message data should match the expected format");
            line = reader.readLine();
            assertEquals("3␞JDoe456␞JSmith123␞wyd?␞None", line,
                    "Written message data should match the expected format");
            line = reader.readLine();
            assertEquals("4␞JSmith123␞JDoe456␞working on my cs180 homework rn :/␞None", line,
                    "Written message data should match the expected format");
            line = reader.readLine();
            assertEquals("5␞JDoe456␞JSmith123␞its due in like 30 min...␞None", line,
                    "Written message data should match the expected format");
            line = reader.readLine();
            assertEquals("6␞JSmith123␞JDoe456␞I know...␞None", line,
                    "Written message data should match the expected format");

            String photoOutput = dbReader.encodeData(testPhotoMessageBytes);
            line = reader.readLine();
            assertEquals("7␞JSmith123␞AliceJ␞I love dogs!␞" + photoOutput, line,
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
                String[] split = line.split("␞");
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

    void testEncodeDecodePhoto() {

        try {
            byte[] testPhotoBytes = Files.readAllBytes(Paths.get("Files/sample_message_pic.jpg"));
            String encoded = dbReader.encodeData(testPhotoBytes);
            byte[] decoded = dbReader.decodePhoto(encoded);
            assertEquals(decoded, testPhotoBytes, "photo bytes should be equal to the original photo");

            byte[] photoBytes = Files.readAllBytes(Paths.get("Files/sample_message_pic.jpg"));
            String encodedPhoto = dbReader.encodeData(photoBytes);
            assertNotNull(encoded, "Encoded photo should not be null");
            byte[] decodedPhoto = dbReader.decodePhoto(encodedPhoto);
            assertNotNull(decoded, "Decoded bytes should not be null");

        } catch (IOException e) {
            System.out.println("test photo not found");
        }
    }
}
