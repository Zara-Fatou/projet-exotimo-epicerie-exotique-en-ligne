package com.example.exotimo.modeles;

public class Client {

    private int id;
    private String nom;
    private String email;
    private String password;
    private String adresse;
    private String telephone;
    private int points;


    public Client() {
    }

    public Client(int id, String nom, String prenom, String password, String adresse, String telephone, int points) {
        this.id = id;
        this.nom = nom;
        this.email = prenom;
        this.password = password;
        this.adresse = adresse;
        this.telephone = telephone;
        this.points = points;
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getAdresse() {
        return adresse;
    }

    public String getTelephone() {
        return telephone;
    }

    public int getPoints() {
        return points;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    @Override
    public String toString() {
        return "Client{" +
                "nom='" + nom + '\'' +
                ", email='" + email + '\'' +
                ", telephone='" + telephone + '\'' +
                '}';
    }
}
