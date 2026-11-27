package com.example.agenda;

import java.io.Serializable;

public class Contacte implements Serializable {

    private long id;
    private String nom = "";
    private String cognom = "";
    private String adreca = "";
    private String telefon = "";
    private String mail = "";
    private String dataNaixement = "";

    public Contacte() {
        this.id = System.currentTimeMillis();
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getCognom() { return cognom; }
    public void setCognom(String cognom) { this.cognom = cognom; }

    public String getAdreca() { return adreca; }
    public void setAdreca(String adreca) { this.adreca = adreca; }

    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }

    public String getMail() { return mail; }
    public void setMail(String mail) { this.mail = mail; }

    public String getDataNaixement() { return dataNaixement; }
    public void setDataNaixement(String dataNaixement) { this.dataNaixement = dataNaixement; }

    public String getNomComplet() {
        return (nom + " " + cognom).trim();
    }
}