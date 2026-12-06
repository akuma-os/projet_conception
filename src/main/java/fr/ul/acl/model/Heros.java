//Position du héros et déplacement.
package fr.ul.acl.model;

public class Heros {

    private int x;
    private int y;
    private int  health = 4;
    private int coupsMonstresRecus = 0;
    private int cristalCounter = 0;
    private final Inventaire inventaire = new Inventaire(8);
    private static final long DUREE_INVINCIBILITE = 1500;
    private long finInvincibilite = 0;
    // Direction vers laquelle regarde le héros
    // Par défaut : droite
    private int directionX = 1;
    private int directionY = 0;
    // Constructeur : position initiale du héros
    public Heros(int x, int y) {
        this.x = x;
        this.y = y;
    }    
    // Récupérer la position horizontale
    public int getX() {
        return x;
    }

    // Récupérer la position verticale
    public int getY() {
        return y;
    }
    public int getDirectionX() {
            return directionX;
    }

    public int getDirectionY() {
        return directionY;
    }
    //Récupérer la vie du heros
    public int getHealth () {
    return health;
    }
    
    //récuperer le nombre de cristaux
    public int getMineralsQuantity() {
    	return cristalCounter;
    }
    
    public Inventaire getInventaire() {
    	return inventaire;}
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void deplacer(int dx, int dy, Labyrinthe labyrinthe) {

        // Mémoriser la direction, même si le déplacement est bloqué
        if (dx != 0 || dy != 0) {
            directionX = dx;
            directionY = dy;
        }

        int nouvelX = x + dx;
        int nouvelY = y + dy;

        if (labyrinthe.deplacementPossible(nouvelX, nouvelY)
                && !labyrinthe.estOccupeeParMonstre(nouvelX, nouvelY)) {

            x = nouvelX;
            y = nouvelY;
        }
    }
    
    public boolean estInvincible() {
    	return System.currentTimeMillis() < finInvincibilite;
    }
    
    public void herosInvincible(long duree) {
    	finInvincibilite = System.currentTimeMillis() + duree;
    }
    
    public void soigner(int qnt) {
    	health = Math.min(4, health + qnt);
    }
    
    public void ajouterCristal(int qnt) {
    	cristalCounter = Math.min(99,  cristalCounter+qnt);
    }
    public void retirerCristal(int qnt) {
    	cristalCounter = Math.max(0, cristalCounter - qnt);
    }
    
    public void recevoirDegats(int degats) {
        if(estInvincible()) {
        	return;
        }
    	health = Math.max(0, health - degats);
        herosInvincible(DUREE_INVINCIBILITE);
    }

    public void recevoirCoupMonstre() {
        if (estInvincible() || health ==0) {
            return;
        }
        coupsMonstresRecus++;

        if (coupsMonstresRecus ==4){
            coupsMonstresRecus =0;
            recevoirDegats(1);
        }
        else {
            herosInvincible(DUREE_INVINCIBILITE);
        }
    }

  
    
   
}
