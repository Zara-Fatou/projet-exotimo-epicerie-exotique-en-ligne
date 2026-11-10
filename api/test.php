<?php
$host = "sql111.infinityfree.com";
$user = "if0_43245015";
$pass = "Nais161921";
$dbname = "if0_43245015_exotimo";

// Connexion
$conn = new mysqli($host, $user, $pass, $dbname);

// Vérifier la connexion
if ($conn->connect_error) {
    die("Connexion échouée: " . $conn->connect_error);
} else {
    echo "Connexion à la base de données réussie !";
}
?>