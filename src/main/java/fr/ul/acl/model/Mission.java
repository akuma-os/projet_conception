package fr.ul.acl.model;

/**
 * Classe abstraite représentant une mission du labyrinthe.
 * Chaque chambre possède une mission avec ses propres objectifs.
 */
public abstract class Mission {

    /**
     * Vérifie si les objectifs de la mission sont atteints.
     */
    public abstract boolean estTerminee();

    /**
     * Retourne la description de la mission.
     */
    public abstract String getDescription();

    /**
     * Réinitialise la progression de la mission.
     */
    public abstract void reinitialiser();
}