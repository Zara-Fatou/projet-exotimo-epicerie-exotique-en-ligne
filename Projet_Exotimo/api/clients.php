<?php
// clients.php - CRUD pour la table "utilisateurs"
require_once "config.php";

$methode = $_SERVER['REQUEST_METHOD'];

switch ($methode) {

    case 'GET':
        if (isset($_GET['check_email'])) {
            $email = $_GET['check_email'];
            $stmt = $conn->prepare("SELECT id FROM utilisateurs WHERE email = ?");
            $stmt->bind_param("s", $email);
            $stmt->execute();
            $existe = $stmt->get_result()->num_rows > 0;
            $stmt->close();
            echo json_encode(["existe" => $existe]);
            break;
        }

        if (isset($_GET['id'])) {
            // Un seul client
            $id = intval($_GET['id']);
            $stmt = $conn->prepare("SELECT id, nom, email, telephone, adresse, date_inscription FROM utilisateurs WHERE id = ?");
            $stmt->bind_param("i", $id);
            $stmt->execute();
            $resultat = $stmt->get_result();
            $client = $resultat->fetch_assoc();
            if ($client) {
                echo json_encode($client);
            } else {
                http_response_code(404);
                echo json_encode(["erreur" => "Client introuvable"]);
            }
            $stmt->close();
        } else {
            // Tous les clients
            $resultat = $conn->query("SELECT id, nom, email, telephone, adresse, date_inscription FROM utilisateurs ORDER BY id DESC");
            $clients = [];
            while ($ligne = $resultat->fetch_assoc()) {
                $clients[] = $ligne;
            }
            echo json_encode($clients);
        }
        break;

    case 'POST':
        $donnees = lireJSON();

        // Vérification des identifiants (action login)
        if ((isset($_GET['action']) && $_GET['action'] === 'login') || (isset($donnees['action']) && $donnees['action'] === 'login')) {
            $email = $donnees['email'] ?? '';
            $mdp = $donnees['mot_de_passe'] ?? ($donnees['password'] ?? '');

            if (empty($email) || empty($mdp)) {
                http_response_code(400);
                echo json_encode(["erreur" => "Email et mot de passe requis"]);
                break;
            }

            $stmt = $conn->prepare("SELECT id, nom, email, mot_de_passe, telephone, adresse FROM utilisateurs WHERE email = ?");
            $stmt->bind_param("s", $email);
            $stmt->execute();
            $client = $stmt->get_result()->fetch_assoc();
            $stmt->close();

            if ($client && (password_verify($mdp, $client['mot_de_passe']) || $client['mot_de_passe'] === $mdp)) {
                unset($client['mot_de_passe']);
                echo json_encode(["succes" => true, "id" => intval($client['id']), "utilisateur" => $client]);
            } else {
                http_response_code(401);
                echo json_encode(["erreur" => "Email ou mot de passe incorrect"]);
            }
            break;
        }

        if (empty($donnees['nom']) || empty($donnees['email'])) {
            http_response_code(400);
            echo json_encode(["erreur" => "Les champs 'nom' et 'email' sont obligatoires"]);
            break;
        }

        if (!filter_var($donnees['email'], FILTER_VALIDATE_EMAIL)) {
            http_response_code(400);
            echo json_encode(["erreur" => "Format d'adresse courriel invalide"]);
            break;
        }

        $nom = $donnees['nom'];
        $email = $donnees['email'];
        $mdpClair = $donnees['mot_de_passe'] ?? ($donnees['password'] ?? null);
        $motDePasse = $mdpClair ? password_hash($mdpClair, PASSWORD_DEFAULT) : null;
        $telephone = $donnees['telephone'] ?? null;
        $adresse = $donnees['adresse'] ?? null;

        $stmt = $conn->prepare("INSERT INTO utilisateurs (nom, email, mot_de_passe, telephone, adresse) VALUES (?, ?, ?, ?, ?)");
        $stmt->bind_param("sssss", $nom, $email, $motDePasse, $telephone, $adresse);

        if ($stmt->execute()) {
            http_response_code(201);
            echo json_encode(["message" => "Client créé", "id" => $stmt->insert_id]);
        } else {
            http_response_code(500);
            echo json_encode(["erreur" => "Création impossible: " . $stmt->error]);
        }
        $stmt->close();
        break;

    case 'PUT':
        $donnees = lireJSON();

        if (empty($donnees['id'])) {
            http_response_code(400);
            echo json_encode(["erreur" => "Le champ 'id' est obligatoire"]);
            break;
        }

        $id = intval($donnees['id']);
        $nom = $donnees['nom'] ?? null;
        $email = $donnees['email'] ?? null;
        $telephone = $donnees['telephone'] ?? null;
        $adresse = $donnees['adresse'] ?? null;
        $mdpClair = $donnees['mot_de_passe'] ?? ($donnees['password'] ?? null);

        if (!empty($mdpClair)) {
            $motDePasse = password_hash($mdpClair, PASSWORD_DEFAULT);
            $stmt = $conn->prepare("UPDATE utilisateurs SET nom = ?, email = ?, telephone = ?, adresse = ?, mot_de_passe = ? WHERE id = ?");
            $stmt->bind_param("sssssi", $nom, $email, $telephone, $adresse, $motDePasse, $id);
        } else {
            $stmt = $conn->prepare("UPDATE utilisateurs SET nom = ?, email = ?, telephone = ?, adresse = ? WHERE id = ?");
            $stmt->bind_param("ssssi", $nom, $email, $telephone, $adresse, $id);
        }

        if ($stmt->execute()) {
            echo json_encode(["message" => "Client mis à jour"]);
        } else {
            http_response_code(500);
            echo json_encode(["erreur" => "Mise à jour impossible: " . $stmt->error]);
        }
        $stmt->close();
        break;

    case 'DELETE':
        if (empty($_GET['id'])) {
            http_response_code(400);
            echo json_encode(["erreur" => "Le paramètre 'id' est obligatoire"]);
            break;
        }

        $id = intval($_GET['id']);
        $stmt = $conn->prepare("DELETE FROM utilisateurs WHERE id = ?");
        $stmt->bind_param("i", $id);

        if ($stmt->execute()) {
            echo json_encode(["message" => "Client supprimé"]);
        } else {
            http_response_code(500);
            echo json_encode(["erreur" => "Suppression impossible: " . $stmt->error]);
        }
        $stmt->close();
        break;

    default:
        http_response_code(405);
        echo json_encode(["erreur" => "Méthode non autorisée"]);
}

$conn->close();
?>
