package fr.ul.acl.model;

import java.util.HashSet;
import java.util.Set;

public class MissionEliminationMonstres extends Mission {

    private static final int NOMBRE_ZOMBIES_REQUIS = 10;

    private final Set<Zombie> zombiesElimines = new HashSet<>();

    @Override
    public boolean verifierObjectif(Heros heros, Chambre chambre) {
        if (heros == null || chambre == null) {
            throw new IllegalArgumentException(
                    "Le héros et la chambre ne peuvent pas être nuls.");
        }

        if (chambre.getId() != 1) {
            return false;
        }

        for (Monstre monstre : chambre.getMonstres()) {
            if (monstre instanceof Zombie && monstre.estElimine()) {
                zombiesElimines.add((Zombie) monstre);
            }
        }

        if (zombiesElimines.size() >= NOMBRE_ZOMBIES_REQUIS) {
            marquerReussie();
        }
        return estReussie();
    }

    public int getNombreZombiesElimines() {
        return zombiesElimines.size();
    }
}
