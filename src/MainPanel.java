import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;

/**
 * MainPanel
 * Sets up main menu panel that includes connections to
 * the profile information page, displays user message bars
 * that connect to message chat panels, and allows users
 * to search all users, add/remove friends, and block other users
 *
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version December 6 2024
 */
public class MainPanel extends JPanel implements ActionListener {
    private final JPanel menuBar = new JPanel(); // Top menu bar
    private final JPanel mainContentShell = new JPanel(); // Contains Search and mainContent
    private final JPanel mainContent = new JPanel(); // For messages

    private final MainFrame window;
    private final Client client;
    private User currentUser;

    private final JButton profileButton = new JButton("Profile");
    private final JButton xButton = new JButton("X");
    private final JTextField searchBar = new JTextField("Search Here:");
    private JButton friendsOnly;
    private boolean friendsOnlyDisplay;

    private ArrayList<Message> receivedMessages;
    private ArrayList<MessageUserBar> bars = new ArrayList<>();

    private final ArrayList<User> users = new ArrayList<>();

    public MainPanel(MainFrame window, Client client) {
        this.client = client;
        this.window = window;
        this.setLayout(new BorderLayout());
        this.currentUser = client.getUser();
        receivedMessages = client.getMessages()[1];
        initializeComponents();
    }

