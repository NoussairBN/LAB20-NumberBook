package com.example.numberbook;

/**
 * Modèle de données représentant un contact.
 * Utilisé à la fois pour les contacts lus depuis le téléphone
 * et pour les contacts reçus depuis le backend via Gson/Retrofit.
 */
public class Contact {
    private int id;
    private String name;
    private String phone;
    private String source;
    private String created_at;

    /** Constructeur vide requis par Gson pour la désérialisation JSON */
    public Contact() {}

    /** Constructeur utilisé lors de la lecture des contacts du téléphone */
    public Contact(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getSource() { return source; }
    public String getCreated_at() { return created_at; }

    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setSource(String source) { this.source = source; }
    public void setCreated_at(String created_at) { this.created_at = created_at; }
}
