<?php
/**
 * NumberBook API — Database Configuration
 * 
 * Gère la connexion PDO à la base de données MySQL.
 * Utilise le pattern singleton implicite via la méthode getConnection().
 */
class Database {
    private $host     = "localhost";
    private $dbName   = "numberbook";
    private $username = "root";
    private $password = "";
    public  $conn;

    /**
     * Établit et retourne la connexion PDO.
     * En cas d'erreur, affiche le message et retourne null.
     *
     * @return PDO|null
     */
    public function getConnection(): ?PDO {
        $this->conn = null;

        try {
            $this->conn = new PDO(
                "mysql:host={$this->host};dbname={$this->dbName};charset=utf8mb4",
                $this->username,
                $this->password
            );
            $this->conn->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
            $this->conn->setAttribute(PDO::ATTR_DEFAULT_FETCH_MODE, PDO::FETCH_ASSOC);
        } catch (PDOException $e) {
            http_response_code(500);
            echo json_encode([
                "success" => false,
                "message" => "Erreur de connexion : " . $e->getMessage()
            ]);
            exit;
        }

        return $this->conn;
    }
}
?>