    private void initializeComponents() {
        Collections.reverse(receivedMessages);
        friendsOnlyDisplay = true;

        this.add(menuBar, BorderLayout.NORTH);
        this.add(mainContentShell, BorderLayout.CENTER);

        menuBar.setLayout(new BorderLayout());
        menuBar.setPreferredSize(new Dimension(800, 50));
        friendsOnly = new JButton("");
        friendsOnly.setText(!friendsOnlyDisplay ? "Friends Only" : "Show Everyone");
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        leftPanel.setBackground(new Color(0x040F1B));
        leftPanel.add(profileButton);
        leftPanel.add(friendsOnly);


        profileButton.setForeground(Color.WHITE);
        profileButton.setBackground(new Color(0x040F1B));
        profileButton.setOpaque(true);
        profileButton.setBorderPainted(false);

        friendsOnly.setForeground(Color.WHITE);
        friendsOnly.setBackground(new Color(0x040F1B));
        friendsOnly.setOpaque(true);
        friendsOnly.setBorderPainted(false);

        // Add left panel to the menu bar
        menuBar.add(leftPanel, BorderLayout.WEST);

        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new FlowLayout());
        xButton.setForeground(Color.WHITE);
        xButton.setBackground(new Color(0x040F1B));
        xButton.setOpaque(true);
        xButton.setBorderPainted(false);
        rightPanel.add(xButton);
        rightPanel.setBackground(new Color(0x040F1B));
        menuBar.add(rightPanel, BorderLayout.EAST);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new FlowLayout());
        JLabel title = new JLabel("BoilerChat");
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        centerPanel.add(title);
        centerPanel.setForeground(Color.WHITE);
        centerPanel.setBackground(new Color(0x040F1B));
        menuBar.add(centerPanel, BorderLayout.CENTER);

        // Set up the main content area
        mainContent.setLayout(new GridLayout(10, 2));
        mainContent.setBackground(new Color(0xFAF2DF));

        // Wrap mainContent in JScrollPane
        JScrollPane scrollPane = new JScrollPane(mainContent);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        mainContentShell.setLayout(new BorderLayout());
        mainContentShell.add(scrollPane, BorderLayout.CENTER);
        mainContentShell.add(searchBar, BorderLayout.NORTH);

        profileButton.addActionListener(this);
        searchBar.addActionListener(this);
        xButton.addActionListener(this);
        friendsOnly.addActionListener(this);


        makeBars("");

        // focusListener to the search bar to handle placeholder text
        searchBar.addFocusListener(new java.awt.event.FocusListener() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (searchBar.getText().equals("Search Here:")) {
                    searchBar.setText("");
                    searchBar.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (searchBar.getText().isEmpty()) {
                    searchBar.setText("Search Here:"); // Set placeholder text back
                    searchBar.setForeground(Color.GRAY);
                }
            }
        });
    }

    public void makeBars(String query) {
        this.currentUser = client.getUser();
        receivedMessages = client.getMessages()[1];

        for (MessageUserBar bar : bars) {
            mainContent.remove(bar);
        }

        bars = new ArrayList<>();
        ArrayList<MessageUserBar> friendMessageBar = new ArrayList<>();
        ArrayList<MessageUserBar> friendEmptyBar = new ArrayList<>();
        ArrayList<MessageUserBar> unknownMessageBar = new ArrayList<>();
        ArrayList<MessageUserBar> unknownEmptyBar = new ArrayList<>();

        ArrayList<User> users = client.searchUser(query);
        if (users == null) {
            return;
        }

        for (User u : users) {
            String message = getMostRecentMessage(receivedMessages, u);
            if (u.getUsername().equals(currentUser.getUsername()))
                continue;
            if (contains(currentUser.getBlocked(), u.getUsername().trim()) != null) {
                continue;
            }
            boolean friend = contains(currentUser.getFriends(), u.getUsername().trim()) != null;
            MessageUserBar bar = new MessageUserBar(currentUser, u, message, client, this, friend);
            bar.setPreferredSize(new Dimension(BoxLayout.X_AXIS, 100));
            if (friend) {
                if (message.equals(Constant.EMPTY_MESSAGE))
                    friendEmptyBar.add(bar);
                else
                    friendMessageBar.add(bar);
            } else {
                if (message.equals(Constant.EMPTY_MESSAGE))
                    unknownEmptyBar.add(bar);
                else
                    unknownMessageBar.add(bar);
            }
        }

        bars.addAll(friendMessageBar);
        bars.addAll(friendEmptyBar);

        if (!friendsOnlyDisplay) {
            bars.addAll(unknownMessageBar);
            if (!query.isEmpty()) {
                bars.addAll(unknownEmptyBar);
            }
        }


        for (MessageUserBar bar : bars) {
            mainContent.add(bar);
        }

        mainContent.revalidate();
        mainContent.repaint();
    }


    private String getMostRecentMessage(ArrayList<Message> messages, User user) {
        for (Message message : messages) {
            if (message.getSender().strip().equals(user.getUsername().strip())) {
                return message.getMessage();
            }
        }
        return Constant.EMPTY_MESSAGE;
    }

    private User contains(ArrayList<User> users, String user) {
        for (User u : users) {
            if (u.getUsername().equals(user) && !currentUser.getUsername().equals(user))
                return u;
        }
        return null;
    }

    private String contains(String[] users, String user) {
        for (String u : users) {
            if (u.trim().equals(user) && !currentUser.getUsername().trim().equals(user))
                return u;
        }
        return null;
    }

    public void removeBar(MessageUserBar bar) {
        mainContent.remove(bar);
        this.bars.remove(bar);
        this.repaint();
        this.revalidate();
        mainContent.revalidate();
        mainContent.repaint();
    }

    public void switchMenu(Menu newMenu, String userToMessage) {
        SwingUtilities.invokeLater(() -> window.switchMenus(newMenu, this, userToMessage));
    }

    public void switchMenu(Menu newMenu) {
        if (newMenu.equals(Menu.MESSAGE)) {
            throw new RuntimeException("No User to Message");
        }
        switchMenu(newMenu, null);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        this.currentUser = client.getUser();
        makeBars("");
        if (e.getSource().equals(searchBar)) {
            searchHandler(e);
        } else if (e.getSource().equals(profileButton)) {
            profileButtonHandler();
        } else if (e.getSource().equals(xButton)) {
            client.exit();
            window.dispose();
        } else if (e.getSource().equals(friendsOnly)) {
            toggleFriendsOnly();
        }
        this.revalidate();
        this.repaint();
    }

    private void toggleFriendsOnly() {
        friendsOnlyDisplay = !friendsOnlyDisplay;
        friendsOnly.setText(!friendsOnlyDisplay ? "Friends Only" : "Show Everyone");
        makeBars("");
    }

    private void searchHandler(ActionEvent e) {
        JTextField s = (JTextField) e.getSource();
        makeBars(s.getText());
    }

    private void profileButtonHandler() {
        switchMenu(Menu.PROFILE);
    }

}