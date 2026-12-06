<?php
// commandes.php - CRUD pour "commandes" + ses lignes "articles_commande"
require_once "config.php";

$methode = $_SERVER['REQUEST_METHOD'];

switch ($methode) {

    case 'GET':
        if (isset($_GET['id'])) {
            // Une commande précise, avec le détail de ses articles
            $id = intval($_GET['id']);

            $stmt = $conn->prepare("SELECT * FROM commandes WHERE id = ?");
            $stmt->bind_param("i", $id);
            $stmt->execute();
            $commande = $stmt->get_result()->fetch_assoc();
            $stmt->close();

            if (!$commande) {
                http_response_code(404);
                echo json_encode(["erreur" => "Commande introuvable"]);
                break;
            }

            $stmt = $conn->prepare(
                "SELECT ac.id, ac.produit_id, p.nom AS produit_nom, ac.quantite, ac.prix_unitaire
                 FROM articles_commande ac
                 JOIN produits p ON p.id = ac.produit_id
                 WHERE ac.commande_id = ?"
            );
            $stmt->bind_param("i", $id);
            $stmt->execute();
            $resultat = $stmt->get_result();
            $articles = [];
            while ($ligne = $resultat->fetch_assoc()) {
                $articles[] = $ligne;
            }
            $stmt->close();

            $commande['articles'] = $articles;
            echo json_encode($commande);

        } else {
            // Toutes les commandes (filtre optionnel par client : ?utilisateur_id=5)
            if (isset($_GET['utilisateur_id'])) {
                $uid = intval($_GET['utilisateur_id']);
                $stmt = $conn->prepare("SELECT * FROM commandes WHERE utilisateur_id = ? ORDER BY date_commande DESC");
                $stmt->bind_param("i", $uid);
                $stmt->execute();
                $resultat = $stmt->get_result();
            } else {
                $resultat = $conn->query("SELECT * FROM commandes ORDER BY date_commande DESC");
            }
            $commandes = [];
            while ($ligne = $resultat->fetch_assoc()) {
                $cmdId = intval($ligne['id']);
                $stmtArt = $conn->prepare(
                    "SELECT ac.id, ac.produit_id, p.nom AS produit_nom, ac.quantite, ac.prix_unitaire
                     FROM articles_commande ac
                     JOIN produits p ON p.id = ac.produit_id
                     WHERE ac.commande_id = ?"
                );
                $stmtArt->bind_param("i", $cmdId);
                $stmtArt->execute();
                $resArt = $stmtArt->get_result();
                $articles = [];
                while ($art = $resArt->fetch_assoc()) {
                    $articles[] = $art;
                }
                $stmtArt->close();
                $ligne['articles'] = $articles;
                $commandes[] = $ligne;
            }
            if (isset($stmt)) {
                $stmt->close();
            }
            echo json_encode($commandes);
        }
        break;

    case 'POST':
        // Création d'une commande avec ses articles
        // Format JSON attendu :
        // {
        //   "utilisateur_id": 3,
        //   "articles": [ {"produit_id": 1, "quantite": 2}, {"produit_id": 4, "quantite": 1} ]
        // }
        $donnees = lireJSON();

        if (empty($donnees['utilisateur_id']) || empty($donnees['articles']) || !is_array($donnees['articles'])) {
            http_response_code(400);
            echo json_encode(["erreur" => "Les champs 'utilisateur_id' et 'articles' (tableau) sont obligatoires"]);
            break;
        }

        $utilisateurId = intval($donnees['utilisateur_id']);
        $statut = $donnees['statut'] ?? 'En préparation';

        $conn->begin_transaction();

        try {
            // 1. Calculer le total à partir des prix actuels et des tailles
            $total = 0;
            $lignesAVerifier = [];

            foreach ($donnees['articles'] as $article) {
                $produitId = intval($article['produit_id']);
                $quantite = intval($article['quantite']);

                if ($quantite <= 0) {
                    throw new Exception("La quantité pour le produit id=$produitId doit être supérieure à zéro");
                }

                $stmt = $conn->prepare("SELECT prix FROM produits WHERE id = ?");
                $stmt->bind_param("i", $produitId);
                $stmt->execute();
                $produit = $stmt->get_result()->fetch_assoc();
                $stmt->close();

                if (!$produit) {
                    throw new Exception("Produit introuvable (id=$produitId)");
                }

                $prixBase = floatval($produit['prix']);

                // Calcul du prix unitaire selon la taille
                if (isset($article['prix_unitaire'])) {
                    $prixUnitaire = floatval($article['prix_unitaire']);
                } else if (isset($article['taille'])) {
                    $taille = strtolower($article['taille']);
                    if ($taille === 'petit') {
                        $prixUnitaire = $prixBase * 0.8;
                    } else if ($taille === 'grand') {
                        $prixUnitaire = $prixBase * 1.2;
                    } else {
                        $prixUnitaire = $prixBase;
                    }
                } else {
                    $prixUnitaire = $prixBase;
                }

                $total += $prixUnitaire * $quantite;

                $lignesAVerifier[] = [
                    'produit_id' => $produitId,
                    'quantite' => $quantite,
                    'prix_unitaire' => $prixUnitaire
                ];
            }

            // Frais de livraison et rabais de points optionnels
            $fraisLivraison = isset($donnees['frais_livraison']) ? floatval($donnees['frais_livraison']) : 0.0;
            if ($total > 0) {
                $total += $fraisLivraison;
            }
            $rabaisPoints = isset($donnees['rabais_points']) ? max(0.0, floatval($donnees['rabais_points'])) : 0.0;
            $total = max(0.0, $total - $rabaisPoints);

            // 2. Créer la commande
            $stmt = $conn->prepare("INSERT INTO commandes (utilisateur_id, statut, total) VALUES (?, ?, ?)");
            $stmt->bind_param("isd", $utilisateurId, $statut, $total);
            $stmt->execute();
            $commandeId = $stmt->insert_id;
            $stmt->close();

            // 3. Créer les lignes articles_commande
            $stmt = $conn->prepare("INSERT INTO articles_commande (commande_id, produit_id, quantite, prix_unitaire) VALUES (?, ?, ?, ?)");
            foreach ($lignesAVerifier as $ligne) {
                $stmt->bind_param("iiid", $commandeId, $ligne['produit_id'], $ligne['quantite'], $ligne['prix_unitaire']);
                $stmt->execute();
            }
            $stmt->close();

            $conn->commit();

            http_response_code(201);
            echo json_encode(["message" => "Commande créée", "id" => $commandeId, "total" => $total]);

        } catch (Exception $e) {
            $conn->rollback();
            http_response_code(500);
            echo json_encode(["erreur" => "Création impossible: " . $e->getMessage()]);
        }
        break;

    case 'PUT':
        // Mise à jour du statut d'une commande (ex: "en attente", "en préparation", "livrée", "annulée")
        $donnees = lireJSON();

        if (empty($donnees['id']) || empty($donnees['statut'])) {
            http_response_code(400);
            echo json_encode(["erreur" => "Les champs 'id' et 'statut' sont obligatoires"]);
            break;
        }

        $id = intval($donnees['id']);
        $statut = $donnees['statut'];

        $stmt = $conn->prepare("UPDATE commandes SET statut = ? WHERE id = ?");
        $stmt->bind_param("si", $statut, $id);

        if ($stmt->execute()) {
            echo json_encode(["message" => "Statut de la commande mis à jour"]);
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

        $conn->begin_transaction();
        try {
            $stmt = $conn->prepare("DELETE FROM articles_commande WHERE commande_id = ?");
            $stmt->bind_param("i", $id);
            $stmt->execute();
            $stmt->close();

            $stmt = $conn->prepare("DELETE FROM commandes WHERE id = ?");
            $stmt->bind_param("i", $id);
            $stmt->execute();
            $stmt->close();

            $conn->commit();
            echo json_encode(["message" => "Commande supprimée"]);
        } catch (Exception $e) {
            $conn->rollback();
            http_response_code(500);
            echo json_encode(["erreur" => "Suppression impossible: " . $e->getMessage()]);
        }
        break;

    default:
        http_response_code(405);
        echo json_encode(["erreur" => "Méthode non autorisée"]);
}

$conn->close();
?>
