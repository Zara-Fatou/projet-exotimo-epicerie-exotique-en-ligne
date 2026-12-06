<?php
// config.php - Connexion à la base de données

$db_host = "sql111.infinityfree.com";   // ex: sql123.infinityfree.com
$db_name = "if0_43245015_exotimo";   // nom complet de la base
$db_user = "if0_43245015";           // utilisateur MySQL
$db_pass = "Nais161921";          // mot de passe MySQL

// Connexion
$conn = new mysqli($db_host, $db_user, $db_pass, $db_name);

if ($conn->connect_error) {
    header("Content-Type: application/json; charset=utf-8");
    http_response_code(500);
    echo json_encode(["erreur" => "Connexion à la base de données échouée: " . $conn->connect_error]);
    exit;
}

// Forcer l'encodage utf8mb4 pour éviter les problèmes d'accents
$conn->set_charset("utf8mb4");

// En-têtes communs à toutes les réponses de l'API
header("Content-Type: application/json; charset=utf-8");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS");
header("Access-Control-Allow-Headers: Content-Type");

// Réponse immédiate aux requêtes "preflight" du navigateur
if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit;
}

// Petite fonction utilitaire pour lire le corps JSON envoyé en POST/PUT
function lireJSON() {
    $donnees = json_decode(file_get_contents("php://input"), true);
    return $donnees ?: [];
}
?>