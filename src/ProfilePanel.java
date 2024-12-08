import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;

/**
 * ProfilePanel
 * sets up GUI panel to display user profile information
 *
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version December 6 2024
 */
public class ProfilePanel extends JPanel {
    private final JButton showPassword = new JButton("Show Password");
    private final JPanel buttonsPanel = new JPanel();
    private final JPanel finalPanel = new JPanel();
    private final JPanel imagePanel = new JPanel();
    private final JButton friendButton = new JButton("+");
    private final StringBuilder abstractPass = new StringBuilder();
    private final JButton blockButton = new JButton("+");
    private final JButton uploadPhoto = new JButton("Upload Photo");
    private final JButton back = new JButton("←");
    private final JButton close = new JButton("X");
    private final JButton logoutButton = new JButton("Logout");
    private final MainFrame frame;
    private User current;
    private JLabel password = new JLabel();
    private JPanel leftLabelPanel = new JPanel();
    private JPanel rightButtonPanel = new JPanel();
    private ImageIcon icon = new ImageIcon();
    private JLabel iconLabel;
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
                    password.setText("Password: " + abstractPass);
                    showPassword.setText("Show Password");
                    showPassword.setFont(new Font("Arial", Font.PLAIN, 18));

                }
                count++;
            }
            // Goes to Friend Page
            if (e.getSource().equals(friendButton)) {
                handleFriends();
            } else if (e.getSource().equals(blockButton)) {
                handleBlocked();
            } else if (e.getSource().equals(back)) {
                handleBack();
            } else if (e.getSource().equals(close)) {
                frame.exit();
            } else if (e.getSource().equals(logoutButton)) {
                logoutHandler();
            } else if (e.getSource().equals(uploadPhoto)) {
                uploadPhotoHandler();
            }
        }
    };
    private JPanel topMenu;
    private JLabel username;
    private JLabel blocked;
    private JLabel friends;

    public ProfilePanel(User user, MainFrame frame) {
        this.frame = frame;


        this.setLayout(new BorderLayout());

        current = user;
        initializePanels();

        loadImage();

        setActionListeners();

        this.add(finalPanel, BorderLayout.CENTER);
        this.add(topMenu, BorderLayout.NORTH);
        revalidate();
        repaint();
    }

    private void initializePanels() {
        leftLabelPanel = new JPanel();
        rightButtonPanel = new JPanel();
        topMenu = new JPanel();

        rightButtonPanel.setLayout(new BoxLayout(rightButtonPanel, BoxLayout.Y_AXIS));
        buttonsPanel.setLayout(new BoxLayout(buttonsPanel, BoxLayout.X_AXIS));
        leftLabelPanel.setLayout(new BoxLayout(leftLabelPanel, BoxLayout.Y_AXIS));
        topMenu.setLayout(new BorderLayout());

        formatComponents();

        // Adds to Panel
        leftLabelPanel.add(username);
        leftLabelPanel.add(Box.createVerticalGlue());
        leftLabelPanel.add(password);
        leftLabelPanel.add(Box.createVerticalGlue());
        leftLabelPanel.add(friends);
        leftLabelPanel.add(Box.createVerticalGlue());
        leftLabelPanel.add(blocked);

        //Add panels to bigPanel
        buttonsPanel.add(leftLabelPanel);
        buttonsPanel.add(Box.createHorizontalGlue());
        buttonsPanel.add(rightButtonPanel);
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BorderLayout());
        contentPanel.add(uploadPhoto, BorderLayout.SOUTH);
        uploadPhoto.setPreferredSize(new Dimension(BoxLayout.X_AXIS, 50));
        contentPanel.add(buttonsPanel, BorderLayout.CENTER);
        //Adds to main page
        imagePanel.setLayout(new BorderLayout());
        iconLabel = new JLabel(icon);
        imagePanel.add(iconLabel, BorderLayout.CENTER);

        finalPanel.setLayout(new BoxLayout(finalPanel, BoxLayout.Y_AXIS));
        finalPanel.add(Box.createRigidArea(new Dimension(50, 50)));
        finalPanel.add(imagePanel);
        finalPanel.add(contentPanel);

        // Coloring
        topMenu.setBackground(new Color(0x040F1B));
        leftLabelPanel.setBackground(new Color(0xFAF2DF));
        rightButtonPanel.setBackground(new Color(0xFAF2DF));
        imagePanel.setBackground(new Color(0xFAF2DF));
        finalPanel.setBackground(new Color(0xFAF2DF));
        buttonsPanel.setBackground(new Color(0xFAF2DF));
        uploadPhoto.setBackground(new Color(0x040F1B));
        uploadPhoto.setForeground(Color.white);
        uploadPhoto.setOpaque(true);
        uploadPhoto.setBorderPainted(false);
        close.setBackground(new Color(0x040F1B));
        close.setForeground(Color.white);
        close.setOpaque(true);
        close.setBorderPainted(false);


        // Back Button
        back.setFont(new Font("Arial", Font.BOLD, 40));
        back.setMargin(new Insets(0, 0, 0, 0));
        back.setForeground(Color.WHITE);
        back.setBackground(Color.WHITE);
        back.setOpaque(false);
        back.setBorder(BorderFactory.createEmptyBorder());
        back.setPreferredSize(new Dimension(70, 30));


        topMenu.add(back, BorderLayout.WEST);
        topMenu.add(close, BorderLayout.EAST);
        int dimension = 25;
        rightButtonPanel.add(logoutButton);
        rightButtonPanel.add(Box.createVerticalGlue());
        rightButtonPanel.add(Box.createRigidArea(new Dimension(dimension, dimension)));
        rightButtonPanel.add(Box.createVerticalGlue());
        rightButtonPanel.add(showPassword);
        rightButtonPanel.add(Box.createVerticalGlue());
        rightButtonPanel.add(Box.createRigidArea(new Dimension(dimension, dimension)));
        rightButtonPanel.add(Box.createVerticalGlue());
        rightButtonPanel.add(friendButton);
        rightButtonPanel.add(Box.createVerticalGlue());
        rightButtonPanel.add(Box.createRigidArea(new Dimension(dimension, dimension)));
        rightButtonPanel.add(Box.createVerticalGlue());
        rightButtonPanel.add(blockButton);
    }

    private void formatComponents() {
        friendButton.setFont(new Font("Arial", Font.PLAIN, 18));
        blockButton.setFont(new Font("Arial", Font.PLAIN, 18));
        logoutButton.setFont(new Font("Arial", Font.PLAIN, 18));

        // Panel Dimensions
        leftLabelPanel.setBorder(BorderFactory.createEmptyBorder(50, 110, 112, 0));
        rightButtonPanel.setBorder(BorderFactory.createEmptyBorder(50, 0, 112, 20));
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(50, 150, 0, 150));
        //Sets Labels

        blocked = new JLabel("Blocked Users");
        friends = new JLabel("Friends");
        friends.setFont(new Font("Arial", Font.PLAIN, 18));
        blocked.setFont(new Font("Arial", Font.PLAIN, 18));
        showPassword.setFont(new Font("Arial", Font.PLAIN, 18));


        // Password abstracted to protect it
        username = new JLabel("Username: " + this.current.getUsername());
        username.setFont(new Font("Arial", Font.PLAIN, 18));

        abstractPass.append("*".repeat(this.current.getPassword().length()));
        password = new JLabel("Password: " + abstractPass);
        password.setFont(new Font("Arial", Font.PLAIN, 18));
    }

    private void setActionListeners() {
        showPassword.addActionListener(action);
        friendButton.addActionListener(action);
        blockButton.addActionListener(action);
        logoutButton.addActionListener(action);
        uploadPhoto.addActionListener(action);
        back.addActionListener(action);
        close.addActionListener(action);
    }

    private void loadImage() {
        imagePanel.remove(iconLabel);
        if (current.decodeImage() != null) {
//          icon = new ImageIcon("noPic.png");
            try { // Not sure why image wasn't working for me, replaced with this for testing
                BufferedImage bufImg = ImageIO.read(new ByteArrayInputStream(current.decodeImage()));
                if (bufImg != null) {
                    Image scaledImage = bufImg.getScaledInstance(250, 250, Image.SCALE_SMOOTH);
                    icon = new ImageIcon(scaledImage);
                } else {
                    byte[] imageBytes = Files.readAllBytes(Paths.get("Files/defaultProfilePicture.jpg"));
                    BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageBytes));
                    icon = new ImageIcon(image.getScaledInstance(250, 250, Image.SCALE_SMOOTH));
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            try {
                byte[] imageBytes = Files.readAllBytes(Paths.get("Files/defaultProfilePicture.jpg"));
                BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageBytes));
                icon = new ImageIcon(image.getScaledInstance(250, 250, Image.SCALE_SMOOTH));
            } catch (RuntimeException | IOException e) {
                throw new RuntimeException(e);
            }
        }
        iconLabel = new JLabel(icon);
        imagePanel.add(iconLabel);
        this.repaint();
        this.revalidate();
        imagePanel.repaint();
    }

    private void uploadPhotoHandler() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select a photo");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Image files",
                "jpg", "png", "gif", "bmp"));

        int result = fileChooser.showOpenDialog(null);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            try {
                Image image = ImageIO.read(selectedFile);
                int imageWidth = image.getWidth(null);
                int imageHeight = image.getHeight(null);

                // Scale image  if bytes are too many

                // If the image is too large, scale it down
                while (imageHeight > 300 || imageWidth > 300) {
                    if (imageHeight > 300 && imageWidth > 300) {
                        imageHeight = (int) (imageHeight * 0.9); // Decrease by 10%
                        imageWidth = (int) (imageWidth * 0.9);
                    } else if (imageHeight > 300) {
                        imageHeight = (int) (imageHeight * 0.9);
                    } else if (imageWidth > 300) {
                        imageWidth = (int) (imageWidth * 0.9);
                    }
                }


                Image resizedImage = image.getScaledInstance(imageWidth, imageHeight, Image.SCALE_DEFAULT);

                JPanel imagePanel = new JPanel() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        super.paintComponent(g);
                        g.drawImage(resizedImage, 0, 0, null);
                    }
                };

                imagePanel.setPreferredSize(new Dimension(resizedImage.getWidth(null), resizedImage.getHeight(null)));

                // Create the confirmation dialog
                int option = JOptionPane.showConfirmDialog(
                        null,
                        imagePanel,
                        "Preview of Photo selected:",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.PLAIN_MESSAGE
                );

                if (option == JOptionPane.YES_OPTION) {
                    // User confirmed to send the photo

                    // Convert Image to BufferedImage
                    BufferedImage bufferedImage = new BufferedImage(imageWidth, imageHeight, BufferedImage.TYPE_INT_RGB);
                    Graphics2D g = bufferedImage.createGraphics();
                    g.drawImage(resizedImage, 0, 0, null);
                    g.dispose();

                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    ImageIO.write(bufferedImage, "jpg", baos); // Save as JPEG (adjust format if needed)

                    Client client = frame.getClient();

                    boolean success = client.setProfilePicture(baos.toByteArray());
                    this.current = client.getUser();

                    if (success) {
                        JOptionPane.showMessageDialog(this, "Photo uploaded!", null,
                                JOptionPane.INFORMATION_MESSAGE);
                        loadImage();
                        revalidate();
                        repaint();
                    } else {
                        JOptionPane.showMessageDialog(this, "Error sending photo.");
                    }

                } else {
                    // User cancelled the action
                    JOptionPane.showMessageDialog(null, "Photo not sent.");
                }

            } catch (IOException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Failed to load image.", "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void logoutHandler() {
        frame.getClient().logout();
        SwingUtilities.invokeLater(() -> frame.switchMenus(Menu.AUTH, this, null));
    }

    private void handleBack() {
        SwingUtilities.invokeLater(() -> frame.switchMenus(Menu.MAIN, this,
                null));
    }

    private void handleBlocked() {
        SwingUtilities.invokeLater(() -> frame.switchMenus(Menu.BLOCKED, this,
                null));
    }

    public void handleFriends() {
        SwingUtilities.invokeLater(() -> frame.switchMenus(Menu.FRIEND, this, null));

    }

}