package fr.ul.acl.model;

public abstract class Mission {

    protected boolean objectifAtteint;

    public abstract boolean verifierObjectif(Heros heros, Chambre chambre);

    public boolean estReussie() {
        return objectifAtteint;
    }

    protected void marquerReussie() {
        objectifAtteint = true;
    }
}
