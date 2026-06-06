-- ============================================================
-- RESET des données de test — Remplacer par les vraies données
-- Exécuter ce script dans phpMyAdmin → onglet SQL
-- Base : numberbook
-- ============================================================

USE numberbook;

-- Supprimer les anciens contacts de test
DELETE FROM contact WHERE source = 'test';

-- Insérer les vrais contacts
INSERT IGNORE INTO contact (name, phone, source) VALUES
    ('Bouanani Noussair', '+212677668547', 'mobile'),
    ('Bouanani Adam',     '+212654231890', 'mobile'),
    ('Agnaou Achraf',     '+212698341276', 'mobile');

-- Vérification
SELECT * FROM contact;
