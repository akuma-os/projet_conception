package fr.ul.acl.view;

import fr.ul.acl.model.Chevalier;
import fr.ul.acl.model.Labyrinthe;
import fr.ul.acl.model.Monstre;
import fr.ul.acl.model.MonstreDifficile;
import fr.ul.acl.model.MonstreFacile;
import fr.ul.acl.model.MonstreIntermediaire;
import fr.ul.acl.model.Zombie;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Dessine les monstres avec leurs sprites animés (direction + marche).
 * Si l'image d'un monstre est absente de src/main/resources, un disque
 * de couleur est dessiné à la place (comme avant le sprint 4).
 */
public class MonstrePainter {

    // Noms des fichiers à placer dans src/main/resources
    private static final String SPRITE_ZOMBIE = "zombie.png";
    private static final String SPRITE_FACILE = "monstre_facile.png";
    private static final String SPRITE_INTERMEDIAIRE = "monstre_intermediaire.png";
    private static final String SPRITE_DIFFICILE = "monstre_difficile.png";
    private static final String SPRITE_CHEVALIER = "chevalier.png";

    // Taille d'affichage en nombre de cases (à ajuster selon les sprites)
    private static final double ECHELLE_ZOMBIE = 2.0;
    private static final double ECHELLE_FACILE = 3.0;
    private static final double ECHELLE_INTERMEDIAIRE = 2.0;
    private static final double ECHELLE_DIFFICILE = 3.0;
    private static final double ECHELLE_CHEVALIER = 4.0;

    private static final long VITESSE_ANIMATION = 150;
    // Les monstres bougent par à-coups : on garde l'animation de marche un moment
    private static final long DUREE_MOUVEMENT = 500;

    private static class Etat {
        int x;
        int y;
        int direction = FeuilleSprites.BAS;
        long dernierMouvement = 0;
    }

    private final Map<Monstre, Etat> etats = new IdentityHashMap<>();

    public void dessiner(Graphics2D g, Labyrinthe labyrinthe, int tailleCase) {

        long maintenant = System.currentTimeMillis();

        for (Monstre monstre : labyrinthe.getMonstres()) {

            if (monstre.estElimine()) {
                etats.remove(monstre);
                continue;
            }

            Etat etat = mettreAJourEtat(monstre, maintenant);
            BufferedImage feuille = SpriteLoader.getSansFond(nomSprite(monstre));

            if (feuille == null) {
                dessinerSecours(g, monstre, tailleCase);
                continue;
            }

            boolean enMouvement = maintenant - etat.dernierMouvement < DUREE_MOUVEMENT;
            int frame = enMouvement
                    ? (int) ((maintenant / VITESSE_ANIMATION)
                             % FeuilleSprites.nombreFrames(feuille))
                    : 0;

            double echelle = echelle(monstre);

            FeuilleSprites.dessiner(g, feuille, etat.direction, frame,
                    monstre.getX(), monstre.getY(), tailleCase, echelle);
        }
    }

    private Etat mettreAJourEtat(Monstre monstre, long maintenant) {

        Etat etat = etats.get(monstre);

        if (etat == null) {
            etat = new Etat();
            etat.x = monstre.getX();
            etat.y = monstre.getY();
            etats.put(monstre, etat);
            return etat;
        }

        if (monstre.getX() > etat.x) {
            etat.direction = FeuilleSprites.DROITE;
        } else if (monstre.getX() < etat.x) {
            etat.direction = FeuilleSprites.GAUCHE;
        } else if (monstre.getY() > etat.y) {
            etat.direction = FeuilleSprites.BAS;
        } else if (monstre.getY() < etat.y) {
            etat.direction = FeuilleSprites.HAUT;
        }

        if (monstre.getX() != etat.x || monstre.getY() != etat.y) {
            etat.dernierMouvement = maintenant;
        }

        etat.x = monstre.getX();
        etat.y = monstre.getY();

        return etat;
    }

    private double echelle(Monstre monstre) {
        if (monstre instanceof Chevalier) {
            return ECHELLE_CHEVALIER;
        }
        if (monstre instanceof Zombie) {
            return ECHELLE_ZOMBIE;
        }
        if (monstre instanceof MonstreIntermediaire) {
            return ECHELLE_INTERMEDIAIRE;
        }
        if (monstre instanceof MonstreDifficile) {
            return ECHELLE_DIFFICILE;
        }
        return ECHELLE_FACILE;
    }

    private String nomSprite(Monstre monstre) {
        if (monstre instanceof Chevalier) {
            return SPRITE_CHEVALIER;
        }
        if (monstre instanceof Zombie) {
            return SPRITE_ZOMBIE;
        }
        if (monstre instanceof MonstreFacile) {
            return SPRITE_FACILE;
        }
        if (monstre instanceof MonstreIntermediaire) {
            return SPRITE_INTERMEDIAIRE;
        }
        if (monstre instanceof MonstreDifficile) {
            return SPRITE_DIFFICILE;
        }
        return SPRITE_FACILE;
    }

    // Affichage de secours : disque coloré selon la difficulté
    private void dessinerSecours(Graphics2D g, Monstre monstre, int tailleCase) {

        String difficulte = monstre.getDifficulte();

        if ("intermediaire".equals(difficulte)) {
            g.setColor(Color.ORANGE);
        } else if ("difficile".equals(difficulte)) {
            g.setColor(Color.RED);
        } else if ("boss".equals(difficulte)) {
            g.setColor(Color.BLACK);
        } else {
            g.setColor(Color.GREEN);
        }

        g.fillOval(monstre.getX() * tailleCase,
                   monstre.getY() * tailleCase,
                   tailleCase, tailleCase);
    }
}
