<?php
/**
 * NumberBook API — Service ContactService
 *
 * Contient toute la logique d'accès aux données (CRUD)
 * pour la table `contact`. Isole les requêtes SQL du reste du code.
 */

require_once __DIR__ . '/../config/Database.php';

class ContactService {

    /** @var PDO Connexion PDO active */
    private PDO $conn;

    /** @var string Nom de la table cible */
    private string $table = "contact";

    /**
     * Instancie le service et établit la connexion PDO.
     */
    public function __construct() {
        $database = new Database();
        $this->conn = $database->getConnection();
    }

    /**
     * Insère un nouveau contact dans la base de données.
     *
     * Utilise une requête préparée pour éviter les injections SQL.
     * Le numéro est nettoyé avant insertion (espaces superflus supprimés).
     *
     * @param string $name   Nom du contact
     * @param string $phone  Numéro de téléphone
     * @param string $source Origine (défaut : "mobile")
     * @return bool          true si l'insertion a réussi
     */
    public function insert(string $name, string $phone, string $source = "mobile"): bool {
        // Normalisation légère : suppression des espaces extrêmes
        $name  = trim($name);
        $phone = trim($phone);

        if (empty($name) || empty($phone)) {
            return false;
        }

        $sql  = "INSERT INTO {$this->table} (name, phone, source) VALUES (:name, :phone, :source)";
        $stmt = $this->conn->prepare($sql);
        return $stmt->execute([
            ':name'   => $name,
            ':phone'  => $phone,
            ':source' => $source
        ]);
    }

    /**
     * Retourne tous les contacts triés alphabétiquement par nom.
     *
     * @return array Tableau associatif de tous les contacts
     */
    public function getAll(): array {
        $sql  = "SELECT id, name, phone, source, created_at FROM {$this->table} ORDER BY name ASC";
        $stmt = $this->conn->prepare($sql);
        $stmt->execute();
        return $stmt->fetchAll();
    }

    /**
     * Recherche des contacts par nom ou numéro de téléphone.
     *
     * Utilise une recherche partielle (LIKE %keyword%) sur les deux colonnes.
     * Un seul paramètre nommé est utilisé, lié deux fois.
     *
     * @param string $keyword Terme de recherche
     * @return array          Liste des contacts correspondants
     */
    public function search(string $keyword): array {
        $keyword = trim($keyword);

        if (empty($keyword)) {
            return [];
        }

        $sql  = "SELECT id, name, phone, source, created_at
                 FROM {$this->table}
                 WHERE name LIKE :keyword OR phone LIKE :keyword
                 ORDER BY name ASC";
        $stmt = $this->conn->prepare($sql);
        $stmt->execute([':keyword' => '%' . $keyword . '%']);
        return $stmt->fetchAll();
    }

    /**
     * Vérifie si un contact avec le même numéro existe déjà.
     *
     * Utile pour éviter les doublons lors d'une synchronisation répétée.
     *
     * @param string $phone Numéro à vérifier
     * @return bool         true si le numéro existe déjà
     */
    public function exists(string $phone): bool {
        $sql  = "SELECT COUNT(*) FROM {$this->table} WHERE phone = :phone";
        $stmt = $this->conn->prepare($sql);
        $stmt->execute([':phone' => trim($phone)]);
        return (int) $stmt->fetchColumn() > 0;
    }
}
?>
