
package fr.ul.acl;

import fr.ul.acl.model.Heros;
import fr.ul.acl.model.Labyrinthe;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class HerosTest {

    private Labyrinthe labyrinthe;
    private Heros heros;

    @Before
    public void initialisation() {
        labyrinthe = new Labyrinthe();
        heros = new Heros(1, 1);
    }

    @Test
    public void testDeplacementValideDroite() {
        heros.deplacer(1, 0, labyrinthe);

        assertEquals(2, heros.getX());
        assertEquals(1, heros.getY());
    }

    @Test
    public void testDeplacementValideBas() {
        heros.deplacer(0, 1, labyrinthe);

        assertEquals(1, heros.getX());
        assertEquals(2, heros.getY());
    }

    @Test
    public void testPositionInchangeeSiCollisionMur() {
        heros.deplacer(0, -1, labyrinthe);

        assertEquals(1, heros.getX());
        assertEquals(1, heros.getY());
    }

    @Test
    public void testPositionInchangeeSiHorsLimitesNegatives() {
        heros.deplacer(-2, 0, labyrinthe);

        assertEquals(1, heros.getX());
        assertEquals(1, heros.getY());
    }

    @Test
    public void testPositionInchangeeSiHorsLimitesPositives() {
        // Déplacement suffisamment grand pour dépasser la largeur du labyrinthe
        heros.deplacer(labyrinthe.getLargeur(), 0, labyrinthe);

        assertEquals(1, heros.getX());
        assertEquals(1, heros.getY());
    }

    @Test
    public void testPositionInchangeeSiCommandeIdle() {
        heros.deplacer(0, 0, labyrinthe);

        assertEquals(1, heros.getX());
        assertEquals(1, heros.getY());
    }
}
