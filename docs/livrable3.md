# Livrable 3 — Infrastructure et système complet

**Projet :** Système de gestion d'événements de randonnée Cairn (CAR-HMS)  
**Cours :** SEG3502 — Automne 2026  
**Professeur :** Kalonji Kalala  
**Date :** 8 décembre 2026  
**Numéro du livrable :** 3

| Membre | Numéro étudiant | Nom d'utilisateur GitHub |
|---|---:|---|
| Bwen Kayembe Entus | 300308680 | Bwenkayembe |
| Derrian Cole McFarlane | 300307495 | Dac-cm |

---

## 1. Sommaire exécutif

Ce livrable présente la réalisation de l'infrastructure et du système complet CAR-HMS. L'objectif est de rendre les cas d'utilisation accessibles au moyen d'une interface Web, de connecter l'application à une base de données persistante, de sécuriser les opérations selon les rôles et d'intégrer les services externes nécessaires.

L'application utilise Angular pour l'interface, Kotlin et Spring Boot pour le serveur, JDBC pour la persistance et PostgreSQL pour les données. Le déploiement local est automatisé avec Docker Compose. Les opérations périodiques de fermeture des inscriptions et d'envoi des rappels sont prises en charge par un ordonnanceur Spring.

Les fonctionnalités livrées comprennent l'authentification, la consultation des randonnées, l'inscription des randonneurs, la création et l'annulation des randonnées, la gestion des inscriptions, la mise à jour des profils, les rapports d'utilisation des sentiers et les opérations planifiées.

Les tests automatisés sont exécutés avec `./gradlew test`. Le guide de démarrage, les comptes de démonstration et les commandes de déploiement sont présentés dans le `README.md` à la racine du dépôt.

## 2. Équipe et contributions

| Membre | Contributions principales |
|---|---|
| Bwen Kayembe Entus | Modélisation du domaine, conception des entités et objets-valeurs, règles métier, cas d'utilisation et intégration des services applicatifs. Contributions précises au livrable 3 à confirmer par l'équipe. |
| Derrian Cole McFarlane | Tests de contrats Cucumber, services applicatifs, validation des fonctionnalités, documentation technique et intégration. Pour le livrable 3 : infrastructure, interface Angular, intégration API, déploiement Docker et validation fonctionnelle. |

Les contributions ont été réparties entre les deux membres selon les responsabilités présentées ci-dessus.

## 3. Hypothèses et modifications du domaine et de l'application

Les règles métier établies dans les livrables précédents sont conservées, sauf les adaptations nécessaires pour connecter le domaine à l'infrastructure.

### 3.1 Modifications et décisions

1. **Persistance relationnelle :** les agrégats et leurs dépôts sont reliés à PostgreSQL au moyen d'implémentations JDBC. Les interfaces des dépôts demeurent dans le domaine; les détails SQL sont isolés dans l'infrastructure.
2. **Authentification :** un service de vérification des identifiants et un mécanisme de session HTTP ont été ajoutés. Les mots de passe sont stockés sous forme hachée avec BCrypt, et non en texte clair.
3. **Autorisation :** les opérations protégées utilisent l'identité et le rôle associés à la session. Les opérations administratives, notamment les rapports et les commandes de l'ordonnanceur, sont réservées aux administrateurs.
4. **Interface Web :** une application Angular autonome dans `frontend/` consomme les points d'accès REST du serveur. Les contrôleurs Web traduisent les requêtes HTTP en commandes ou requêtes applicatives; ils n'accèdent pas directement aux dépôts.
5. **Rapport d'utilisation des sentiers :** un cas d'utilisation applicatif et un service de rapport JDBC ont été ajoutés. Le rapport calcule le nombre de randonnées, le nombre de participants confirmés et le nombre de randonnées annulées pour un sentier et une période.
6. **Ordonnanceur :** les fermetures d'inscriptions expirées et les rappels du lendemain sont déclenchés automatiquement par Spring. Des commandes réservées à l'administrateur permettent aussi de déclencher ces opérations pendant les tests et la démonstration.
7. **Réinscription :** une inscription annulée peut être réactivée lors d'une nouvelle inscription admissible. L'enregistrement existant est réutilisé plutôt que de créer une deuxième inscription pour le même cas.
8. **Indisponibilité des courriels :** une notification qui ne peut pas être livrée est conservée avec le statut `PENDING`. L'indisponibilité de SMTP ne doit pas annuler l'opération métier.
9. **Indisponibilité météo :** si le service météo échoue, le rappel continue sans avertissement météorologique.
10. **Déploiement :** l'application et PostgreSQL sont exécutés comme services distincts dans Docker Compose. Les données PostgreSQL sont conservées dans un volume Docker nommé.

