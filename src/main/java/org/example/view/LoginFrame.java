package org.example.view;

import org.example.Data_Access_Object.UserDAO;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField loginField;
    private JPasswordField passwordField;
    private JLabel messageLabel;
    private UserDAO userDAO;

    public LoginFrame() {
        userDAO = new UserDAO();

        setTitle("Connexion");
        setSize(350, 220);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initUI();
    }

    private void initUI() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Login :"));
        loginField = new JTextField();
        panel.add(loginField);

        panel.add(new JLabel("Mot de passe :"));
        passwordField = new JPasswordField();
        panel.add(passwordField);

        JButton loginButton = new JButton("Se connecter");
        messageLabel = new JLabel("", SwingConstants.CENTER);
        messageLabel.setForeground(Color.RED);

        loginButton.addActionListener(e -> handleLogin());

        panel.add(new JLabel());
        panel.add(loginButton);
        panel.add(messageLabel);

        add(panel);
    }

    private void handleLogin() {
        String login = loginField.getText();
        String password = new String(passwordField.getPassword());

        if (login.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Champs obligatoires");
            return;
        }

        boolean success = userDAO.login(login, password);
        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Connexion réussie",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE);

            new MainFrame().setVisible(true); // ouvrir MainFrame
            dispose(); // fermer LoginFrame


        } else {
            messageLabel.setText("Login ou mot de passe incorrect");
        }
    }
}
