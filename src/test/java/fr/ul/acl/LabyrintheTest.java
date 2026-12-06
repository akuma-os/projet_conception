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
        assertEquals("Le labyrinthe doit faire exactement 30 cases de large.", 30, labyrinthe.getLargeur());
        assertEquals("La chambre initiale doit faire exactement 30 cases de haut.", 30, labyrinthe.getHauteur());
    }

    @Test
    public void testDeplacementPossibleCaseVide() {
        assertTrue("Le déplacement sur une case vide (0) doit être autorisé.", labyrinthe.deplacementPossible(1, 1));
    }

    @Test
    public void testCollisionMur() {
        assertFalse("Le déplacement sur un mur (1) doit être refusé.", labyrinthe.deplacementPossible(0, 0));
        assertTrue("La méthode estMur doit identifier le mur en (0,0).", labyrinthe.estMur(0, 0));
    }

    @Test
    public void testCollisionObstacle() {
        int obsX = -1, obsY = -1;
        for (int y = 0; y < labyrinthe.getHauteur(); y++) {
            for (int x = 0; x < labyrinthe.getLargeur(); x++) {
                if (labyrinthe.estObstacle(x, y)) {
                    obsX = x;
                    obsY = y;
                    break;
                }
            }
            if (obsX != -1) break;
        }
        assertTrue("La chambre 0 doit contenir au moins un obstacle.", obsX != -1);
        assertTrue("La méthode estObstacle doit identifier l'obstacle.", labyrinthe.estObstacle(obsX, obsY));
        assertFalse("Le déplacement sur un obstacle doit être refusé.", labyrinthe.deplacementPossible(obsX, obsY));
    }
    @Test
    public void testHorsLimitesNegatives() {
        assertFalse("L'accès à un X négatif doit être refusé.", labyrinthe.deplacementPossible(-1, 2));
        assertFalse("L'accès à un Y négatif doit être refusé.", labyrinthe.deplacementPossible(2, -1));
    }

    @Test
    public void testHorsLimitesPositives() {
        assertFalse("L'accès à un X hors grille (>=30) doit renvoyer false.", labyrinthe.deplacementPossible(30, 1));
        assertFalse("L'accès à un Y hors grille (>=30) doit renvoyer false.", labyrinthe.deplacementPossible(1, 30));
    }

    @Test
    public void testChangementDeChambreEtDelegation() {
        assertEquals(4, labyrinthe.getChambres().size());
        assertEquals(2, labyrinthe.getChambreActuelle().getId());

        labyrinthe.changerChambre(2);
        Chambre chambre = labyrinthe.getChambreActuelle();
        assertNotNull(chambre);
        assertEquals(30, labyrinthe.getHauteur());
        assertEquals(30, labyrinthe.getLargeur());
        assertSame(chambre.getGrille(), labyrinthe.getGrille());
        assertSame(chambre.getDecors(), labyrinthe.getDecors());
        assertSame(chambre.getRessources(), labyrinthe.getRessources());

        labyrinthe.changerChambre(99);
        assertEquals(2, labyrinthe.getChambreActuelle().getId());
        assertNull(labyrinthe.getChambre(99));}
        
    @Test
    public void testConstructeurAvecIdentifiantInconnuUtiliseChambreZero() {
        Labyrinthe labyrintheAvecChambreInconnue = new Labyrinthe(99);

        assertEquals(0,labyrintheAvecChambreInconnue.getChambreActuelle().getId());
    }
}