import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
/**
 * User class test cases
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Chase Koester, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version November 3 2024
 */
public class UserTests {

    private User user;

    @BeforeEach
    void createUser() {
        user = new User("JSmith123", "123456", "/Images/image_1.png",
                new String[]{"AliceJ", "CWhite99", "DGreen456"}, new String[]{"BBrown321", "FBlack22"});
    }

    @Test
    void testUsernameConstructor() {
        assertEquals("JSmith123", user.getUsername(), "Username should be 'JSmith123'");
        assertEquals("123456", user.getPassword(), "Password should be '123456'");
        assertArrayEquals(new String[]{"AliceJ", "CWhite99", "DGreen456"}, user.getFriends(), "Friends should match the provided array");
        assertArrayEquals(new String[]{"BBrown321", "FBlack22"}, user.getBlocked(), "Blocked users should match the provided array");
    }

    @Test
    void testFullConstructor() {
        User newUser = new User("JDoe456", "password1");
        assertEquals("JDoe456", newUser.getUsername(), "Username should be 'JDoe456'");
        assertArrayEquals(new String[]{}, newUser.getFriends(), "Friends should be an empty array");
        assertArrayEquals(new String[]{}, newUser.getBlocked(), "Blocked users should be an empty array");
    }

    @Test
    void testGettersSetters() {
        user.setUsername("UpdatedUsername");
        user.setFriends(new String[]{"JDoe456", "GKing111"});
        user.setBlocked(new String[]{"AliceJ"});

        assertEquals("UpdatedUsername", user.getUsername(), "Username should be updated to 'UpdatedUsername'");
        assertArrayEquals(new String[]{"JDoe456", "GKing111"}, user.getFriends(), "Friends should be updated to ['JDoe456', 'GKing111']");
        assertArrayEquals(new String[]{"AliceJ"}, user.getBlocked(), "Blocked users should be updated to ['AliceJ']");
    }

    @Test
    void testToString() {
        String expected = "User{username='JSmith123', password='123456', image='/Images/image_1.png', friends=[AliceJ, CWhite99, DGreen456], blocked=[BBrown321, FBlack22], isPublic=true}";
        assertEquals(expected, user.toString(), "toString should match the expected format");
    }
    @Test
    void testsAddFriends() {
        user.addFriend("BillyBob444");
        assertTrue(Arrays.asList(user.getFriends()).contains("BillyBob444"), "Name not added to friends list");
    }

    @Test
    void testsBlock() {
        user.addBlocked("Beetroot555");
        assertTrue(Arrays.asList(user.getBlocked()).contains("Beetroot555"), "Name not added to block list");
    }

    @Test
    void testEmptyFriendsAndBlockedLists() {
        User emptyUser = new User("EBlue123", "password2");
        assertArrayEquals(new String[]{}, emptyUser.getFriends(), "Friends should be an empty array");
    }

    @Test
    void testSetNameAndImage() {
        user.setImage("/Images/newImage.png");

        assertEquals("/Images/newImage.png", user.getImage(), "Image should be updated to '/Images/newImage.png'");
    }

    @Test
    void testIsPublic() {
        user.setPublic(false);
        assertFalse(user.isPublic(), "User should be private");
    }
}
