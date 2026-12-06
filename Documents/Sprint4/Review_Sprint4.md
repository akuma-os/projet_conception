# Sprint 4 Review

## Objectif du sprint

L'objectif du Sprint 4 était de finaliser le jeu d'aventures en intégrant les fonctionnalités qui n'avaient pas été achevées lors des sprints précédents.

Le sprint devait aboutir à une version jouable permettant au héros de parcourir les quatre chambres, d'accomplir les missions associées, de combattre les monstres, de gérer ses points de vie et d'atteindre la chambre finale afin de libérer la princesse.

Une attention particulière devait également être portée à l'intégration graphique des personnages, à la cohérence du système de progression et à la validation du fonctionnement global du jeu.

## Fonctionnalités réalisées et validées

### 1. Gestion des missions et de la progression

Chaque chambre dispose d'une mission spécifique que le héros doit accomplir avant de pouvoir accéder à la zone de questionnaire. Une fois la mission terminée, la porte de transition entre les chambres et la zone de questionnaire deviennent accessible. Le héros doit ensuite répondre correctement au questionnaire correspondant au thème de la chambre pour obtenir la clé et débloquer la porte de sortie.

- **Première chambre – Forêt :** le héros doit détruire les obstacles nécessaires pour atteindre une case adjacente à la zone de questionnaire. Une fois cette condition remplie, la porte apparaît et le questionnaire portant sur les opérations mathématiques, peut être déclenché.
- **Deuxième chambre – Zombies :** le héros doit éliminer dix zombies. Après avoir atteint cet objectif, la porte devient accessible. Le héros doit alors réussir le questionnaire de culture générale pour l'ouvrir et poursuivre son aventure.
- **Troisième chambre – Volcan :** le héros doit collecter cinq cristaux rouges tout en évitant les pièges de l'environnement. Lorsque les cinq cristaux sont réunis, la porte apparaît. Le questionnaire porte sur le cours ACL et doit être réussi pour débloquer la porte et ainsi la suite du parcours.
- **Quatrième chambre – Sommet enneigé :** le héros doit éliminer les différents groupes de monstres, vaincre le chevalier et libérer la princesse afin de terminer l'aventure.

**Gestion de la progression :** les conditions de réussite des missions sont vérifiées automatiquement au cours de la partie. Leur intégration au gestionnaire de progression permet de contrôler l'accès aux questionnaires, l'attribution des clés et l'ouverture des portes entre les chambres.

### 2. Gestion des pièges, des vies et du retour à la chambre précédente

La gestion des pièges et des points de vie intervient notamment dans la chambre volcanique, où le héros doit faire attention aux cases dangereuses et aux ressources empoisonnées.

- **Cases trous :** lorsque le héros tombe dans un trou, il perd un cœur et revient à la position initiale de la chambre volcanique, en coordonnées (1,1).
- **Potions empoisonnées :** lorsqu'il collecte une potion empoisonnée, il perd un cristal rouge déjà collecté. S'il ne possède aucun cristal, il perd un cœur à la place.
- **Perte de tous les cœurs :** lorsque le héros perd ses quatre cœurs, il est renvoyé vers la chambre précédente et son état de santé est réinitialisé.

**Reprise de la progression après un retour en arrière :** lorsqu'il revient dans la chambre précédente après avoir perdu tous ses cœurs, le héros conserve la mission déjà accomplie dans cette chambre. Il n'a donc pas besoin de recommencer cette mission. En revanche, il doit repasser le questionnaire pour pouvoir obtenir à nouveau la clé et accéder à la chambre suivante. Cette règle permet de conserver une partie de la progression tout en imposant au joueur de repasser par l'étape du questionnaire.

### 3. Système de combat et gestion des monstres

- **Points de vie des monstres :** définition de la résistance de chaque type de monstre en fonction de sa difficulté :
  - Zombies : 2 points de vie.
  - Monstres faciles : 2 points de vie.
  - Monstres intermédiaires : 4 points de vie.
  - Monstres difficiles : 6 points de vie.
  - Chevalier : 10 points de vie.
