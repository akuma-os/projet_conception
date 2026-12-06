package fr.ul.acl.model;

public class GestionnaireCombat {

    public int calculerDegats(Heros heros, Monstre monstre) {
        return 1;
    }

    public boolean estAPortee(Heros heros, Monstre monstre) {
        int distance = Math.abs(heros.getX() - monstre.getX())
                     + Math.abs(heros.getY() - monstre.getY());

        return distance == 1;
    }

    public void attaquer(Heros heros, Monstre monstre) {
        if (!monstre.estElimine() && estAPortee(heros, monstre)) {
            monstre.recevoirDegats(calculerDegats(heros, monstre));
        }
    }

    public boolean verifierElimination(Monstre monstre) {
        return monstre.estElimine();
    }

    /**
     * Attaque un monstre et indique s'il vient d'être éliminé.
     *
     * @return true si cette attaque a éliminé le monstre,
     *         false sinon.
     */
    public boolean attaquerEtVerifierElimination(
            Heros heros, Monstre monstre) {

        // Impossible d'attaquer un monstre déjà éliminé
        if (monstre.estElimine()) {
            return false;
        }

        // Le héros doit être à portée
        if (!estAPortee(heros, monstre)) {
            return false;
        }

        // Infliger les dégâts
        monstre.recevoirDegats(calculerDegats(heros, monstre));

        // Retourner true uniquement si cette attaque l'a éliminé
        return monstre.estElimine();
    }
    public void subitDegats(Heros heros, Monstre monstre) {
        if (heros.getHealth() > 0
                && !monstre.estElimine()
                && estAPortee(heros, monstre)) {
            //heros.recevoirDegats(calculerDegats(heros, monstre));
            heros.recevoirCoupMonstre();
        }
    }
}