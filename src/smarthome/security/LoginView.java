package smarthome.security;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.function.BiPredicate;

/**
 * Login window shown by the DashboardProxy. It only collects the credentials;
 * the proxy decides whether they are valid.
 */
public class LoginView extends JFrame {

    private final JTextField userField = new JTextField(16);
    private final JPasswordField passwordField = new JPasswordField(16);
    private final JLabel errorLabel = new JLabel(" ");
    private final BiPredicate<String, char[]> authenticator;

    public LoginView(BiPredicate<String, char[]> authenticator) {
        super("Smart Home - Sign in");
        this.authenticator = authenticator;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;

        JLabel title = new JLabel("Smart Home Control Panel");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        form.add(title, c);

        c.gridwidth = 1;
        c.gridy = 1; c.gridx = 0; form.add(new JLabel("Username"), c);
        c.gridx = 1;              form.add(userField, c);
        c.gridy = 2; c.gridx = 0; form.add(new JLabel("Password"), c);
        c.gridx = 1;              form.add(passwordField, c);

        errorLabel.setForeground(new Color(0xC62828));
        c.gridy = 3; c.gridx = 0; c.gridwidth = 2;
        form.add(errorLabel, c);

        JButton signIn = new JButton("Sign in");
        signIn.addActionListener(e -> attemptLogin());
        c.gridy = 4; c.anchor = GridBagConstraints.EAST;
        form.add(signIn, c);

        getRootPane().setDefaultButton(signIn);   // Enter key signs in
        add(form);
        pack();
        setLocationRelativeTo(null);
    }

    private void attemptLogin() {
        String user = userField.getText().trim();
        char[] password = passwordField.getPassword();
        try {
            if (authenticator.test(user, password)) {
                dispose();                        // the proxy has opened the dashboard
            } else {
                errorLabel.setText("Invalid username or password");
                passwordField.setText("");
                passwordField.requestFocusInWindow();
            }
        } finally {
            Arrays.fill(password, '\0');          // don't keep the password in memory
        }
    }
}