import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.net.URL;


public class ProfilePanel extends JPanel {
    private User current;
    private JButton showPassword = new JButton("Show Password");
    private JLabel password = new JLabel();
    private JPanel panel = new JPanel();
    private JPanel panelTwo = new JPanel();
    private JPanel bigPanel = new JPanel();
    private JPanel finalPanel = new JPanel();
    private ImageIcon icon = new ImageIcon();
    private JButton friendButton = new JButton("+");
    private StringBuilder abstractPass = new StringBuilder();
    private JButton blockButton = new JButton("+");
    private JPanel topMenu;
    private JButton back = new JButton("<-");
    private JButton close = new JButton("X");
    private MainFrame frame;


    public ProfilePanel(User user, MainFrame frame) {
        this.frame = frame;


        panel = new JPanel();
        this.setLayout(new BorderLayout());
        panelTwo = new JPanel();
        topMenu = new JPanel();
        topMenu.setBackground(Color.lightGray);
        current = user;


        panelTwo.setLayout(new BoxLayout(panelTwo, BoxLayout.Y_AXIS));
        bigPanel.setLayout(new BoxLayout(bigPanel, BoxLayout.X_AXIS));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        topMenu.setLayout(new BorderLayout());

        friendButton.setFont(new Font("Arial", Font.PLAIN, 18));
        blockButton.setFont(new Font("Arial", Font.PLAIN, 18));

        // Panel Dimensions
        panel.setBorder(BorderFactory.createEmptyBorder(50, 0, 120, 0));
        panelTwo.setBorder(BorderFactory.createEmptyBorder(77, 0, 112, 0));
        bigPanel.setBorder(BorderFactory.createEmptyBorder(50, 100, 0, 100));
        //Sets Labels

        JLabel blocked = new JLabel("Blocked Users");
        JLabel friends = new JLabel("Friends");
        friends.setFont(new Font("Arial", Font.PLAIN, 18));
        blocked.setFont(new Font("Arial", Font.PLAIN, 18));
        showPassword.setFont(new Font("Arial", Font.PLAIN, 18));
        showPassword.setMinimumSize(new Dimension(0, (int) friends.getSize().getHeight()));

        // Password abstracted to protect it
        JLabel username = new JLabel("Username: " + user.getUsername());
        username.setFont(new Font("Arial", Font.PLAIN, 18));
        for (int i = 0; i < user.getPassword().length(); i++) {
            abstractPass.append("*");
        }
        password = new JLabel(String.valueOf("Password: " + abstractPass));
        password.setFont(new Font("Arial", Font.PLAIN, 18));


        // Adds Image
        loadImage();

        //Button Creation
        topMenu.add(back, BorderLayout.WEST);
        topMenu.add(close, BorderLayout.EAST);

        //ActionListeners
        setActionListeners();

        // Adds Panel Two
        panelTwo.add(showPassword);
        panelTwo.add(Box.createVerticalGlue());
        panelTwo.add(friendButton);
        panelTwo.add(Box.createVerticalGlue());
        panelTwo.add(blockButton);


        // Adds to Panel
        panel.add(username);
        panel.add(Box.createVerticalGlue());
        panel.add(password);
        panel.add(Box.createVerticalGlue());
        panel.add(friends);
        panel.add(Box.createVerticalGlue());
        panel.add(blocked);

        //Add panels to bigPanel
        bigPanel.add(panel);
        bigPanel.add(Box.createHorizontalGlue());
        bigPanel.add(panelTwo);

        //Adds to main page
        JPanel imagePanel = new JPanel();
        imagePanel.setLayout(new BorderLayout());
        imagePanel.add(new JLabel(icon), BorderLayout.CENTER);
        finalPanel.setLayout(new BoxLayout(finalPanel, BoxLayout.Y_AXIS));
        finalPanel.add(Box.createRigidArea(new Dimension(50, 50)));
        finalPanel.add(imagePanel);
        finalPanel.add(bigPanel);

        this.add(finalPanel, BorderLayout.CENTER);
        this.add(topMenu, BorderLayout.NORTH);
        revalidate();
        repaint();
    }

    private void setActionListeners() {
        showPassword.addActionListener(action);
        friendButton.addActionListener(action);
        blockButton.addActionListener(action);
        back.addActionListener(action);
        close.addActionListener(action);
    }

    private void loadImage() {
        if (current.decodeImage() == null) {
//          icon = new ImageIcon("noPic.png");
            try { // Not sure why image wasn't working for me, replaced with this for testing
                icon = new ImageIcon(ImageIO.read(new URL("https://static.vecteezy.com/system/resources/thumbnails/024/983/914/small/simple-user-default-icon-free-png.png")));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            icon = new ImageIcon(current.decodeImage());
        }
        icon = new ImageIcon(icon.getImage().getScaledInstance(250, 250, Image.SCALE_DEFAULT));
    }


    // Action Listener
    ActionListener action = new ActionListener() {
        int count = 0;

        @Override
        public void actionPerformed(ActionEvent e) {
            //Show and Hide Password
            if (e.getSource() == showPassword) {

                if (count % 2 == 0) {
                    password.setText("Password: " + current.getPassword());
                    showPassword.setText("Hide Password");

                } else {
                    password.setText(String.valueOf("Password: " + abstractPass));
                    showPassword.setText("Show Password");
                    showPassword.setFont(new Font("Arial", Font.PLAIN, 18));

                }
                count++;
            }
            // Goes to Friend Page
            if (e.getSource() == friendButton) {
                handleFriends();
            } else if (e.getSource() == blockButton) {
                handleBlocked();
            }
            // Goes to Main Page
            if (e.getSource() == back) {
                handleBack();
            }
            // Closes GUI
            if (e.getSource() == close) {
                frame.exit();
            }
        }
    };

    private void handleBack() {
        SwingUtilities.invokeLater(() -> frame.switchMenus(Menu.MAIN, this, null));
    }

    private void handleBlocked() {
        SwingUtilities.invokeLater(() -> frame.switchMenus(Menu.BLOCKED, this, null));
    }

    public void handleFriends() {
        SwingUtilities.invokeLater(() -> frame.switchMenus(Menu.FRIEND, this, null));

    }

}




