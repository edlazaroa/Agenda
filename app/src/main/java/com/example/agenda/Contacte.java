package com.example.agenda;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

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

    // ---------- Persistència en JSON ----------

    private JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("id", id);
        o.put("nom", nom);
        o.put("cognom", cognom);
        o.put("adreca", adreca);
        o.put("telefon", telefon);
        o.put("mail", mail);
        o.put("dataNaixement", dataNaixement);
        return o;
    }

    private static Contacte fromJson(JSONObject o) {
        Contacte c = new Contacte();
        c.id = o.optLong("id");
        c.nom = o.optString("nom");
        c.cognom = o.optString("cognom");
        c.adreca = o.optString("adreca");
        c.telefon = o.optString("telefon");
        c.mail = o.optString("mail");
        c.dataNaixement = o.optString("dataNaixement");
        return c;
    }

    public static String llistaAJson(List<Contacte> llista) {
        JSONArray arr = new JSONArray();
        try {
            for (Contacte c : llista) arr.put(c.toJson());
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return arr.toString();
    }

    public static List<Contacte> llistaDeJson(String json) {
        List<Contacte> resultat = new ArrayList<>();
        if (json == null || json.isEmpty()) return resultat;
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length(); i++) {
                resultat.add(fromJson(arr.getJSONObject(i)));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return resultat;
    }
}
