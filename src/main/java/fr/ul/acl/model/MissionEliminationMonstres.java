package fr.ul.acl.model;

public class MissionEliminationMonstres extends Mission {

    private static final int OBJECTIF_ZOMBIES = 10;

    private int zombiesElimines;

    public MissionEliminationMonstres() {
        reinitialiser();
    }

    /**
     * Met à jour le nombre de zombies éliminés.
     */
    public void verifierEliminations(Chambre chambre) {

        if (chambre == null || chambre.getId() != 1) {
            return;
        }

        zombiesElimines = 0;

        for (Monstre monstre : chambre.getMonstres()) {

            if (monstre instanceof Zombie && monstre.estElimine()) {
                zombiesElimines++;
            }
        }

        if (estTerminee()) {
            System.out.println("Mission chambre 1 terminée !");
        }
    }

    @Override
    public boolean estTerminee() {
        return zombiesElimines >= OBJECTIF_ZOMBIES;
    }

    @Override
    public String getDescription() {
        return "Éliminer les 10 zombies de la chambre.";
    }

    @Override
    public void reinitialiser() {
        zombiesElimines = 0;
    }

    public int getZombiesElimines() {
        return zombiesElimines;
    }
}