package fr.ul.acl.view;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

public class SpriteLoader {
    private static final Map<String, BufferedImage> cache = new HashMap<>();
    private static final Map<String, BufferedImage> cacheSansFond = new HashMap<>();

    // Tolérance (par canal RVB) pour considérer un pixel comme "fond"
    private static final int TOLERANCE_FOND = 25;

    /**
     * Comme get(), mais si l'image a un fond opaque (couleur du pixel en haut
     * à gauche), ce fond est rendu transparent. Pour les personnages.
     */
    public static BufferedImage getSansFond(String nom) {
        if (cacheSansFond.containsKey(nom)) return cacheSansFond.get(nom);
        BufferedImage img = get(nom);
        BufferedImage res = (img == null) ? null : retirerFond(img);
        cacheSansFond.put(nom, res);
        return res;
    }

    private static BufferedImage retirerFond(BufferedImage img) {
        int fond = img.getRGB(0, 0);
        if (((fond >>> 24) & 0xFF) < 255) return img; // déjà transparent

        BufferedImage res = new BufferedImage(
                img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int p = img.getRGB(x, y);
                boolean estFond = ((p >>> 24) & 0xFF) == 255
                        && Math.abs(((p >> 16) & 0xFF) - ((fond >> 16) & 0xFF)) <= TOLERANCE_FOND
                        && Math.abs(((p >> 8) & 0xFF) - ((fond >> 8) & 0xFF)) <= TOLERANCE_FOND
                        && Math.abs((p & 0xFF) - (fond & 0xFF)) <= TOLERANCE_FOND;
                res.setRGB(x, y, estFond ? 0 : p);
            }
        }
        return res;
    }

    public static BufferedImage get(String nom) {
        if (cache.containsKey(nom)) return cache.get(nom);
        BufferedImage img = null;
        try (InputStream in = SpriteLoader.class.getResourceAsStream("/" + nom)) {
            if (in != null) img = ImageIO.read(in);
            else System.err.println("Image introuvable : " + nom);
        } catch (IOException e) {
            System.err.println("Erreur de lecture : " + nom);
        }
        cache.put(nom, img);
        return img;
    }
}