# Livrable 2 : Domaine

**Projet :** Système de gestion d'événements de randonnée Cairn (CAR-HMS)
**Équipe :** _[nom de l'équipe]_
**Cours :** SEG 3502, automne 2026
**Professeur :** Kalonji Kalala
**Date :** _[date de remise]_
**Numéro du livrable :** 2

| Membre | Numéro d'étudiant | Nom d'utilisateur GitHub |
|---|---|---|
| Bwen Kayembe Entus | 300308680 | Modélisation du domaine, conception des entités et des objets-valeurs, implémentation des cas d'utilisation et des règles métier, intégration des services applicatifs. |
| Derrian Cole McFarlane | 300307495 | Développement des tests de contrats avec Cucumber, implémentation des services applicatifs, validation des fonctionnalités, documentation technique et intégration du projet.|

---

## 1. Sommaire exécutif

Ce document présente la conception tactique du domaine de CAR-HMS : le modèle du domaine de chaque sous-domaine et la réalisation des neuf cas d'utilisation du livrable 1 comme collaborations d'objets du domaine. Il s'adresse à l'équipe de développement et aux personnes qui évaluent le projet, et il sert de référence à l'implémentation du dépôt, dont les contrats Cucumber s'exécutent avec `./gradlew test`.

## 2. Description de l'équipe et des rôles

| Membre | Tâches réalisées | % du travail | Heures |
|---|---|---|---|
| Bwen Kayembe Entus | _[à compléter]_ | | |
| Derrian Cole McFarlane | _[à compléter]_ | | |

_[Si la répartition est inégale, expliquez pourquoi dans un court paragraphe.]_

## 3. Hypothèses et décisions de conception

Les hypothèses du livrable 1 restent valides. Les décisions suivantes ne découlent pas directement des contrats ou des exigences.

**Découpage du domaine**

1. **Cinq sous-domaines ont un modèle du domaine :** Randonneurs, Randonnées, Inscriptions, Sentiers et Notifications. Le sous-domaine « Organisateurs et certifications » du livrable 1 est fusionné dans Randonneurs : la certification est saisie par le cas « Mettre à jour un randonneur » et n'a pas d'identité propre, elle est donc un objet-valeur de `Hiker`.
2. **Les sous-domaines génériques n'ont pas de modèle dans ce livrable.** L'authentification, la météo et la messagerie sont des services extérieurs au domaine, déclarés comme interfaces dans `application.services` (`AuthorizationService`, `WeatherService`, `EmailService`). Les rapports ne sont pas modélisés, car leur cas d'utilisation est exclu de ce livrable.
3. **`Hike` et `Registration` sont deux agrégats distincts.** Une inscription référence sa randonnée et son randonneur par id. `Hike` ne garde que sa capacité (places prises). La couche application coordonne les deux : elle réserve la place dans `Hike`, puis enregistre l'inscription.
4. **Un code d'invitation est un agrégat à usage unique** (`InvitationCode`). Il est marqué utilisé quand le compte est créé.
5. **`Trail` est une donnée de référence en lecture seule** qui vient de la CCN. Il n'a donc pas de fabrique. `TrailRepository` lance `TrailDataUnavailableException` quand les données sont indisponibles.
6. **`Hike` garde une copie du sentier** (`TrailSnapshot` : id, nom, difficulté, point de départ) prise à la création. L'inscription, la consultation et le rappel continuent ainsi de fonctionner quand les données de la CCN sont indisponibles (hypothèse 1 du livrable 1).

**Règles métier**

7. **Trois niveaux partout :** difficulté d'un sentier (`EASY`, `MODERATE`, `DIFFICULT`), habileté d'un randonneur (`BEGINNER`, `INTERMEDIATE`, `ADVANCED`) et niveau d'organisateur (`LEVEL_1` à `LEVEL_3`). Un randonneur peut s'inscrire si la difficulté dépasse son niveau d'au plus un niveau. Un organisateur peut diriger une randonnée dont la difficulté ne dépasse pas son niveau.
8. **Les inscriptions et les annulations sont acceptées** tant que la randonnée est ouverte ou complète et que la date limite n'est pas atteinte.
9. **Promotion depuis la liste d'attente :** quand une inscription confirmée est annulée, la place passe directement au premier de la liste d'attente et la randonnée reste complète. Sans liste d'attente, la place est libérée et une randonnée complète redevient ouverte.
10. **Chaque transition de statut est conservée** dans `Hike` (`StatusTransition` : ancien statut, nouveau statut, responsable, moment). La fermeture automatique est attribuée au responsable `SYSTEM`, pas à un utilisateur.
11. **Le statut `COMPLETED` existe dans le modèle** (lacune 7.1 du livrable 1), mais aucune transition n'y mène encore, car aucun cas d'utilisation de ce livrable ne la déclenche.
12. **Parcourir les randonnées n'affiche que les randonnées au statut ouvert.** Les randonnées complètes ne sont pas affichées.
13. **Un membre de moins de 18 ans** à la date de l'enregistrement doit fournir l'acceptation et le nom de son tuteur légal.
14. **Date limite d'une nouvelle randonnée :** elle ne suit pas le début de la randonnée et ne précède pas sa date de plus de deux semaines (`HikeCreationPolicy`, service de domaine).
15. **Le rappel est envoyé seulement aux inscriptions confirmées**, la veille de la randonnée. L'avertissement météo est ajouté si de la pluie ou de la neige est prévue.
16. **Une notification non livrée est conservée** au statut `PENDING` et l'opération en cours n'est pas annulée. La nouvelle tentative d'envoi sera implémentée au livrable 3.

**Couche application**

17. **Les commandes signalent un refus par leur valeur de retour**, sans exception : les commandes de création retournent l'identifiant ou `null`, les autres retournent un booléen. Les interfaces du livrable 1 ont été ajustées en conséquence.
18. **`BrowseHikes` retourne une liste de `HikeSummary`** au lieu d'une liste de chaînes, pour porter le titre, la date, l'heure, le sentier, l'organisateur, les places restantes et l'indication de niveau.
19. **`UpdateHikerRequest` reçoit un champ `actorId`**, nécessaire pour vérifier les autorisations. Le randonneur modifie seulement ses propres renseignements personnels ; seul un administrateur modifie le statut d'adhésion et la certification. Une mise à jour est appliquée en entier ou pas du tout.
20. **Les façades émettent les événements de domaine** par l'interface `DomainEventEmitter` de `application.services`. Les requêtes (Parcourir les randonnées) n'émettent aucun événement.
21. **L'heure vient d'une horloge injectée** (`java.time.Clock`) dans les commandes, ce qui rend les contrats sur les dates limites reproductibles.
22. **Le mot de passe est conservé tel que reçu** pour l'instant. Son hachage relève de l'authentification et sera traité au livrable 3.

## 4. Modèle du domaine

Conventions des diagrammes : `<<Entité racine>>` marque la racine d'un agrégat, `<<Objet-valeur>>` un objet-valeur. Les associations à l'intérieur d'un agrégat sont des agrégations. Une association vers un autre agrégat est un attribut qui porte l'id de cet agrégat (`hikeId`, `hikerId`, `trailId`, `organizerId`).

### 4.1 Sous-domaine Randonneurs (inclut les certifications d'organisateur)

Deux agrégats : `Hiker` et `InvitationCode`.

```mermaid
classDiagram
    class Hiker {
        <<Entité racine>>
        +String id
        +String password
        +String phone
        +String address
        +LocalDate dateOfBirth
        +hasActiveMembership() Boolean
        +canJoin(difficulty) Boolean
        +canLead(hikeDate, difficulty) Boolean
        +updatePersonalInformation(update)
        +changeMembershipStatus(newStatus)
        +recordCertification(certification)
    }
    class EmailAddress {
        <<Objet-valeur>>
        +String value
    }
    class PersonName {
        <<Objet-valeur>>
        +String firstName
        +String lastName
        +fullName() String
    }
    class EmergencyContact {
        <<Objet-valeur>>
        +String name
        +String phone
    }
    class LiabilityWaiver {
        <<Objet-valeur>>
        +Boolean accepted
        +String guardianName
    }
    class OrganizerCertification {
        <<Objet-valeur>>
        +String number
        +LocalDate issueDate
        +LocalDate expiryDate
        +isValidOn(date) Boolean
    }
    class SkillLevel {
        <<Objet-valeur>>
        BEGINNER
        INTERMEDIATE
        ADVANCED
        +allows(difficulty) Boolean
    }
    class OrganizerLevel {
        <<Objet-valeur>>
        LEVEL_1
        LEVEL_2
        LEVEL_3
        +covers(difficulty) Boolean
    }
    class MembershipStatus {
        <<Objet-valeur>>
        ACTIVE
        INACTIVE
    }
    class InvitationCode {
        <<Entité racine>>
        +String code
        +Boolean used
        +isUsable() Boolean
        +markUsed()
    }
    Hiker "1" o-- "1" EmailAddress : email
    Hiker "1" o-- "1" PersonName : name
    Hiker "1" o-- "1" EmergencyContact : emergencyContact
    Hiker "1" o-- "1" LiabilityWaiver : waiver
    Hiker "1" o-- "1" SkillLevel : skillLevel
    Hiker "1" o-- "1" MembershipStatus : membershipStatus
    Hiker "1" o-- "0..1" OrganizerCertification : certification
    OrganizerCertification "1" o-- "1" OrganizerLevel : level
```

### 4.2 Sous-domaine Randonnées

Un agrégat : `Hike`. Il référence son organisateur (`organizerId`, un `Hiker`) et son sentier (`trailId` dans `TrailSnapshot`, un `Trail`) par id.

```mermaid
classDiagram
    class Hike {
        <<Entité racine>>
        +String id
        +String title
        +String description
        +String organizerId
        +LocalDateTime registrationDeadline
        +String cancellationReason
        +isRegistrationOpen(now) Boolean
        +hasStarted(now) Boolean
        +takePlace(takenBy, now) Boolean
        +releasePlace(releasedBy, now) Boolean
        +close(closedBy, now) Boolean
        +cancel(cancelledBy, reason, now) Boolean
    }
    class HikeSchedule {
        <<Objet-valeur>>
        +LocalDate date
        +LocalTime startTime
        +Int durationMinutes
        +startsAt() LocalDateTime
    }
    class Capacity {
        <<Objet-valeur>>
        +Int total
        +Int taken
        +remaining() Int
        +isFull() Boolean
        +takeOne() Capacity
        +releaseOne() Capacity
    }
    class TrailSnapshot {
        <<Objet-valeur>>
        +String trailId
        +String name
        +DifficultyLevel difficulty
        +String startingPoint
    }
    class StatusTransition {
        <<Objet-valeur>>
        +HikeStatus from
        +HikeStatus to
        +String changedBy
        +LocalDateTime at
    }
    class HikeStatus {
        <<Objet-valeur>>
        OPEN
        FULL
        CLOSED
        CANCELLED
        COMPLETED
    }
    class HikeCreationPolicy {
        <<Service de domaine>>
        +isSatisfiedBy(data, now) Boolean
        +isDeadlineValid(data) Boolean
    }
    Hike "1" o-- "1" HikeSchedule : schedule
    Hike "1" o-- "1" Capacity : capacity
    Hike "1" o-- "1" TrailSnapshot : trail
    Hike "1" o-- "1" HikeStatus : status
    Hike "1" o-- "1..*" StatusTransition : statusHistory
    HikeCreationPolicy ..> Hike : valide la création
```

### 4.3 Sous-domaine Inscriptions et listes d'attente

Un agrégat : `Registration`. Il référence la randonnée (`hikeId`) et le randonneur (`hikerId`) par id. La liste d'attente d'une randonnée est l'ensemble de ses inscriptions `WAITLISTED`, dans l'ordre de `requestedAt`.

```mermaid
classDiagram
    class Registration {
        <<Entité racine>>
        +String id
        +String hikeId
        +String hikerId
        +LocalDateTime requestedAt
        +isActive() Boolean
        +isConfirmed() Boolean
        +isWaitlisted() Boolean
        +cancel() Boolean
        +promote() Boolean
    }
    class RegistrationStatus {
        <<Objet-valeur>>
        CONFIRMED
        WAITLISTED
        CANCELLED
    }
    Registration "1" o-- "1" RegistrationStatus : status
```

### 4.4 Sous-domaine Sentiers (données de la CCN)

Un agrégat : `Trail`, en lecture seule.

```mermaid
classDiagram
    class Trail {
        <<Entité racine>>
        +String id
        +String name
        +Boolean hikingPermitted
        +String startingPoint
        +String surface
        +Boolean parkingAvailable
        +allowsHikeOn(date) Boolean
    }
    class OpenSeason {
        <<Objet-valeur>>
        +MonthDay start
        +MonthDay end
        +contains(date) Boolean
    }
    class DifficultyLevel {
        <<Objet-valeur>>
        EASY
        MODERATE
        DIFFICULT
    }
    Trail "1" o-- "1" OpenSeason : openSeason
    Trail "1" o-- "1" DifficultyLevel : difficulty
```

### 4.5 Sous-domaine Notifications et rappels

Un agrégat : `Notification`.

```mermaid
classDiagram
    class Notification {
        <<Entité racine>>
        +String id
        +String recipientEmail
        +String subject
        +String body
        +isPending() Boolean
        +markSent()
    }
    class NotificationStatus {
        <<Objet-valeur>>
        PENDING
        SENT
    }
    Notification "1" o-- "1" NotificationStatus : status
```

### 4.6 Événements de domaine

| Sous-domaine | Événements |
|---|---|
| Randonneurs | `HikerRegistered`, `HikerPersonalInformationUpdated`, `MembershipStatusChanged`, `OrganizerCertificationRecorded` |
| Randonnées | `HikeCreated`, `HikeBecameFull`, `HikeReopened`, `HikeClosed`, `HikeCancelled` |
| Inscriptions | `RegistrationConfirmed`, `HikerWaitlisted`, `RegistrationCancelled`, `WaitlistedHikerPromoted` |
| Notifications | `NotificationSent`, `NotificationRetainedForRetry` |

## 5. Réalisations de cas d'utilisation

Conventions :

- **Niveau 1 :** l'objet commande de la couche application (`application.usecases.implementation`) collabore avec les façades des sous-domaines et les services d'application.
- **Niveau 2 :** l'intérieur des façades : fabriques, dépôts, entités et émetteur d'événements.
- Les diagrammes montrent le scénario nominal ; les blocs `alt` et `opt` montrent les variantes des contrats. Un refus retourne `null` ou `false` sans changer l'état.

### 5.0 Réalisation commune : envoi d'une notification

Plusieurs cas d'utilisation appellent `NotificationFacade.notify`. Sa réalisation de niveau 2 est donnée une seule fois ici.

```mermaid
sequenceDiagram
    participant UC as Commande
    participant NF as NotificationFacadeImpl
    participant Fa as NotificationFactory
    participant ES as EmailService
    participant N as Notification
    participant Re as NotificationRepository
    participant EE as DomainEventEmitter
    UC->>NF: notify(recipientEmail, subject, body)
    NF->>Fa: createNotification(recipientEmail, subject, body)
    Fa-->>NF: notification (PENDING)
    NF->>ES: send(recipientEmail, subject, body)
    alt courriel livré
        NF->>N: markSent()
        NF->>Re: save(notification)
        NF->>EE: emit(NotificationSent)
        NF-->>UC: true
    else service de courriel indisponible
        NF->>Re: save(notification)
        NF->>EE: emit(NotificationRetainedForRetry)
        NF-->>UC: false
    end
```

### 5.1 Parcourir les randonnées

#### Niveau 1

```mermaid
sequenceDiagram
    actor U as Visiteur ou randonneur
    participant UC as BrowseHikesImpl
    participant HF as HikeFacade
    participant KF as HikerFacade
    U->>UC: execute(BrowseHikesRequest)
    UC->>HF: findOpenHikes()
    HF-->>UC: randonnées ouvertes, triées par date
    UC->>UC: filtrer par sentier, date, difficulté
    loop chaque randonnée retenue
        UC->>KF: getFullName(organizerId)
        KF-->>UC: nom de l'organisateur
        opt randonneur connecté
            UC->>KF: canJoinHike(hikerId, difficulty)
            KF-->>UC: convient au niveau ou non
        end
    end
    UC-->>U: List~HikeSummary~
```

#### Niveau 2

```mermaid
sequenceDiagram
    participant UC as BrowseHikesImpl
    participant HF as HikeFacadeImpl
    participant HR as HikeRepository
    participant KF as HikerFacadeImpl
    participant KR as HikerRepository
    participant K as Hiker
    UC->>HF: findOpenHikes()
    HF->>HR: findAll()
    HR-->>HF: randonnées
    HF->>HF: garder le statut OPEN, trier par début
    HF-->>UC: List~HikeDetails~
    UC->>KF: canJoinHike(hikerId, difficulty)
    KF->>KR: findById(hikerId)
    KR-->>KF: hiker
    KF->>K: canJoin(difficulty)
    K-->>KF: Boolean
    KF-->>UC: Boolean
    Note over UC,K: Requête sans changement d'état, aucun événement de domaine.
```

### 5.2 Enregistrer un randonneur

#### Niveau 1

```mermaid
sequenceDiagram
    actor M as Membre du club
    participant UC as RegisterHikerImpl
    participant KF as HikerFacade
    M->>UC: execute(RegisterHikerRequest)
    UC->>UC: construire HikerRegistrationData
    UC->>KF: registerHiker(data, today)
    alt enregistrement accepté
        KF-->>UC: hikerId
        UC-->>M: hikerId
    else code invalide, courriel déjà utilisé, renseignements invalides ou tuteur manquant
        KF-->>UC: null
        UC-->>M: null
    end
```

#### Niveau 2

```mermaid
sequenceDiagram
    participant UC as RegisterHikerImpl
    participant KF as HikerFacadeImpl
    participant IR as InvitationCodeRepository
    participant IC as InvitationCode
    participant KR as HikerRepository
    participant Fa as HikerFactory
    participant EE as DomainEventEmitter
    UC->>KF: registerHiker(data, today)
    KF->>IR: findByCode(invitationCode)
    IR-->>KF: invitation
    KF->>IC: isUsable()
    IC-->>KF: true
    KF->>KF: valider les renseignements, la décharge et l'acceptation du tuteur
    KF->>KR: findByEmail(email)
    KR-->>KF: null
    KF->>Fa: createHiker(data)
    Fa-->>KF: hiker (adhésion ACTIVE)
    KF->>KR: save(hiker)
    KF->>IC: markUsed()
    KF->>IR: save(invitation)
    KF->>EE: emit(HikerRegistered)
    KF-->>UC: hikerId
```

### 5.3 S'inscrire à une randonnée

#### Niveau 1

```mermaid
sequenceDiagram
    actor R as Randonneur
    participant UC as SignUpForHikeImpl
    participant HF as HikeFacade
    participant KF as HikerFacade
    participant RF as RegistrationFacade
    participant NF as NotificationFacade
    R->>UC: execute(SignUpForHikeRequest)
    UC->>HF: getHike(hikeId)
    HF-->>UC: HikeDetails
    UC->>KF: hasActiveMembership(hikerId)
    UC->>HF: isRegistrationOpen(hikeId, now)
    UC->>KF: canJoinHike(hikerId, difficulty)
    UC->>RF: hasActiveRegistration(hikeId, hikerId)
    Note over UC: Si une vérification échoue, retourne null.
    UC->>HF: takePlace(hikeId, hikerId, now)
    HF-->>UC: placeAvailable
    UC->>RF: signUp(hikeId, hikerId, placeAvailable, now)
    RF-->>UC: SignUpResult
    UC->>KF: getEmail(hikerId)
    alt inscription confirmée
        UC->>NF: notify(email, confirmation)
    else liste d'attente
        UC->>NF: notify(email, position sur la liste)
    end
    UC-->>R: registrationId
```

#### Niveau 2

```mermaid
sequenceDiagram
    participant UC as SignUpForHikeImpl
    participant HF as HikeFacadeImpl
    participant HR as HikeRepository
    participant H as Hike
    participant RF as RegistrationFacadeImpl
    participant Fa as RegistrationFactory
    participant RR as RegistrationRepository
    participant EE as DomainEventEmitter
    UC->>HF: takePlace(hikeId, hikerId, now)
    HF->>HR: findById(hikeId)
    HR-->>HF: hike
    HF->>H: takePlace(hikerId, now)
    alt une place est disponible
        H->>H: capacity = capacity.takeOne()
        opt dernière place prise
            H->>H: transition vers FULL
        end
        H-->>HF: true
        HF->>HR: save(hike)
        opt la randonnée est devenue complète
            HF->>EE: emit(HikeBecameFull)
        end
        HF-->>UC: true
    else la randonnée est complète
        H-->>HF: false
        HF-->>UC: false
    end
    UC->>RF: signUp(hikeId, hikerId, placeAvailable, now)
    alt placeAvailable
        RF->>Fa: createRegistration(hikeId, hikerId, CONFIRMED, now)
        Fa-->>RF: registration
        RF->>RR: save(registration)
        RF->>EE: emit(RegistrationConfirmed)
    else liste d'attente
        RF->>Fa: createRegistration(hikeId, hikerId, WAITLISTED, now)
        Fa-->>RF: registration
        RF->>RR: save(registration)
        RF->>RR: findByHikeId(hikeId)
        RR-->>RF: inscriptions (position = rang dans la liste d'attente)
        RF->>EE: emit(HikerWaitlisted)
    end
    RF-->>UC: SignUpResult
    Note over UC,EE: L'envoi du courriel suit la réalisation 5.0.
```

### 5.4 Annuler une inscription

#### Niveau 1

```mermaid
sequenceDiagram
    actor R as Randonneur
    participant UC as CancelSignUpImpl
    participant HF as HikeFacade
    participant RF as RegistrationFacade
    participant KF as HikerFacade
    participant NF as NotificationFacade
    R->>UC: execute(CancelSignUpRequest)
    UC->>HF: getHike(hikeId)
    UC->>HF: isRegistrationOpen(hikeId, now)
    Note over UC: Après la date limite, retourne false.
    UC->>RF: cancelRegistration(hikeId, hikerId)
    RF-->>UC: statut précédent
    opt l'inscription annulée était confirmée
        UC->>RF: promoteFirstWaitlisted(hikeId)
        alt un randonneur est promu
            RF-->>UC: promotedHikerId
            UC->>KF: getEmail(promotedHikerId)
            UC->>NF: notify(email, place obtenue)
        else liste d'attente vide
            RF-->>UC: null
            UC->>HF: releasePlace(hikeId, hikerId, now)
        end
    end
    UC-->>R: true
```

#### Niveau 2

```mermaid
sequenceDiagram
    participant UC as CancelSignUpImpl
    participant RF as RegistrationFacadeImpl
    participant RR as RegistrationRepository
    participant Reg as Registration
    participant HF as HikeFacadeImpl
    participant HR as HikeRepository
    participant H as Hike
    participant EE as DomainEventEmitter
    UC->>RF: cancelRegistration(hikeId, hikerId)
    RF->>RR: findByHikeId(hikeId)
    RR-->>RF: inscriptions
    RF->>Reg: cancel()
    RF->>RR: save(registration)
    RF->>EE: emit(RegistrationCancelled)
    RF-->>UC: statut précédent
    UC->>RF: promoteFirstWaitlisted(hikeId)
    RF->>RR: findByHikeId(hikeId)
    RR-->>RF: inscriptions
    alt la liste d'attente n'est pas vide
        RF->>Reg: promote() sur la première inscription en attente
        RF->>RR: save(registration)
        RF->>EE: emit(WaitlistedHikerPromoted)
        RF-->>UC: promotedHikerId
    else liste d'attente vide
        RF-->>UC: null
        UC->>HF: releasePlace(hikeId, hikerId, now)
        HF->>HR: findById(hikeId)
        HR-->>HF: hike
        HF->>H: releasePlace(hikerId, now)
        H->>H: capacity = capacity.releaseOne()
        opt la randonnée était complète
            H->>H: transition vers OPEN
        end
        HF->>HR: save(hike)
        opt la randonnée était complète
            HF->>EE: emit(HikeReopened)
        end
    end
```

### 5.5 Mettre à jour un randonneur

#### Niveau 1

```mermaid
sequenceDiagram
    actor A as Randonneur ou administrateur
    participant UC as UpdateHikerImpl
    participant KF as HikerFacade
    participant AS as AuthorizationService
    A->>UC: execute(UpdateHikerRequest)
    UC->>KF: exists(hikerId)
    opt renseignements personnels modifiés
        UC->>UC: vérifier actorId == hikerId
    end
    opt statut d'adhésion ou certification modifiés
        UC->>AS: isAdministrator(actorId)
        AS-->>UC: Boolean
    end
    Note over UC: Sans autorisation, retourne false.
    UC->>KF: updateHiker(hikerId, HikerUpdate)
    KF-->>UC: Boolean
    UC-->>A: Boolean
```

#### Niveau 2

```mermaid
sequenceDiagram
    participant UC as UpdateHikerImpl
    participant KF as HikerFacadeImpl
    participant KR as HikerRepository
    participant K as Hiker
    participant EE as DomainEventEmitter
    UC->>KF: updateHiker(hikerId, update)
    KF->>KR: findById(hikerId)
    KR-->>KF: hiker
    KF->>KF: valider toutes les modifications
    opt renseignements personnels
        KF->>K: updatePersonalInformation(update)
    end
    opt statut d'adhésion
        KF->>K: changeMembershipStatus(newStatus)
    end
    opt certification
        KF->>K: recordCertification(certification)
    end
    KF->>KR: save(hiker)
    opt renseignements personnels
        KF->>EE: emit(HikerPersonalInformationUpdated)
    end
    opt statut d'adhésion
        KF->>EE: emit(MembershipStatusChanged)
    end
    opt certification
        KF->>EE: emit(OrganizerCertificationRecorded)
    end
    KF-->>UC: true
```

### 5.6 Fermer une randonnée

#### Niveau 1

```mermaid
sequenceDiagram
    participant S as Système (déclencheur)
    participant UC as CloseHikeImpl
    participant HF as HikeFacade
    S->>UC: execute(CloseHikeRequest)
    UC->>HF: closeHike(hikeId, "SYSTEM", now)
    HF-->>UC: Boolean
    UC-->>S: Boolean
```

#### Niveau 2

```mermaid
sequenceDiagram
    participant UC as CloseHikeImpl
    participant HF as HikeFacadeImpl
    participant HR as HikeRepository
    participant H as Hike
    participant EE as DomainEventEmitter
    UC->>HF: closeHike(hikeId, "SYSTEM", now)
    HF->>HR: findById(hikeId)
    HR-->>HF: hike
    HF->>H: close("SYSTEM", now)
    alt ouverte ou complète, date limite atteinte
        H->>H: ajouter StatusTransition(statut, CLOSED, "SYSTEM", now)
        H-->>HF: true
        HF->>HR: save(hike)
        HF->>EE: emit(HikeClosed)
        HF-->>UC: true
    else annulée, déjà fermée ou date limite non atteinte
        H-->>HF: false
        HF-->>UC: false
    end
    Note over H: La capacité n'est pas modifiée par la fermeture.
```

### 5.7 Envoyer un rappel de randonnée

#### Niveau 1

```mermaid
sequenceDiagram
    participant S as Système (déclencheur)
    participant UC as SendHikeReminderImpl
    participant HF as HikeFacade
    participant RF as RegistrationFacade
    participant WS as WeatherService
    participant KF as HikerFacade
    participant NF as NotificationFacade
    S->>UC: execute(SendHikeReminderRequest)
    UC->>HF: getHike(hikeId)
    HF-->>UC: HikeDetails
    Note over UC: Randonnée annulée ou pas prévue demain : retourne false.
    UC->>RF: getConfirmedHikerIds(hikeId)
    RF-->>UC: randonneurs confirmés
    UC->>WS: getForecast(startingPoint, date)
    alt pluie ou neige prévue
        WS-->>UC: prévisions
        UC->>UC: ajouter l'avertissement météo
    else service météo indisponible ou temps sec
        UC->>UC: aucun avertissement
    end
    loop chaque randonneur confirmé
        UC->>KF: getEmail(hikerId)
        UC->>NF: notify(email, date, heure, sentier, point de départ)
    end
    UC-->>S: true
```

#### Niveau 2

```mermaid
sequenceDiagram
    participant UC as SendHikeReminderImpl
    participant HF as HikeFacadeImpl
    participant HR as HikeRepository
    participant RF as RegistrationFacadeImpl
    participant RR as RegistrationRepository
    participant KF as HikerFacadeImpl
    participant KR as HikerRepository
    UC->>HF: getHike(hikeId)
    HF->>HR: findById(hikeId)
    HR-->>HF: hike
    HF-->>UC: HikeDetails
    UC->>RF: getConfirmedHikerIds(hikeId)
    RF->>RR: findByHikeId(hikeId)
    RR-->>RF: inscriptions
    RF->>RF: garder les inscriptions CONFIRMED
    RF-->>UC: ids des randonneurs
    loop chaque randonneur confirmé
        UC->>KF: getEmail(hikerId)
        KF->>KR: findById(hikerId)
        KR-->>KF: hiker
        KF-->>UC: email
    end
    Note over UC,KR: La randonnée et les inscriptions ne changent pas. Chaque envoi suit la réalisation 5.0 et émet NotificationSent ou NotificationRetainedForRetry.
```

### 5.8 Créer une randonnée

#### Niveau 1

```mermaid
sequenceDiagram
    actor O as Organisateur
    participant UC as CreateHikeImpl
    participant TF as TrailFacade
    participant KF as HikerFacade
    participant HF as HikeFacade
    O->>UC: execute(CreateHikeRequest)
    UC->>TF: getTrail(trailId)
    TF-->>UC: TrailInfo
    UC->>TF: isHikeAllowed(trailId, date)
    TF-->>UC: Boolean
    Note over UC,TF: Sentier inconnu, non permis, hors saison ou données de la CCN indisponibles : retourne null.
    UC->>KF: canLeadHike(organizerId, date, difficulty)
    KF-->>UC: Boolean
    Note over UC,KF: Certification expirée ou niveau insuffisant : retourne null.
    UC->>HF: createHike(HikeCreationData, now)
    HF-->>UC: hikeId
    UC-->>O: hikeId
```

#### Niveau 2

```mermaid
sequenceDiagram
    participant UC as CreateHikeImpl
    participant TF as TrailFacadeImpl
    participant TR as TrailRepository
    participant T as Trail
    participant KF as HikerFacadeImpl
    participant KR as HikerRepository
    participant K as Hiker
    participant HF as HikeFacadeImpl
    participant P as HikeCreationPolicy
    participant Fa as HikeFactory
    participant HR as HikeRepository
    participant EE as DomainEventEmitter
    UC->>TF: isHikeAllowed(trailId, date)
    TF->>TR: findById(trailId)
    TR-->>TF: trail
    TF->>T: allowsHikeOn(date)
    T-->>TF: true
    TF-->>UC: true
    UC->>KF: canLeadHike(organizerId, date, difficulty)
    KF->>KR: findById(organizerId)
    KR-->>KF: hiker
    KF->>K: canLead(date, difficulty)
    K-->>KF: true
    KF-->>UC: true
    UC->>HF: createHike(data, now)
    HF->>P: isSatisfiedBy(data, now)
    P-->>HF: true
    HF->>Fa: createHike(data, now)
    Fa-->>HF: hike (statut OPEN, identifiant unique)
    HF->>HR: save(hike)
    HF->>EE: emit(HikeCreated)
    HF-->>UC: hikeId
```

### 5.9 Annuler une randonnée

#### Niveau 1

```mermaid
sequenceDiagram
    actor A as Organisateur ou administrateur
    participant UC as CancelHikeImpl
    participant HF as HikeFacade
    participant AS as AuthorizationService
    participant RF as RegistrationFacade
    participant KF as HikerFacade
    participant NF as NotificationFacade
    A->>UC: execute(CancelHikeRequest)
    UC->>HF: getHike(hikeId)
    HF-->>UC: HikeDetails
    opt l'acteur n'est pas l'organisateur de la randonnée
        UC->>AS: isAdministrator(actorId)
        AS-->>UC: Boolean
    end
    Note over UC: Sans autorisation, retourne false.
    UC->>HF: cancelHike(hikeId, actorId, reason, now)
    HF-->>UC: true
    UC->>RF: cancelAllForHike(hikeId)
    RF-->>UC: randonneurs concernés
    loop chaque randonneur concerné
        UC->>KF: getEmail(hikerId)
        UC->>NF: notify(email, motif de l'annulation)
    end
    UC-->>A: true
```

#### Niveau 2

```mermaid
sequenceDiagram
    participant UC as CancelHikeImpl
    participant HF as HikeFacadeImpl
    participant HR as HikeRepository
    participant H as Hike
    participant RF as RegistrationFacadeImpl
    participant RR as RegistrationRepository
    participant Reg as Registration
    participant EE as DomainEventEmitter
    UC->>HF: cancelHike(hikeId, actorId, reason, now)
    HF->>HR: findById(hikeId)
    HR-->>HF: hike
    HF->>H: cancel(actorId, reason, now)
    H->>H: conserver le motif, transition vers CANCELLED
    H-->>HF: true
    HF->>HR: save(hike)
    HF->>EE: emit(HikeCancelled)
    HF-->>UC: true
    UC->>RF: cancelAllForHike(hikeId)
    RF->>RR: findByHikeId(hikeId)
    RR-->>RF: inscriptions
    loop chaque inscription confirmée ou en attente
        RF->>Reg: cancel()
        RF->>RR: save(registration)
        RF->>EE: emit(RegistrationCancelled)
    end
    RF-->>UC: ids des randonneurs concernés
    Note over UC,EE: Chaque avis suit la réalisation 5.0. Si le service de courriel est indisponible, l'annulation reste en vigueur.
```

## 6. Déclaration d'utilisation de l'IA générative

L'énoncé du livrable indique que les outils d'IA générative ne sont pas permis pour la conception. Nous déclarons ici, en toute transparence, qu'un outil d'IA générative a été utilisé pour la conception et pour l'implémentation. _[Préciser ici l'autorisation donnée par le professeur.]_

