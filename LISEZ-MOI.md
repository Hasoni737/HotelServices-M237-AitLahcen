# HôtelServices — TP1

Projet pédagogique Java/Maven pour le module M237 — Qualité logicielle et méthodes agiles.

## Objectif

Le projet sert à exécuter des tests déjà écrits, puis à examiner des rapports Checkstyle et JaCoCo. Pendant ce TP, ne modifiez ni le code de production ni les tests. Aucun objectif de 100 % de couverture n’est fixé.

## Prérequis

- JDK 17 ;
- Maven 3.8 ou supérieur ;
- un environnement de développement Java au choix ;
- un navigateur pour ouvrir les rapports HTML.

Une connexion Internet est nécessaire lors de la première exécution pour télécharger les dépendances Maven.

## Commandes du TP

Ouvrez un terminal dans le dossier qui contient `pom.xml`.

```bash
java -version
mvn -version
mvn clean test
mvn checkstyle:checkstyle
mvn jacoco:report
```

Vous pouvez aussi produire les tests et le rapport JaCoCo avec :

```bash
mvn clean verify
```

## Rapports à ouvrir

- Checkstyle : `target/site/checkstyle.html` ;
- résultat XML Checkstyle, selon l’exécution : `target/checkstyle-result.xml` ;
- JaCoCo : `target/site/jacoco/index.html` ;
- rapport XML JaCoCo : `target/site/jacoco/jacoco.xml`.

Les valeurs affichées dépendent du code et des tests réellement exécutés. Ne recopiez aucune valeur d’un exemple pédagogique dans vos résultats réels.

## Structure du projet

```text
HotelServices_TP1/
├── pom.xml
├── config/checkstyle/checkstyle.xml
├── src/main/java/ma/est/hotelservices/
│   ├── modele/
│   └── service/
└── src/test/java/ma/est/hotelservices/service/
```

Classes principales :

- `RechercheService` : recherche les chambres disponibles ;
- `DisponibiliteService` : vérifie les dates, la capacité et les conflits ;
- `ReservationService` : gère en mémoire réservation, consultation et annulation ;
- `NotificationService` : conserve des notifications simulées en mémoire.

## Choix pédagogiques et limites

- Les tests fournis contiennent des assertions et ne doivent pas être modifiés.
- Certaines branches restent volontairement non couvertes afin de préparer leur analyse.
- Quelques écarts de style sont volontairement présents pour l’exercice Checkstyle ; ils ne prouvent pas un dysfonctionnement.
- La règle de complexité Checkstyle est configurée, mais sa convention peut différer du calcul manuel du cours.
- Aucune base de données partagée, aucun paiement et aucun service externe ne sont utilisés.
- Les notifications restent locales et simulées.
- Utilisez uniquement les comptes génériques présents dans les tests, sans données personnelles ni secrets.
- SonarQube est présenté uniquement dans la démonstration locale de l’enseignant ; aucune installation étudiante n’est nécessaire.

Pour toute observation de la démonstration, utilisez la mention :

> Observation issue de la démonstration SonarQube de l’enseignant.
