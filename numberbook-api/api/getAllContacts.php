<?php
/**
 * NumberBook API — Endpoint : Récupération de tous les contacts
 *
 * Méthode acceptée : GET
 * Paramètres       : aucun
 * Réponse          : JSON Array de contacts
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

$service = new ContactService();
$result  = $service->getAll();

echo json_encode($result);
?>
