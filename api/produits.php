<?php
// produits.php - CRUD pour la table "produits"
require_once "config.php";

$methode = $_SERVER['REQUEST_METHOD'];

switch ($methode) {

    case 'GET':
        if (isset($_GET['id'])) {
            $id = intval($_GET['id']);
            $stmt = $conn->prepare("SELECT * FROM produits WHERE id = ?");
            $stmt->bind_param("i", $id);
            $stmt->execute();
            $resultat = $stmt->get_result();
            $produit = $resultat->fetch_assoc();
            if ($produit) {
                echo json_encode($produit);
            } else {
                http_response_code(404);
                echo json_encode(["erreur" => "Produit introuvable"]);
            }
            $stmt->close();
        } else {
            // Tous les produits (filtre optionnel par catégorie : ?categorie=plats)
            if (isset($_GET['categorie'])) {
                $categorie = $_GET['categorie'];
                $stmt = $conn->prepare("SELECT * FROM produits WHERE LOWER(categorie) = LOWER(?) OR (LOWER(?) = 'repas' AND LOWER(categorie) = 'plats') ORDER BY nom");
                $stmt->bind_param("ss", $categorie, $categorie);
                $stmt->execute();
                $resultat = $stmt->get_result();
            } else {
                $resultat = $conn->query("SELECT * FROM produits ORDER BY nom");
            }
            $produits = [];
            while ($ligne = $resultat->fetch_assoc()) {
                $produits[] = $ligne;
            }
            echo json_encode($produits);
        }
        break;

    case 'POST':
        $donnees = lireJSON();

        if (empty($donnees['nom']) || !isset($donnees['prix'])) {
            http_response_code(400);
            echo json_encode(["erreur" => "Les champs 'nom' et 'prix' sont obligatoires"]);
            break;
        }

        if (floatval($donnees['prix']) < 0) {
            http_response_code(400);
            echo json_encode(["erreur" => "Le prix ne peut pas être négatif"]);
            break;
        }

        $nom = $donnees['nom'];
        $description = $donnees['description'] ?? null;
        $prix = floatval($donnees['prix']);
        $image = $donnees['image'] ?? null;
        $categorie = $donnees['categorie'] ?? null;
        $disponible = isset($donnees['disponible']) ? intval($donnees['disponible']) : 1;

        $stmt = $conn->prepare("INSERT INTO produits (nom, description, prix, image, categorie, disponible) VALUES (?, ?, ?, ?, ?, ?)");
        $stmt->bind_param("ssdssi", $nom, $description, $prix, $image, $categorie, $disponible);

        if ($stmt->execute()) {
            http_response_code(201);
            echo json_encode(["message" => "Produit créé", "id" => $stmt->insert_id]);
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
        $description = $donnees['description'] ?? null;
        $prix = isset($donnees['prix']) ? floatval($donnees['prix']) : null;
        $image = $donnees['image'] ?? null;
        $categorie = $donnees['categorie'] ?? null;
        $disponible = isset($donnees['disponible']) ? intval($donnees['disponible']) : 1;

        $stmt = $conn->prepare("UPDATE produits SET nom = ?, description = ?, prix = ?, image = ?, categorie = ?, disponible = ? WHERE id = ?");
        $stmt->bind_param("ssdssii", $nom, $description, $prix, $image, $categorie, $disponible, $id);

        if ($stmt->execute()) {
            echo json_encode(["message" => "Produit mis à jour"]);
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
        $stmt = $conn->prepare("DELETE FROM produits WHERE id = ?");
        $stmt->bind_param("i", $id);

        if ($stmt->execute()) {
            echo json_encode(["message" => "Produit supprimé"]);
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
