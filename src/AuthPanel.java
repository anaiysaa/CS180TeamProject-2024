import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * AuthPanel
 * Has user either login or register
 *
 * <p>
 * Purdue University -- CS18000 -- Fall 2024 -- CS Team Project-- DatabaseReader
 *
 * @author Anaiysaa Deswal, Paras Punater, Rylan Ostrognai, Shay Manor
 * @version December 6 2024
 */
public class AuthPanel extends JPanel {
    private final Client client;
    private final MainFrame mainFrame;
    private final JLabel titleLabel = new JLabel("BoilerChat");
    private final JButton xButton = new JButton("X");
    private final JLabel usernameLabel = new JLabel("Username: ");
    private final JLabel passwordLabel = new JLabel("Password: ");
    private final JTextField usernameField = new JTextField("");
    private final JPasswordField passwordField = new JPasswordField("");
    private final JButton loginButton = new JButton("Login");
    private final JButton registerButton = new JButton("Register");

    ActionListener loginButtonListener = new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            String userName;
            String password;

            if (usernameField.getText().equals("") || String.valueOf(passwordField.getPassword()).equals("")) {
                JOptionPane.showMessageDialog(AuthPanel.this, "Please fill all the fields",
                        "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                userName = usernameField.getText();
                password = String.valueOf(passwordField.getPassword());

                boolean loggedIn = client.login(userName, password);
                if (loggedIn) {
                    switchToMain();
                }
                if (!loggedIn) {
                    JOptionPane.showMessageDialog(AuthPanel.this,
                            "Invalid username or password - please try again \n      Don't have an acc" +
                                    "ount? Register! ", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    };

    ActionListener registerButtonListener = new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            String userName;
            String password;

            if (usernameField.getText().equals("") || String.valueOf(passwordField.getPassword()).equals("")) {
                JOptionPane.showMessageDialog(AuthPanel.this, "Please fill all the fields",
                        "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                userName = usernameField.getText();
                password = String.valueOf(passwordField.getPassword());

                boolean registered = client.register(userName, password);
                if (registered) {
                    client.login(userName, password);
                    switchToMain();
                }
                if (!registered) {
                    JOptionPane.showMessageDialog(AuthPanel.this,
                            "An account with that username already exits", "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    };

    ActionListener xButtonListener = new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            mainFrame.exit();
        }
    };

    public AuthPanel(MainFrame frame, Client client) {
        this.client = client;
        mainFrame = frame;

        this.setLayout(new BorderLayout());
        this.setBackground(new Color(0xFAF2DF));

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BorderLayout());
        titlePanel.setBackground(new Color(0x040F1B));
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        xButton.setFont(new Font("Arial", Font.BOLD, 20));
        xButton.setMargin(new Insets(0, 0, 0, 20));
        xButton.setBorder(BorderFactory.createEmptyBorder());
        xButton.setBackground(new Color(0x040F1B));
        titleLabel.setForeground(Color.WHITE);
        xButton.setForeground(Color.WHITE);
        xButton.setOpaque(false);
        JPanel p = new JPanel();
        p.add(titleLabel, BorderLayout.CENTER);
        p.setBackground(Color.BLACK);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        titlePanel.add(p, BorderLayout.CENTER);
        titlePanel.add(xButton, BorderLayout.EAST);
        titlePanel.add(new JLabel("A"), BorderLayout.WEST); // Dummy
        JPanel panel = new JPanel();
        panel.setLayout(null);

        usernameLabel.setBounds(25, 25, 150, 25);
        passwordLabel.setBounds(25, 75, 150, 25);
        panel.add(usernameLabel);
        panel.add(passwordLabel);

        usernameField.setBounds(25, 50, 300, 25);
        passwordField.setBounds(25, 100, 300, 25);
        panel.add(usernameField);
        panel.add(passwordField);
        panel.setBackground(new Color(0xFAF2DF));

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout());

        loginButton.addActionListener(loginButtonListener);
        loginButton.setBackground(new Color(0x99BDBD));
        loginButton.setFont(new Font("Arial", Font.BOLD, 15));
        registerButton.addActionListener(registerButtonListener);
        registerButton.setBackground(new Color(0xF5BDC6));
        registerButton.setFont(new Font("Arial", Font.BOLD, 15));

        xButton.addActionListener(xButtonListener);

        loginButton.setOpaque(true);
        loginButton.setBorderPainted(false);
        registerButton.setOpaque(true);
        registerButton.setBorderPainted(false);


        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        buttonPanel.setBackground(new Color(0xFAF2DF));

        this.add(titlePanel, BorderLayout.NORTH);
        this.add(panel, BorderLayout.CENTER);
        this.add(buttonPanel, BorderLayout.SOUTH);

        this.setVisible(true);
    }

    public void switchToMain() {
        mainFrame.switchMenus(Menu.MAIN, this, null);
    }

}
