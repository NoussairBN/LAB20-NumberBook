<?php
/**
 * NumberBook API — Endpoint : Insertion d'un contact
 *
 * Méthode acceptée : POST
 * Corps attendu   : JSON { "name": "...", "phone": "..." }
 * Réponse         : JSON { "success": bool, "message": string }
 *
 * Amélioration anti-doublons : vérifie l'existence du numéro avant insertion.
 */

header("Content-Type: application/json; charset=utf-8");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");

// Répondre aux requêtes preflight CORS (navigateurs)
if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(204);
    exit;
}

require_once __DIR__ . '/../service/ContactService.php';

// Vérification de la méthode HTTP
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    echo json_encode(["success" => false, "message" => "Méthode non autorisée. Utilisez POST."]);
    exit;
}

// Lecture et décodage du corps JSON
$raw  = file_get_contents("php://input");
$data = json_decode($raw, true);

if (json_last_error() !== JSON_ERROR_NONE || !is_array($data)) {
    http_response_code(400);
    echo json_encode(["success" => false, "message" => "JSON invalide."]);
    exit;
}

// Validation des champs obligatoires
if (empty($data['name']) || empty($data['phone'])) {
    http_response_code(422);
    echo json_encode([
        "success" => false,
        "message" => "Les champs 'name' et 'phone' sont obligatoires."
    ]);
    exit;
}

$service = new ContactService();
$name    = trim($data['name']);
$phone   = trim($data['phone']);
$source  = isset($data['source']) ? trim($data['source']) : "mobile";

// Vérification anti-doublons
if ($service->exists($phone)) {
    echo json_encode([
        "success"   => false,
        "message"   => "Ce numéro existe déjà dans la base.",
        "duplicate" => true
    ]);
    exit;
}

// Insertion
$ok = $service->insert($name, $phone, $source);

echo json_encode([
    "success" => $ok,
    "message" => $ok ? "Contact inséré avec succès." : "Erreur lors de l'insertion."
]);
?>
