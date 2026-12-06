
# Projet Conception

# Balade dans un labyrinthe

## Jeu d'aventure et d'exploration multi-niveaux

Ce projet est réalisé dans le cadre du cours d'**Analyse et Conception de Logiciels (ACL)**. Il consiste à concevoir et à développer un jeu vidéo d'aventure en Java, dans lequel le joueur incarne un héros chargé de traverser un labyrinthe composé de quatre chambres thématiques afin de retrouver et de libérer une princesse kidnappée par un chevalier.

Chaque chambre constitue une étape de l'aventure et possède son propre environnement, ses obstacles, ses monstres et une mission spécifique que le héros doit accomplir pour poursuivre son parcours.

Les quatre chambres sont organisées autour des thèmes suivants :

- **Chambre 1 — La forêt :** explorer la forêt et détruire les obstacles nécessaires pour atteindre la zone de questionnaire. Le héros doit réussir un questionnaire de mathématiques pour obtenir la clé et poursuivre son aventure.
- **Chambre 2 — Le territoire des zombies :** éliminer dix zombies, puis répondre correctement à un questionnaire de culture générale pour débloquer la porte de sortie.
- **Chambre 3 — Le volcan :** collecter cinq cristaux rouges tout en évitant les pièges et les ressources empoisonnées. Une fois la mission accomplie, le héros doit réussir un questionnaire portant sur le cours d'ACL.
- **Chambre 4 — Le sommet enneigé :** affronter plusieurs groupes de monstres de difficultés différentes, vaincre le chevalier et libérer la princesse pour terminer le jeu.

Tout au long de son parcours, le héros doit également gérer ses points de vie, combattre les monstres et éviter les dangers présents dans les chambres. Il dispose de quatre cœurs représentant ses points de vie. Les pièges et les attaques des monstres peuvent lui faire perdre des cœurs et, lorsqu'il les perd tous, il retourne dans la chambre précédente.

Le jeu propose également un système de collecte de ressources, comprenant notamment des cristaux, des armes et des potions. Certaines ressources sont intégrées à la progression et à l'environnement, tandis que leur utilisation dans les mécaniques de jeu reste susceptible d'être enrichie.

L'objectif final est de mener le héros jusqu'au sommet enneigé, de vaincre le chevalier et de libérer la princesse. La réussite de cette mission est matérialisée par l'affichage d'un écran de victoire.

Le développement du jeu a été organisé en quatre sprints successifs, permettant de construire progressivement une première version jouable, puis d'enrichir les mécaniques de déplacement, d'exploration, de progression, de combat et de gestion des personnages.

---

## Aperçu des versions de l'application

### Version 1 — Sprint 1

La première version constitue une base graphique et fonctionnelle du jeu. Elle repose sur un labyrinthe fixe dans lequel le héros est représenté par un carré coloré.

Le joueur peut déplacer le héros à l'aide des quatre flèches du clavier. Les déplacements prennent en compte les murs et les limites du labyrinthe afin d'empêcher les passages interdits.

Cette première version a permis de mettre en place les bases du jeu et d'intégrer le moteur graphique fourni dans le cadre du cours.

![Version 1 du jeu](Images/Version1Jeu.jpg)

### Version 2 — Sprint 2

La deuxième version apporte une évolution de l'interface et des mécaniques d'exploration.

Elle introduit notamment :

- L'intégration d'un sprite pour représenter le héros.
- La possibilité d'explorer plusieurs chambres.
- La gestion des déplacements et des collisions avec les murs et les obstacles.
- L'intégration des portes permettant de passer d'une chambre à une autre.
- L'affichage des monstres et des différentes ressources dans les chambres.

Cette version permet ainsi de passer d'un labyrinthe fixe à un environnement d'exploration composé de plusieurs chambres.

[Voir la démonstration du jeu — Sprint 2](Videos/Video_Demo_Sprint2.mp4)

