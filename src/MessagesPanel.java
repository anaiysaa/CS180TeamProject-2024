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
import java.util.Base64;
import java.util.Comparator;

public class MessagesPanel extends JPanel{
    private MainFrame frame;
    private Client client;
    private User user;
    private User user2;
    private DatabaseReader DB_READER;
    private JTextField textMessageField;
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
        backButton.setFont(new Font("Arial", Font.BOLD, 40));
        backButton.setMargin(new Insets(0, 0, 0, 0));
        backButton.setForeground(Color.WHITE);
        backButton.setBackground(Color.WHITE);
        backButton.setOpaque(false);
        backButton.setBorder(BorderFactory.createEmptyBorder());
        backButton.setPreferredSize(new Dimension(70, 30));

        byte[] image = user2.decodeImage();
        if (image == null) { //set pfp to default pic
            try {
                image = Files.readAllBytes(Paths.get("Files/sample_message_pic.jpg")); //right now is a pic of a dog but to be replaced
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
        centerPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10));  // Center userLabel and imageLabel
        centerPanel.add(imageLabel);
        centerPanel.add(userLabel);

        headerPanel.add(backButton, BorderLayout.WEST);
        headerPanel.add(centerPanel, BorderLayout.CENTER);

        // Text input panel
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new BorderLayout());
        textMessageField = new JTextField();

        JButton sendButton = new JButton("Send");
        sendButton.setForeground(Color.WHITE);
        sendButton.setBackground(new Color(0x040F1B));
        sendButton.setBorderPainted(false);
        sendButton.setOpaque(true);

        JButton uploadButton = new JButton("Upload");
        uploadButton.setForeground(Color.WHITE);
        uploadButton.setBackground(new Color(0x040F1B));
        uploadButton.setBorderPainted(false);
        uploadButton.setOpaque(true);
        uploadButton.setPreferredSize(new Dimension(120, 30));  // Adjust as needed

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

        uploadButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
                int returnValue = fileChooser.showOpenDialog(MessagesPanel.this);

                if (returnValue == JFileChooser.APPROVE_OPTION) {
                    File selectedFile = fileChooser.getSelectedFile();
                    sendPhotoMessage(selectedFile);
                }
            }
        });

        //start scroller at bottom
        SwingUtilities.invokeLater(() -> {
            messagePane.revalidate();
            JScrollBar verticalScrollBar = messagePane.getVerticalScrollBar();
            verticalScrollBar.setValue(verticalScrollBar.getMaximum());
        });
    }

    public void sendPhotoMessage(File selectedFile){
        try {
            BufferedImage originalImage = ImageIO.read(selectedFile);

            // Scale the image
            Image scaledImage = originalImage.getScaledInstance(100, 100, Image.SCALE_SMOOTH);

            // Convert back
            BufferedImage resizedImage = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
            resizedImage.getGraphics().drawImage(scaledImage, 0, 0, null);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(resizedImage, "jpg", baos); // Save as JPEG (adjust format if needed)

            String sender = user.getUsername();
            String receiver = user2.getUsername();

            boolean success = client.sendMessage(sender, receiver, null, baos.toByteArray());

            if (success) {
                JOptionPane.showMessageDialog(this, "Photo sent!");
                displayMessages();
            } else {
                JOptionPane.showMessageDialog(this, "Error sending photo.");
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading the image file.");
            e.printStackTrace();
        }
    }

    public void goBack (){
        frame.switchMenus(Menu.MAIN, this, null);
    }

    public void updateMessageChanges(){
        ArrayList<Message> updatedChatHistory = getChatHistory(user.getUsername(), user2.getUsername());
        if (updatedChatHistory.size() != chatMessages.size()){ //redisplay messages if message log has changed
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


    public void displayMessages(){
        chatMessages = getChatHistory(user.getUsername(), user2.getUsername());

        JPanel chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        chatPanel.setBackground(new Color(0xFAF2DF));
        if (chatMessages != null) {
            for (Message message : chatMessages) {
                String[] splitMessage = message.toString().split(";");
                JLabel messageLabel = new JLabel(message.getMessage());
                JPanel messagePanel = new JPanel();

                if (splitMessage[4].equals("None")) { // if no photo
                    messageLabel.setFont(new Font("Arial", Font.PLAIN, 15));

                    messagePanel.setBackground(new Color(0xFAF2DF));
                    messagePanel.setLayout(new FlowLayout());
                    messageLabel.setOpaque(true);
                    messageLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

                } else {
                    byte[] imageBytes = message.decodePhoto();
                    ImageIcon imageIcon = new ImageIcon(imageBytes);
                    Image scaledImage = imageIcon.getImage().getScaledInstance(200, 200, Image.SCALE_SMOOTH);
                    JLabel imageLabel = new JLabel(new ImageIcon(scaledImage));
                    messagePanel.add(imageLabel);
                }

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
        ArrayList<Message>[] messages = client.getMessages();
        ArrayList<Message> allMessages = new ArrayList<>();
        allMessages.addAll(messages[0]);
        allMessages.addAll(messages[1]);
        if (allMessages == null){
            return null;
        }

        /* Filter Messages
        ArrayList<Message> chatMessages = new ArrayList<>();

        for (Message message : allMessages) {
            if ((message.getSender().equals(senderUsername) && message.getReceiver().equals(receiverUsername)) ||
                    (message.getSender().equals(receiverUsername) && message.getReceiver().equals(senderUsername))) {
                chatMessages.add(message);
            }
        }

        chatMessages.sort(Comparator.comparingInt(Message::getId));*/
        allMessages.sort(Comparator.comparingInt(Message::getId));
        return allMessages;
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


    //Used for testing
    /*public static void main(String[] args) {
        User user = new User("JSmith123", "123456", new String[]{"TESTUSER", "CWhite99", "DGreen456"},
                new String[]{"BBrown321", "FBlack22"});
        User user2 = new User("JDoe456", "123457", new String[]{"JSmith123", "CWhite99", "DGreen456"},
                new String[]{"BBrown321", "FBlack22"});

        Client client = new Client();

        // test frame
        JFrame testFrame = new JFrame("MessagesPanel Test");
        testFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        testFrame.setSize(600, 800);

        //Test one sides messaging view
        //MessagesPanel messagesPanel = new MessagesPanel(user, user2, dbReader);
        //testFrame.add(messagesPanel);

        //Two tabs to test message sending from both sides
        JTabbedPane tabbedPane = new JTabbedPane();
        MessagesPanel messagesPanelForUser1 = new MessagesPanel(user, user2, client);
        MessagesPanel messagesPanelForUser2 = new MessagesPanel(user2, user, client);

        tabbedPane.addTab(user.getUsername() + " -> " + user2.getUsername(), messagesPanelForUser1);
        tabbedPane.addTab(user2.getUsername() + " -> " + user.getUsername(), messagesPanelForUser2);

        testFrame.add(tabbedPane);
        testFrame.setVisible(true);
    }*/

}
