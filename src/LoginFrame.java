import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginFrame extends JFrame {
    private final Client client;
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
                JOptionPane.showMessageDialog(LoginFrame.this, "Please fill all the fields",
                        "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                userName = usernameField.getText();
                password = String.valueOf(passwordField.getPassword());
                System.out.println(password);

                boolean loggedIn = client.login(userName, password);
                if (loggedIn) {
                    User user = client.getUser();
                    // TODO change menu once logged in
                }
                if (!loggedIn) {
                    JOptionPane.showMessageDialog(LoginFrame.this,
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
                JOptionPane.showMessageDialog(LoginFrame.this, "Please fill all the fields",
                        "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                userName = usernameField.getText();
                password = String.valueOf(passwordField.getPassword());

                boolean registered = client.register(userName, password);
                if (registered) {
                    client.login(userName, password);
                    User user = client.getUser();
                    // TODO change menu once registered
                }
                if (!registered) {
                    JOptionPane.showMessageDialog(LoginFrame.this,
                            "An account with that username already exits", "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    };

    public LoginFrame() {
        super("BoilerChat");
        this.client = new Client();

        this.setLayout(new BorderLayout());
        this.setBackground(Color.WHITE);
        this.setSize(350, 250);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setTitle("BoilerChat");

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

    public static void main(String[] args) {
        new LoginFrame();
    }
}
