# 📱 NumberBook — Android Contact Sync App

<div align="center">

![NumberBook Banner](https://img.shields.io/badge/NumberBook-System%20Dashboard-00E5FF?style=for-the-badge&logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Java-ED8B00?style=for-the-badge&logo=java)
![Backend](https://img.shields.io/badge/Backend-PHP%20%2B%20MySQL-777BB4?style=for-the-badge&logo=php)
![Network](https://img.shields.io/badge/Network-Retrofit%202-48B983?style=for-the-badge)
![License](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)

**Application Android connectée à un backend distant — TP 20 | Programmation Mobile**

</div>

---

## 📋 Table des matières

- [Présentation](#-présentation)
- [Fonctionnalités](#-fonctionnalités)
- [Architecture](#-architecture)
- [Technologies utilisées](#-technologies-utilisées)
- [Installation Backend](#-installation-backend)
- [Installation Android](#-installation-android)
- [Structure du projet](#-structure-du-projet)
- [API Reference](#-api-reference)
- [Concepts techniques](#-concepts-techniques)
- [Démonstration vidéo](#-démonstration-vidéo)
- [Auteur](#-auteur)

---

## 🎯 Présentation

**NumberBook** est une application Android développée dans le cadre du cours de Programmation Mobile avec Java. Elle illustre la communication complète entre un appareil Android et un backend distant :

> L'application lit les contacts du téléphone, les affiche dans une interface moderne à thème **System Dashboard**, les synchronise vers un serveur distant via une API REST, et permet de les rechercher à distance.

Ce projet couvre l'ensemble du cycle mobile complet :

```
Téléphone Android  ──►  API PHP (REST)  ──►  MySQL
       ▲                                        │
       └──────── JSON (Retrofit + Gson) ◄───────┘
```

---

## ✨ Fonctionnalités

| Fonctionnalité | Description |
|---|---|
| 📇 **Lecture des contacts** | Accès via `ContentResolver` et permission `READ_CONTACTS` |
| 📋 **Affichage en liste** | `RecyclerView` avec layout moderne et thème sombre |
| ☁️ **Synchronisation distante** | Envoi des contacts vers MySQL via Retrofit (POST JSON) |
| 🔍 **Recherche distante** | Recherche par nom ou numéro dans la base de données |
| 🚫 **Anti-doublons** | Vérification côté serveur avant insertion |
| 🔒 **Gestion des permissions** | API moderne Android (`ActivityResultLauncher`) |

---

## 🏗️ Architecture

```
numberbook/                          ← Projet Android Studio
├── app/src/main/
│   ├── java/com/example/numberbook/
│   │   ├── Contact.java             ← Modèle de données
│   │   ├── ApiResponse.java         ← Réponse JSON du serveur
│   │   ├── ContactApi.java          ← Interface Retrofit (endpoints)
│   │   ├── RetrofitClient.java      ← Singleton Retrofit configuré
│   │   ├── ContactAdapter.java      ← Adapter RecyclerView
│   │   └── MainActivity.java        ← Activité principale
│   └── res/
│       ├── layout/
│       │   ├── activity_main.xml    ← Écran principal (thème Dashboard)
│       │   └── item_contact.xml     ← Ligne de contact personnalisée
│       └── values/
│           ├── colors.xml           ← Palette #121212 + #00E5FF
│           └── themes.xml           ← Thème System Dashboard

numberbook-api/                      ← Backend PHP (XAMPP/WAMP/serveur)
├── config/
│   └── Database.php                 ← Connexion PDO MySQL
├── model/
│   └── Contact.php                  ← Objet métier Contact
├── service/
│   └── ContactService.php           ← Logique CRUD (insert, getAll, search)
├── api/
│   ├── insertContact.php            ← POST /api/insertContact.php
│   ├── getAllContacts.php            ← GET  /api/getAllContacts.php
│   └── searchContact.php            ← GET  /api/searchContact.php?keyword=...
└── database/
    └── init.sql                     ← Script SQL d'initialisation
```

---

## 🛠️ Technologies utilisées

### Côté Android
| Technologie | Version | Rôle |
|---|---|---|
| Java | 11+ | Langage principal |
| Android SDK | 24+ | API minimale |
| Retrofit | 2.11.0 | Client HTTP REST |
| Gson Converter | 2.11.0 | Sérialisation JSON ↔ Java |
| RecyclerView | 1.3.2 | Affichage de liste optimisé |
| Material Design | 1.11.0 | Composants UI modernes |

### Côté Backend
| Technologie | Version | Rôle |
|---|---|---|
| PHP | 7.4+ | Langage serveur |
| PDO | natif | Accès base de données sécurisé |
| MySQL | 5.7+ | Base de données relationnelle |
| JSON | natif | Format d'échange de données |

---

## 🖥️ Installation Backend

### Prérequis
- XAMPP, WAMP, ou tout serveur PHP+MySQL
- PHP 7.4 ou supérieur

### Étapes

**1. Copier les fichiers backend**
```bash
# Copier numberbook-api/ dans le dossier web de votre serveur
# XAMPP (Windows) :
C:\xampp\htdocs\numberbook-api\

# WAMP :
C:\wamp64\www\numberbook-api\
```

**2. Initialiser la base de données**
```bash
# Option A — via phpMyAdmin :
# Importer le fichier : numberbook-api/database/init.sql

# Option B — via ligne de commande :
mysql -u root -p < database/init.sql
```

**3. Vérifier la configuration**

Éditer `config/Database.php` si nécessaire :
```php
private $host     = "localhost";   // ← adresse MySQL
private $dbName   = "numberbook";  // ← nom de la base
private $username = "root";        // ← utilisateur MySQL
private $password = "";            // ← mot de passe MySQL
```

**4. Tester les endpoints**
```
GET  http://localhost/numberbook-api/api/getAllContacts.php
GET  http://localhost/numberbook-api/api/searchContact.php?keyword=test
POST http://localhost/numberbook-api/api/insertContact.php
     Body: {"name":"Test User","phone":"0600000000"}
```

---

## 📱 Installation Android

### Prérequis
- Android Studio Flamingo ou supérieur
- SDK Android API 24+
- Appareil physique ou émulateur avec contacts

### Étapes

**1. Créer le projet dans Android Studio**
- Nom : `NumberBook`
- Package : `com.example.numberbook`
- Language : `Java`
- Minimum SDK : `API 24`

**2. Mettre à jour l'adresse IP du serveur**

Dans `RetrofitClient.java`, remplacer l'IP par celle de votre machine :
```java
private static final String BASE_URL = "http://192.168.100.246/numberbook-api/api/";
```

> ⚠️ **Important** : L'émulateur Android utilise `10.0.2.2` pour accéder à `localhost`.  
> Un appareil physique doit utiliser l'IP LAN réelle (ex: `192.168.1.10`).

**3. Copier tous les fichiers Java et XML fournis**

**4. Lancer l'application**
- Connecter un appareil Android en mode développeur
- Cliquer sur **Run ▶**

---

## 📡 API Reference

### `POST /api/insertContact.php`

Insère un contact dans la base de données.

**Corps de la requête :**
```json
{
  "name": "Alice Martin",
  "phone": "+33612345678",
  "source": "mobile"
}
```

**Réponse succès :**
```json
{
  "success": true,
  "message": "Contact inséré avec succès."
}
```

**Réponse doublon :**
```json
{
  "success": false,
  "message": "Ce numéro existe déjà dans la base.",
  "duplicate": true
}
```

---

### `GET /api/getAllContacts.php`

Retourne tous les contacts triés par nom.

**Réponse :**
```json
[
  {
    "id": 1,
    "name": "Alice Martin",
    "phone": "+33612345678",
    "source": "mobile",
    "created_at": "2025-01-15 10:30:00"
  }
]
```

---

### `GET /api/searchContact.php?keyword={terme}`

Recherche des contacts par nom ou numéro.

**Exemple :**
```
GET /api/searchContact.php?keyword=alice
```

**Réponse :** Même format que `getAllContacts.php`, filtré par le terme.

---

## 🧠 Concepts techniques

### ContentResolver et Android Contacts
Android expose ses données système (contacts, agenda, SMS...) via des **ContentProviders**. 
Le `ContentResolver` permet de les interroger avec une syntaxe similaire à SQL :

```java
Cursor cursor = getContentResolver().query(
    ContactsContract.CommonDataKinds.Phone.CONTENT_URI, // URI de la source
    null,                                                // colonnes (null = toutes)
    null,                                                // filtre WHERE
    null,                                                // valeurs du filtre
    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC" // tri
);
```

### Retrofit et la communication REST
Retrofit transforme une interface Java en client HTTP complet :

```java
// Déclaration de l'endpoint
@POST("insertContact.php")
Call<ApiResponse> insertContact(@Body Contact contact);

// Appel asynchrone (non bloquant)
contactApi.insertContact(contact).enqueue(new Callback<ApiResponse>() {
    @Override
    public void onResponse(...) { /* succès */ }
    
    @Override
    public void onFailure(...) { /* erreur réseau */ }
});
```

### Pourquoi `enqueue()` et non `execute()` ?
Android interdit les opérations réseau sur le thread principal (UI Thread). 
`enqueue()` exécute l'appel en arrière-plan et retourne le résultat sur le thread UI.

### RecyclerView vs ListView
| Critère | RecyclerView | ListView |
|---|---|---|
| Performance | ✅ Recyclage des vues | ⚠️ Crée toutes les vues |
| Flexibilité | ✅ Multi-layouts | ⚠️ Linéaire uniquement |
| Animation | ✅ Intégrée | ⚠️ Manuelle |
| Usage recommandé | ✅ Toujours en 2024 | ⚠️ Déprécié |

### Sécurité — Requêtes préparées PDO
Les requêtes préparées protègent contre les injections SQL :

```php
// ❌ DANGEREUX — injection possible
$sql = "SELECT * FROM contact WHERE name = '" . $name . "'";

// ✅ SÉCURISÉ — paramètres liés
$stmt = $conn->prepare("SELECT * FROM contact WHERE name = :name");
$stmt->execute([':name' => $name]);
```

---

## 🎬 Démonstration vidéo

> 📹 **Lien vers la démonstration :**  
> `[À compléter — insérer votre lien YouTube/Google Drive ici]`

**Scénario de démonstration :**
1. Lancement de l'application
2. Demande de permission contacts → Accepter
3. Chargement des contacts via **"Charger les contacts"**
4. Affichage de la liste dans le RecyclerView
5. Synchronisation via **"Synchroniser vers le serveur"**
6. Vérification dans phpMyAdmin
7. Recherche par nom → résultats affichés
8. Recherche par numéro → résultats affichés

---

## 👤 Auteur

**Bouanani Noussair — Cours de Programmation Mobile**  
Cours : *Android avec Java*  
TP : *20 — Application Number Book*

---

<div align="center">

*Développé dans un cadre pédagogique — Tous droits réservés*

![Made with ❤️](https://img.shields.io/badge/Made%20with-%E2%9D%A4%EF%B8%8F-red?style=flat-square)
![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android)

</div>