| Outil (nom et version) | Parties | Ce qui a été demandé | Comment le résultat a été vérifié |
|---|---|---|---|
| Claude (modèle Fable 5.2), Anthropic | **Conception :** décisions de conception (section 3), modèle du domaine (section 4), réalisations de cas d'utilisation (section 5) | Produire la conception tactique à partir du livrable 1, de ses contrats Cucumber et de ses interfaces de commande | _[à compléter par l'équipe : relecture, comparaison avec la solution de référence, corrections apportées]_ |
| Claude (modèle Fable 5.2), Anthropic | **Code :** modèle du domaine (`domain`), services (`application.services`), réalisations (`application.usecases.implementation`), définitions d'étapes et stubs (`src/test`), dépendances Cucumber de `build.gradle.kts` | Implémenter la conception et rendre les contrats exécutables | Par l'outil : compilation avec le compilateur Kotlin 2.1.21 et exécution des 31 scénarios par un exécuteur local de remplacement (sans Gradle ni Cucumber). Par l'équipe : _[à compléter : exécution de `./gradlew test`, relecture du code]_ |
| Claude (modèle Fable 5.2), Anthropic | **Bonus :** `.github/workflows/contracts.yml` | Créer un workflow à déclenchement manuel qui exécute les contrats | _[à compléter par l'équipe : exécutions dans l'onglet Actions]_ |

## 7. Intégration continue (bonus)

- Exécution où tous les tests réussissent : https://github.com/Bwenkayembe/Livrable2Domaine/actions/runs/46989512431

## 8. Références

1. Kalala, K. (2026). _SEG 3502 : Automne 2026, projet, livrable 2 : Domaine_. Université d'Ottawa.
2. Kalala, K. (2026). _Système de gestion des événements de randonnée du Cairn (CAR-HMS) : Document des exigences initiales (CAR-Req-01)_. Université d'Ottawa.
3. Kayembe Entus, B., et McFarlane, D. C. (2026). _SEG 3502, livrable 1 : Domaine initial_. Université d'Ottawa.
4. SEG3102-Fall2026. _auction-system-tutorials_, branche `uc_realization`. https://github.com/SEG3102-Fall2026/auction-system-tutorials
5. Evans, E. (2003). _Domain-Driven Design: Tackling Complexity in the Heart of Software_. Addison-Wesley.
6. LLM Guidelines. _Declare usage_. https://llm-guidelines.org/guidelines/declare-usage/
7. Mermaid. _Documentation des diagrammes de classes et de séquence_. https://mermaid.js.org/
