# Sprint 4 Rétrospective

## Objectif du sprint

Le Sprint 4 constitue le dernier sprint du projet « Balade dans un labyrinthe ». Son objectif était de finaliser les fonctionnalités du jeu d'aventure et d'assurer leur intégration afin d'obtenir une version complète et jouable.

Le travail devait principalement porter sur la finalisation des missions des quatre chambres, l'intégration du système de combat, la gestion des points de vie et des pièges, l'amélioration graphique des personnages ainsi que la mise en place d'une condition de victoire finale.

Ce sprint devait également permettre de vérifier la cohérence entre les différentes mécaniques développées depuis le début du projet et de corriger les anomalies rencontrées lors de leur intégration.

## Résultats obtenus

À la fin du Sprint 4, les fonctionnalités suivantes ont été développées :

| Fonctionnalités prévues | État |
|---|---|
| Missions spécifiques aux quatre chambres | Validé |
| Vérification des conditions de réussite des missions | Validé |
| Intégration des missions au système de progression | Validé |
| Gestion des questionnaires et des conditions d'accès aux portes | Validé |
| Système de combat entre le héros et les monstres | Validé |
| Gestion des points de vie des monstres selon leur difficulté | Validé |
| Attaques des monstres et dégâts infligés au héros | Validé |
| Gestion des points de vie du héros et affichage des cœurs | Validé |
| Détection des pièges et gestion de leurs effets | Validé |
| Retour à la chambre précédente après la perte de tous les cœurs | Validé |
| Apparition successive des groupes de monstres dans la chambre finale | Validé |
| Intégration des sprites des monstres et de la princesse | Validé |
| Affichage de la princesse dans la chambre finale | Validé |
| Affichage de l'écran de victoire après la libération de la princesse | Validé |
| Collecte et gestion des ressources dans l'inventaire | Partiellement validé |
| Utilisation des ressources collectées pendant la partie | Non validé |
| Tests fonctionnels et validation globale | À compléter /  validé |

## Points positifs

- La finalisation des missions permet désormais de donner un objectif précis à chacune des quatre chambres et de structurer la progression du joueur.
- L'intégration des missions au système de progression permet de relier les objectifs des chambres aux questionnaires, à l'attribution des clés et au déblocage des portes.
- Le système de combat a été complété avec des points de vie adaptés à la difficulté des monstres : 2 points de vie pour les zombies et les monstres faciles, 4 pour les monstres intermédiaires, 6 pour les monstres difficiles et 10 pour le chevalier.
- Les attaques des monstres ont été intégrées à la gestion des vies du héros. Celui-ci perd un cœur après avoir reçu quatre attaques, quel que soit le type de monstre.
- La gestion des points de vie du héros et l'affichage des cœurs permettent au joueur de suivre son état pendant la partie.
- Les pièges et les ressources dangereuses introduisent des risques supplémentaires lors de l'exploration, notamment dans la chambre volcanique.
- Le retour à la chambre précédente après la perte de tous les cœurs permet de gérer les conséquences de la défaite du héros.
- La chambre finale a été enrichie par un système de combat organisé en vagues successives, suivi de l'affrontement contre le chevalier.
- L'intégration du sprite de la princesse et son positionnement dans la dernière chambre permettent de concrétiser l'objectif final du jeu.
- L'écran de victoire constitue une véritable condition de fin de partie et permet de signaler la réussite du joueur.
- La collaboration entre les membres de l'équipe et la fusion des différentes parties du projet ont permis de réunir les fonctionnalités développées au cours des différents sprints.

## Points à améliorer

- Finaliser l'utilisation des ressources collectées. Bien que les clés, les potions et les armes puissent être présentes dans les chambres et certaines collectées, leurs effets ne sont pas tous exploités pendant la partie.
- Permettre l'utilisation des potions collectées afin de restaurer les points de vie du héros.
- Exploiter les clés comme de véritables ressources permettant d'ouvrir les portes, conformément aux règles de progression initialement définies.
- Donner une utilité concrète aux autres ressources collectées, notamment les armes, afin qu'elles puissent influencer les interactions et les combats.
- Prévoir davantage de temps pour les tests complets du jeu, depuis la première chambre jusqu'à la libération de la princesse.
- Anticiper les problèmes d'intégration entre les différentes classes et vérifier plus régulièrement la compatibilité des modifications apportées par les membres de l'équipe.
- Définir plus tôt les comportements attendus dans certaines situations particulières, notamment après la mort du héros ou lorsqu'il revient dans une chambre précédente.
- Améliorer la coordination entre les développements fonctionnels et graphiques afin de faciliter leur intégration.

## Décisions et enseignements pour la suite

Le Sprint 4 étant le dernier sprint du projet, aucune nouvelle itération n'est prévue dans le cadre du planning initial. Toutefois, plusieurs améliorations pourraient être envisagées dans une évolution future du jeu :

- Compléter l'exploitation des ressources en permettant au héros d'utiliser les potions pour récupérer des cœurs.
- Finaliser l'utilisation des clés pour ouvrir les portes et exploiter les armes collectées pendant les combats.
- Renforcer les tests de bout en bout afin de vérifier toutes les possibilités de progression et les situations particulières.
- Améliorer l'équilibrage des combats et des ressources pour rendre la difficulté plus cohérente entre les chambres.
- Poursuivre l'amélioration graphique et l'animation des personnages.

## Conclusion

Le Sprint 4 a permis de franchir une étape importante dans la finalisation du jeu d'aventures pour sauver la princesse. Les missions, le système de combat, la gestion des vies, les pièges et les conditions de victoire ont été intégrés afin de proposer une aventure structurée autour de quatre chambres thématiques.

La chambre finale constitue notamment l'aboutissement du parcours du joueur, avec l'apparition progressive des groupes de monstres, le combat contre le chevalier et la libération de la princesse.

Cependant, certaines fonctionnalités restent incomplètes, en particulier l'exploitation des ressources collectées. Les potions ne permettent pas encore de restaurer les points de vie, les clés ne sont pas pleinement exploitées comme moyen alternatif d'ouverture des portes et certaines ressources restent sans effet concret.

Le Sprint 4 a donc permis d'aboutir à une version largement enrichie et jouable du jeu, tout en faisant apparaître des améliorations possibles pour une version ultérieure.