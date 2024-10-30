import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    private User user;

    @BeforeEach
    void createUsers() {
        user = new User("JSmith123", "John Smith", "123456", "/Images/image_1.png",
                new String[]{"AliceJ", "CWhite99", "DGreen456"});
    }

    @Test
    void testUsernameConstructor() {
        assertEquals("JSmith123", user.getUsername(), "Username should be 'JSmith123'");
        assertEquals("123456", user.getPassword(), "Password should be '123456'");
        assertArrayEquals(new String[]{"AliceJ", "CWhite99", "DGreen456"}, user.getFriends(), "Friends should match the provided array");
        assertArrayEquals(new String[]{"JDoe456", "BBrown321", "FBlack22"}, user.getBlocked(), "Blocked users should match the provided array");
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
        String expected = "User{username='JSmith123', name='John Smith', image='/Images/image_1.png', password='123456', friends=[AliceJ, CWhite99, DGreen456], blocked=[JDoe456, BBrown321, FBlack22]}";
        assertEquals(expected, user.toString(), "toString should match the expected format");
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
}
