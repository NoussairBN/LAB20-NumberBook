# NumberBook — Android Contact Sync App

<div align="center">

![NumberBook Banner](https://img.shields.io/badge/NumberBook-System%20Dashboard-00E5FF?style=for-the-badge&logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Language-Java-ED8B00?style=for-the-badge&logo=java&logoColor=white)
![Backend](https://img.shields.io/badge/Backend-PHP%20%2B%20MySQL-777BB4?style=for-the-badge&logo=php&logoColor=white)
![Network](https://img.shields.io/badge/Network-Retrofit%202.11-48B983?style=for-the-badge)
![SDK](https://img.shields.io/badge/Min%20SDK-API%2024-3DDC84?style=for-the-badge&logo=android)
![Status](https://img.shields.io/badge/Status-Fonctionnel%20✅-00E5FF?style=for-the-badge)

**Application Android connectée à un backend distant**
*TP 20 — Programmation Mobile avec Java | Bouanani Noussair*

</div>

---


## Table des matières

- [Présentation](#-présentation)
- [Fonctionnalités démontrées](#-fonctionnalités-démontrées)
- [Architecture du projet](#-architecture-du-projet)
- [Technologies utilisées](#-technologies-utilisées)
- [Installation Backend](#-installation-backend)
- [Installation Android](#-installation-android)
- [Structure du projet](#-structure-du-projet)
- [API Reference](#-api-reference)
- [Concepts techniques](#-concepts-techniques)
- [Questions de compréhension](#-questions-de-compréhension)
- [Auteur](#-auteur)

---

## Présentation

**NumberBook** est une application Android développée dans le cadre du TP 20 du cours de *Programmation Mobile avec Java*. Elle démontre la communication complète entre un appareil Android et un backend distant :

```
┌─────────────────────┐        HTTP / JSON        ┌─────────────────────┐
│   Android (Java)    │ ◄────────────────────────► │   PHP + MySQL       │
│                     │       Retrofit 2.11        │                     │
│  • ContentResolver  │                            │  • insertContact    │
│  • RecyclerView     │                            │  • getAllContacts   │
│  • Permissions      │                            │  • searchContact    │
└─────────────────────┘                            └─────────────────────┘
```

---

## Fonctionnalités démontrées

| # | Fonctionnalité | Résultat |
|---|---|---|
| 1 | **Chargement des contacts** | Permission demandée → contacts affichés dans RecyclerView |
| 2 | **Synchronisation serveur** | Snackbar : `Sync terminée : ✅ X insérés` |
| 3 | **Recherche distante** | Recherche `bouanani` → résultats depuis MySQL |

### Scénario complet (visible dans la vidéo)
1. Lancement de l'application → thème System Dashboard sombre
2. Clic **CHARGER LES CONTACTS** → permission accordée → liste affichée
3. Clic **SYNCHRONISER VERS LE SERVEUR** → contacts envoyés via Retrofit
4. Saisie `bouanani` → clic **RECHERCHER** → résultats distants affichés

---

## Architecture du projet

```
LAB20-NumberBook/
│
├── 📱 app/                              ← Application Android (Java)
│   └── src/main/
│       ├── AndroidManifest.xml          ← Permissions + usesCleartextTraffic
│       ├── java/com/example/numberbook/
│       │   ├── Contact.java             ← Modèle de données
│       │   ├── ApiResponse.java         ← Réponse JSON serveur
│       │   ├── ContactApi.java          ← Interface Retrofit (3 endpoints)
│       │   ├── RetrofitClient.java      ← Singleton Retrofit (IP LAN)
│       │   ├── ContactAdapter.java      ← Adapter RecyclerView + avatar
│       │   └── MainActivity.java        ← Activité principale complète
│       └── res/
│           ├── layout/
│           │   ├── activity_main.xml    ← Dashboard sombre complet
│           │   └── item_contact.xml     ← Carte contact avec avatar bleu
│           ├── drawable/
│           │   └── circle_accent.xml   ← Forme circulaire bleue
│           └── values/
│               ├── colors.xml          ← Palette #121212 + #00E5FF
│               └── themes.xml          ← Thème System Dashboard
│
├── 🖥️ numberbook-api/                  ← Backend PHP (XAMPP)
│   ├── config/Database.php             ← Connexion PDO MySQL
│   ├── model/Contact.php               ← Modèle métier
│   ├── service/ContactService.php      ← Logique CRUD + anti-doublons
│   ├── api/
│   │   ├── insertContact.php           ← POST — Insertion
│   │   ├── getAllContacts.php           ← GET  — Tous les contacts
│   │   └── searchContact.php           ← GET  — Recherche par mot-clé
│   └── database/
│       ├── init.sql                    ← Création BDD + table + données
│       └── reset_contacts.sql          ← Réinitialisation des données
│
└── 📁 docs/
    └── media/
        ├── demo_screenshot.png         ← Capture de l'application
        └── demo_video.mp4              ← Vidéo de démonstration
```

---

## Technologies utilisées

### Côté Android

| Technologie | Version | Rôle |
|---|---|---|
| Java | 11 | Langage principal |
| Android SDK | min 24 / target 36 | API Android |
| Retrofit | 2.11.0 | Client HTTP REST asynchrone |
| Gson Converter | 2.11.0 | Sérialisation JSON ↔ Java |
| RecyclerView | 1.3.2 | Affichage optimisé de la liste |
| Material Design 3 | 1.11.0 | Composants UI (boutons, cartes) |
| ContentResolver | natif Android | Lecture des contacts système |
| ActivityResultLauncher | natif Android | Gestion moderne des permissions |

### Côté Backend

| Technologie | Rôle |
|---|---|
| PHP 7.4+ | Langage serveur |
| PDO | Accès base de données sécurisé (requêtes préparées) |
| MySQL / MariaDB | Stockage des contacts |
| JSON | Format d'échange de données |
| XAMPP | Serveur local (Apache + MySQL) |

---

## 🖥️ Installation Backend

### Prérequis
- XAMPP ou WAMP installé et démarré (Apache + MySQL)

### Étapes

**1. Déployer le backend**
```
Copier le dossier numberbook-api/
→ vers C:\xampp\htdocs\numberbook-api\
```

**2. Initialiser la base de données**

Dans **phpMyAdmin → SQL**, exécuter :
```sql
-- Fichier : numberbook-api/database/init.sql
CREATE DATABASE IF NOT EXISTS numberbook CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE numberbook;
CREATE TABLE IF NOT EXISTS contact (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    phone VARCHAR(50) NOT NULL UNIQUE,
    source VARCHAR(50) DEFAULT 'mobile',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

**3. Tester l'API**
```
http://localhost/numberbook-api/api/getAllContacts.php
→ Résultat attendu : JSON []
```

---

## Installation Android

### Prérequis
- Android Studio (Flamingo ou supérieur)
- SDK Android API 24+
- Appareil ou émulateur Android

### Étapes

**1. Ouvrir le projet**
```
File → Open → LAB20-NumberBook/
```

**2. Configurer l'IP du serveur**

Dans [`RetrofitClient.java`](app/src/main/java/com/example/numberbook/RetrofitClient.java) :
```java
// Appareil physique sur le même WiFi :
private static final String BASE_URL = "http://192.168.100.246/numberbook-api/api/";

// Émulateur Android Studio :
private static final String BASE_URL = "http://10.0.2.2/numberbook-api/api/";
```

**3. Gradle Sync**
```
File → Sync Project with Gradle Files
```

**4. Lancer**
```
Run ▶ sur l'appareil cible
```

---

## API Reference

### `POST /api/insertContact.php`

```json
// Requête
{ "name": "Bouanani Noussair", "phone": "+212677668547" }

// Réponse succès
{ "success": true, "message": "Contact inséré avec succès." }

// Réponse doublon
{ "success": false, "message": "Ce numéro existe déjà.", "duplicate": true }
```

### `GET /api/getAllContacts.php`

```json
[
  { "id": "1", "name": "Bouanani Noussair", "phone": "+212677668547", "source": "mobile", "created_at": "2026-06-06 01:33:07" },
  { "id": "2", "name": "Bouanani Adam",     "phone": "+212654231890", "source": "mobile", "created_at": "2026-06-06 01:33:07" },
  { "id": "3", "name": "Agnaou Achraf",     "phone": "+212698341276", "source": "mobile", "created_at": "2026-06-06 01:33:07" }
]
```

### `GET /api/searchContact.php?keyword={terme}`

```
GET /api/searchContact.php?keyword=bouanani
→ Retourne tous les contacts dont le nom ou numéro contient "bouanani"
```

---

## Concepts techniques

### 1. ContentResolver — Lecture des contacts Android

Android expose ses données système via des **ContentProviders**.
Le `ContentResolver` permet d'interroger ces données comme une base SQL :

```java
Cursor cursor = getContentResolver().query(
    ContactsContract.CommonDataKinds.Phone.CONTENT_URI, // Source : contacts avec numéros
    null,          // projection null = toutes les colonnes
    null,          // selection null = aucun filtre
    null,          // selectionArgs
    "display_name ASC"  // tri alphabétique
);
while (cursor.moveToNext()) {
    String name  = cursor.getString(cursor.getColumnIndexOrThrow(DISPLAY_NAME));
    String phone = cursor.getString(cursor.getColumnIndexOrThrow(NUMBER));
}
cursor.close(); // IMPORTANT : libérer les ressources
```

### 2. Gestion des permissions — API moderne

Depuis Android 6.0, les permissions sensibles (`READ_CONTACTS`) doivent être
demandées à l'exécution avec l'API `ActivityResultLauncher` :

```java
private final ActivityResultLauncher<String> requestPermissionLauncher =
    registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
        if (isGranted) loadContacts();
        else showSnackbar("Permission refusée", false);
    });
```

### 3. Retrofit — Communication REST asynchrone

Retrofit transforme une interface Java en client HTTP complet :

```java
// Déclaration de l'endpoint
@POST("insertContact.php")
Call<ApiResponse> insertContact(@Body Contact contact);

// Appel asynchrone (non bloquant sur le thread UI)
contactApi.insertContact(contact).enqueue(new Callback<ApiResponse>() {
    @Override
    public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
        // Exécuté sur le thread UI
    }
    @Override
    public void onFailure(Call<ApiResponse> call, Throwable t) {
        // Erreur réseau
    }
});
```

> **Pourquoi `enqueue()` et non `execute()` ?**
> Android interdit les appels réseau sur le thread principal.
> `enqueue()` exécute l'appel en arrière-plan et retourne sur le thread UI.

### 4. Sécurité backend — Requêtes préparées PDO

```php
// ❌ DANGEREUX — injection SQL possible
$sql = "SELECT * FROM contact WHERE name = '" . $name . "'";

// ✅ SÉCURISÉ — paramètre lié
$stmt = $conn->prepare("SELECT * FROM contact WHERE name = :name");
$stmt->execute([':name' => $name]);
```

### 5. Sérialisation JSON automatique avec Gson

Gson (via `GsonConverterFactory`) convertit automatiquement :
- Objet Java `Contact` → JSON pour les requêtes POST
- JSON reçu → Liste d'objets `Contact` pour les réponses GET

---

## ❓ Questions de compréhension

| # | Question |
|---|---|
| 1 | Quel est le rôle de `ContentResolver` dans Android ? |
| 2 | Pourquoi faut-il demander `READ_CONTACTS` à l'exécution ? |
| 3 | Quelle différence entre `RecyclerView` et `ListView` ? |
| 4 | Quel est le rôle de Retrofit dans ce projet ? |
| 5 | Pourquoi utiliser `enqueue()` plutôt qu'un appel synchrone ? |
| 6 | Pourquoi le backend retourne-t-il du JSON ? |
| 7 | Pourquoi le numéro de téléphone est stocké en `VARCHAR` et non `INT` ? |
| 8 | Quel est l'intérêt des requêtes préparées PDO côté PHP ? |

---

## Extensions possibles

- [ ] Suppression d'un contact distant
- [ ] Détection et affichage des doublons côté Android
- [ ] Authentification utilisateur (JWT)
- [ ] Sauvegarde locale avec Room Database
- [ ] Synchronisation bidirectionnelle
- [ ] Recherche en temps réel (SearchView + debounce)
- [ ] Affichage détaillé d'un contact (nouvelle activité)
- [ ] ProgressBar pendant la synchronisation

---

## Démonstration

### Capture d'écran

![NumberBook Screenshot](docs/media/demo_screenshot.png)

### 🎥 Vidéo de démonstration

> La vidéo montre les fonctionnalités complètes de l'application :
> chargement des contacts, synchronisation vers le serveur et recherche distante.

![Demo](docs/media/demo_video.mp4)

### Capture d'écran

![NumberBook Screenshot](docs/media/demo_screenshot.png)

---

## 👤 Auteur

**Bouanani Noussair**
*Cours de Programmation Mobile — Android avec Java*
*TP 20 — Application Number Book avec Contacts et API distante via Retrofit*

---

<div align="center">

![Made with Java](https://img.shields.io/badge/Made%20with-Java-ED8B00?style=flat-square&logo=java)
![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android)
![PHP](https://img.shields.io/badge/Backend-PHP%20%2B%20MySQL-777BB4?style=flat-square&logo=php)

*Bouanani Noussair — 2026*

</div>