### 3.2 Hypothèses et limites

- L'application est déployée en une seule instance pour cette remise. L'ordonnanceur Spring n'est donc pas conçu pour coordonner plusieurs instances simultanées.
- La configuration Docker Compose fournie vise le développement et la démonstration locale; les identifiants et paramètres par défaut ne constituent pas une configuration de production.
- SMTP est facultatif. Sans configuration SMTP valide, les notifications restent en attente dans la base de données.
- Le service météo utilise Open-Meteo. Son indisponibilité ne doit pas empêcher l'envoi logique d'un rappel.
- Le modèle de domaine du livrable 2 considère les données de sentiers comme provenant de la CCN. Dans l'implémentation remise, l'application lit les sentiers depuis la table PostgreSQL `trails` au moyen de `JdbcTrailRepository`. Ce document ne prétend pas qu'une synchronisation automatique avec une API de la CCN est déployée.
- Le rapport compte les inscriptions au statut `CONFIRMED` sur les randonnées non annulées. Comme l'état historique des inscriptions n'est pas conservé séparément après certaines annulations, ce nombre représente les participants confirmés enregistrés, et non nécessairement un historique complet de participation.

## 4. Justification de l'architecture

### 4.1 Architecture en couches et Clean Architecture

Le système conserve une séparation entre le domaine, la couche application et l'infrastructure.

| Couche | Responsabilité | Exemples |
|---|---|---|
| Domaine | Entités, objets-valeurs, règles métier et contrats des dépôts | `Hiker`, `Hike`, `Registration`, façades et interfaces des dépôts |
| Application | Orchestration des cas d'utilisation et définition des services nécessaires | `CreateHike`, `SignUpForHike`, `GenerateTrailUsageReport`, `WeatherService`, `EmailService` |
| Infrastructure | Adaptateurs techniques pour le Web, la base de données, la sécurité, les courriels, la météo et l'ordonnanceur | `PublicHikeController`, `JdbcHikeRepository`, `SmtpEmailService`, `OpenMeteoWeatherService`, `HikeScheduler` |
| Présentation | Interaction avec les utilisateurs et consommation de l'API | Application Angular dans `frontend/` |

Les dépendances techniques sont dirigées vers les contrats définis par les couches internes. Par exemple, les implémentations JDBC réalisent les interfaces de dépôts du domaine. Les contrôleurs HTTP appellent les cas d'utilisation et ne manipulent pas directement les dépôts.

Cette séparation permet de tester les règles métier sans démarrer PostgreSQL ou les services externes et de remplacer un adaptateur technique sans réécrire les règles métier.

### 4.2 Attributs de qualité

#### Authentification et autorisation

Les mots de passe sont hachés avec BCrypt avant leur stockage. Après authentification, le serveur crée une session HTTP. L'identifiant du randonneur et son rôle sont associés à cette session.

Les opérations protégées récupèrent l'utilisateur courant à partir de la session. Les opérations administratives vérifient explicitement le rôle `ADMIN`. La consultation publique des randonnées ouvertes reste accessible sans authentification.

Cette approche limite l'exposition des opérations sensibles et évite de faire confiance à un rôle envoyé directement par le navigateur.

#### Confidentialité des renseignements personnels

Les renseignements personnels des randonneurs sont conservés dans la base PostgreSQL. Les opérations de mise à jour utilisent l'identité de l'utilisateur authentifié et limitent les modifications à son propre profil, tandis que les champs administratifs sont réservés aux autorisations appropriées.

Les mots de passe ne sont pas enregistrés en clair. Les paramètres de démonstration Docker ne sont toutefois pas destinés à un déploiement public; une mise en production nécessiterait notamment une gestion sécurisée des secrets et une configuration HTTPS.

#### Résilience des services externes

La météo et les courriels sont isolés derrière des interfaces applicatives.

- Si le service météo est indisponible, le rappel est tout de même préparé et envoyé logiquement, mais sans avertissement météo.
- Si SMTP est indisponible, la notification est conservée avec le statut `PENDING`; l'opération métier ne dépend donc pas de la disponibilité du serveur de courriel.

