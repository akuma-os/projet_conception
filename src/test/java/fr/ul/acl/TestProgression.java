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
        MissionDestructionObstacles mission = (MissionDestructionObstacles) chambre0.getMission();

        assertFalse(mission.estTerminee());

        // Placer le héros sur une case adjacente à la zone de questionnaire
        ZoneQuestionnaire zone = chambre0.getZoneQuestionnaire();
        assertNotNull("La chambre 0 doit avoir une zone de questionnaire.", zone);
        heros.setPosition(zone.getX() - 1, zone.getY());

        game.evolve(Cmd.IDLE);
        assertTrue("La mission de la chambre 0 doit être terminée à côté de la zone.", mission.estTerminee());
    }

    @Test
    public void testMissionChambre1EliminationZombies() {
        labyrinthe.changerChambre(1);
        Chambre chambre1 = labyrinthe.getChambreActuelle();
        assertTrue(chambre1.getMission() instanceof MissionEliminationMonstres);
        MissionEliminationMonstres mission = (MissionEliminationMonstres) chambre1.getMission();

        assertFalse(mission.estTerminee());

        // Éliminer 2 zombies dans la chambre 1
        int zombiesTues = 0;
        for (Monstre m : chambre1.getMonstres()) {
            if (m instanceof Zombie && zombiesTues < 2) {
                m.recevoirDegats(999);
                zombiesTues++;
            }
        }
        assertEquals("La chambre 1 doit contenir au moins 2 zombies.", 2, zombiesTues);

        game.evolve(Cmd.IDLE);
        assertTrue("La mission de la chambre 1 doit être terminée après 2 zombies éliminés.", mission.estTerminee());
    }

    @Test
    public void testMissionChambre2CristauxEtPiegeTrou() {
        labyrinthe.changerChambre(2);
        Chambre chambre2 = labyrinthe.getChambreActuelle();
        assertTrue(chambre2.getMission() instanceof MissionVolcan);
        MissionVolcan mission = (MissionVolcan) chambre2.getMission();

        // 1. Tester la chute dans un trou (piège volcanique)
        int trouX = -1, trouY = -1;
        for (int y = 0; y < chambre2.getHauteur(); y++) {
            for (int x = 0; x < chambre2.getLargeur(); x++) {
                if (chambre2.getGrille()[y][x] == Chambre.TROU) {
                    trouX = x;
                    trouY = y;
                    break;
                }
            }
            if (trouX != -1) break;
        }
        assertTrue("La chambre volcanique doit contenir au moins un trou.", trouX != -1);

        heros.setPosition(trouX, trouY);
        game.evolve(Cmd.IDLE);

        assertEquals("La chute dans un trou doit retirer 1 PV.", 3, heros.getHealth());
        assertEquals("Le héros doit être replacé en X=1 après chute.", 1, heros.getX());
        assertEquals("Le héros doit être replacé en Y=1 après chute.", 1, heros.getY());

        // 2. Tester la collecte des 5 cristaux
        for (int i = 0; i < 5; i++) {
            chambre2.getGrille()[2][2] = Chambre.CASE_LIBRE;
            chambre2.ajouterRessource(new Ressource(TypeRessource.CRISTAL_ROUGE,2,2));
            heros.setPosition(2, 2);
            game.evolve(Cmd.IDLE);
        }

        assertEquals(5, mission.getCristauxCollectes());
        assertTrue("La mission volcanique doit être terminée après 5 cristaux.", mission.estTerminee());
    }

    @Test
    public void testCollecteEtUtilisationPotionEtArme() {
        labyrinthe.changerChambre(0);
        Chambre chambre = labyrinthe.getChambreActuelle();

        // Blesser le héros (4 PV -> 3 PV)
        heros.recevoirDegats(1);
        assertEquals(3, heros.getHealth());

        // Placer et ramasser une potion de vie
        chambre.getGrille()[2][2] = Chambre.CASE_LIBRE;
        chambre.ajouterRessource(new Ressource(TypeRessource.POTION,2,2));
        heros.setPosition(2, 2);
        game.evolve(Cmd.IDLE);

        assertEquals("La potion doit être ajoutée dans l'inventaire.", 1, heros.getInventaire().getTailleInventaire());
        assertEquals(TypeRessource.POTION, heros.getInventaire().getRessource(0));

        // Utiliser la potion : soigne de 1 PV (3 -> 4) et libère l'emplacement
        game.utiliserItem(0);
        assertEquals("La potion doit restaurer 1 PV.", 4, heros.getHealth());
        assertEquals("La potion consommée doit être retirée de l'inventaire.", 0, heros.getInventaire().getTailleInventaire());

        // Placer et ramasser une arme
        chambre.getGrille()[2][3] = Chambre.CASE_LIBRE;
        chambre.ajouterRessource(new Ressource(TypeRessource.ARME,2,3));
        heros.setPosition(2, 3);
        game.evolve(Cmd.IDLE);

        assertEquals(1, heros.getInventaire().getTailleInventaire());
        assertEquals(TypeRessource.ARME, heros.getInventaire().getRessource(0));
    }

    @Test
    public void testQuestionnaireEtValidationProgression() {
        labyrinthe.changerChambre(0);
        Chambre chambre = labyrinthe.getChambreActuelle();
        game.simulerMissionTerminee();

        for (int y = 0; y < labyrinthe.getHauteur(); y++) {
            for (int x = 0; x < labyrinthe.getLargeur(); x++) {
                if (chambre.estDansZoneQuestionnaire(x, y)) {
                    heros.setPosition(x, y);
                    break;
                }
            }
        }
        game.evolve(Cmd.IDLE);

        Question premiereQuestion = game.getQuestionActuelle();
        assertNotNull("Une question doit être chargée après entrée dans la zone.", premiereQuestion);

        assertFalse(game.repondreQuestionnaire("REPONSE_FAUSSE_TEST"));
        assertFalse(game.estQuestionnaireReussi());

        int gardeFou = 0;
        while (!game.estQuestionnaireReussi() && game.getQuestionActuelle() != null && gardeFou < 10) {
            Question q = game.getQuestionActuelle();
            assertTrue(game.repondreQuestionnaire(q.getBonneReponse()));
            gardeFou++;
        }

        assertTrue("Le questionnaire doit être réussi après toutes les bonnes réponses.", game.estQuestionnaireReussi());
        game.terminerQuestionnaire();
        assertFalse(game.estQuestionnaireEnAttente());
    }

    @Test
    public void testMortHerosEtRetourChambrePrecedente() {
        labyrinthe.changerChambre(1);
        assertEquals(1, labyrinthe.getChambreActuelle().getId());

        heros.recevoirDegats(10);
        game.evolve(Cmd.IDLE);

        assertEquals("Le héros mort en chambre 1 doit revenir en chambre 0.", 0, labyrinthe.getChambreActuelle().getId());
        assertEquals("La vie du héros doit être restaurée à 4 PV.", 4, heros.getHealth());
    }
}