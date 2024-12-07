import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

/**
 * MessageTests
 * Tests Message class, including message and photo message information storage.
 * Also tests photo message encoding and decoding
 *
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version December 6 2024
 */

class MessageTests {

    private Message message;
    private Message photoMessage;


    @BeforeEach
    void createMessage() {
        message = new Message(0, "JSmith123", "AliceJ", "Hey! How are you doing?");
        try {
            byte[] testPhotoBytes = Files.readAllBytes(Paths.get("Files/sample_message_pic.jpg"));
            photoMessage = new Message(0, "JSmith123", "AliceJ", "I love dogs!",
                    testPhotoBytes);
        } catch (IOException e) {
            System.out.println("test photo not found");
        }
    }

    @Test
    void testMessageConstructor() {
        assertEquals("JSmith123", message.getSender(), "Sender should be JSmith123");
        assertEquals("AliceJ", message.getReceiver(), "Reciever should be AliceJ");
        assertEquals("Hey! How are you doing?", message.getMessage(),
                "Message should be \"Hey! How are you doing?\"");
    }

    @Test
    void testFullConstructor() {
        Message newMessage = new Message("JDoe456", "DGreen456", "This is a test message");
        assertEquals("JDoe456", newMessage.getSender(), "Sender should be 'JDoe456'");
        assertEquals("DGreen456", newMessage.getReceiver(), "Receiver should be JDoe456");
        assertEquals("This is a test message", newMessage.getMessage(),
                "Message should be This is a test message");
    }

    @Test
    void testGettersSetters() {
        message.setSender("FBlack22");
        message.setReceiver("GKing111");
        message.setMessage("Hello!");

        assertEquals("FBlack22", message.getSender(), "Sender should be FBlack22");
        assertEquals("GKing111", message.getReceiver(), "Receiver should be GKing111");
        assertEquals("Hello!", message.getMessage(), "Message should be Hello!");
    }

    @Test
    void testToString() {
        String expected = "0␞JSmith123␞AliceJ␞Hey! How are you doing?␞None";
        assertEquals(expected, message.toString(), "toString should match the expected format");
    }

    @Test
    void testNoPhotoCase() {
        String expected = "None";
        assertEquals(expected, message.getPhoto(), "Photo should be listed as none for message 1");
    }

    @Test
    void testEncodeDecodePhoto() {

        try {
            byte[] testPhotoBytes = Files.readAllBytes(Paths.get("Files/sample_message_pic.jpg"));
            Message photoMessageDuplicate = new Message(0, "AliceJ", "JSmith123",
                    "I also love dogs!", testPhotoBytes);
            assertEquals(photoMessage.getPhoto(), photoMessageDuplicate.getPhoto(), "photos should be equal");

            byte[] photoBytes = Files.readAllBytes(Paths.get("Files/sample_message_pic.jpg"));
            String encodedPhoto = photoMessage.getPhoto();
            assertNotNull(encodedPhoto, "Encoded photo should not be null");

            byte[] decodedBytes = photoMessage.decodePhoto();
            assertNotNull(decodedBytes, "Decoded bytes should not be null");

            // Assert that the decoded bytes match the original photo byte data
            assertArrayEquals(photoBytes, decodedBytes,
                    "Decoded photo bytes should match the original photo bytes");

        } catch (IOException e) {
            System.out.println("test photo not found");
        }
    }


}
