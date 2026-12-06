package fr.ul.acl;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import java.util.ArrayList;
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
     * Place le héros sur une case libre adjacente au monstre (haut, bas, gauche ou droite).
     */
    private void placerHerosAdjacent(Monstre m) {
        int[][] offsets = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int[] d : offsets) {
            int nx = m.getX() + d[0];
            int ny = m.getY() + d[1];
            if (labyrinthe.deplacementPossible(nx, ny)) {
                heros.setPosition(nx, ny);
                return;
            }
        }
        heros.setPosition(m.getX() - 1, m.getY());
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
        assertNotNull("La chambre 1 doit contenir au moins un monstre actif.", cible);

        int pvInitiaux = cible.getPointsDeVie();
        placerHerosAdjacent(cible);

        int coups = 0;
        while (!cible.estElimine() && coups < 50) {
            placerHerosAdjacent(cible);
            game.evolve(Cmd.ATTACK);
            coups++;
        }

        assertTrue("Les points de vie du monstre doivent diminuer.", cible.getPointsDeVie() < pvInitiaux);
        assertEquals("Les points de vie d'un monstre éliminé doivent être à 0.", 0, cible.getPointsDeVie());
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
        assertNotNull("Un monstre doit être présent pour tester la riposte.", attaquant);

        int pvHerosInitiaux = heros.getHealth();
        placerHerosAdjacent(attaquant);

        // Les monstres agissent tous les 5 tours dans LabyrintheGame
        for (int i = 0; i < 5; i++) {
            game.evolve(Cmd.IDLE);
        }

        assertTrue("Le héros adjacent doit subir des dégâts après 5 tours.", heros.getHealth() < pvHerosInitiaux);
    }

    @Test
    public void testMissionFinaleVaguesChevalierEtLiberationPrincesse() {
        labyrinthe.changerChambre(3);
        Chambre chambreFinale = labyrinthe.getChambreActuelle();
        assertTrue(chambreFinale.getMission() instanceof MissionFinale);

        MissionFinale missionFinale = (MissionFinale) chambreFinale.getMission();

        // 1. Tant que les groupes et le chevalier ne sont pas vaincus, la princesse reste captive
        assertFalse(missionFinale.groupesMonstresElimines());
        assertFalse(missionFinale.isChevalierVaincu());
        assertFalse(missionFinale.libererPrincesse());
        assertFalse(game.isFinished());

        // 2. Éliminer tous les monstres et le chevalier présents dans la chambre 3
        for (Monstre m : labyrinthe.getMonstres()) {
            int gardeFou = 0;
            while (!m.estElimine() && gardeFou < 100) {
                placerHerosAdjacent(m);
                game.evolve(Cmd.ATTACK);
                gardeFou++;
            }
        }

        assertTrue("Tous les groupes de monstres (5 faciles, 3 intermédiaires, 2 difficiles) doivent être éliminés.",
                missionFinale.groupesMonstresElimines());
        assertTrue("Le chevalier doit être vaincu.", missionFinale.isChevalierVaincu());

        // 3. Libérer la princesse et vérifier la victoire
        game.libererPrincesse();

        assertTrue("La princesse doit être libérée.", missionFinale.isPrincesseLiberee());
        assertTrue("La mission finale doit être terminée.", missionFinale.estTerminee());
        assertTrue("Le jeu doit passer en état de victoire.", game.isFinished());
        assertNotNull(game.getMessageVictoire());
    }
}