- **Attaques du héros :** gestion des attaques contre les monstres et de leur élimination lorsque leurs points de vie atteignent zéro.
- **Attaques des monstres :** intégration des attaques des monstres contre le héros.
- **Gestion des dégâts :** le héros perd un cœur après avoir reçu quatre attaques, indépendamment du type de monstre.
- **Combat final :** organisation de l'apparition des monstres de la dernière chambre en vagues successives avant l'affrontement contre le chevalier.

### 4. Gestion des vies et des pièges

- **Affichage des points de vie :** intégration de quatre cœurs représentant les vies du héros et actualisation de leur affichage pendant la partie.
- **Gestion des dégâts :** prise en compte des attaques des monstres et des effets des pièges sur les points de vie.
- **Détection des pièges :** intégration des cases dangereuses dans la chambre volcanique et gestion de leurs conséquences lorsque le héros tombe dedans.
- **Mort du héros :** gestion du retour à la chambre précédente lorsque tous les cœurs sont perdus, avec réinitialisation de son état de santé.

### 5. Intégration graphique des personnages

- **Sprites des monstres :** amélioration de leur représentation graphique grâce à l'intégration de sprites.
- **Sprite de la princesse :** ajout d'une représentation graphique spécifique pour la princesse.
- **Positionnement :** placement de la princesse dans une case définie de la chambre finale.
- **Affichage des personnages :** intégration des personnages dans les environnements des différentes chambres.

### 6. Finalisation de la chambre finale

- **Apparition progressive des monstres :** organisation des combats en plusieurs vagues selon le niveau de difficulté des monstres.
- **Combat contre le chevalier :** intégration du dernier affrontement, qui constitue l'objectif final du système de combat.
- **Libération de la princesse :** prise en compte de sa libération comme condition nécessaire à la victoire.
- **Écran de victoire :** création d'une fenêtre de fin de partie affichant un message de félicitations ainsi que les sprites du héros et de la princesse.

## Fonctionnalités partiellement réalisées ou non finalisées

Certaines fonctionnalités prévues dans les backlogs précédents n'ont pas été complètement exploitées malgré la mise en place de leur collecte ou de leur représentation dans le jeu.

- **Utilisation des clés :** les clés peuvent être présentes parmi les ressources et intégrées à la logique de progression, mais leur exploitation comme moyen alternatif d'ouverture des portes, notamment en remplacement de la validation du questionnaire, n'est pas entièrement finalisée.
- **Utilisation des potions :** les potions peuvent être collectées, mais leur utilisation pour restaurer les points de vie du héros n'est pas opérationnelle.
- **Utilisation des armes :** les ressources de type arme ne sont pas encore pleinement exploitées dans les mécaniques de combat.
- **Exploitation générale de l'inventaire :** la collecte et le stockage de certaines ressources sont possibles, mais toutes ne disposent pas encore d'une fonctionnalité associée permettant au joueur de les utiliser.

## Bilan du sprint

Le Sprint 4 a permis de finaliser les principales mécaniques nécessaires au déroulement de l'aventure. Le joueur dispose désormais de missions propres aux quatre chambres, d'un système de combat prenant en compte la difficulté des monstres, d'une gestion des points de vie et de pièges ainsi que d'un objectif final clairement défini.

La dernière chambre représente l'aboutissement du parcours : le joueur doit affronter plusieurs groupes de monstres, vaincre le chevalier et libérer la princesse. L'affichage d'un écran de victoire permet de matérialiser la réussite de cette dernière mission.

Le travail réalisé au cours des différents sprints a ainsi permis de faire évoluer progressivement le jeu : d'une première version centrée sur les déplacements et les collisions, à une aventure comportant des chambres thématiques, des monstres, des ressources, des questionnaires, des missions et un système de combat.

Toutefois, le jeu ne tire pas encore pleinement parti de toutes les ressources mises à disposition du joueur. L'utilisation des potions, des armes et des clés constitue notamment une amélioration à envisager pour rendre l'inventaire plus fonctionnel et enrichir davantage les possibilités de jeu.

Le Sprint 4 a donc permis d'atteindre l'essentiel de l'objectif de finalisation du jeu, avec quelques fonctionnalités secondaires qui restent à approfondir dans une version ultérieure.