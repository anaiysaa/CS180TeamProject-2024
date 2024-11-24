import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class FriendsFrame {
    private JFrame friendFrame = new JFrame("Friend List");
    private JPanel panel = new JPanel();
    private User current;
    private String[] friends;
    private int friendCount;
    private JPanel menu = new JPanel();
    private JPanel optionPanel = new JPanel();
    private JButton back = new JButton("<-");
    private JButton close = new JButton("X");
    private JButton remove = new JButton("Remove");
    private JTextField removeField = new JTextField();
    protected JButton unfriend = new JButton("Unfriend");


    public FriendsFrame(User user) {
        current = user;
        friendFrame.setLayout(new BorderLayout());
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
        // Addedd all Panels to Frame
        menu.add(remove, BorderLayout.CENTER);
        menu.add(close, BorderLayout.EAST);
        menu.add(back, BorderLayout.WEST);
        friendFrame.add(menu, BorderLayout.NORTH);
        friendFrame.add(panel);
        friendFrame.setSize(480, 620);

        friendFrame.setLocationRelativeTo(null);
        friendFrame.setVisible(true);


    }

    ActionListener action = new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            //Closes GUI
            if (e.getSource() == close) {
                friendFrame.dispose();
            }
            // Goes to Friend Frame
            if (e.getSource() == back) {
                friendFrame.dispose();
                new ProfileFrame(current);
            }
            // Updates page to remove friend support
            if (e.getSource() == remove) {
                removeField.setColumns(10);
                optionPanel.add(unfriend, BorderLayout.WEST);
                optionPanel.add(removeField, BorderLayout.NORTH);
                unfriend.addActionListener(action);
                friendFrame.add(optionPanel, BorderLayout.SOUTH);

                panel.revalidate();
            }
            if (e.getSource() == unfriend) {
                removeFriend(removeField.getText());
                friendFrame.dispose();
                new FriendsFrame(current);


            }


        }
    };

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
