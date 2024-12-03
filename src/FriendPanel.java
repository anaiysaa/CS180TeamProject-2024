import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class FriendPanel extends JPanel {
    private final MainFrame frame;
    private final JPanel panel = new JPanel();
    private final User current;
    private final String[] friends;
    private int friendCount;
    private final JPanel menu = new JPanel();
    private final JPanel optionPanel = new JPanel();
    private final JButton back = new JButton("<-");
    private final JButton close = new JButton("X");
    private final JButton remove = new JButton("Remove");
    private final JTextField removeField = new JTextField();
    protected JButton unfriend = new JButton("Unfriend");


    public FriendPanel(User user, MainFrame frame) {
        this.frame = frame;
        current = user;
        this.setLayout(new BorderLayout());
        friendCount = current.getFriends().length;
        friends = current.getFriends();
        //friends[]
        for (int i = 0; i < friendCount; i++) {
            createFriend(friends[i]);
        }
        //Layout Configs
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        menu.setLayout(new BorderLayout());
        // ActionListening
        close.addActionListener(action);
        back.addActionListener(action);
        remove.addActionListener(action);
        // Added all Panels to Frame
        menu.add(remove, BorderLayout.CENTER);
        menu.add(close, BorderLayout.EAST);
        menu.add(back, BorderLayout.WEST);
        this.add(menu, BorderLayout.NORTH);
        this.add(panel);
    }

    ActionListener action = new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            //Closes GUI
            if (e.getSource() == close) {
                frame.exit();
            }
            // Goes to Friend Frame
            if (e.getSource() == back) {
                backHandler();
            }
            // Updates page to remove friend support
            if (e.getSource() == remove) {
                removeHandler();
            }
            if (e.getSource() == unfriend) {
                unfriendHandler();
            }
            panel.revalidate();
        }
    };

    private void backHandler() {
        frame.switchMenus(Menu.PROFILE, this, null);
    }

    private void removeHandler() {
        removeField.setColumns(10);
        optionPanel.add(unfriend, BorderLayout.WEST);
        optionPanel.add(removeField, BorderLayout.NORTH);
        unfriend.addActionListener(action);
        this.add(optionPanel, BorderLayout.SOUTH);
    }

    private void unfriendHandler() {
        removeFriend(removeField.getText());
        this.revalidate();
    }

    // Method for Creating friend so that support for additional info can be added
    private void createFriend(String user) {
        JLabel friendInput = new JLabel(user);
        JPanel friendPanel = new JPanel();
        friendInput.setAlignmentX(Component.CENTER_ALIGNMENT);
        friendPanel.add(friendInput);
        panel.add(friendPanel);


    }
    //Method for removing Friends

    private void removeFriend(String friendName) {

        String[] newFriendArray = new String[0];
        int count = 0;
        for (int i = 0; i < friendCount; i++) {
            if (friends[i].equals(friendName)) {
                newFriendArray = new String[friendCount - 1];

                friendCount--;
                count++;

            }
        }
        if (count == 0) {
            return;
        }
        int n = 0;
        for (int i = 0; i < friendCount; i++) {
            if (friends[i].equals(friendName)) {
                newFriendArray[i] = friends[i + 1];
                n = 1;
                continue;
            }
            newFriendArray[i] = friends[i + n];
        }
        current.setFriends(newFriendArray);
    }
}
