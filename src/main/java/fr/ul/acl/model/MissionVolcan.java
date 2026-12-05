package fr.ul.acl.model;

public class MissionVolcan extends Mission {

    private boolean parcoursTermine;
    private int nombrePiegesDeclenches;
    private static final int OBJECTIF_CRISTAUX = 5;
    private int cristauxCollectes = 0;

    public MissionVolcan() {
        reinitialiser();
    }
    public void enregistrerCristalCollecte() {
        if (cristauxCollectes < OBJECTIF_CRISTAUX) {
            cristauxCollectes++;
        }
    }

    public void retirerCristaux(int quantite) {
        cristauxCollectes = Math.max(0, cristauxCollectes - quantite);
    }

    public int getCristauxCollectes() {
        return cristauxCollectes;
    }

    @Override
    public boolean estTerminee() {
        return cristauxCollectes >= OBJECTIF_CRISTAUX;
    }

    @Override
    public String getDescription() {
        return "Collecter 5 cristaux dans la zone volcanique.";
    }

    @Override
    public void reinitialiser() {
        cristauxCollectes = 0;
    }
}