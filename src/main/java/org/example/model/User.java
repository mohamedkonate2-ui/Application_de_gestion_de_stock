package org.example.model;

public class User {

    private String prenom;
    private String nom;
    private String login;
    private String password;

    public User() {
        // constructeur vide (utile pour Swing / DAO)
    }

    public User(String prenom, String nom, String login, String password) {
        if (login == null || login.isEmpty())
            throw new IllegalArgumentException("Login obligatoire");

        this.prenom = prenom;
        this.nom = nom;
        this.login = login;
        this.password = password;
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

    public boolean checkPassword(String input) {
        return password.equals(input);
    }

    public String getPassword() {
            return password;
    }

    public void setPrenom(String prenom) {

    }

    public void setId(int id) {

    }

    public void setNom(String nom) {

    }

    public void setLogin(String login) {

    }

    public void setPassword(String password) {

    }

    public Object getId( ) {

        return null;
    }
}
