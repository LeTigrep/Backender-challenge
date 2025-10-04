# Backenders  - Bataille Navale API

Ce projet est une API pour le jeu de bataille navale, développée en Java avec Spring Boot.

## Prérequis

Avant de commencer, assurez-vous d'avoir installé les éléments suivants :

- **Java 17+**
- **Maven**
- **MySQL** avec une base de données nommée `bataille_navale`
- **Postman** (ou un outil similaire) pour tester les API
- **Spring Boot** (inclus via Maven)

### Configuration de la Base de Données

Pour connecter l'application à MySQL, configurez les détails de votre base de données dans le fichier `application.properties` :

```
spring.datasource.url=jdbc:mysql://localhost:3306/bataille_navale
spring.datasource.username=VOTRE_NOM_UTILISATEUR
spring.datasource.password=VOTRE_MOT_DE_PASSE
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

### Installez les dépendances et compilez le projet avec Maven :
```bash 
mvn clean install 
```

**Lancez l'application** avec la commande suivante :
```bash 
mvn spring-boot:run 
``` 

## Tester les Endpoints

Pour tester les différents endpoints, vous pouvez utiliser Postman ou tout autre client API. Exemples de routes disponibles :

- **POST** `/bataille_navale/register/` : Inscription d'un nouvel utilisateur
- **GET** `/bataille_navale/authorized/` : Accès à une route protégée (nécessite un token JWT)

---
## 1. Login
Authentifier l'utilisateur avec le système et obtenir un auth_token.
### Requête

| Méthode | URL                     |
| ------- | ----------------------- |
| POST    | /bataille_navale/login/ |

### Détails des champs de la requête

| Champ    | Type   | Exemple             | Obligatoire |
| -------- | ------ | ------------------- | ----------- |
| username | String | "test1"             | Oui         |
| password | String | "securePassword123" | Oui         |

### Exemple du corps de la requête (JSON)

```json
{
    "username": "test1",
    "password": "securePassword123"
}
```
### Réponses possibles

| Code HTTP                 | Description                                 | Exemple de réponse (JSON)                           |
| ------------------------- | ------------------------------------------- | --------------------------------------------------- |
| 200 OK                    | Authentification réussie, renvoie un token. | { "token": "eyJhbGciOiJIUzI1NiIsInR5..." }          |
| 400 Bad Request           | Identifiants incorrects.                    | { "message": "Invalid username or password!" }      |
| 500 Internal Server Error | Erreur interne du serveur.                  | { "message": "Something went wrong during login." } |

## 2.  Register

Créer un nouvel utilisateur en fournissant des informations de base telles que le nom d'utilisateur, l'email, et le mot de passe. À la fin de l'inscription, un token JWT est généré et renvoyé, permettant à l'utilisateur d'accéder aux contenus protégés

### Requête

| Méthode | URL                        |
| ------- | -------------------------- |
| POST    | /bataille_navale/register/ |

### Détails des champs de la requête

| Champ    | Type   | Exemple             | Obligatoire |
| -------- | ------ | ------------------- | ----------- |
| username | String | "test1"             | Oui         |
| email    | String | "test1@example.com" | Oui         |
| password | String | "securePassword123" | Oui         |

### Exemple du corps de la requête (JSON)


```json
{
    "username": "test1",
    "email": "test1@example.com",
    "password": "securePassword123"
}
```
### Réponses possibles

| Code HTTP                 | Description                                      | Exemple de réponse (JSON)                                             |
| ------------------------- | ------------------------------------------------ | --------------------------------------------------------------------- |
| 200 OK                    | Inscription réussie, renvoie un token.           | { "token": "eyJhbGciOiJIUzI1NiIsInR5..." }                            |
| 400 Bad Request           | Le nom d'utilisateur existe déjà.                | { "message": "Username already exists!" }                             |
| 400 Bad Request           | L'email existe déjà.                             | { "message": "Email already exists!"                                  |
| 400 Bad Request           | Format d'email invalide.                         | { "message": "Invalid email format!" }                                |
| 400 Bad Request           | Mot de passe invalide (moins de 8 caractères).   | { "message": "Invalid Password: password is at least 8 characters." } |
| 500 Internal Server Error | Erreur interne du serveur pendant l'inscription. | { "error": "Something went wrong during registration." }              |


---
Exemple d'en-tête :

``` json
Authorization : Bearer eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOiJ0YXRhIiwi...
```
### Réponses possibles

| Code HTTP     | Description                                                 | Exemple de réponse (texte)   |
| ------------- | ----------------------------------------------------------- | ---------------------------- |
| 200 OK        | Accès autorisé, l'utilisateur est authentifié.              | "Authorized access granted!" |
| 403 Forbidden | Accès refusé, l'utilisateur n'a pas fourni de token valide. |                              |
## 3. Authorized (Route de Test)

Cette route a été créée à des fins de test afin de vérifier l'accès aux données protégées. Elle permet de s'assurer que seuls les utilisateurs authentifiés peuvent accéder à des informations sécurisées après s'être connectés correctement et avoir reçu un auth_token.
### Objectif de la Route

La route /bataille_navale/authorized/ sert à tester si un utilisateur est correctement authentifié en vérifiant le token JWT qui doit être fourni dans l'en-tête de la requête. Si l'utilisateur est authentifié avec un token valide, la réponse renverra la chaîne :  "Authorized access granted!"

### Requête

| Méthode | URL                          |
| ------- | ---------------------------- |
| GET     | /bataille_navale/authorized/ |

L'utilisateur doit inclure le token JWT dans l'en-tête de la requête sous la forme suivante :
Authorization : Bearer TOKEN

Exemple d'en-tête :
``` json
Authorization : Bearer eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOiJ0YXRhIiwi...
```
### Réponses possibles

| Code HTTP     | Description                                                 | Exemple de réponse (texte)   |
| ------------- | ----------------------------------------------------------- | ---------------------------- |
| 200 OK        | Accès autorisé, l'utilisateur est authentifié.              | "Authorized access granted!" |
| 403 Forbidden | Accès refusé, l'utilisateur n'a pas fourni de token valide. |                              |
### 4. Démarrer une partie (start)
Démarrer une nouvelle partie de bataille navale avec les paramètres fournis.
#### Joueur contre un bot : 

| Méthode | URL                                         |
| ------- | ------------------------------------------- |
| POST    | http://localhost:8080/bataille_navale/start |

### Détails des champs de la requête

| Champ      | Type    | Description                                  |
| ---------- | ------- | -------------------------------------------- |
| playerId   | Integer | L'identifiant unique du joueur.              |
| difficulty | Enum    | Niveau de difficulté (easy,medium,difficult) |
| move       | Enum    | Mode de jeux <br>(multiplayer , bot)         |

### Exemple du corps de la requête (JSON)
``` json
{
    "playerId": 3,
    "difficulty": "difficult",
    "mode":"bot"
}
```

### Réponses possibles

| Code HTTP | Description                                       | Exemple de réponse (texte)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                      |
| --------- | ------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 200 Ok    | La partie contre <br>un bot est bien<br> démarrée | {<br>    "idGame": 2,<br>    "player1": {<br>        "id": 3,<br>        "username": "test2",<br>        "userRank": "unrated",<br>        "score": 0.0,<br>        "bot": false<br>    },<br>    "player2": {<br>        "id": 4,<br>        "username": "bot-6776690a",<br>        "userRank": "unrated",<br>        "score": 0.0,<br>        "bot": true<br>    },<br>    "difficulty": "difficult",<br>    "status": "waiting",<br>    "startGame": "2024-10-28T19:10:32.6731697",<br>    "ships": [<br>        {<br>            "id": 1,<br>            "shipType": "BATTLESHIP",<br>            "name": "BATTLESHIP",<br>            "size": 4<br>        },<br>        {<br>            "id": 3,<br>            "shipType": "CRUISER",<br>            "name": "CRUISER",<br>            "size": 3<br>        },<br>        {<br>            "id": 2,<br>            "shipType": "CRUISER",<br>            "name": "CRUISER",<br>            "size": 3<br>        },<br>        {<br>            "id": 4,<br>            "shipType": "DESTROYER",<br>            "name": "DESTROYER",<br>            "size": 2<br>        }<br>    ]<br>} |

## 5.  Placer les navires et lancer le jeu (launch)
**L'utilisateur va placer les navires et envoyer la configuration du plateau pour ensuite commencer à jouer.
#### Joueur contre un bot : 

| Méthode | URL                                          |
| ------- | -------------------------------------------- |
| POST    | http://localhost:8080/bataille_navale/launch |

### Détails des champs de la requête

| Champ        | Type    | Description                                                                                                                                                                                                  |
| ------------ | ------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| gameId       | Integer | L'identifiant unique du jeu.                                                                                                                                                                                 |
| userId       | Integer | L'identifiant unique du joueur.                                                                                                                                                                              |
| cellContents | Object  | Un dictionnaire représentant les cellules du plateau et leur contenu, où la clé est la cellule (ex: B10) et la valeur est un entier représentant l’ID du navire  <br>Uniquement les cellules avec un navire. |
| ships        | Array   | Une liste d'objets représentant les navires, chaque objet contenant les détails suivants :                                                                                                                   |
| - id         | Integer | L'identifiant unique du navire.                                                                                                                                                                              |
| - shipType   | String  | Le type de navire (ex: BATTLESHIP, DESTROYER, CRUISER).                                                                                                                                                      |
| - name       | String  | Le nom du navire (ex: BATTLESHIP, DESTROYER, CRUISER).                                                                                                                                                       |
| - size       | Integer | La taille du navire en cellules. On suppose que les navires ont une largeur de 1 cellule et une longueur dépendante de leur taille. Ils peuvent être placés verticalement ou horizontalement.                |

### Exemple du corps de la requête (JSON)
``` json
{
  "gameId": 2,
  "userId": 3,
  "cellContents": {
    "B10": 1,
    "B9": 1,
    "B8": 1,
    "B7": 1,
    "E9": 2,
    "F9": 2,
    "G9": 2,
    "B5": 3,
    "C5": 3,
    "D5": 3,
    "E4": 4,
    "F4": 4
  },

  "ships": [
        {
            "id": 1,
            "shipType": "BATTLESHIP",
            "name": "BATTLESHIP",
            "size": 4
        },
        {
            "id": 4,
            "shipType": "DESTROYER",
            "name": "DESTROYER",
            "size": 2
        },
        {
            "id": 3,
            "shipType": "CRUISER",
            "name": "CRUISER",
            "size": 3
        },
        {
            "id": 2,
            "shipType": "CRUISER",
            "name": "CRUISER",
            "size": 3
        }
    ]
}
```
### Réponses possibles

| Code HTTP | Description                                                                                   | Exemple de réponse (texte)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                   |
| --------- | --------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 200 Ok    | Le placement des<br> navires est enregistré. <br>Le joueur va pouvoir <br>passer à l’attaque. | {<br>    "message": null,<br>    "gameId": 2,<br>    "difficulty": "difficult",<br>    "status": "in_progress",<br>    "startGame": "2024-10-28T19:10:32.67317",<br>    "player1": {<br>        "id": 3,<br>        "username": "test2",<br>        "userRank": "unrated",<br>        "score": 0.0,<br>        "bot": false<br>    },<br>    "player1_board": {<br>        "B10": 1,<br>        "B9": 1,<br>        "B8": 1,<br>        "B7": 1,<br>        "E9": 2,<br>        "F9": 2,<br>        "G9": 2,<br>        "B5": 3,<br>        "C5": 3,<br>        "D5": 3,<br>        "E4": 4,<br>        "F4": 4<br>    },<br>    "player2": {<br>        "id": 4,<br>        "username": "bot-6776690a",<br>        "userRank": "unrated",<br>        "score": 0.0,<br>        "bot": true<br>    },<br>    "player2_board": {<br>        "D4": 1,<br>        "C3": 2,<br>        "C4": 1,<br>        "B3": 2,<br>        "B4": 1,<br>        "A3": 2,<br>        "A4": 1,<br>        "F10": 4,<br>        "E10": 4,<br>        "I5": 3,<br>        "H5": 3,<br>        "G5": 3<br>    },<br>    "ships": [<br>        {<br>            "id": 1,<br>            "shipType": "BATTLESHIP",<br>            "name": "BATTLESHIP",<br>            "size": 4<br>        },<br>        {<br>            "id": 4,<br>            "shipType": "DESTROYER",<br>            "name": "DESTROYER",<br>            "size": 2<br>        },<br>        {<br>            "id": 3,<br>            "shipType": "CRUISER",<br>            "name": "CRUISER",<br>            "size": 3<br>        },<br>        {<br>            "id": 2,<br>            "shipType": "CRUISER",<br>            "name": "CRUISER",<br>            "size": 3<br>        }<br>    ],<br>    "nextTurn": {<br>        "id": 3,<br>        "username": "test2",<br>        "userRank": "unrated",<br>        "score": 0.0,<br>        "bot": false<br>    }<br>}<br> |

## 6.  Attaquer un navire (shoot)

| Méthode | URL                                         |
| ------- | ------------------------------------------- |
| POST    | http://localhost:8080/bataille_navale/shoot |

### Détails des champs de la requête

| Champ          | Type    | Description                                                                                                            |
| -------------- | ------- | ---------------------------------------------------------------------------------------------------------------------- |
| targetPosition | String  | La position ciblée pour le tir, indiquée par une combinaison de lettres (colonnes) et de chiffres (lignes) (ex: "A3"). |
| gameId         | Integer | L'identifiant unique de la partie en cours.                                                                            |
| userId         | Integer | L'identifiant unique du joueur qui effectue le tir.                                                                    |
``` json
{
    "targetPosition": "A3",
    "gameId": 2,
    "userId": 3
}
```

### Réponses possibles:

#### Joueur contre un bot : 

| Code HTTP | Description | Exemple de réponse (texte)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |
| --------- | ----------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 200 Ok    |             | {<br>    "message": null,<br>    "gameId": 2,<br>    "difficulty": "difficult",<br>    "player": {<br>        "id": 3,<br>        "username": "test2",<br>        "userRank": "unrated",<br>        "score": 0.0,<br>        "bot": false<br>    },<br>    "playerMove": {<br>        "targetPosition": "A3",<br>        "result": "hit",<br>        "attackedShip": null<br>    },<br>    "playerBoard": null,<br>    "botMove": {<br>        "targetPosition": "J6",<br>        "result": "miss",<br>        "attackedShip": null<br>    },<br>    "winner": null,<br>    "nextTurn": {<br>        "id": 3,<br>        "username": "test2",<br>        "userRank": "unrated",<br>        "score": 0.0,<br>        "bot": false<br>    }<br>} |

## 7. Changement de mot de passe

Changer de mot de passe avec les paramètres fournis et retourne un nouveau token JWT
### Requête 

| Méthode | URL                   |
| ------- | --------------------- |
| PUT     | batille_navale/passwd |

L'utilisateur doit inclure le token JWT dans l'en-tête de la requête sous la forme suivante :
Authorization : Bearer TOKEN
Exemple d'en-tête :
```json
Authorization : Bearer eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOiJ0YXRhIiwi...
```
### Détails des champs de la requête

| Champ     | Type   | Description                                                                       |
| --------- | ------ | --------------------------------------------------------------------------------- |
| aPassWord | string | Ancien mot de passe de l’utilisateur pour autoriser le changement de mot de passe |
| nPassWord | string | Nouveau mot de passe que l’utilisateur souhaite utiliser                          |

### Réponses possibles

| Code HTTP        | Description                                                          | Exemple de réponse (texte)                                                                                                                          |
| ---------------- | -------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------- |
| 400 Bad request  | Le nouveau mot de passe doit être différent de l’ancien mot de passe | New password must be different from the current password.                                                                                           |
| 400 Bad request  | L’entrée “ancien mot de passe “ n’est pas bonne                      | {<br>    "message": "Invalid current password."<br>}                                                                                                |
| 400 Bad request  | Le nouveau mot de passe doit faire au moins 8 caractères             | {<br><br>"message": "New password must be at least 8 characters long."<br><br>}                                                                     |
| 400 Bad request  | Le nouveau mot de passe doit être différent de celui déjà enregistré | {<br><br>"message": "New password must be different from the current password."<br><br>}                                                            |
| 401 Unauthorized | Si le token donné est mauvais.                                       |                                                                                                                                                     |
| 200 Ok           | Le mot de passe a bien été changé.                                   | {<br><br>"message": "Password updated successfully.",<br><br>"token": "eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOiJpYiIsImlhdCI6MTcyOTE5Mjg4NSwiZXhw…"<br><br>} |

## 8. Changement d’email

Changer l’adresse email avec les paramètres fournis et retourne un nouveau token JWT
### Requête 

| Méthode | URL                  |
| ------- | -------------------- |
| PUT     | batille_navale/email |

L'utilisateur doit inclure le token JWT dans l'en-tête de la requête sous la forme suivante :

- Authorization : Bearer TOKEN

Exemple d'en-tête :
```json
Authorization : Bearer eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOiJ0YXRhIiwi...
```
### Détails des champs de la requête

| Champ    | Type   | Description                                             |
| -------- | ------ | ------------------------------------------------------- |
| newEmail | string | Nouvelle adresse email que l’utilisateur veut utiliser. |

### Réponses possibles

| Code HTTP        | Description                             | Exemple de réponse (texte)                                                                                                                                                                                                          |
| ---------------- | --------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 400 Bad request  | Le format de l’email est n’est pas bon  | {<br><br>"message": "Invalid email format."<br><br>}                                                                                                                                                                                |
| 400 Bad request  | L’adresse email existe déjà dans la bdd | {<br><br>"message": "Email is already taken."<br><br>}                                                                                                                                                                              |
| 401 Unauthorized | Si le token donné est mauvais.          |                                                                                                                                                                                                                                     |
| 200 Ok           | L’email a bien été changé.              | {<br><br>"message": "Email updated successfully.",<br><br>"token": "eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOiJpYiIsImlhdCI6MTcyOTE5MzQ1OCwiZXhwIjoxNzI5MTkzNTY2fQ.ti32ejcO2MQuhrliWFyq-GNZoNGEz7XXkYF1Nv1NkxnePcSDAUGz1fijSo9OCm5u…"<br><br>} |

## 9. Changement de nom d’utilisateur
Changer l’username avec les paramètres fournis et retourne un nouveau token JWT
### Requête 

| Méthode | URL                            |
| ------- | ------------------------------ |
| PUT     | batille_navale/update/username |

L'utilisateur doit inclure le token JWT dans l'en-tête de la requête sous la forme suivante :

- Authorization : Bearer TOKEN
  Exemple d'en-tête :
```json
Authorization : Bearer eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOiJ0YXRhIiwi...
```
### Détails des champs de la requête

| Champ       | Type   | Description                                           |
| ----------- | ------ | ----------------------------------------------------- |
| newUsername | string | Nouveau username que l’utilisateur souhaite utiliser. |

### Réponses possibles

| Code HTTP        | Description                         | Exemple de réponse (texte)                                                                                           |
| ---------------- | ----------------------------------- | -------------------------------------------------------------------------------------------------------------------- |
| 400 Bad request  | L’username  existe déjà dans la bdd | {<br><br>"message": "Username is already taken."<br><br>}                                                            |
| 401 Unauthorized | Si le token donné est mauvais.      |                                                                                                                      |
| 200 Ok           | L’username a bien été changé.       | {<br><br>"message": "Username updated successfully.",<br><br>"token": "eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOiJpYiBsZSBnb…"} |

## 10. Supprimer le compte
Si l’utilisateur veut supprimer son compte.
### Requête 

| Méthode | URL                        |
| ------- | -------------------------- |
| PUT     | batille_navale/user/delete |

L'utilisateur doit inclure le token JWT dans l'en-tête de la requête sous la forme suivante :

- Authorization : Bearer TOKEN
  Exemple d'en-tête :
```json
Authorization : Bearer eyJhbGciOiJIUzM4NCJ9.eyJzdWIiOiJ0YXRhIiwi...
```
### Détails des champs de la requête

Il n’y a pas d’entrée à fournir.
### Réponses possibles

| Code HTTP        | Description                    | Exemple de réponse (texte)                                        |
| ---------------- | ------------------------------ | ----------------------------------------------------------------- |
| 401 Unauthorized | Si le token donné est mauvais. |                                                                   |
| 200 Ok           | Le compte a bien été supprimé  | {<br><br>"message": "User account deleted successfully."<br><br>} |

## 11. Détection du vainqueur 
### Requête 

| Méthode | URL                               |
| ------- | --------------------------------- |
| GET     | batille_navale/vainqueur/{gameId} |

### Réponses possibles

| Code HTTP | Description                                           | Exemple de réponse (texte)                                                                                         |
| --------- | ----------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------ |
|           | Si les deux joueurs ont toujours un des navirs en jeu | {<br><br>“Il n’y a pas de vainqeur<br><br>}                                                                        |
| 200 Ok    | S’il y a bien un vainqueur                            | {<br>    "id": 25,<br>    "username": "aya",<br>    "userRank": "or",<br>    "score": 0.0,<br>    "bot": null<br>} |
