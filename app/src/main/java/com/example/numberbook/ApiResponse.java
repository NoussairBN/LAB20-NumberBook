package com.example.numberbook;

/**
 * Représente la réponse JSON du backend pour les opérations d'insertion.
 *
 * Exemple de réponse serveur :
 * { "success": true, "message": "Contact inséré avec succès.", "duplicate": false }
 */
public class ApiResponse {
    private boolean success;
    private String message;
    private boolean duplicate;

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public boolean isDuplicate() { return duplicate; }
}
