
package fr.ul.acl;

import fr.ul.acl.model.Labyrinthe;
import fr.ul.acl.model.Chambre;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class LabyrintheTest {

    private Labyrinthe labyrinthe;

    @Before
    public void initialisation() {
        labyrinthe = new Labyrinthe();
    }

    @Test
    public void testDimensionsGrille() {
        assertTrue("La largeur doit être positive.",
                labyrinthe.getLargeur() > 0);

        assertTrue("La hauteur doit être positive.",
                labyrinthe.getHauteur() > 0);

        assertEquals(labyrinthe.getHauteur(),
                labyrinthe.getGrille().length);

        assertEquals(labyrinthe.getLargeur(),
                labyrinthe.getGrille()[0].length);
    }

    @Test
    public void testDeplacementPossibleCaseVide() {
        assertTrue("Le déplacement vers une case vide doit être possible.",
                labyrinthe.deplacementPossible(1, 1));
    }

    @Test
    public void testCollisionMur() {
        assertFalse("Le déplacement vers un mur doit être impossible.",
                labyrinthe.deplacementPossible(0, 0));

        assertTrue("La case (0,0) doit être un mur.",
                labyrinthe.estMur(0, 0));
    }

    @Test
    public void testCollisionObstacle() {
        int[][] grille = labyrinthe.getGrille();
        boolean obstacleTrouve = false;

        for (int y = 0; y < labyrinthe.getHauteur(); y++) {
            for (int x = 0; x < labyrinthe.getLargeur(); x++) {
                if (grille[y][x] == Chambre.OBSTACLE) {
                    obstacleTrouve = true;

                    assertFalse(
                            "Le déplacement vers un obstacle doit être impossible.",
                            labyrinthe.deplacementPossible(x, y)
                    );

                    break;
                }
            }

            if (obstacleTrouve) {
                break;
            }
        }

        assertTrue("La chambre doit contenir au moins un obstacle.",
                obstacleTrouve);
    }

    @Test
    public void testHorsLimitesNegatives() {
        assertFalse(labyrinthe.deplacementPossible(-1, 2));
        assertFalse(labyrinthe.deplacementPossible(2, -1));
    }

    @Test
    public void testHorsLimitesPositives() {
        assertFalse(labyrinthe.deplacementPossible(
                labyrinthe.getLargeur(), 1));

        assertFalse(labyrinthe.deplacementPossible(
                1, labyrinthe.getHauteur()));
    }

    @Test
    public void testChangementDeChambreEtDelegation() {
        assertEquals(4, labyrinthe.getChambres().size());

        labyrinthe.changerChambre(2);

        Chambre chambre = labyrinthe.getChambreActuelle();

        assertNotNull(chambre);
        assertEquals(2, chambre.getId());

        assertEquals(30, labyrinthe.getHauteur());
        assertEquals(30, labyrinthe.getLargeur());

        assertSame(chambre.getGrille(), labyrinthe.getGrille());
        assertSame(chambre.getRessources(), labyrinthe.getRessources());

        // Un identifiant invalide ne doit pas changer la chambre actuelle.
        labyrinthe.changerChambre(99);

        assertEquals(2, labyrinthe.getChambreActuelle().getId());
        assertNull(labyrinthe.getChambre(99));
    }

    @Test
    public void testConstructeurAvecIdentifiantInconnuUtiliseChambreZero() {
        Labyrinthe labyrintheAvecChambreInconnue =
                new Labyrinthe(99);

        assertEquals(0,
                labyrintheAvecChambreInconnue
                        .getChambreActuelle().getId());
    }
}
