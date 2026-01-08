package org.example.view;

import org.example.Data_Access_Object.UserDAO;
import org.example.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UserPanel extends JPanel {

    private JTable userTable;
    private DefaultTableModel tableModel;
    final UserDAO userDAO;

    public UserPanel() {
        setLayout(new BorderLayout());
        userDAO = new UserDAO(); // notre DAO
        initUI();
        loadUsers();
    }

    private void initUI() {
        // 🔹 Titre
        JLabel titleLabel = new JLabel("Gestion des utilisateurs", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        add(titleLabel, BorderLayout.NORTH);

        // 🔹 Table des utilisateurs
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Prénom", "Nom", "Login"}, 0
        );
        userTable = new JTable(tableModel);
        add(new JScrollPane(userTable), BorderLayout.CENTER);

        // 🔹 Boutons
        JPanel buttonPanel = new JPanel();

        JButton addButton = new JButton("Ajouter");
        JButton deleteButton = new JButton("Supprimer");
        JButton refreshButton = new JButton("Rafraîchir");

        addButton.addActionListener(e -> addUser());
        deleteButton.addActionListener(e -> deleteUser());
        refreshButton.addActionListener(e -> loadUsers());

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    // 🔧 Méthodes CRUD

    private void loadUsers() {
        tableModel.setRowCount(0); // vider la table

        try {
            // ⚠️ Ici on suppose que tu ajoutes une méthode getAllUsers() dans UserDAO
            List<User> users = userDAO.getAllUsers();

            for (User u : users) {
                tableModel.addRow(new Object[]{u.getId(), u.getPrenom(), u.getNom(), u.getLogin()});
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors du chargement des utilisateurs : " + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addUser() {
        JTextField prenomField = new JTextField();
        JTextField nomField = new JTextField();
        JTextField loginField = new JTextField();
        JPasswordField passwordField = new JPasswordField();

        Object[] message = {
                "Prénom :", prenomField,
                "Nom :", nomField,
                "Login :", loginField,
                "Mot de passe :", passwordField
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Ajouter utilisateur", JOptionPane.OK_CANCEL_OPTION);

        if (option == JOptionPane.OK_OPTION) {
            try {
                User user = new User();
                user.setPrenom(prenomField.getText());
                user.setNom(nomField.getText());
                user.setLogin(loginField.getText());
                user.setPassword(new String(passwordField.getPassword())); // à hasher idéalement

                userDAO.addUser(user);
                loadUsers();

            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Erreur lors de l'ajout : " + e.getMessage(),
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteUser() {
        int row = userTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Sélectionnez un utilisateur",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(row, 0);
        int choice = JOptionPane.showConfirmDialog(this,
                "Supprimer cet utilisateur ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                userDAO.deleteUser(id); // tu dois ajouter cette méthode dans UserDAO
                loadUsers();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Erreur lors de la suppression : " + e.getMessage(),
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }


    public void refreshData() {
        loadVentes();
    }

    private void loadVentes() {
        refreshData();
    }

}