Cette conception réduit le couplage entre les cas d'utilisation et les fournisseurs externes.

#### Persistance et cohérence

PostgreSQL fournit une persistance relationnelle durable. Les adaptateurs JDBC centralisent les requêtes SQL et la conversion entre les lignes de la base et les objets du domaine.

Le volume Docker nommé conserve les données entre les redémarrages des conteneurs. Les contraintes relationnelles et les validations du domaine contribuent à protéger la cohérence des données.

#### Testabilité et maintenabilité

Les cas d'utilisation dépendent d'interfaces plutôt que de fournisseurs concrets. Les tests peuvent donc remplacer les services externes par des doublures contrôlées. L'exécution de `./gradlew test` valide les tests automatisés du projet.

### 4.3 Style de déploiement et concurrence

Le déploiement choisi est un monolithe modulaire : l'interface Angular compilée est servie par l'application Spring Boot, tandis que PostgreSQL fonctionne dans un conteneur séparé.

Ce choix réduit la complexité opérationnelle pour le projet et permet de démarrer l'ensemble avec une seule commande Docker Compose. La séparation de PostgreSQL conserve néanmoins une frontière claire entre l'application et le stockage.

Les opérations périodiques sont exécutées par l'ordonnanceur Spring dans l'instance applicative. La fermeture des inscriptions est vérifiée toutes les 60 secondes et les rappels sont planifiés à 08:00 chaque jour. Les opérations métier demeurent dans les cas d'utilisation `CloseHike` et `SendHikeReminder`; l'ordonnanceur ne fait que déterminer les randonnées à traiter et invoquer ces cas.

Le déploiement de remise utilise une seule instance de l'application. Une exécution multi-instance demanderait une coordination distribuée des tâches planifiées afin d'éviter le traitement concurrent d'une même randonnée.

### 4.4 Diagramme de déploiement Docker Compose

```mermaid
flowchart TB
    U["Utilisateur - Navigateur Web"]
    subgraph DC["Docker Compose"]
        APP["car-hms-app - Spring Boot :8081 - API REST et Angular"]
        DB[("car-hms-postgres - PostgreSQL 17 :5432")]
        VOL[("Volume car_hms_data")]
        APP -->|"JDBC"| DB
        DB --- VOL
    end
    WEATHER["Open-Meteo"]
    SMTP["Serveur SMTP facultatif"]
    U -->|"HTTP :8081"| APP
    APP -->|"HTTPS"| WEATHER
    APP -.->|"SMTP"| SMTP
```

## 5. Expérience utilisateur (UX)
### 5.1 Organisation de l'interface
L'application Angular regroupe les fonctionnalités dans une interface Web. Les opérations accessibles dépendent de l'authentification et du rôle de l'utilisateur.
Écran	Fonctionnalités
Connexion	Saisie du courriel et du mot de passe
Inscription	Création d'un compte avec un code d'invitation
Randonnées	Consultation des randonnées ouvertes
Création	Formulaire de création d'une randonnée
Profil	Mise à jour des renseignements personnels
Rapport administratif	Statistiques d'utilisation des sentiers
Administration	Déclenchement manuel des tâches planifiées

### 5.2 Maquettes fonctionnelles
A. Connexion
+--------------------------------------+
|                CAIRN                 |
|                                      |
|              Connexion               |
|                                      |
| Adresse courriel                     |
| [____________________________]       |
|                                      |
| Mot de passe                         |
| [____________________________]       |
|                                      |
|          [ Se connecter ]            |
|                                      |
|          [ Inscription ]             |
+--------------------------------------+


