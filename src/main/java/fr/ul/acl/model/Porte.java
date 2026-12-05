
package fr.ul.acl.model;

public class Porte {

    private final int x;
    private final int y;

    private boolean visible;
    private boolean accessible;
    private boolean ouverte;

    public Porte(int x, int y) {

        if (x < 0 || y < 0) {
            throw new IllegalArgumentException(
                    "La position de la porte est invalide."
            );
        }

        this.x = x;
        this.y = y;

        // Au début, la porte est cachée et verrouillée.
        this.visible = false;
        this.accessible = false;
        this.ouverte = false;
    }

    public void rendreVisible() {
        visible = true;
    }

    // Déverrouiller la porte après la validation du questionnaire.
    public void rendreAccessible() {
        visible = true;
        accessible = true;
    }

    public boolean ouvrir() {
        if (!accessible) {
            return false;
        }

        ouverte = true;
        return true;
    }

    // Vérifier si la porte est accessible
    public boolean estAccessible() {
        return accessible;
    }

    public boolean estVisible() {
        return visible;
    }

    // Vérifier si la porte est ouverte
    public boolean estOuverte() {
        return ouverte;
    }

    // Position de la porte
    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}
