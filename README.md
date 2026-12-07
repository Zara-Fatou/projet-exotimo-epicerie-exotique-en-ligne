# Exotimo

Appli Android pour commander de l'épicerie et des plats exotiques en ligne. Faite dans le cadre du cours Application mobile au Cégep Limoilou.

## C'est quoi

Exotimo, c'est une épicerie et un petit resto exotique où tu peux te connecter, parcourir le catalogue (épicerie ou plats préparés), ajouter des trucs à ton panier, payer (simulé) et suivre ta commande en direct. Tu accumules aussi des points de fidélité à chaque commande, que tu peux réutiliser comme rabais.

## Fonctionnalités

- Connexion / inscription
- Catalogue épicerie et plats
- Panier avec points de fidélité utilisables comme rabais
- Paiement simulé par carte
- Suivi de commande (en préparation → en route → livrée)
- Gestion du profil

## Côté technique

- Android, en Java, architecture à Fragments avec DrawerLayout + Toolbar
- Base de données MySQL hébergée sur InfinityFree, accédée via une API REST en PHP
- Si le serveur ne répond pas, l'app bascule automatiquement sur une base de données locale (SQLite), donc ça continue de fonctionner même sans connexion au serveur

## Installer l'app

Télécharge `app-debug.apk` dans la section [Releases (v1.0)](https://github.com/Zara-Fatou/projet-exotimo-epicerie-exotique-en-ligne/releases/tag/v1.0) de ce dépôt et installe-le sur un téléphone Android (il faut autoriser les sources inconnues dans les paramètres du téléphone).

## Auteure

Zara
