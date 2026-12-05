package fr.ul.acl.view;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/**
 * Outil commun pour dessiner une frame d'une feuille de sprites (spritesheet).
 *
 * Format attendu (le même que celui du héros CraftPix) :
 *  - 4 lignes = 4 directions : 0 = bas, 1 = gauche, 2 = droite, 3 = haut ;
 *  - frames carrées, côte à côte sur chaque ligne.
 * La taille d'une frame est déduite de l'image : hauteur / 4.
 */
public class FeuilleSprites {

    public static final int BAS = 0;
    public static final int GAUCHE = 1;
    public static final int DROITE = 2;
    public static final int HAUT = 3;

    private static final int NB_DIRECTIONS = 4;

    private FeuilleSprites() {
    }

    public static int tailleFrame(BufferedImage feuille) {
        return Math.max(1, feuille.getHeight() / NB_DIRECTIONS);
    }

    public static int nombreFrames(BufferedImage feuille) {
        return Math.max(1, feuille.getWidth() / tailleFrame(feuille));
    }

    /**
     * Dessine une frame centrée sur la case (x, y), comme le héros.
     * echelle = taille du sprite en nombre de cases.
     */
    public static void dessiner(Graphics2D g, BufferedImage feuille,
                                int ligne, int frame,
                                int caseX, int caseY,
                                int tailleCase, double echelle) {

        int taille = tailleFrame(feuille);
        int nbFrames = nombreFrames(feuille);

        int sx = (frame % nbFrames) * taille;
        int sy = Math.min(ligne, NB_DIRECTIONS - 1) * taille;

        if (sx + taille > feuille.getWidth()
                || sy + taille > feuille.getHeight()) {
            return;
        }

        int tailleAffichee = (int) Math.round(tailleCase * echelle);
        int dx = caseX * tailleCase - (tailleAffichee - tailleCase) / 2;
        int dy = caseY * tailleCase - (tailleAffichee - tailleCase) / 2;

        g.drawImage(feuille,
                dx, dy, dx + tailleAffichee, dy + tailleAffichee,
                sx, sy, sx + taille, sy + taille,
                null);
    }
}