B. Consultation des randonnées
+------------------------------------------------+
| CAIRN                              [Connexion] |
|                                                |
| Randonnées disponibles                         |
| [Sentier] [Date] [Difficulté]                  |
|                                                |
| +--------------------------------------------+ |
| | Nom de la randonnée                        | |
| | Sentier | Date | Heure | Durée | Places     | |
| | Description                                | |
| | [S'inscrire]                               | |
| +--------------------------------------------+ |
|                                                |
| [Créer une randonnée]                          |
+------------------------------------------------+


C. Rapport administratif
+------------------------------------------------+
| Administration                                 |
|                                                |
| Rapport d'utilisation des sentiers             |
| Sentier       [Sélectionner un sentier       ] |
| Date de début [AAAA-MM-JJ]                     |
| Date de fin   [AAAA-MM-JJ]                     |
|                                                |
|              [Générer le rapport]              |
|                                                |
| Nombre de randonnées          : XX             |
| Nombre de participants        : XX             |
| Nombre de randonnées annulées : XX             |
|                                                |
| [Traiter les inscriptions expirées]            |
| [Envoyer les rappels de demain]                |
+------------------------------------------------+


### 5.3 Storyboards des cas d'utilisation
#### Scénario 1 — Connexion
1. L'utilisateur ouvre l'application Cairn.
2. Il saisit son adresse courriel et son mot de passe.
3. Il sélectionne « Se connecter ».
4. Le serveur vérifie les identifiants.
5. Si les identifiants sont valides, une session est créée et les fonctionnalités autorisées selon son rôle deviennent accessibles.
6. Sinon, un message d'erreur est affiché.
#### Scénario 2 — Déconnexion
1. Un utilisateur connecté sélectionne « Déconnexion ».
2. Le navigateur envoie une requête au serveur.
3. Le serveur invalide la session HTTP.
4. L'interface revient à l'état non authentifié.
5. Les fonctionnalités protégées nécessitent une nouvelle connexion.
#### Scénario 3 — Création d'une randonnée
1. Un organisateur admissible se connecte.
2. Il ouvre le formulaire de création.
3. Il sélectionne un sentier et saisit le titre, la description, la date, l'heure, la durée, la date limite et la capacité.
4. Il soumet le formulaire.
5. Le cas d'utilisation valide les règles métier et enregistre la randonnée.
6. L'interface confirme la création et permet de retrouver la randonnée.
#### Scénario 4 — Inscription à une randonnée
1. Un randonneur consulte les randonnées ouvertes.
2. Il choisit une randonnée et sélectionne « S'inscrire ».
3. S'il n'est pas connecté, il doit d'abord s'authentifier.
4. Le serveur vérifie son admissibilité, la capacité et la date limite.
5. Si l'inscription est acceptée, elle est enregistrée et l'interface affiche le résultat.
6. Sinon, l'utilisateur reçoit un message expliquant pourquoi l'inscription a échoué.
### 5.4 Clarté et rétroaction
Les formulaires utilisent des libellés explicites. Les opérations affichent un retour de réussite ou d'erreur. Les fonctions administratives sont regroupées dans une section distincte. La consultation publique permet de découvrir les randonnées sans devoir créer un compte.


## 6. Déclaration d'utilisation de l'intelligence artificielle générative

L'équipe déclare avoir utilisé **ChatGPT (OpenAI, modèle GPT-6)** comme outil d'assistance pendant le développement et la préparation de ce livrable.

Les utilisations comprennent :
- l'aide à la compréhension de problèmes techniques et au débogage;
- la proposition et la révision de code pour certains composants de l'infrastructure, des contrôleurs, des services et de l'interface;
- l'aide à la rédaction et à la structuration de la documentation technique;
- la préparation de commandes de vérification et l'interprétation de résultats de tests.

Les suggestions générées ont été examinées et adaptées au projet. Les commandes ont été exécutées dans l'environnement de développement de l'équipe et les résultats ont été vérifiés, notamment par la compilation Angular, les tests Gradle et des essais HTTP des fonctionnalités principales.

L'outil d'IA a servi d'assistant; les membres de l'équipe demeurent responsables du code remis, de son fonctionnement et de l'exactitude de cette déclaration.

## 7. Démonstration

**Lien vers la vidéo de démonstration :** [Ajouter le lien de la vidéo avant la remise]

La démonstration doit présenter les principaux cas d'utilisation de bout en bout, les fonctionnalités administratives, le rapport d'utilisation des sentiers, les tâches planifiées et le comportement du système lorsque le service météo est indisponible.

## 8. Références

1. Spring, *Spring Boot Reference Documentation*. https://docs.spring.io/spring-boot/
2. Angular, *Angular Documentation*. https://angular.dev/
3. PostgreSQL, *PostgreSQL Documentation*. https://www.postgresql.org/docs/
4. Docker, *Docker Compose Documentation*. https://docs.docker.com/compose/
5. Open-Meteo, *Weather API Documentation*. https://open-meteo.com/en/docs
6. Open-Meteo, *Geocoding API Documentation*. https://open-meteo.com/en/docs/geocoding-api
7. OpenJDK, *Java Documentation*. https://docs.oracle.com/en/java/

