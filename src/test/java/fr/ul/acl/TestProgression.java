
package fr.ul.acl;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;

import engine.Cmd;
import fr.ul.acl.model.*;

public class TestProgression {

    private LabyrintheGame game;
    private Heros heros;
    private Labyrinthe labyrinthe;

    @Before
    public void setUp() {
        game = new LabyrintheGame();
        heros = game.getHeros();
        labyrinthe = game.getLabyrinthe();
    }

    @Test
    public void testInitialisationJeu() {
        assertEquals(1, heros.getX());
        assertEquals(1, heros.getY());
        assertEquals(4, heros.getHealth());
        assertFalse(game.isFinished());
    }

    @Test
    public void testMissionChambre0DestructionObstacles() {
        labyrinthe.changerChambre(0);

        Chambre chambre0 = labyrinthe.getChambreActuelle();

        assertTrue(chambre0.getMission() instanceof MissionDestructionObstacles);

        MissionDestructionObstacles mission =
                (MissionDestructionObstacles) chambre0.getMission();

        assertFalse(mission.estTerminee());

        ZoneQuestionnaire zone = chambre0.getZoneQuestionnaire();

        assertNotNull("La chambre 0 doit avoir une zone de questionnaire.", zone);

        // Placer le héros à côté de la zone du questionnaire
        heros.setPosition(zone.getX() - 1, zone.getY());

        game.evolve(Cmd.IDLE);

        assertTrue(
                "La mission de la chambre 0 doit être terminée à côté de la zone.",
                mission.estTerminee()
        );
    }

    
    @Test
    public void testMissionChambre1EliminationZombies() {
        labyrinthe.changerChambre(1);

        Chambre chambre1 = labyrinthe.getChambreActuelle();

        assertTrue(
                chambre1.getMission() instanceof MissionEliminationMonstres
        );

        MissionEliminationMonstres mission =
                (MissionEliminationMonstres) chambre1.getMission();

        assertFalse(mission.estTerminee());

        // Vérifier que la chambre contient exactement 10 zombies
        int nombreZombies = 0;

        for (Monstre monstre : chambre1.getMonstres()) {
            if (monstre instanceof Zombie) {
                nombreZombies++;
            }
        }

        assertEquals(
                "La chambre d'id 1 doit contenir exactement 10 zombies.",
                10,
                nombreZombies
        );

        // Éliminer les 10 zombies
        int zombiesTues = 0;

        for (Monstre monstre : chambre1.getMonstres()) {
            if (monstre instanceof Zombie && !monstre.estElimine()) {
                monstre.recevoirDegats(999);
                zombiesTues++;
            }
        }

        assertEquals(
                "Les 10 zombies doivent être éliminés.",
                10,
                zombiesTues
        );

        // Actualiser et vérifier la mission
        game.evolve(Cmd.IDLE);

        assertTrue(
                "La mission doit être terminée après élimination des 10 zombies.",
                mission.estTerminee()
        );
    }


    @Test
    public void testMissionChambre2CristauxEtPiegeTrou() {
        labyrinthe.changerChambre(2);

        Chambre chambre2 = labyrinthe.getChambreActuelle();

        assertTrue(chambre2.getMission() instanceof MissionVolcan);

        MissionVolcan mission = (MissionVolcan) chambre2.getMission();

        // Rechercher un trou dans la grille
        int trouX = -1;
        int trouY = -1;

        for (int y = 0; y < chambre2.getHauteur(); y++) {
            for (int x = 0; x < chambre2.getLargeur(); x++) {
                if (chambre2.getGrille()[y][x] == Chambre.TROU) {
                    trouX = x;
                    trouY = y;
                    break;
                }
            }

            if (trouX != -1) {
                break;
            }
        }

        assertTrue(
                "La chambre volcanique doit contenir au moins un trou.",
                trouX != -1
        );

        // Tester la chute dans un trou
        heros.setPosition(trouX, trouY);
        game.evolve(Cmd.IDLE);

        assertEquals("La chute doit retirer 1 PV.", 3, heros.getHealth());
        assertEquals("Le héros doit réapparaître en X=1.", 1, heros.getX());
        assertEquals("Le héros doit réapparaître en Y=1.", 1, heros.getY());

        // Tester la collecte de 5 cristaux
        for (int i = 0; i < 5; i++) {
            chambre2.getGrille()[2][2] = Chambre.CASE_LIBRE;

            chambre2.ajouterRessource(
                    new Ressource(TypeRessource.CRISTAL_ROUGE, 2, 2)
            );

            heros.setPosition(2, 2);
            game.evolve(Cmd.IDLE);
        }

        assertEquals(5, mission.getCristauxCollectes());

        assertTrue(
                "La mission volcanique doit être terminée après 5 cristaux.",
                mission.estTerminee()
        );
    }

