<?php
/**
 * NumberBook API — Endpoint : Recherche de contacts
 *
 * Méthode acceptée : GET
 * Paramètre URL    : keyword (ex: ?keyword=ali)
 * Réponse          : JSON Array de contacts correspondants ([] si vide)
 *
 * Exemple d'appel  :
 *   GET /api/searchContact.php?keyword=martin
 */

header("Content-Type: application/json; charset=utf-8");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, OPTIONS");

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(204);
    exit;
}

require_once __DIR__ . '/../service/ContactService.php';

if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    http_response_code(405);
    echo json_encode(["success" => false, "message" => "Méthode non autorisée. Utilisez GET."]);
    exit;
}

// Vérification du paramètre keyword
if (!isset($_GET['keyword']) || trim($_GET['keyword']) === '') {
    // Retourner un tableau vide plutôt qu'une erreur (comportement pédagogique propre)
    echo json_encode([]);
    exit;
}

$keyword = trim($_GET['keyword']);
$service = new ContactService();
$result  = $service->search($keyword);

echo json_encode($result);
?>
