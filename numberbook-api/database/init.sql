-- ============================================================
-- NumberBook — Script d'initialisation de la base de données
-- ============================================================
-- Auteur   : Étudiant (TP Android - Programmation Mobile)
-- SGBD     : MySQL 5.7+ / MariaDB 10.3+
-- Encodage : utf8mb4 (supporte les accents + émojis)
-- ============================================================

-- Création de la base si elle n'existe pas
CREATE DATABASE IF NOT EXISTS numberbook
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE numberbook;

-- ============================================================
-- Table : contact
-- Stocke les contacts synchronisés depuis l'application mobile
-- ============================================================
CREATE TABLE IF NOT EXISTS contact (
    id         INT AUTO_INCREMENT PRIMARY KEY COMMENT 'Identifiant unique auto-incrémenté',
    name       VARCHAR(150) NOT NULL           COMMENT 'Nom complet du contact',
    phone      VARCHAR(50)  NOT NULL UNIQUE    COMMENT 'Numéro de téléphone (UNIQUE pour éviter les doublons)',
    source     VARCHAR(50)  DEFAULT 'mobile'   COMMENT 'Origine du contact : mobile | web | import',
    created_at DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT 'Date et heure d\'insertion automatique'
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='Contacts synchronisés depuis l\'application Android NumberBook';

-- Index pour accélérer les recherches par nom
CREATE INDEX IF NOT EXISTS idx_contact_name ON contact (name);

-- ============================================================
-- Données de test
-- ============================================================
INSERT IGNORE INTO contact (name, phone, source) VALUES
    ('Bouanani Noussair', '+212677668547', 'mobile'),
    ('Bouanani Adam',     '+212654231890', 'mobile'),
    ('Agnaou Achraf',     '+212698341276', 'mobile');

-- Vérification
SELECT * FROM contact;
