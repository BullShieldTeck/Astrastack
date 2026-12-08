# AstraStack — Les Chroniques de l'Anneau d'Éther

> **Jeu d'arcade de chute et d'empilement de blocs (Tetris-like) 100 % hors-ligne pour Android** — conçu en Kotlin & Jetpack Compose avec moteur Canvas temps réel, synthèse audio PCM embarquée, 12 secteurs narratifs, 120 niveaux, combats de Boss, thèmes dynamiques et zéro publicité.  
> **Édition 2026 v1** • **Créé par ekho.re**

---

## Sommaire

1. [Présentation du jeu (Pour les joueurs)](#présentation-du-jeu-pour-les-joueurs)
2. [Contenu & Progression](#contenu--progression)
3. [Bonus, Malus & Blocs spéciaux](#bonus-malus--blocs-spéciaux)
4. [Système audio, thèmes & personnalisation](#système-audio-thèmes--personnalisation)
5. [Architecture technique (Pour les développeurs)](#architecture-technique-pour-les-développeurs)
6. [Prérequis & Compilation](#prérequis--compilation)
7. [Guides de modification & d'extension](#guides-de-modification--dextension)
8. [Tests](#tests)

---

## Présentation du jeu (Pour les joueurs)

Dans **AstraStack**, vous pilotez le stabilisateur de la matrice orbitale à travers *Les Chroniques de l'Anneau d'Éther*. Empilez les 7 tétrominos classiques (`I, O, T, S, Z, J, L`) sur une grille **10 × 20**, enchaînez Doubles, Triples, **Quads (4 lignes)** et **Back-to-Back**, et brisez les défenses des 12 Gardiens de l'Anneau.

### Modes de jeu
* **Campagne (12 Secteurs • 120 Niveaux)** : chaque secteur raconte un chapitre de l'Anneau d'Éther et culmine au 10e niveau par un combat contre un **Boss** qui pousse régulièrement des lignes de débris tant que son bouclier n'est pas réduit à 0.
* **Vortex Infini (Arcade)** : vagues progressives sans fin avec vitesse croissante, récompenses de survie et un **Mini-Boss toutes les 5 vagues**.

### Double système de contrôle (commutable en direct depuis Pause)
* **Mode Tactile & Boutons Arcade** :
  * *Toucher la matrice* : pivoter la pièce de 90° (avec wall-kicks).
  * *Glisser gauche/droite* ou boutons `◀` / `▶` : déplacer latéralement.
  * *Glisser vers le bas* ou bouton `⬇` / `⬇⬇` : descente douce ou **Hard Drop** instantané.
  * *Bouton Réserve (Hold)* : mettre une pièce de côté pour un coup stratégique.
  * *Aperçu 3 pièces suivantes* + *silhouette fantôme* au sol.
* **Mode Inclinaison (Accéléromètre)** : penchez votre smartphone à gauche ou à droite pour guider la pièce, avec réglage de sensibilité directement accessible dans les **Réglages** ou le **menu Pause** sans quitter la partie.

### Engagement quotidien & Confort
* **Série quotidienne (Streak)** : popup de bienvenue motivante avec fanfare et indicateur sur 7 jours.
* **Rappel local personnalisable** : au premier lancement, une fenêtre dédiée propose d'activer (ou refuser) un rappel local (19h00 par défaut), personnalisable à la minute près dans les Réglages.
* **Zéro réseau / Zéro pub / Zéro tracking** : tout est stocké localement sur l'appareil.

---

## Contenu & Progression

| Élément | Détails |
| :--- | :--- |
| **Campagne** | 12 Secteurs × 10 niveaux = **120 niveaux** (jusqu'à **360 étoiles ★**) |
| **Boss** | **12 Boss de secteur** (niveaux 10, 20, …, 120) + Mini-Boss toutes les 5 vagues en mode Infini |
| **Thèmes visuels** | **14 thèmes intégrés** (4 disponibles à 0★ + 10 à débloquer jusqu'à 360★) + créateur illimité |
| **Packs sonores** | **9 timbres synthétisés en PCM** sans latence |
| **Badges** | **28 trophées gaming vectoriels** (Bronze, Argent, Or, Prisme) avec popup animée de déblocage post-partie |
| **Protection anti-débordement** | Charges de **Bouclier Matrice** purgeant automatiquement le sommet en cas d'urgence |

---

## Bonus, Malus & Blocs spéciaux

### Blocs spéciaux dans la matrice
* **Cristal Bonus (`BONUS_CRYSTAL`)** : présent sur certaines grilles ou porté par **24 %** des nouvelles pièces. Effacer sa ligne déclenche une capsule aléatoire (**82 % Bonus / 18 % Malus**).
* **Bloc Explosif (`EXPLOSIVE`)** : explose dans un rayon **3 × 3** lorsqu'il est effacé.
* **Bloc Blindé (`ARMOR`)** : nécessite **2 passages de ligne** (ou une explosion) pour céder.
* **Corrompu / Débris (`CORRUPTED`, `GARBAGE`)** : blocs injectés par les secteurs avancés et les attaques de Boss.

### Les 9 Bonus
1. **Rayon Éclair (`LINE_LASER`)** : vaporise instantanément les 2 lignes les plus encombrées.
2. **Bombe Chaîne (`CHAIN_BOMB`)** : détonation **5 × 5** en bas de grille détruisant blindages et anomalies (+35 dégâts au Boss).
3. **Ralenti Temporel (`TIME_SLOW`)** : ralentit la chute des pièces de 45 % pendant **14 s**.
4. **Bouclier Matrice (`OVERFLOW_SHIELD`)** : ajoute +1 charge de bouclier anti-saturation (max 3).
5. **Aimant Pur (`MAGNET_SETTLE`)** : tasse tous les blocs vers le bas pour combler les vides isolés.
6. **Prisme x2 (`SCORE_DOUBLE`)** : double les points et les dégâts aux Boss pendant **14 s**.
7. **Vague Purifiante (`CLEANSE_PULSE`)** : élimine jusqu'à 6 blocs corrompus, blindés ou débris.
8. **Verrou d'Éther (`GHOST_LOCK`)** : double le délai d'ajustement au sol avant verrouillage pendant **15 s**.
9. **Purge Solaire (`EMERGENCY_PURGE`)** : nettoie les 3 rangées occupées les plus hautes.

### Les 2 Malus (Anomalies à multiplicateur de score)
1. **Gravité Accélérée (`GRAVITY_SURGE`)** *(9 s)* : chute ~2× plus rapide, **+50 % de score**.
2. **Faille Sombre (`BLIND_FOG`)** *(9 s)* : masque la silhouette fantôme au sol, **+50 % de score**.  
*(Les multiplicateurs se cumulent : ex. Prisme x2 + un malus = score ×3.)*

---

## Système audio, thèmes & personnalisation

### Les 14 thèmes intégrés (0 ★ → 360 ★)
* **0 ★ (Débloqués au départ)** : *Néon Cyber 2026* (défaut), *Obsidian Glass*, *AMOLED Pur*, *Clair Pur* (mode clair fond blanc pur `#FFFFFF`)
* **6 ★ → 360 ★** : *Synthwave 1986* (6★), *Jungle Émeraude* (18★), *Magma Pulse* (36★), *Aurora Borealis* (60★), *Sakura Nuit* (95★), *Cryo Glacier* (140★), *Tempête Solaire* (190★), *Nébuleuse Astrale* (245★), *Onyx Impérial* (300★), *Prisme Absolu* (360★)

### Créateur & Partage de thèmes
* Choix libre des couleurs (accent principal, secondaire, fond, palette des 5 couleurs de blocs) et du pack sonore.
* Fond de matrice personnalisé via **Android Photo Picker** (image unique recadrée sans déformation) ou **dossier d'images aléatoire** (1 image différente tirée à chaque niveau/vague).
* **Export / Import `.astrastacktheme.json`** : les images personnalisées sont encodées directement en **Base64** dans le JSON afin de partager un thème complet en un seul fichier.

### Les 9 packs sonores synthétisés (`SoundTimbre`)
* `CYBER_PURE` • `MODERN_SOFT` • `ZEN_BAMBOO` • `CRYSTAL_GLASS` • `LOFI_CHILL` • `RETRO_SYNTH` • `ANALOG_WARM` • `ETHEREAL_CHIME` • `HYPER_PULSE`

---

## Architecture technique (Pour les développeurs)

Architecture **MVVM / StateFlow** purement Kotlin, sans dépendance réseau, publicitaire ou backend.

### Stack technique
* **Langage** : Kotlin (JVM Target 11)
* **UI** : Jetpack Compose (Material 3, Edge-to-Edge, `Canvas` haute fréquence via `withFrameNanos`)
* **Persistance** : AndroidX DataStore Preferences (`astrastack_local_save`) + stockage JSON local (`CustomThemeStore`)
* **Capteurs & Feedback** : `SensorManager` (`TYPE_ACCELEROMETER`), `AudioTrack` PCM 16-bit 44.1 kHz, `VibratorManager` / `VibrationEffect`
* **Notifications locales** : `AlarmManager` + `BroadcastReceiver` + `NotificationCompat`
* **SDK Android** : `minSdk = 24`, `targetSdk = 36`, `compileSdk = 36.1`
* **Tests** : JUnit 4 + Robolectric 4.16.1

### Arborescence des sources (`app/src/main/java/com/example/`)

    com/example/
    ├── MainActivity.kt                    # Point d'entrée Edge-to-Edge, permissions notif, navigation
    ├── audio/
    │   ├── HapticHelper.kt                # Retours haptiques gradués (léger, moyen, explosion)
    │   ├── SoundEngine.kt                 # Synthétiseur PCM multi-timbres (9 packs, fanfares, SFX)
    │   └── TiltController.kt              # Lecture filtrée de l'accéléromètre
    ├── data/
    │   ├── BadgeCatalog.kt                # Définition des 28 badges et conditions de déblocage
    │   ├── CustomThemeStore.kt            # Gestion JSON, images internes et export/import Base64
    │   └── GameRepository.kt              # DataStore Preferences (progression, étoiles, stats, série)
    ├── engine/
    │   ├── GameEngine.kt                  # Boucle 60 FPS, 7-bag, wall-kicks, Boss, bonus/malus
    │   ├── GameModels.kt                  # Modèles immuables (GridCell, ActivePiece, Snapshot)
    │   ├── LevelCatalog.kt                # 12 secteurs narratifs, 120 niveaux & mode Infini
    │   └── PowerUpType.kt                 # Catalogue des 9 bonus et 2 malus
    ├── notifications/
    │   └── StreakReminderManager.kt       # Planification AlarmManager & BroadcastReceiver quotidien
    └── ui/
        ├── MainViewModel.kt               # Orchestration StateFlow, capteurs/audio, unlocks
        ├── components/
        │   ├── AnimatedThemeBackground.kt # 14 fonds animés générés sur Canvas
        │   ├── ArenaRenderer.kt           # Rendu matrice 10×20, ghost piece, particules, popups
        │   ├── ErgonomicBottomBar.kt      # Barre retour ergonomique en bas d'écran
        │   ├── GamingBadgeEmblem.kt       # Rendu vectoriel des 28 emblèmes de badges
        │   ├── PowerUpIconRenderer.kt     # Icônes vectorielles des 11 capsules
        │   └── UnlockCelebrationDialog.kt # Popup animée de déblocage (badges & thèmes)
        ├── screens/
        │   ├── SplashScreen.kt            # Intro animée avec logo AstraStack
        │   ├── HomeScreen.kt              # Accueil, stats rapides, rappel, série, quitter
        │   ├── LevelSelectScreen.kt       # Sélecteur des 12 secteurs & grille 120 niveaux
        │   ├── GameScreen.kt              # HUD, Hold/Next, gestes, pavé arcade, Pause & Modales
        │   ├── StatsBadgesScreen.kt       # Statistiques globales (lignes, Quads, combos) & 28 badges
        │   ├── ThemesScreen.kt            # Galerie des 14 thèmes intégrés + thèmes perso
        │   ├── ThemeEditorScreen.kt       # Éditeur couleurs / image / dossier / pack sonore
        │   ├── SettingsScreen.kt          # Contrôles, sensibilités, audio, rappels, reset
        │   └── AboutScreen.kt             # Histoire, guide des commandes et catalogue capsules
        └── theme/
            ├── Color.kt
            ├── GameTheme.kt               # Définition des 14 GameTheme et 9 SoundTimbre
            ├── Theme.kt
            └── Type.kt

---

## Prérequis & Compilation

### Prérequis
* **Android Studio** (AGP 9.1.1 / Gradle Kotlin DSL)
* **JDK 11+**
* Android SDK **API 36**

### Commandes Gradle

    # Compiler l'APK Debug
    ./gradlew :app:assembleDebug

    # Lancer tous les tests unitaires & Robolectric
    ./gradlew :app:testDebugUnitTest

> Aucune clé API, variable `.env` ou configuration Firebase n'est requise : le projet compile et s'exécute immédiatement hors-ligne.

---

## Guides de modification & d'extension

* **Ajouter un niveau ou modifier la difficulté** : éditez `LevelCatalog.kt` (`allMetadata`, `buildSeededFormation`, `chapters` pour le lore et les noms de Boss).
* **Ajuster la physique ou les règles Tetris** : modifiez `GameEngine.kt` (`GameConstants`, table de wall-kicks, vitesses `baseFallInterval`, logique de dégâts Boss ou `triggerRandomPowerUp`).
* **Ajouter un Bonus ou Malus** :
  1. Ajoutez l'entrée dans `PowerUpType.kt` (`isMalus = true/false`).
  2. Implémentez son icône vectorielle dans `PowerUpIconRenderer.kt`.
  3. Ajoutez son effet dans le `when (chosen)` de `GameEngine.kt`.
* **Ajouter un Thème intégré** :
  1. Ajoutez une valeur dans `ThemeBgStyle` + son rendu dans `AnimatedThemeBackground.kt`.
  2. Créez l'objet `GameTheme` dans `GameThemes` (`GameTheme.kt`) avec son seuil `requiredStars` et ajoutez-le à `GameThemes.all`.
* **Ajouter un Badge** : ajoutez une entrée `GameBadge` dans `BadgeCatalog.kt` (et, si besoin, un nouveau `BadgeIconKind` dans `GamingBadgeEmblem.kt`).
* **Ajouter un Pack sonore** : ajoutez une valeur dans `SoundTimbre` (`GameTheme.kt`) et définissez ses fréquences/enveloppes dans `SoundEngine.kt`.

---

## Tests

La suite de tests (`app/src/test/java/com/example/`) couvre :
* `GameEngineUnitTest.kt` : validation des 12 secteurs et 120 niveaux + Boss, génération du mode Infini, intégrité des 14 thèmes (0★ à 360★) et 9 timbres, conditions des 28 badges, planification des rappels quotidiens, mécanique Tetris (`moveRight`, `rotateCW`, `holdCurrentPiece`, `hardDrop`, `setTiltInput`) et flush incrémental des statistiques.
* `ExampleRobolectricTest.kt` : vérification des ressources Android (`app_name`, signature).

---

**AstraStack** — *Édition 2026 v1* — **Créé par ekho.re**