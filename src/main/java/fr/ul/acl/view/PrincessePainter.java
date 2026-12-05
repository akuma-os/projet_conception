package fr.ul.acl.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.image.BufferedImage;

/**
 * Dessine la princesse sur sa case dans la dernière chambre.
 * Sprite attendu : src/main/resources/princesse.png (même format que
 * les autres personnages, voir FeuilleSprites). Sans image, un dessin
 * simple est utilisé à la place.
 */
public class PrincessePainter {

    private static final String SPRITE = "princesse.png";
    private static final double ECHELLE = 3.0;
    private static final long VITESSE_ANIMATION = 250;

    private PrincessePainter() {
    }

    public static void dessiner(Graphics2D g, int x, int y, int tailleCase) {

        BufferedImage feuille = SpriteLoader.getSansFond(SPRITE);

        if (feuille == null) {
            dessinerSecours(g, x, y, tailleCase);
            return;
        }

        // Elle reste immobile, tournée vers le bas, avec une petite animation
        int frame = (int) ((System.currentTimeMillis() / VITESSE_ANIMATION)
                % FeuilleSprites.nombreFrames(feuille));

        FeuilleSprites.dessiner(g, feuille, FeuilleSprites.BAS, frame,
                x, y, tailleCase, ECHELLE);
    }

    private static void dessinerSecours(Graphics2D g, int x, int y, int tailleCase) {

        int px = x * tailleCase;
        int py = y * tailleCase;
        int u = Math.max(1, tailleCase / 10);

        // Robe
        g.setColor(new Color(240, 120, 180));
        g.fillPolygon(new Polygon(
                new int[] {px + 5 * u, px + 2 * u, px + 8 * u},
                new int[] {py + 4 * u, py + 10 * u, py + 10 * u},
                3));

        // Tête
        g.setColor(new Color(250, 215, 180));
        g.fillOval(px + 3 * u + u / 2, py + u, 3 * u, 3 * u);

        // Couronne
        g.setColor(new Color(255, 215, 0));
        g.fillRect(px + 3 * u + u / 2, py, 3 * u, u);
    }
}
