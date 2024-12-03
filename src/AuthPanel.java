import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AuthPanel extends JPanel {
    private final Client client;
    private final MainFrame mainFrame;
    private final JLabel titleLabel = new JLabel("BoilerChat");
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
                System.out.println(password);

                boolean loggedIn = client.login(userName, password);
                if (loggedIn) {
                    mainFrame.setSize(800, 800);
                    switchToMain();
                }
                if (!loggedIn) {
                    JOptionPane.showMessageDialog(AuthPanel.this,
                            "Invalid username or password", "Error", JOptionPane.ERROR_MESSAGE);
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
                    mainFrame.setSize(800, 800);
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

    public AuthPanel(MainFrame frame, Client client) {
        this.client = client;
        mainFrame = frame;

        this.setLayout(new BorderLayout());
        this.setBackground(Color.WHITE);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new FlowLayout());
        Font bold = new Font(titleLabel.getFont().getName(), Font.BOLD, titleLabel.getFont().getSize() + 10);
        titleLabel.setFont(bold);
        titlePanel.add(titleLabel);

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

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout());

        loginButton.addActionListener(loginButtonListener);
        registerButton.addActionListener(registerButtonListener);

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        this.add(titlePanel, BorderLayout.NORTH);
        this.add(panel, BorderLayout.CENTER);
        this.add(buttonPanel, BorderLayout.SOUTH);

        this.setVisible(true);
    }

    public void switchToMain() {
        mainFrame.switchMenus(Menu.MAIN, this, null);
    }

}
