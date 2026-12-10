# Station Météo Connectée — Projet Fil Rouge

Application Spring Boot qui gère un parc de capteurs météo, reçoit leurs télémesures via MQTT,
les enregistre dans PostgreSQL et les affiche en temps réel sur un dashboard.

Pour publier le projet sur GitHub avec les tags `etape1` à `etape5`, suivre [GIT_STEPS.md](GIT_STEPS.md).

## Prérequis

- Java 17
- Docker Desktop (pour Mosquitto et PostgreSQL), **ou** Mosquitto et PostgreSQL installés à la main
- Python 3 (uniquement pour le simulateur de capteurs)

Maven n'a pas besoin d'être installé : le projet contient le wrapper `mvnw` (`mvnw.cmd` sous Windows).

## 1. Démarrer le broker MQTT et la base de données

```bash
docker compose up -d
```

Cela démarre :

| Service    | Port | Détails |
|------------|------|---------|
| Mosquitto  | 1883 | configuration dans `mosquitto/mosquitto.conf` (connexions anonymes autorisées) |
| PostgreSQL | 5432 | base `stationmeteo`, utilisateur `stationmeteo`, mot de passe `stationmeteo` |

**Sans Docker** : installer Mosquitto (https://mosquitto.org/download) et le lancer avec
`mosquitto -c mosquitto/mosquitto.conf`, puis créer la base dans PostgreSQL :

```sql
CREATE USER stationmeteo WITH PASSWORD 'stationmeteo';
CREATE DATABASE stationmeteo OWNER stationmeteo;
```

La connexion à la base et au broker se règle dans `src/main/resources/application.properties`.
Les tables sont créées automatiquement par Hibernate au démarrage.

## 2. Lancer l'application

```bash
./mvnw spring-boot:run        # Linux / macOS
mvnw.cmd spring-boot:run      # Windows
```

Puis ouvrir http://localhost:8081 (le port 8080 est souvent déjà pris par d'autres outils ;
il se change dans `application.properties` avec `server.port`).

## Connexion

L'application est protégée par Spring Security (formulaire de connexion, mots de passe chiffrés en BCrypt,
comptes en mémoire déclarés dans `config/SecurityConfig.java`) :

| Compte | Mot de passe | Rôle | Droits |
|--------|--------------|------|--------|
| `admin` | `admin123` | ADMIN | tout, y compris ajouter, modifier et supprimer des capteurs |
| `operateur` | `operateur123` | USER | consultation seulement (les boutons de gestion sont masqués, les URL renvoient une page 403) |

Les logs de démarrage montrent la création des beans, leur injection (constructeur et setter)
et la connexion au broker MQTT :

```
Bean StationInfo cree : StationMeteo-Backend v1.0.0
StationInfo injecte par constructeur dans HomeController
Bean HorlogeService cree
HorlogeService injecte par setter dans HomeController
Connexion reussie au broker MQTT tcp://localhost:1883 : Connected and subscribed to [meteo/capteur/+/data]
```

## 3. Écrans

| Écran | URL | Étape |
|-------|-----|-------|
| Accueil (date/heure dynamique, statut broker, nombre de capteurs actifs) | `/` | 1 |
| Gestion des capteurs (liste, ajout, modification, suppression) | `/capteurs` | 2 |
| Console MQTT (trames brutes reçues, en direct via WebSocket) | `/console` | 3 |
| Historique des mesures (filtre par capteur et période, pagination) | `/historique` | 4 |
| Dashboard temps réel (WebSocket STOMP + Chart.js) | `/dashboard` | 5 (facultative) |

Deux emplacements sont créés au premier démarrage : « Serre A1 » et « Toit Bât. B ».

## 4. Scénario de test de bout en bout

1. **Déclarer un capteur** : se connecter en `admin`, puis sur `/capteurs`, ajouter `C01`, type `Temp/Hum`, emplacement « Serre A1 ».
   Laisser le nom vide ou saisir `c1` comme identifiant pour voir les erreurs de validation.

2. **Publier une télémesure** :

   ```bash
   mosquitto_pub -h localhost -t meteo/capteur/C01/data -q 1 \
     -m '{"sensorId":"C01","temperature":22.5,"humidity":65}'
   ```

   Avec Docker, sans Mosquitto installé localement :

   ```bash
   docker compose exec mosquitto mosquitto_pub -h localhost -t meteo/capteur/C01/data -q 1 \
     -m '{"sensorId":"C01","temperature":22.5,"humidity":65}'
   ```

   Le message apparaît dans les logs de l'application et sur `/console`.
   Les trames d'un capteur inconnu ou inactif sont affichées mais pas enregistrées.

3. **Vérifier la persistance** :

   ```bash
   docker compose exec postgres psql -U stationmeteo -d stationmeteo \
     -c "SELECT * FROM mesure WHERE capteur_id = 'C01' ORDER BY horodatage DESC LIMIT 1;"
   ```

   La mesure est aussi visible sur `/historique`.

4. **Dashboard temps réel** : ouvrir `/dashboard`, puis republier une trame.
   Le graphique et la carte du capteur se mettent à jour sans recharger la page.
   La console du navigateur affiche `Connexion WebSocket STOMP etablie`.

## 5. Simulateur de capteurs

```bash
cd simulateur
pip install -r requirements.txt
python simulateur.py C01 C02
```

Publie une mesure aléatoire par capteur toutes les 3 secondes.

## 6. Tests

```bash
./mvnw test
```

- `CapteurControllerTest` : le formulaire refuse les champs vides et un identifiant déjà utilisé ;
  un visiteur non connecté est redirigé vers la connexion ; un opérateur peut consulter mais pas supprimer.
- `TelemesureServiceTest` : une trame valide est enregistrée, une trame d'un capteur inconnu est ignorée.

## Structure du code

```
src/main/java/fr/iot/stationmeteo
├── config/      beans (StationInfo, HorlogeService), sécurité, WebSocket, données initiales
├── model/       entités JPA : Emplacement, Capteur, Mesure
├── repository/  repositories Spring Data JPA (requêtes de filtrage par capteur et par période)
├── mqtt/        client MQTT (Spring Integration), traitement des trames, console en mémoire
└── web/         contrôleurs Spring MVC des cinq écrans
```

Pile : Spring Boot 3.5.16, Java 17, Spring Security, Thymeleaf + Bootstrap (thème dans `static/css/app.css`), Spring Data JPA, PostgreSQL,
Spring Integration MQTT (Eclipse Paho), Spring WebSocket (STOMP), Chart.js.
