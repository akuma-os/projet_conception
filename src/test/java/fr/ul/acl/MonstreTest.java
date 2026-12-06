package fr.ul.acl;

import fr.ul.acl.model.Heros;
import fr.ul.acl.model.Labyrinthe;
import fr.ul.acl.model.Monstre;
import fr.ul.acl.model.Zone;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class MonstreTest {

    // Sous-classe concrète minimale pour instancier la classe abstraite Monstre
    private static class MonstreConcret extends Monstre {
        public MonstreConcret(int x, int y, int pv, String diff, Zone dep, Zone det) {
            super(x, y, pv, diff, dep, det);
        }
    }

    // Labyrinthe simulé sans murs ni autres monstres pour isoler le comportement du Monstre
    private static class LabyrintheVide extends Labyrinthe {
        @Override
        public boolean deplacementPossible(int x, int y) {
            return x >= 0 && y >= 0 && x < 20 && y < 20;
        }

        @Override
        public boolean estOccupeeParMonstre(int x, int y) {
            return false;
        }
    }

    private Monstre monstre;
    private Zone zoneDeplacement;
    private Zone zoneDetection;
    private Labyrinthe labyrinthe;
    private Heros heros;

    @Before
    public void setUp() {
        zoneDeplacement = new Zone(0, 0, 15, 15);
        zoneDetection = new Zone(3, 3, 5, 5);

        monstre = new MonstreConcret(5, 5, 100, "Normal", zoneDeplacement, zoneDetection);
        labyrinthe = new LabyrintheVide();
        heros = new Heros(0, 0);
    }

    @Test
    public void testInitialisation() {
        assertEquals(5, monstre.getX());
        assertEquals(5, monstre.getY());
        assertEquals(100, monstre.getPointsDeVie());
        assertEquals("Normal", monstre.getDifficulte());
        assertFalse(monstre.estElimine());
    }

    @Test
    public void testRecevoirDegatsEtElimination() {
        monstre.recevoirDegats(40);
        assertEquals(60, monstre.getPointsDeVie());
        assertFalse(monstre.estElimine());

        monstre.recevoirDegats(100);
        assertEquals(0, monstre.getPointsDeVie());
        assertTrue(monstre.estElimine());
    }

    @Test
    public void testDetecterHeros() {
        assertFalse(monstre.detecterHeros(heros));

        heros.setPosition(7, 7);
        assertTrue(monstre.detecterHeros(heros));
    }

    @Test
    public void testPoursuivreHerosEtSuiviZoneDetection() {
        heros.setPosition(7, 5);
        monstre.poursuivreHeros(heros, labyrinthe);

        assertEquals(6, monstre.getX());
        assertEquals(5, monstre.getY());

        heros.setPosition(8, 5);
        assertTrue(monstre.detecterHeros(heros));
    }

    @Test
    public void testMonstreNeMarchePasSurHeros() {
        heros.setPosition(6, 5);
        monstre.poursuivreHeros(heros, labyrinthe);

        assertEquals(5, monstre.getX());
        assertEquals(5, monstre.getY());
    }

    @Test
    public void testMonstreBloqueParMurOuAutreMonstre() {
        Labyrinthe labyrintheBloque = new Labyrinthe() {
            @Override
            public boolean deplacementPossible(int x, int y) {
                return !(x == 6 && y == 5);
            }

            @Override
            public boolean estOccupeeParMonstre(int x, int y) {
                return x == 5 && y == 6;
            }
        };

        heros.setPosition(6, 6);
        monstre.poursuivreHeros(heros, labyrintheBloque);

        assertEquals(5, monstre.getX());
        assertEquals(5, monstre.getY());
    }

    @Test
    public void testAgirQuandElimine() {
        monstre.recevoirDegats(100);
        heros.setPosition(6, 5);

        monstre.agir(heros, labyrinthe);

        assertEquals(5, monstre.getX());
        assertEquals(5, monstre.getY());
    }

    @Test
    public void testDeplacementAleatoireResteDansZone() {
        for (int i = 0; i < 100; i++) {
            monstre.seDeplacerAleatoirement(labyrinthe, heros);
            assertTrue(zoneDeplacement.contient(monstre.getX(), monstre.getY()));
        }
    }
}