<?php
/**
 * NumberBook API — Modèle Contact
 *
 * Représente la structure d'un contact dans le système.
 * Utilisé pour la documentation et la lisibilité du code.
 */
class Contact {
    /** @var int Identifiant unique auto-incrémenté */
    public int $id;

    /** @var string Nom complet du contact */
    public string $name;

    /** @var string Numéro de téléphone (format chaîne pour conserver +, -, espaces) */
    public string $phone;

    /** @var string Origine du contact (mobile, web, import...) */
    public string $source;

    /** @var string Date/heure d'insertion (format DATETIME MySQL) */
    public string $created_at;
}
?>
