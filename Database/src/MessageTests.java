import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
/**
 * Message class test cases
 *
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Chase Koester, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version November 3 2024
 */
class MessageTests {

    private Message message;

    @BeforeEach
    void createMessage() {
        message = new Message(0,"JSmith123", "AliceJ", "Hey! How are you doing?");
    }

    @Test
    void testMessageConstructor() {
        assertEquals("JSmith123", message.getSender(), "Sender should be JSmith123");
        assertEquals("AliceJ", message.getReceiver(), "Reciever should be AliceJ");
        assertEquals("Hey! How are you doing?", message.getMessage(), "Message should be \"Hey! How are you doing?\"");
    }

    @Test
    void testFullConstructor() {
        Message newMessage = new Message(1,"JDoe456", "DGreen456", "This is a test message");
        assertEquals("JDoe456", newMessage.getSender(), "Sender should be 'JDoe456'");
        assertEquals("DGreen456", newMessage.getReceiver(), "Receiver should be JDoe456");
        assertEquals("This is a test message", newMessage.getMessage(), "Message should be This is a test message");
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
        System.out.println(message.toString());
        String expected = "Message{id=0, sender=JSmith123, receiver=AliceJ, message='Hey! How are you doing?'}";
        assertEquals(expected, message.toString(), "toString should match the expected format");
    }
}
