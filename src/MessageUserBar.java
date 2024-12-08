import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * MessageUserBar
 * Sets up a bar panel that displays usernames
 * and most recent message. Used in mainPanel to
 * display all messaged users.
 *
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version December 6 2024
 */
public class MessageUserBar extends JPanel implements ActionListener {
    private final User user;
    private final User originalUser;
    private final String message;
    private final boolean friend;

    private final JButton userButton;
    private final JButton messageButton;
    private final JButton addFriendButton = new JButton("+");
    private final JButton removeFriendButton = new JButton("-");
    private final JButton blockButton = new JButton("B");
    private final JPanel friendBlockMenu = new JPanel();

    private final Client c;
    private final MainPanel panel;


    public MessageUserBar(User originalUser, User user, String message, Client c, MainPanel panel, boolean friend) {
        this.originalUser = originalUser;
        this.friend = friend;
        this.message = message;
        this.user = user;
        this.c = c;
        this.panel = panel;
        this.setLayout(new BorderLayout());
        friendBlockMenu.setLayout(new GridLayout(0, 2));
        this.add(friendBlockMenu, BorderLayout.EAST);

        this.messageButton = new JButton(message); // Needs to be here because buttons are final
        this.userButton = new JButton(user.getUsername());

        initializeButtons();
    }

    private void initializeButtons() {
        this.add(userButton, BorderLayout.WEST);
        this.add(messageButton, BorderLayout.CENTER);
        addFriendButton.setBackground(new Color(0x99BDBD));
        removeFriendButton.setBackground(new Color(0xF5BDC6));

        if (friend) {
            userButton.setBackground(new Color(0x99BDBD));
            userButton.setOpaque(true);
            userButton.setBorderPainted(false);
            friendBlockMenu.add(removeFriendButton, 0);
            removeFriendButton.addActionListener(this);
            removeFriendButton.setBackground(new Color(0xF5BDC6));
            removeFriendButton.setOpaque(true);
            addFriendButton.setBackground(new Color(0x99BDBD));
            removeFriendButton.setBorderPainted(false);
        } else {
            userButton.setBackground(new Color(0xF5BDC6));
            userButton.setOpaque(true);
            userButton.setBorderPainted(false);
            friendBlockMenu.add(addFriendButton, 0);
            addFriendButton.addActionListener(this);
            removeFriendButton.setBackground(new Color(0xF5BDC6));
            addFriendButton.setBackground(new Color(0x99BDBD));
            addFriendButton.setOpaque(true);
            addFriendButton.setBorderPainted(false);

        }
        friendBlockMenu.add(blockButton, 1);

        userButton.addActionListener(this);
        messageButton.addActionListener(this);
        messageButton.setBackground(new Color(0xFAF2DF));
        messageButton.setOpaque(true);
        messageButton.setBorderPainted(false);
        blockButton.addActionListener(this);
        blockButton.setBackground(new Color(0x040F1B));
        blockButton.setForeground(Color.WHITE);
        blockButton.setOpaque(true);
        blockButton.setBorderPainted(false);
        addFriendButton.repaint();
    }

    public String getMessage() {
        return message;
    }

    public User getUser() {
        return user;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource().equals(userButton)) {
            panel.switchMenu(Menu.VIEWPROFILE, user.getUsername());
        } else if (e.getSource().equals(messageButton)) {
            panel.switchMenu(Menu.MESSAGE, user.getUsername());
        } else if (e.getSource().equals(addFriendButton)) {
            addFriendHandler();
        } else if (e.getSource().equals(removeFriendButton)) {
            removeFriendHandler();
        } else if (e.getSource().equals(blockButton)) {
            blockHandler();
        }
        this.revalidate();
        this.repaint();
        panel.revalidate();
        panel.repaint();
    }

    private void blockHandler() {
        c.updateBlocked(user.getUsername(), true);
        originalUser.addBlocked(user.getUsername());
        panel.removeBar(this);
    }

    public void setUserButtonColor(Color color) {
        userButton.setBackground(color);
    }

    private void addFriendHandler() {
        userButton.setBackground(new Color(0x99BDBD));
        userButton.setOpaque(true);
        userButton.setBorderPainted(false);

        removeFriendButton.setBackground(new Color(0xF5BDC6));
        removeFriendButton.setOpaque(true);
        removeFriendButton.setBorderPainted(false);

        c.updateFriend(user.getUsername(), true);
        originalUser.addFriend(user.getUsername().strip());
        friendBlockMenu.remove(addFriendButton);
        addFriendButton.setBackground(new Color(0x99BDBD));
        friendBlockMenu.add(removeFriendButton, 0);
        if (removeFriendButton.getActionListeners().length == 0) {
            removeFriendButton.addActionListener(this);
        }
    }

    private void removeFriendHandler() {
        userButton.setBackground(new Color(0xF5BDC6));
        userButton.setOpaque(true);
        userButton.setBorderPainted(false);

        removeFriendButton.setOpaque(true);
        removeFriendButton.setBorderPainted(false);
        removeFriendButton.setBackground(new Color(0x99BDBD));
        addFriendButton.setBackground(new Color(0x99BDBD));
        addFriendButton.setOpaque(true);
        addFriendButton.setBorderPainted(false);
        addFriendButton.repaint();
        addFriendButton.revalidate();
        c.updateFriend(user.getUsername(), false);
        originalUser.removeFriend(user.getUsername().strip());
        friendBlockMenu.remove(removeFriendButton);
        friendBlockMenu.add(addFriendButton, 0);
        addFriendButton.addActionListener(this);
        if (addFriendButton.getActionListeners().length == 0) {
            addFriendButton.addActionListener(this);
        }
    }
}