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
public class ViewUser extends JPanel {
    private final JPanel buttonsPanel = new JPanel();
    private final JPanel finalPanel = new JPanel();
    private final JPanel imagePanel = new JPanel();
    private final JButton back = new JButton("←");
    private final JButton close = new JButton("X");
    private final MainFrame frame;
    // Action Listener
    ActionListener action = new ActionListener() {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (e.getSource().equals(back)) {
                handleBack();
            } else if (e.getSource().equals(close)) {
                frame.exit();
            }
        }
    };
    private User user;
    private JPanel leftLabelPanel = new JPanel();
    private JPanel rightButtonPanel = new JPanel();
    private ImageIcon icon = new ImageIcon();
    private JLabel iconLabel;
    private JPanel topMenu;
    private JLabel username;

    public ViewUser(User user, MainFrame frame) {
        this.frame = frame;


        this.setLayout(new BorderLayout());

        this.user = user;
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

        //Add panels to bigPanel
        buttonsPanel.add(leftLabelPanel);
        buttonsPanel.add(Box.createHorizontalGlue());
        buttonsPanel.add(rightButtonPanel);
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BorderLayout());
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
    }

    private void formatComponents() {
        // Panel Dimensions
        leftLabelPanel.setBorder(BorderFactory.createEmptyBorder(50, 110, 112, 0));
        rightButtonPanel.setBorder(BorderFactory.createEmptyBorder(50, 0, 112, 20));
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(50, 150, 0, 150));
        //Sets Labels

        // Password abstracted to protect it
        username = new JLabel("Username: " + this.user.getUsername());
        username.setFont(new Font("Arial", Font.PLAIN, 18));

    }

    private void setActionListeners() {
        back.addActionListener(action);
        close.addActionListener(action);
    }

    private void loadImage() {
        imagePanel.remove(iconLabel);
        if (user.decodeImage() != null) {
//          icon = new ImageIcon("noPic.png");
            try { // Not sure why image wasn't working for me, replaced with this for testing
                BufferedImage bufImg = ImageIO.read(new ByteArrayInputStream(user.decodeImage()));
                if (bufImg != null) {
                    Image scaledImage = bufImg.getScaledInstance(250, 250, Image.SCALE_SMOOTH);
                    icon = new ImageIcon(scaledImage);
                    System.out.println(Arrays.toString(user.decodeImage()));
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
    }

    private void handleBack() {
        SwingUtilities.invokeLater(() -> frame.switchMenus(Menu.MAIN,
                this, null));
    }
}