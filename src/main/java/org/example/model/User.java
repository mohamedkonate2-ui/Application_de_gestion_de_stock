package org.example.model;

public class User {

    private int id;
    private String prenom;
    private String nom;
    private String login;
    private String password;

    // Constructeur vide (utile pour Swing / DAO)
    public User() {
    }

    // Constructeur complet sans ID (pour création)
    public User(String prenom, String nom, String login, String password) {
        if (login == null || login.isEmpty()) {
            throw new IllegalArgumentException("Login obligatoire");
        }
        this.prenom = prenom;
        this.nom = nom;
        this.login = login;
        this.password = password;
    }

    // Constructeur complet avec ID (pour lecture depuis DB)
    public User(int id, String prenom, String nom, String login, String password) {
        this(prenom, nom, login, password);
        this.id = id;
    }

    // ===== GETTERS =====

    public int getId() {
        return id;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getNom() {
        return nom;
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    // ===== SETTERS =====

    public void setId(int id) {
        this.id = id;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // ===== MÉTHODES UTILES =====

    /**
     * Vérifie si le mot de passe correspond
     */
    public boolean checkPassword(String input) {
        return password != null && password.equals(input);
    }

    /**
     * Retourne le nom complet de l'utilisateur
     */
    public String getFullName() {
        return prenom + " " + nom;
    }

    @Override
    public String toString() {
        return String.format("User #%d: %s %s (login: %s)",
                id, prenom, nom, login);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return id == user.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}