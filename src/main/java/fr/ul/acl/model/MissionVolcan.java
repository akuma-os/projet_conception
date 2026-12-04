package fr.ul.acl.model;

public class MissionVolcan extends Mission {

    private boolean parcoursTermine;
    private int nombrePiegesDeclenches;

    public MissionVolcan() {
        reinitialiser();
    }

    // Appelée lorsque le héros atteint la sortie de la zone volcanique.
    public void validerParcours() {
        parcoursTermine = true;
    }

    // Appelée par le système de pièges de Jules.
    public void enregistrerPiegeDeclenche() {
        nombrePiegesDeclenches++;
    }

    @Override
    public boolean estTerminee() {
        return parcoursTermine;
    }

    @Override
    public String getDescription() {
        return "Traverser la zone volcanique et atteindre la sortie.";
    }

    @Override
    public void reinitialiser() {
        parcoursTermine = false;
        nombrePiegesDeclenches = 0;
    }

    public int getNombrePiegesDeclenches() {
        return nombrePiegesDeclenches;
    }
}