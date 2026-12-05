package fr.ul.acl.model;

public class Heros {

    private int x;
    private int y;
    private int directionX = 0;
    private int directionY = 1; // Par défaut vers le bas
    private int health = 4;
    private int cristalCounter = 0;
    private final Inventaire inventaire = new Inventaire(8);
    
    public Heros(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    
    public int getDirectionX() { return directionX; }
    public int getDirectionY() { return directionY; }

    public int getHealth() { return health; }
    public int getMineralsQuantity() { return cristalCounter; }
    public Inventaire getInventaire() { return inventaire; }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void deplacer(int dx, int dy, Labyrinthe labyrinthe) {
        if (dx != 0 || dy != 0) {
            this.directionX = dx;
            this.directionY = dy;
        }

        int nouvelX = x + dx;
        int nouvelY = y + dy;

        if (labyrinthe.deplacementPossible(nouvelX, nouvelY)
                && !labyrinthe.estOccupeeParMonstre(nouvelX, nouvelY)) {
            x = nouvelX;
            y = nouvelY;
        }
    }
    
    public void soigner(int qnt) {
        health = Math.min(4, health + qnt);
    }
    
    public void ajouterCristal(int qnt) {
        cristalCounter = Math.min(99, cristalCounter + qnt);
    }
}