### Version 3 — Sprint 3

La troisième version enrichit le jeu avec l'introduction des quatre chambres thématiques et de nouvelles mécaniques liées à la progression du héros.

Les principales évolutions sont :

- La création d'environnements graphiques distincts pour les quatre chambres : forêt, territoire des zombies, volcan et sommet enneigé.
- L'intégration des questionnaires portant sur les mathématiques, la culture générale et le cours d'ACL.
- La vérification des réponses et la gestion de la progression du joueur.
- L'attribution des clés et la gestion des portes de sortie.
- L'intégration de nouvelles ressources et de leurs mécanismes de collecte.
- L'amélioration du comportement des monstres, avec leurs déplacements et la détection du héros.
- L'introduction des premières mécaniques de combat et de gestion des ressources.

Cette version constitue une étape importante dans la transformation du jeu en une véritable aventure à objectifs multiples.

[Voir la démonstration du jeu — Sprint 3](Videos/Video_Demo_Sprint3.mp4)

### Version finale — Sprint 4

La quatrième version apporte les principales fonctionnalités nécessaires à la finalisation du jeu.

Elle intègre notamment :

- La mise en place des missions spécifiques aux quatre chambres et la vérification automatique de leurs conditions de réussite.
- L'intégration des missions au système de progression, des questionnaires et du déblocage des portes.
- La gestion des combats et des points de vie des monstres selon leur difficulté.
- La gestion des attaques des monstres contre le héros et des dégâts reçus.
- L'affichage des quatre cœurs et la gestion de la perte de points de vie.
- L'intégration des pièges dans la chambre volcanique et de leurs conséquences sur la progression.
- Le retour à la chambre précédente lorsque le héros perd tous ses cœurs, tout en conservant la mission déjà accomplie dans cette chambre. Le questionnaire doit cependant être repassé pour poursuivre l'aventure.
- L'organisation du combat final en plusieurs vagues de monstres, suivies de l'affrontement contre le chevalier.
- L'intégration graphique des sprites des monstres et de la princesse.
- La création d'un écran de victoire affiché après la libération de la princesse.

Cette version représente l'aboutissement du développement réalisé pendant les quatre sprints et propose un parcours complet reposant sur l'exploration, les missions, les questionnaires et les combats.

[Voir la démonstration du jeu — Sprint 4](Videos/Video_Demo_Sprint4.mp4)
---

## Crédits graphiques

Les sprites et certains éléments graphiques utilisés dans le jeu, notamment des ressources et des éléments de décor, proviennent de la bibliothèque de ressources graphiques **CraftPix**.

Site web : https://craftpix.net/

---

## Technologies utilisées

- **Java** : développement de l'application.
- **Apache Maven** : compilation, gestion des dépendances et exécution du projet.
- **JUnit** : tests unitaires.
- **Git** : gestion de versions et travail collaboratif.

---

## Architecture du projet

Le projet suit la structure standard Maven.

- `src/main/java` : code source de l'application.
- `src/test/java` : tests unitaires.
- `pom.xml` : configuration Maven et gestion des dépendances.
- `.gitignore` : fichiers et dossiers exclus du suivi Git.

---

## Prérequis

- Un JDK compatible avec le projet.
- Apache Maven.

Vérifiez leur installation :

```sh
java -version
mvn -version
```

---

## Exécution des tests

Depuis la racine du projet, exécutez :

```sh
mvn test
```
Ou des tests individuels 
```sh
mvn -Dtest=TestProgression test
mvn -Dtest=HerosTest test
mvn -Dtest=LabyrintheTest test
mvn -Dtest=MonstretTest test
mvn -Dtest=CombatTest test

```

Cette commande compile le projet et exécute les tests unitaires.

---

## Lancement de l'application

Pour lancer l'application graphique, exécutez :

```sh
mvn compile
mvn exec:java
```

Cette commande démarre le jeu du labyrinthe.