    @Test
    public void testCollecteEtUtilisationPotionEtArme() {
        labyrinthe.changerChambre(0);

        Chambre chambre = labyrinthe.getChambreActuelle();

        // Faire perdre 1 PV au héros
        heros.recevoirDegats(1);

        assertEquals(3, heros.getHealth());

        // Placer et ramasser une potion
        chambre.getGrille()[2][2] = Chambre.CASE_LIBRE;

        chambre.ajouterRessource(
                new Ressource(TypeRessource.POTION, 2, 2)
        );

        heros.setPosition(2, 2);
        game.evolve(Cmd.IDLE);

        assertEquals(
                "La potion doit être ajoutée dans l'inventaire.",
                1,
                heros.getInventaire().getTailleInventaire()
        );

        assertEquals(
                TypeRessource.POTION,
                heros.getInventaire().getRessource(0)
        );

        // Utiliser la potion : restauration de 1 PV
        game.utiliserItem(0);

        assertEquals("La potion doit restaurer 1 PV.", 4, heros.getHealth());

        assertEquals(
                "La potion consommée doit être retirée de l'inventaire.",
                0,
                heros.getInventaire().getTailleInventaire()
        );

        // Placer et ramasser une arme
        chambre.getGrille()[2][3] = Chambre.CASE_LIBRE;

        chambre.ajouterRessource(
                new Ressource(TypeRessource.ARME, 2, 3)
        );

        heros.setPosition(2, 3);
        game.evolve(Cmd.IDLE);

        assertEquals(1, heros.getInventaire().getTailleInventaire());

        assertEquals(
                TypeRessource.ARME,
                heros.getInventaire().getRessource(0)
        );
    }

    @Test
    public void testQuestionnaireEtValidationProgression() {
        labyrinthe.changerChambre(0);

        Chambre chambre = labyrinthe.getChambreActuelle();

        // Simuler la fin de la mission
        game.simulerMissionTerminee();

        // Placer le héros dans la zone du questionnaire
        boolean positionTrouvee = false;

        for (int y = 0; y < labyrinthe.getHauteur() && !positionTrouvee; y++) {
            for (int x = 0; x < labyrinthe.getLargeur(); x++) {
                if (chambre.estDansZoneQuestionnaire(x, y)) {
                    heros.setPosition(x, y);
                    positionTrouvee = true;
                    break;
                }
            }
        }

        assertTrue(
                "Une position dans la zone du questionnaire doit exister.",
                positionTrouvee
        );

        game.evolve(Cmd.IDLE);

        Question premiereQuestion = game.getQuestionActuelle();

        assertNotNull(
                "Une question doit être chargée après l'entrée dans la zone.",
                premiereQuestion
        );

        // Une mauvaise réponse ne doit pas valider le questionnaire
        assertFalse(game.repondreQuestionnaire("REPONSE_FAUSSE_TEST"));
        assertFalse(game.estQuestionnaireReussi());

        // Répondre correctement aux questions
        int gardeFou = 0;

        while (!game.estQuestionnaireReussi()
                && game.getQuestionActuelle() != null
                && gardeFou < 10) {

            Question question = game.getQuestionActuelle();

            assertTrue(
                    "La bonne réponse doit être acceptée.",
                    game.repondreQuestionnaire(question.getBonneReponse())
            );

            gardeFou++;
        }

        assertTrue(
                "Le questionnaire doit être réussi après les bonnes réponses.",
                game.estQuestionnaireReussi()
        );

        game.terminerQuestionnaire();

        assertFalse(game.estQuestionnaireEnAttente());
    }

    @Test
    public void testMortHerosEtRetourChambrePrecedente() {
        labyrinthe.changerChambre(1);

        assertEquals(1, labyrinthe.getChambreActuelle().getId());

        // Provoquer la mort du héros
        heros.recevoirDegats(10);

        game.evolve(Cmd.IDLE);

        assertEquals(
                "Le héros mort en chambre 1 doit revenir en chambre 0.",
                0,
                labyrinthe.getChambreActuelle().getId()
        );

        assertEquals(
                "La vie du héros doit être restaurée à 4 PV.",
                4,
                heros.getHealth()
        );
    }
}
