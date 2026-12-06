
package fr.ul.acl;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

import engine.Cmd;
import fr.ul.acl.model.*;

public class CombatTest {

    private LabyrintheGame game;
    private Heros heros;
    private Labyrinthe labyrinthe;

    @Before
    public void setUp() {
        game = new LabyrintheGame();
        heros = game.getHeros();
        labyrinthe = game.getLabyrinthe();
    }

    /**
     * Place le héros sur une case adjacente au monstre.
     * Le déplacement est effectué directement pour garantir
     * une distance de Manhattan égale à 1.
     */
    private void placerHerosAdjacent(Monstre m) {

        int[][] offsets = {
            {-1, 0},
            {1, 0},
            {0, -1},
            {0, 1}
        };

        for (int[] d : offsets) {

            int nx = m.getX() + d[0];
            int ny = m.getY() + d[1];

            if (nx > 0 && nx < labyrinthe.getLargeur() - 1
                    && ny > 0 && ny < labyrinthe.getHauteur() - 1) {

                heros.setPosition(nx, ny);
                return;
            }
        }

        fail("Impossible de placer le héros à proximité du monstre.");
    }

    /**
     * Place le héros à proximité du monstre en évitant
     * la zone réservée à l'apparition du chevalier.
     */
    private void placerHerosAdjacentHorsZoneBoss(Monstre m) {

        int px = labyrinthe.getLargeur() - 2;
        int py = labyrinthe.getHauteur() - 2;

        int[][] offsets = {
            {-1, 0},
            {1, 0},
            {0, -1},
            {0, 1}
        };

        for (int[] d : offsets) {

            int nx = m.getX() + d[0];
            int ny = m.getY() + d[1];

            boolean dansZoneBoss =
                    ny == py && (nx == px || nx == px - 1);

            if (nx > 0 && nx < labyrinthe.getLargeur() - 1
                    && ny > 0 && ny < labyrinthe.getHauteur() - 1
                    && !dansZoneBoss) {

                heros.setPosition(nx, ny);
                return;
            }
        }

        fail("Impossible de placer le héros hors de la zone du boss.");
    }

    @Test
    public void testAttaqueHerosSurMonstreEtElimination() {

        labyrinthe.changerChambre(1);

        Monstre cible = null;

        for (Monstre m : labyrinthe.getMonstres()) {
            if (!m.estElimine()) {
                cible = m;
                break;
            }
        }

        assertNotNull(
                "La chambre 1 doit contenir au moins un monstre actif.",
                cible
        );

        int pvInitiaux = cible.getPointsDeVie();

        int coups = 0;

        while (!cible.estElimine() && coups < 50) {

            placerHerosAdjacent(cible);

            game.evolve(Cmd.ATTACK);

            coups++;
        }

        assertTrue(
                "Les points de vie du monstre doivent diminuer.",
                cible.getPointsDeVie() < pvInitiaux
        );

        assertEquals(
                "Les points de vie d'un monstre éliminé doivent être à 0.",
                0,
                cible.getPointsDeVie()
        );

        assertTrue("Le monstre doit être éliminé.", cible.estElimine());
    }

    @Test
    public void testAttaqueMonstreAdjacentSurHeros() {

        labyrinthe.changerChambre(1);

        Monstre attaquant = null;

        for (Monstre m : labyrinthe.getMonstres()) {
            if (!m.estElimine()) {
                attaquant = m;
                break;
            }
        }

        assertNotNull(
                "Un monstre doit être présent pour tester la riposte.",
                attaquant
        );

        placerHerosAdjacent(attaquant);

        // Les monstres agissent toutes les 5 évolutions.
        for (int i = 0; i < 5; i++) {
            game.evolve(Cmd.IDLE);
        }

        // Le premier coup reçu déclenche l'invincibilité.
        assertTrue(
                "Le héros doit devenir temporairement invincible après le coup.",
                heros.estInvincible()
        );

        // Le système de combat a bien enregistré un coup,
        // même si les PV ne diminuent qu'après quatre coups reçus.
    }

    @Test
    public void testMissionFinaleVaguesChevalierEtLiberationPrincesse() {

        labyrinthe.changerChambre(3);

        Chambre chambreFinale = labyrinthe.getChambreActuelle();

        assertTrue(
                chambreFinale.getMission() instanceof MissionFinale
        );

        MissionFinale missionFinale =
                (MissionFinale) chambreFinale.getMission();

        assertFalse(missionFinale.groupesMonstresElimines());
        assertFalse(missionFinale.isChevalierVaincu());
        assertFalse(missionFinale.libererPrincesse());
        assertFalse(game.isFinished());

        /*
         * Élimination des monstres des différentes vagues.
         * La liste est relue à chaque itération car le jeu
         * ajoute de nouveaux monstres pendant la progression.
         */
        int gardeFou = 0;

        while (!missionFinale.groupesMonstresElimines()
                && gardeFou < 500) {

            Monstre cible = null;

            for (Monstre m : chambreFinale.getMonstres()) {
                if (!m.estElimine()) {
                    cible = m;
                    break;
                }
            }

            assertNotNull(
                    "Un monstre doit être disponible tant que les groupes ne sont pas éliminés.",
                    cible
            );

            placerHerosAdjacentHorsZoneBoss(cible);

            // Éviter la mort du héros pendant le test.
            heros.soigner(4);

            game.evolve(Cmd.ATTACK);

            gardeFou++;
        }

        assertTrue(
                "Les groupes doivent être éliminés : 5 faciles, 3 intermédiaires et 2 difficiles.",
                missionFinale.groupesMonstresElimines()
        );

        /*
         * Élimination du chevalier.
         */
        gardeFou = 0;

        while (!missionFinale.isChevalierVaincu()
                && gardeFou < 200) {

            Monstre chevalier = null;

            for (Monstre m : chambreFinale.getMonstres()) {
                if (m instanceof Chevalier && !m.estElimine()) {
                    chevalier = m;
                    break;
                }
            }

            assertNotNull(
                    "Le chevalier doit apparaître après l'élimination des groupes.",
                    chevalier
            );

            placerHerosAdjacentHorsZoneBoss(chevalier);

            heros.soigner(4);

            game.evolve(Cmd.ATTACK);

            gardeFou++;
        }

        assertTrue(
                "Le chevalier doit être vaincu.",
                missionFinale.isChevalierVaincu()
        );

        /*
         * Libération de la princesse et vérification de la victoire.
         */
        game.libererPrincesse();

        assertTrue(
                "La princesse doit être libérée.",
                missionFinale.isPrincesseLiberee()
        );

        assertTrue(
                "La mission finale doit être terminée.",
                missionFinale.estTerminee()
        );

        assertTrue(
                "Le jeu doit passer en état de victoire.",
                game.isFinished()
        );

        assertNotNull(game.getMessageVictoire());
    }
}
