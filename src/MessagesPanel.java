import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;

/**
 * MessagePanel
 * Displays all chat messages with another user and user information,
 * including profile pictures and username. Also allows for users
 * to send messages and photos. Users can also delete chat history.
 * Updates every 2 second to display incoming messages.
 *
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version December 6 2024
 */
public class MessagesPanel extends JPanel {
    private final MainFrame frame;
    private final Client client;
    private final User user;
    private final User user2;
    private final JTextField textMessageField;
    private DatabaseReader DB_READER;
    private JScrollPane messagePane;
    private ArrayList<Message> chatMessages;

    public MessagesPanel(User user, User recipient, Client client, MainFrame frame) {
        this.frame = frame;
        this.client = client;
        this.user = user;
        this.user2 = recipient;
        this.messagePane = new JScrollPane();
        this.chatMessages = getChatHistory(user.getUsername(), user2.getUsername());

        //layout
        this.setLayout(new BorderLayout());

        //headerPanel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(0x040F1B));
        headerPanel.setLayout(new BorderLayout());

        JLabel userLabel = new JLabel(user2.getUsername());
        userLabel.setForeground(Color.WHITE);
        userLabel.setFont(new Font("Arial", Font.BOLD, 35));

        JButton backButton = new JButton("←");
        JButton xButton = new JButton("X");
        backButton.setFont(new Font("Arial", Font.BOLD, 40));
        xButton.setFont(new Font("Arial", Font.BOLD, 40));
        backButton.setMargin(new Insets(0, 0, 0, 0));
        xButton.setMargin(new Insets(0, 0, 0, 0));
        backButton.setForeground(Color.WHITE);
        xButton.setForeground(Color.WHITE);
        backButton.setBackground(Color.WHITE);
        xButton.setBackground(Color.WHITE);
        backButton.setOpaque(false);
        xButton.setOpaque(false);
        backButton.setBorder(BorderFactory.createEmptyBorder());
        xButton.setBorder(BorderFactory.createEmptyBorder());
        backButton.setPreferredSize(new Dimension(70, 30));
        xButton.setPreferredSize(new Dimension(70, 30));

        byte[] image = user2.decodeImage();
        if (image == null) { //set pfp to default pic
            //right now is a pic of a dog but to be replaced
            try {
                image = Files.readAllBytes(Paths.get("Files/defaultProfilePicture.jpg"));
            } catch (IOException e) {
                System.out.println("Error loading default image");
            }
        }

        ImageIcon imageIcon = new ImageIcon(image);
        Image img = imageIcon.getImage().getScaledInstance(30, 30, Image.SCALE_SMOOTH);
        ImageIcon scaledImageIcon = new ImageIcon(img);

        JLabel imageLabel = new JLabel(scaledImageIcon);

        JPanel centerPanel = new JPanel();
        centerPanel.setBackground(new Color(0x040F1B));
        // Center userLabel and imageLabel
        centerPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));
        centerPanel.add(imageLabel);
        centerPanel.add(userLabel);

        headerPanel.add(backButton, BorderLayout.WEST);
        headerPanel.add(xButton, BorderLayout.EAST);
        headerPanel.add(centerPanel, BorderLayout.CENTER);

        // Text input panel
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new BorderLayout());
        textMessageField = new JTextField();

        JButton sendButton = new JButton("Send");
        sendButton.setOpaque(true);
        sendButton.setBorderPainted(false);
        sendButton.setForeground(Color.WHITE);
        sendButton.setBackground(new Color(0x040F1B));

        JButton uploadButton = new JButton("Upload Photo");
        uploadButton.setOpaque(true);
        uploadButton.setBorderPainted(false);
        uploadButton.setForeground(Color.WHITE);
        uploadButton.setBackground(new Color(0x040F1B));
        uploadButton.setPreferredSize(new Dimension(120, 30));  // Adjust as needed

        // Add the upload button to the input panel
        inputPanel.add(uploadButton, BorderLayout.WEST);

        inputPanel.add(textMessageField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);

        //Display Messages
        displayMessages();
        // Timer to refresh received messages every 2 seconds
        Timer timer = new Timer(2000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateMessageChanges();
            }
        });
        timer.start();

        this.add(headerPanel, BorderLayout.NORTH);
        this.add(inputPanel, BorderLayout.SOUTH);

        //button stuff
        sendButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sendTextMessage();
            }
        });

        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                goBack();
            }
        });

        xButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                exit();
            }
        });

        uploadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sendPhotoMessage();
            }
        });

        //start scroller at bottom
        SwingUtilities.invokeLater(() -> {
            messagePane.revalidate();
            JScrollBar verticalScrollBar = messagePane.getVerticalScrollBar();
            verticalScrollBar.setValue(verticalScrollBar.getMaximum());
        });
    }

    public void goBack() {
        frame.switchMenus(Menu.MAIN, this, null);
    }

    public void exit() {
        frame.exit();
    }

    public void sendPhotoMessage() {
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

                // Scale image  if height or width greater than 100 pixels
                while (imageHeight > 100 || imageWidth > 100) {
                    if (imageHeight > 100 && imageWidth > 100) {
                        imageHeight = (int) (imageHeight * 0.9); // Decrease by 10%
                        imageWidth = (int) (imageWidth * 0.9);
                    } else if (imageHeight > 100) {
                        imageHeight = (int) (imageHeight * 0.9);
                    } else if (imageWidth > 100) {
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

                imagePanel.setPreferredSize(new Dimension(resizedImage.getWidth(null),
                        resizedImage.getHeight(null)));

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
                    BufferedImage bufferedImage = new BufferedImage(imageWidth, imageHeight,
                            BufferedImage.TYPE_INT_RGB);
                    Graphics2D g = bufferedImage.createGraphics();
                    g.drawImage(resizedImage, 0, 0, null);
                    g.dispose();

                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    ImageIO.write(bufferedImage, "jpg", baos); // Save as JPEG (adjust format if needed)

                    String sender = user.getUsername();
                    String receiver = user2.getUsername();

                    boolean success = client.sendMessage(sender, receiver, null, baos.toByteArray());

                    if (success) {
                        JOptionPane.showMessageDialog(this, "Photo sent!", null,
                                JOptionPane.INFORMATION_MESSAGE);
                        displayMessages();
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

    public void updateMessageChanges() {
        ArrayList<Message> updatedChatHistory = getChatHistory(user.getUsername(), user2.getUsername());
        if (updatedChatHistory.size() != chatMessages.size()) { //redisplay messages if message log has changed
            displayMessages();

            SwingUtilities.invokeLater(() -> {
                messagePane.revalidate();
                JScrollBar verticalScrollBar = messagePane.getVerticalScrollBar();
                verticalScrollBar.setValue(verticalScrollBar.getMaximum());
            });
        } else {  //if size is same, check message IDs for new/deleted messages
            boolean messageMatched = false;

            for (int i = 0; i < updatedChatHistory.size(); i++) {
                messageMatched = false;
                Message newMessage = updatedChatHistory.get(i);
                int updatedMessageID = newMessage.getId();
                for (int j = 0; j < chatMessages.size(); j++) {
                    int messageID = chatMessages.get(j).getId();
                    if (messageID == updatedMessageID) {
                        messageMatched = true;
                        break;
                    }
                }
                if (!messageMatched) { //couldn't find same message in old chat history
                    System.out.println("updated message found");
                    displayMessages();

                    SwingUtilities.invokeLater(() -> {
                        messagePane.revalidate();
                        JScrollBar verticalScrollBar = messagePane.getVerticalScrollBar();
                        verticalScrollBar.setValue(verticalScrollBar.getMaximum());
                    });
                    break;
                }
            }
        }
    }


    public void displayMessages() {
        chatMessages = getChatHistory(user.getUsername(), user2.getUsername());

        JPanel chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        chatPanel.setBackground(new Color(0xFAF2DF));
        if (chatMessages != null) {
            for (Message message : chatMessages) {
                String[] splitMessage = message.toString().split(Constant.SPLITTER);
                JLabel messageLabel;
                if (splitMessage[4].equals("None")) { // if no photo
                    messageLabel = new JLabel(message.getMessage());
                    messageLabel.setFont(new Font("Arial", Font.PLAIN, 15)); // Set message text size
                    messageLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                } else {
                    byte[] imageBytes = message.decodePhoto();
                    ImageIcon ImageIcon = new ImageIcon(imageBytes);
                    messageLabel = new JLabel(ImageIcon);
                }
                JPanel messagePanel = new JPanel();
                messagePanel.setBackground(new Color(0xFAF2DF));
                messagePanel.setLayout(new FlowLayout());
                messageLabel.setOpaque(true);
                //messageLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

                JButton deleteButton = new JButton("x");

                //make delete button less ugly
                deleteButton.setPreferredSize(new Dimension(15, 15));
                deleteButton.setFont(new Font("Arial", Font.BOLD, 12));
                deleteButton.setMargin(new Insets(0, 0, 0, 0));
                deleteButton.setBorderPainted(true);
                deleteButton.setFocusPainted(false);
                deleteButton.setOpaque(true);
                deleteButton.setBackground(Color.WHITE);
                deleteButton.setForeground(Color.lightGray);

                // Add a listener to the delete button
                deleteButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        deleteMessage(message.getId());
                    }
                });

                if (splitMessage[2].equals(user2.getUsername())) { //sent by user
                    messageLabel.setBackground(new Color(0x99BDBD));
                    messagePanel.setLayout(new FlowLayout(FlowLayout.RIGHT)); // Align to the right
                    messagePanel.add(messageLabel);
                    messagePanel.add(deleteButton);
                }
                if (splitMessage[2].equals(user.getUsername())) { //received by user
                    messageLabel.setBackground(new Color(0xF5BDC6));
                    messagePanel.setLayout(new FlowLayout(FlowLayout.LEFT)); // Align to the right
                    messagePanel.add(deleteButton);
                    messagePanel.add(messageLabel);
                }
                chatPanel.add(messagePanel);
            }
        }

        JScrollPane newMessagePane = new JScrollPane(chatPanel);
        newMessagePane.setPreferredSize(new Dimension(400, 600)); // Set size of the scrollable area

        this.remove(messagePane);
        this.add(newMessagePane, BorderLayout.CENTER);
        this.messagePane = newMessagePane;

        //reset scroller at bottom
        SwingUtilities.invokeLater(() -> {
            messagePane.revalidate();
            JScrollBar verticalScrollBar = messagePane.getVerticalScrollBar();
            verticalScrollBar.setValue(verticalScrollBar.getMaximum());
        });

        this.revalidate();
        this.repaint();
    }

    public ArrayList<Message> getChatHistory(String senderUsername, String receiverUsername) {
        ArrayList<Message>[] messages = client.getMessages();  // returns all messages sent to this user
        ArrayList<Message> allMessages = new ArrayList<>();
        allMessages.addAll(messages[0]);
        allMessages.addAll(messages[1]);
        if (allMessages == null) {
            return null;
        }

        // filter Messages for only this sender and receiver
        ArrayList<Message> Messages = new ArrayList<>();

        for (Message message : allMessages) {
            if ((message.getSender().equals(senderUsername) && message.getReceiver().equals(receiverUsername)) ||
                    (message.getSender().equals(receiverUsername) && message.getReceiver().equals(senderUsername))) {
                Messages.add(message);
            }
        }

        Messages.sort(Comparator.comparingInt(Message::getId));
        return Messages;
    }

    public void deleteMessage(int messageID) {
        int result = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this message?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            client.deleteMessage(messageID);
            JOptionPane.showMessageDialog(this, "Message Deleted");
        } else {
            JOptionPane.showMessageDialog(this, "Message Not Deleted");
        }
    }

    public void sendTextMessage() {
        String messageText = textMessageField.getText();
        if (!messageText.isEmpty()) {
            String sender = user.getUsername();
            String receiver = user2.getUsername();

            // Add the message to the database
            boolean success = client.sendMessage(sender, receiver, messageText, null);

            /*if (success) {
                JOptionPane.showMessageDialog(this, "Message sent!");
            } else {
                JOptionPane.showMessageDialog(this, "Error sending message.");
            }*/

            // Clear the text area
            textMessageField.setText("");
            messagePane.revalidate();
            displayMessages();
        }
    }


    // Used for testing
    // Tested with database as constructor variable
    // (tabbed view changed now to instead connect with main frame)
    /*
    public static void main(String[] args) {
        Thread  serverThread = new Thread(() -> {
            Server.main(new String[]{"Files/users.txt", "Files/messages.txt"});
        });
        serverThread.start();

        User user = new User("JSmith123", "123456", new String[]{"TESTUSER", "CWhite99", "DGreen456"},
                new String[]{"BBrown321", "FBlack22"});
        User user2 = new User("JDoe456", "123457", new String[]{"JSmith123", "CWhite99", "DGreen456"},
                new String[]{"BBrown321", "FBlack22"});

        Client client = new Client();
        MainFrame frame = new MainFrame();
        // test frame
        JFrame testFrame = new JFrame("MessagesPanel Test");
        testFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        testFrame.setSize(600, 800);

        //Two tabs to test message sending from both sides
        JTabbedPane tabbedPane = new JTabbedPane();


        MessagesPanel messagesPanelForUser1 = new MessagesPanel(user, user2, client);
        MessagesPanel messagesPanelForUser2 = new MessagesPanel(user2, user, client);

        tabbedPane.addTab(user.getUsername() + " -> " + user2.getUsername(), messagesPanelForUser1);
        tabbedPane.addTab(user2.getUsername() + " -> " + user.getUsername(), messagesPanelForUser2);

        testFrame.add(tabbedPane);
        testFrame.setVisible(true);

        //Test one sides messaging view
        //MessagesPanel messagesPanel = new MessagesPanel(user, user2, dbReader);
        //testFrame.add(messagesPanel);
    }
    */
}
