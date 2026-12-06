package fr.ul.acl.model;

public class Chevalier extends Monstre {

    public Chevalier(int x, int y, Zone zoneDeplacement) {
        super(x, y, 10, "boss", zoneDeplacement,
              new Zone(x - 8, y - 8, 17, 17));
    }

    @Override 
    public void agir(Heros heros, Labyrinthe labyrinthe){
        if (!estElimine() && detecterHeros(heros)) {
            poursuivreHeros(heros, labyrinthe);
        }
    }
}