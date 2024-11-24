import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;


public class ProfileFrame extends JComponent {
    private User current;
    private JButton showPassword = new JButton("Show Password");
    private JLabel password = new JLabel();
    private JPanel panel = new JPanel();
    private JPanel panelTwo = new JPanel();
    private JPanel picPanel = new JPanel();
    private JPanel bigPanel = new JPanel();
    private ImageIcon icon = new ImageIcon();
    private JFrame profilePage = new JFrame();
    private JButton friendButton = new JButton("+");
    private StringBuilder abstractPass = new StringBuilder();
    private JButton blockButton = new JButton("+");
    private JPanel menu;
    private JButton back = new JButton("<-");
    private JButton close = new JButton("X");
    private JLabel profilePic;


    public ProfileFrame(User user) {
        //Makes the Frame and Panel


        profilePage.setSize(480, 620);
        profilePage.setLayout(new BorderLayout());
        profilePage.setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE);
        profilePage.setTitle(user.getUsername() + "'s Profile");


        panel = new JPanel();
        panelTwo = new JPanel();
        menu = new JPanel();
        menu.setBackground(Color.lightGray);
        current = user;


        panelTwo.setLayout(new BoxLayout(panelTwo, BoxLayout.Y_AXIS));
        bigPanel.setLayout(new BoxLayout(bigPanel, BoxLayout.X_AXIS));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        menu.setLayout(new BorderLayout());

        // Panel Dimensions


        panel.setBorder(BorderFactory.createEmptyBorder(50, 0, 120, 0));
        panelTwo.setBorder(BorderFactory.createEmptyBorder(77, 0, 112, 0));
        bigPanel.setBorder(BorderFactory.createEmptyBorder(280, 100, 0, 80));
        //Sets Labels

        JLabel blocked = new JLabel("Blocked Users");
        JLabel friends = new JLabel("Friends");
        // Password abstracted to protect it

        JLabel username = new JLabel("Username: " + user.getUsername());
        for (int i = 0; i < user.getPassword().length(); i++) {
            abstractPass.append("*");
        }
        password = new JLabel(String.valueOf("Password: " + abstractPass));


        // Adds Image
        if (current.decodeImage() == null) {
            icon = new ImageIcon("noPic.png");
            icon = new ImageIcon(icon.getImage().getScaledInstance(150, 150, Image.SCALE_DEFAULT));
            profilePic = new JLabel(icon);
            profilePic.setBounds(165, 130, 150, 150);
            picPanel.add(profilePic);
        } else {
            icon = new ImageIcon(current.decodeImage());
            icon = new ImageIcon(icon.getImage().getScaledInstance(150, 150, Image.SCALE_DEFAULT));
            profilePic = new JLabel(icon);
            profilePic.setBounds(165, 130, 150, 150);
            picPanel.add(profilePic);
        }


        //Button Creation
        menu.add(back, BorderLayout.WEST);
        menu.add(close, BorderLayout.EAST);

        //ActionListeners
        showPassword.addActionListener(action);
        friendButton.addActionListener(action);
        blockButton.addActionListener(action);
        back.addActionListener(action);
        close.addActionListener(action);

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
        profilePage.add(profilePic);
        profilePage.add(bigPanel);
        profilePage.add(menu, BorderLayout.NORTH);
        profilePage.setLocationRelativeTo(null);
        profilePage.setVisible(true);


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

                }
                count++;
            }
            // Goes to Friend Page
            if (e.getSource() == friendButton) {
                new FriendsFrame(current);
                profilePage.dispose();
            }
            // Goes to Block Page
            if (e.getSource() == blockButton) {
                new BlockFrame(current);
                profilePage.dispose();
            }
            // Goes to Main Page
            if (e.getSource() == back) {
                profilePage.dispose();
                new MainFrame();
            }
            // Closes GUI
            if (e.getSource() == close) {
                profilePage.dispose();
            }
        }
    };

}




