package fr.ul.acl.model;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
public class MissionFinale extends Mission {
    private int monstresFacilesElimines;
    private int monstresIntermediairesElimines;
    private int monstresDifficilesElimines;
    private boolean chevalierVaincu;
    private boolean princesseLiberee;
    // Empêche de compter deux fois le même monstre.
    private Set<Monstre> monstresComptes;
    public MissionFinale() {
        reinitialiser();
    }

    /**
     * Enregistre l'élimination d'un monstre.
     * Cette méthode doit être appelée uniquement après une élimination réelle.
     */
    public void enregistrerMonstreElimine(Monstre monstre) {

        if (monstre == null || !monstre.estElimine()) {
            return;
        }

        if (!monstresComptes.add(monstre)) {
            return;
        }

        // Le chevalier est aussi un Monstre :
        // il faut donc vérifier son type avant sa difficulté.
        if (monstre instanceof Chevalier) {
            chevalierVaincu = true;
            return;
        }

        switch (monstre.getDifficulte()) {

            case "facile":
                if (monstresFacilesElimines < 5) {
                    monstresFacilesElimines++;
                }
                break;

            case "intermediaire":
                if (monstresIntermediairesElimines < 3) {
                    monstresIntermediairesElimines++;
                }
                break;

            case "difficile":
                if (monstresDifficilesElimines < 2) {
                    monstresDifficilesElimines++;
                }
                break;

            default:
                break;
        }
    }

    public boolean groupesMonstresElimines() {
        return monstresFacilesElimines >= 5
                && monstresIntermediairesElimines >= 3
                && monstresDifficilesElimines >= 2;
    }

    /**
     * La princesse ne peut être libérée qu'après
     * l'élimination des groupes et du chevalier.
     */
    public boolean libererPrincesse() {

        if (!groupesMonstresElimines() || !chevalierVaincu) {
            return false;
        }

        princesseLiberee = true;
        return true;
    }
    @Override
    public boolean estTerminee() {
        return groupesMonstresElimines()
                && chevalierVaincu
                && princesseLiberee;
    }
    @Override
    public String getDescription() {
        return "Éliminer les monstres, vaincre le chevalier et libérer la princesse.";
    }
    @Override
    public void reinitialiser() {
        monstresFacilesElimines = 0;
        monstresIntermediairesElimines = 0;
        monstresDifficilesElimines = 0;
        chevalierVaincu = false;
        princesseLiberee = false;
        monstresComptes = Collections.newSetFromMap(
                new IdentityHashMap<Monstre, Boolean>()
        );
    }
    public int getMonstresFacilesElimines() {
        return monstresFacilesElimines;
    }
    public int getMonstresIntermediairesElimines() {
        return monstresIntermediairesElimines;
    }
    public int getMonstresDifficilesElimines() {
        return monstresDifficilesElimines;
    }
    public boolean isChevalierVaincu() {
        return chevalierVaincu;
    }
    public boolean isPrincesseLiberee() {
        return princesseLiberee;
    }
    public String getMessageVictoire() {
        if (!estTerminee()) {
            return null;
        }

        return "Félicitations ! Vous avez vaincu le chevalier "
                + "et libéré la princesse. Vous avez gagné !";
    }
}