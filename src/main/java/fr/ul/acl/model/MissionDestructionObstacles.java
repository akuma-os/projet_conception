package fr.ul.acl.model;

public class MissionDestructionObstacles extends Mission {

    private boolean arriveeAtteinte;

    public MissionDestructionObstacles() {
        reinitialiser();
    }

    /**
     * Vérifie si le héros a atteint une case adjacente
     * à la zone de questionnaire.
     */
    public void verifierPosition(Heros heros, Chambre chambre) {

        if (heros == null || chambre == null) {
            return;
        }

        if (chambre.getId() != 0 || arriveeAtteinte) {
            return;
        }

        ZoneQuestionnaire zone = chambre.getZoneQuestionnaire();

        if (zone == null) {
            return;
        }

        int xHeros = heros.getX();
        int yHeros = heros.getY();

        int xZone = zone.getX();
        int yZone = zone.getY();

        // Haut, bas, gauche ou droite de la zone
        if ((xHeros == xZone && yHeros == yZone - 1)
                || (xHeros == xZone && yHeros == yZone + 1)
                || (xHeros == xZone - 1 && yHeros == yZone)
                || (xHeros == xZone + 1 && yHeros == yZone)) {

            arriveeAtteinte = true;
            System.out.println("Mission chambre 0 terminée !");
        }
    }

    @Override
    public boolean estTerminee() {
        return arriveeAtteinte;
    }

    @Override
    public String getDescription() {
        return "Atteindre une case adjacente à la zone de questionnaire.";
    }

    @Override
    public void reinitialiser() {
        arriveeAtteinte = false;
    }
}