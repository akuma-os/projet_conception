package fr.ul.acl.model;
import java.util.Collections;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ConstructeurChambres {
    private static final TypeDecor[][] THEMES = {
        {TypeDecor.ARBRE_VERT, TypeDecor.RUINE_BLANCHE},
        {TypeDecor.ARBRE_AUTOMNE, TypeDecor.ROCHER_GRIS},
        {TypeDecor.ARBRE_MORT, TypeDecor.ROCHER_BEIGE},
        
        {
            TypeDecor.ARBRE_VERT, TypeDecor.RUINE_BLANCHE, TypeDecor.ARBRE_AUTOMNE,
            TypeDecor.ARBRE_MORT, TypeDecor.ROCHER_GRIS, TypeDecor.ROCHER_BEIGE
        }
    };
    
    private static final TypeRessource[][] RESSOURCE = {
          
            { TypeRessource.CRISTAL_BLEU, TypeRessource.CRISTAL_JAUNE },
            { TypeRessource.POTION,TypeRessource.CRISTAL_VIOLET},
            {TypeRessource.CRISTAL_ROUGE,
                TypeRessource.CRISTAL_ROUGE,
                TypeRessource.CRISTAL_ROUGE,
                TypeRessource.ARME,
                TypeRessource.POTION_EMPOISONNEE},
                            
            {
            	TypeRessource.POTION, TypeRessource.ARME,TypeRessource.CRISTAL_VIOLET, TypeRessource.POTION_EMPOISONNEE, 
            	TypeRessource.CRISTAL_BLEU, TypeRessource.CRISTAL_JAUNE, TypeRessource.CRISTAL_ROUGE 
            },
        };
  
    private static final TypeRessource[][] CLE = {
            {TypeRessource.CLE},
            {TypeRessource.CLE}
    };                
    private ConstructeurChambres() {
    }

    public static List<Chambre> creerChambresParDefaut() {
        List<Chambre> chambres = new ArrayList<>();
        int[][] grille12 = {
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1},
            {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
            {1, 0, 1, 1, 1, 0, 2, 1, 1, 0, 0, 1},
            {1, 0, 0, 0, 1, 0, 0, 0, 1, 0, 5, 1},
            {1, 2, 0, 0, 1, 0, 1, 0, 1, 0, 0, 1},
            {1, 0, 0, 0, 1, 0, 1, 0, 0, 0, 0, 1},
            {1, 0, 1, 1, 1, 0, 1, 1, 1, 1, 0, 1},
            {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4, 1},
            {1, 0, 2, 1, 1, 0, 2, 1, 1, 0, 0, 1},
            {1, 0, 0, 0, 1, 0, 0, 0, 1, 0, 0, 1},
            {1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1},
            {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1}
        };
       
        chambres.add(creerChambre(0, grille12));
        chambres.get(0).setMission(new MissionDestructionObstacles());
        chambres.add(creerChambre(1, genererGrille(20, 1)));
        chambres.get(1).setMission(new MissionEliminationMonstres());
        chambres.add(creerChambre(2, genererGrille(30, 2)));
        chambres.get(2).setMission(new MissionVolcan());
        chambres.add(creerChambre(3, genererGrille(50, 3)));
        chambres.get(3).setMission(new MissionFinale());
        return chambres;
    }
    //Ajouter des trous dans la chambre volcanique (id = 2)
    private static void ajouterTrousVolcan(Chambre chambre) {

        Random random = new Random();
        int nombreTrous = 12;
        int trousAjoutes = 0;
        
        while (trousAjoutes < nombreTrous) {

            int x = 1 + random.nextInt(chambre.getLargeur() - 2);
            int y = 1 + random.nextInt(chambre.getHauteur() - 2);

            // Ne pas placer de trou sur le départ
            if (x == 1 && y == 1) {
                continue;
            }

            // Ne pas placer de trou sur la zone questionnaire
            ZoneQuestionnaire zone = chambre.getZoneQuestionnaire();
            if (zone != null
                    && x == zone.getX()
                    && y == zone.getY()) {
                continue;
            }
            if (zone != null && zone.contientHeros(x, y)) {
                continue;
            }

            // Ne pas placer de trou sur la porte
            Porte porte = chambre.getPorte();

            if (porte != null && porte.getX() == x && porte.getY() == y) {
                continue;
            }

            // ajouterTrou vérifie que la case est libre
            if (chambre.getGrille()[y][x] == Chambre.CASE_LIBRE) {
                chambre.ajouterTrou(x, y);
                trousAjoutes++;
            }
        }

        System.out.println("Nombre de trous dans la chambre volcanique : "
                + trousAjoutes);
    }
        
    private static void ajouterZoneCentrale(Chambre chambre, int[][] grille) {

        int hauteur = grille.length;
        int largeur = grille[0].length;

        double centreX = (largeur - 1) / 2.0;
        double centreY = (hauteur - 1) / 2.0;

        boolean[][] visitees = new boolean[hauteur][largeur];

        // File pour parcourir les cases accessibles depuis le départ
        int[][] file = new int[hauteur * largeur][2];

        int debut = 0;
        int fin = 0;

        // Position initiale du héros
        file[fin][0] = 1;
        file[fin][1] = 1;
        fin++;

        visitees[1][1] = true;

        int[] dx = {0, 0, -1, 1};
        int[] dy = {-1, 1, 0, 0};

        int meilleureX = -1;
        int meilleureY = -1;
        double meilleureDistance = Double.MAX_VALUE;

        while (debut < fin) {

            int x = file[debut][0];
            int y = file[debut][1];
            debut++;

            // On cherche une case libre autre que le départ
            if (!(x == 1 && y == 1) && grille[y][x] == 0) {

                double distance = Math.pow(x - centreX, 2)
                        + Math.pow(y - centreY, 2);

                if (distance < meilleureDistance) {
                    meilleureDistance = distance;
                    meilleureX = x;
                    meilleureY = y;
                }
            }

            // Explorer les quatre cases voisines
            for (int i = 0; i < 4; i++) {

                int nx = x + dx[i];
                int ny = y + dy[i];

                if (nx > 0 && nx < largeur - 1
                        && ny > 0 && ny < hauteur - 1
                        && !visitees[ny][nx]
                        && grille[ny][nx] == 0) {

                    visitees[ny][nx] = true;

                    file[fin][0] = nx;
                    file[fin][1] = ny;
                    fin++;
                }
            }
        }

        if (meilleureX == -1) {
            throw new IllegalStateException(
                    "Aucune case accessible pour le questionnaire."
            );
        }

        chambre.ajouterZoneQuestionnaire(meilleureX, meilleureY);

        System.out.println(
                "Zone questionnaire chambre " + chambre.getId()
                + " : (" + meilleureX + ", " + meilleureY + ")"
        );
    }


    
    private static Chambre creerChambre(int id, int[][] grille) {

        Chambre chambre = new Chambre(id, "Chambre " + id, grille);
        // Dernière chambre : la princesse occupe une case fixe en bas à droite,
        // à l'opposé du héros (loin de l'inventaire affiché à droite).
        // Les cases voisines sont libérées pour qu'elle reste accessible.
        if (id == 3) {
            int px = grille[0].length - 2;
            int py = grille.length - 2;
            grille[py][px] = Chambre.CASE_LIBRE;
            grille[py][px - 1] = Chambre.CASE_LIBRE;
            grille[py - 1][px] = Chambre.CASE_LIBRE;
            chambre.placerPrincesse(px, py);
        } 
        
        TypeDecor[] themes = THEMES[id];
        TypeRessource[] ressource = RESSOURCE[id];
        TypeRessource[] cle = CLE[0];        	        	    		        	    		        	    
        for (int y = 0; y < grille.length; y++) {
            for (int x = 0; x < grille[y].length; x++) {

                if (grille[y][x] == 2) {
                    chambre.ajouterDecor(
                        new Decor(themes[(x + y) % themes.length], x, y)
                    );
                }
                
                if (grille[y][x] == 4) {
                    chambre.ajouterRessource(
                        new Ressource(ressource[(x + y) % ressource.length], x, y)
                    );
                }
                
                if (grille[y][x] == 5) {
                    chambre.ajouterCle(
                        new Ressource(cle[(x + y) % cle.length], x, y)
                    );
                }
            }
        }


        // Ajouter une zone de questionnaire au centre de la chambre
        if (id != 3) {
            ajouterZoneCentrale(chambre, grille);
        }
        if (id == 0) {
                ajouterObstaclesSurCheminVersQuestionnaire(chambre);
                ajouterObstaclesAutourQuestionnaire(chambre);
            }
        // Ajouter une porte de sortie pour les chambres 0, 1 et 2
        if (id < 3) {
            chambre.ajouterPorte(grille[0].length - 2, 1);
        }
        // Ajouter les trous uniquement dans la chambre volcanique
        if (id == 2) {
            ajouterTrousVolcan(chambre);
        }

        ajouterMonstres(chambre);

        return chambre;
    }
     private static void ajouterObstaclesSurCheminVersQuestionnaire(
            Chambre chambre) {
        ZoneQuestionnaire zone = chambre.getZoneQuestionnaire();
        List<int[]> chemin = trouverChemin(
                chambre, 1, 1, zone.getX(), zone.getY());
        int dernierIndexEligible = chemin.size() - 3;
        int premierIndex = Math.min(3, dernierIndexEligible);
        int[] indicesObstacles = premierIndex == dernierIndexEligible
                ? new int[] {premierIndex}
                : new int[] {premierIndex, dernierIndexEligible};

        for (int index : indicesObstacles) {
            int[] position = chemin.get(index);
            chambre.ajouterDecor(
                    new Decor(TypeDecor.ARBRE_VERT, position[0], position[1])
            );
        }
    }
    private static List<int[]> trouverChemin(
            Chambre chambre, int departX, int departY, int arriveeX, int arriveeY) {
        int hauteur = chambre.getHauteur();
        int largeur = chambre.getLargeur();
        boolean[][] visitees = new boolean[hauteur][largeur];
        int[][] precedentX = new int[hauteur][largeur];
        int[][] precedentY = new int[hauteur][largeur];
        int[][] file = new int[hauteur * largeur][2];

        for (int y = 0; y < hauteur; y++) {
            for (int x = 0; x < largeur; x++) {
                precedentX[y][x] = -1;
                precedentY[y][x] = -1;
            }
        }

        int[] dx = {0, 0, -1, 1};
        int[] dy = {-1, 1, 0, 0};
        int debut = 0;
        int fin = 0;

        file[fin++] = new int[] {departX, departY};
        visitees[departY][departX] = true;

        while (debut < fin && !visitees[arriveeY][arriveeX]) {
            int[] position = file[debut++];
            for (int direction = 0; direction < dx.length; direction++) {
                int x = position[0] + dx[direction];
                int y = position[1] + dy[direction];

                if (x < 0 || x >= largeur || y < 0 || y >= hauteur
                        || visitees[y][x]
                        || chambre.getGrille()[y][x] != Chambre.CASE_LIBRE) {
                    continue;
                }

                visitees[y][x] = true;
                precedentX[y][x] = position[0];
                precedentY[y][x] = position[1];
                file[fin++] = new int[] {x, y};
            }
        }

        if (!visitees[arriveeY][arriveeX]) {
            throw new IllegalStateException(
                    "Aucun chemin accessible vers le questionnaire."
            );
        }

        List<int[]> chemin = new ArrayList<>();
        int x = arriveeX;
        int y = arriveeY;
        while (x != departX || y != departY) {
            chemin.add(new int[] {x, y});
            int precedent = precedentX[y][x];
            y = precedentY[y][x];
            x = precedent;
        }
        chemin.add(new int[] {departX, departY});
        Collections.reverse(chemin);
        return chemin;
    }
    private static void ajouterObstaclesAutourQuestionnaire(Chambre chambre) {
        ZoneQuestionnaire zone = chambre.getZoneQuestionnaire();
        int[] dx = {0, 0, -1, 1};
        int[] dy = {-1, 1, 0, 0};

        for (int i = 0; i < dx.length; i++) {
            int x = zone.getX() + dx[i];
            int y = zone.getY() + dy[i];

            if (x >= 0 && x < chambre.getLargeur()
                    && y >= 0 && y < chambre.getHauteur()
                    && chambre.getGrille()[y][x] == Chambre.CASE_LIBRE) {
                chambre.ajouterDecor(
                        new Decor(TypeDecor.ARBRE_VERT, x, y)
                );
            }
        }
    }
    private static int[][] genererGrille(int taille, int variante) {
        
    	int[][] grille = new int[taille][taille];
        for (int y = 0; y < taille; y++) {
            for (int x = 0; x < taille; x++) {
                if (x == 0 || y == 0 || x == taille - 1 || y == taille - 1) {
                    grille[y][x] = 1;
                }
            }
        }

        for (int y = 2; y < taille - 2; y++) {
            for (int x = 2; x < taille - 2; x++) {
                boolean murVertical = (x + variante * 2) % (4 + variante) == 0;
                boolean murHorizontal = (y + variante * 2) % (5 + variante) == 0;
                if (murVertical || murHorizontal) {
                    grille[y][x] = 1;
                }
            }
        }

        for (int x = 2; x < taille - 2; x++) {
            if ((x + variante * 2) % (4 + variante) != 0) {
                continue;
            }
            int debutSegment = 2;
            for (int y = 2; y <= taille - 2; y++) {
                boolean finGrille = y == taille - 2;
                boolean murHorizontal = !finGrille
                    && (y + variante * 2) % (5 + variante) == 0;
                if (finGrille || murHorizontal) {
                    if (debutSegment < y) {
                        int ouvertureY = debutSegment + (y - debutSegment - 1) / 2;
                        grille[ouvertureY][x] = 0;
                    }
                    debutSegment = y + 1;
                }
            }
        }

        for (int y = 2; y < taille - 2; y++) {
            if ((y + variante * 2) % (5 + variante) != 0) {
                continue;
            }
            int debutSegment = 2;
            for (int x = 2; x <= taille - 2; x++) {
                boolean finGrille = x == taille - 2;
                boolean murVertical = !finGrille
                    && (x + variante * 2) % (4 + variante) == 0;
                if (finGrille || murVertical) {
                    if (debutSegment < x) {
                        int ouvertureX = debutSegment + (x - debutSegment - 1) / 2;
                        grille[y][ouvertureX] = 0;
                    }
                    debutSegment = x + 1;
                }
            }
        }
        //génère obstacle
        for (int y = 2; y < taille - 2; y++) {
            for (int x = 2; x < taille - 2; x++) {
                if (grille[y][x] == 0
                    && grille[y - 1][x] == 0
                    && grille[y + 1][x] == 0
                    && grille[y][x - 1] == 0
                    && grille[y][x + 1] == 0
                    && (x * 3 + y * 5 + variante) % 17 == 0) {
                    grille[y][x] = 2;
                }
                
            }
        }
        
      //génère clé
        
        for (int y = 2; y < taille - 2; y++) {
            for (int x = 2; x < taille - 2; x++) {
            	
                if (grille[y][x] == 0
                    && grille[y - 1][x] == 1
                    && grille[y + 1][x] == 0
                    && grille[y][x - 1] == 0
                    && grille[y][x + 1] == 0
                    && (x * 3 + y * 5 + variante) % 17 == 0){
                	grille[y][x] = 5;
                }
                
            }
        }
        
        // Génère les ressources
        for (int y = 2; y < taille - 2; y++) {
            for (int x = 2; x < taille - 2; x++) {

                boolean caseDisponible =
                        grille[y][x] == 0
                        && grille[y - 1][x] != 4
                        && grille[y + 1][x] != 4
                        && grille[y][x - 1] != 4
                        && grille[y][x + 1] != 4;

                boolean placerRessource;

                if (variante == 2) {
                    // Chambre volcanique : davantage de ressources
                    placerRessource = (x * 3 + y * 5 + variante) % 11 == 0;
                } else {
                    // Autres chambres : fréquence initiale
                    placerRessource = (x * 3 + y * 5 + variante) % 17 == 0;
                }

                if (caseDisponible && placerRessource) {
                    grille[y][x] = 4;
                }
            }
        }
        return grille;
}
        
    private static void ajouterMonstres(Chambre chambre) {

        if (chambre.getId() == 1) {
            for (int i = 0; i < 10; i++) {
                placerMonstre(chambre, "zombie");
            }
        }

        if (chambre.getId() == 3) {


            for (int i = 0; i < 5; i++) {
                placerMonstre(chambre, "facile");
            }

        }
    }
    private static void placerMonstre(Chambre chambre, String type, int herosX, int herosY) {

        Random random = new Random();
        int x;
        int y;

        do {
            x = 1 + random.nextInt(chambre.getLargeur() - 2);
            y = 1 + random.nextInt(chambre.getHauteur() - 2);

        } while (chambre.getGrille()[y][x] != Chambre.CASE_LIBRE
                || (x == 1 && y == 1)
                || (x == herosX && y == herosY)
                || chambre.estOccupeeParMonstre(x, y)
                || (chambre.aPrincesse() 
                && x == chambre.getPrincesseX()
                && y == chambre.getPrincesseY()));

        Zone zone = new Zone(x - 4, y - 4, 9, 9);

        switch (type) {
            case "zombie":
                chambre.ajouterMonstre(new Zombie(x, y, zone));
                break;

            case "facile":
                chambre.ajouterMonstre(new MonstreFacile(x, y, zone));
                break;

            case "intermediaire":
                chambre.ajouterMonstre(new MonstreIntermediaire(x, y, zone));
                break;

            case "difficile":
                chambre.ajouterMonstre(new MonstreDifficile(x, y, zone));
                break;

            case "chevalier":
                chambre.ajouterMonstre(new Chevalier(x, y, zone));
                break;
        }
    }
    public static void ajouterVague(Chambre chambre, int vague, Heros heros) {
        if (vague == 2) {
            for (int i=0;i<3;i++) {
                placerMonstre(chambre, "intermediaire", heros.getX(), heros.getY());
            }
        }

        if (vague ==3) {
            for (int i=0;i<2;i++){
                placerMonstre(chambre, "difficile", heros.getX(), heros.getY());
            }
        }
    }
     public static void ajouterBossFinal(Chambre chambre) {

            int px = chambre.getLargeur() - 4;
            int py = chambre.getHauteur() - 4;

            // Faire apparaître la princesse
            chambre.placerPrincesse(px, py);

            // Faire apparaître le chevalier
            placerChevalierGardien(chambre);
        }


    // Le chevalier se tient juste à gauche de la princesse et reste près d'elle
    private static void placerChevalierGardien(Chambre chambre) {
        int px = chambre.getPrincesseX();
        int py = chambre.getPrincesseY();

        // Zone de déplacement : à gauche et au-dessus de la princesse (jamais sur sa case)
        Zone zone = new Zone(px - 8, py - 8, 17, 17);

        chambre.ajouterMonstre(new Chevalier(px - 1, py, zone));
    }

    private static void placerMonstre(Chambre chambre, String type){
        placerMonstre(chambre, type, 1,1);
    }
    
}
