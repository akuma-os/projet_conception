package fr.ul.acl.model;
import engine.Cmd;
import engine.Game;
public class LabyrintheGame implements Game {
		/*
	  private static final TypeRessource[][] RESSOURCE = {
	          
	            {TypeRessource.CLE, TypeRessource.CRISTAL_BLEU, TypeRessource.CRISTAL_JAUNE },
	            { TypeRessource.POTION,TypeRessource.CRISTAL_VIOLET},
	            {TypeRessource.ARME,TypeRessource.CRISTAL_ROUGE },
	            
	            {
	            	TypeRessource.CLE, TypeRessource.POTION, TypeRessource.ARME,TypeRessource.CRISTAL_VIOLET, 
	            	TypeRessource.CRISTAL_BLEU, TypeRessource.CRISTAL_JAUNE, TypeRessource.CRISTAL_ROUGE 
	            },
	        };
	   */
	//intirialisation de affiche porte
    private  boolean AffichePorte = false;
    private boolean victoire = false;
    public boolean GetAffichePorte() {
    	return AffichePorte;
    }
    
    public void SetAffichePorte(boolean AffichePorte) {
    	this.AffichePorte = AffichePorte;
    }
    
    
	public boolean RessourceEstTouche = false;
    private GestionnaireProgression gestionnaireProgression;
    private Heros heros;
    private Labyrinthe labyrinthe;
    private int compteurTours = 0;
    private int vagueActuelle = 1;
    private final GestionnaireCombat gestionnaireCombat = new GestionnaireCombat();

    private boolean questionnaireDeclenche;
    private boolean questionnaireEnAttente;
    public LabyrintheGame() {
        this.labyrinthe = new Labyrinthe();
        this.heros = new Heros(1, 1);
        BanqueQuestions banqueQuestions = new BanqueQuestions();
        this.gestionnaireProgression =
            new GestionnaireProgression(banqueQuestions);
        this.questionnaireDeclenche = false;
        this.questionnaireEnAttente = false;
         // TEST TEMPORAIRE : mission considérée comme terminée
        //validerMissionActuelle();
    }

    // Appelée lorsque la mission de la chambre actuelle est terminée
    public void validerMissionActuelle() {

        Chambre chambreActuelle = labyrinthe.getChambreActuelle();

        // La chambre finale ne suit pas le système porte/questionnaire.
        if (chambreActuelle.getId() == 3) {
                return;
        }
        // 1. Le gestionnaire valide la mission
        gestionnaireProgression.validerMission();

        // 2. Si la porte devient accessible,
        // on la rend réellement visible dans la chambre
        if (gestionnaireProgression.estPorteAccessible()) {
       
            chambreActuelle.rendrePorteAccessible();
            chambreActuelle.rendreZoneQuestionnaireAccessible();
        }
    }
    // Simuler la fin de mission pour les tests
    public void simulerMissionTerminee() {
        validerMissionActuelle();
    }
    private void verifierZoneQuestionnaire() {

        Chambre chambreActuelle = labyrinthe.getChambreActuelle();

        // La chambre finale ne possède pas de questionnaire
        if (chambreActuelle.getId() >= 3) {
            return;
        }

        if (chambreActuelle.estDansZoneQuestionnaire(
                heros.getX(), heros.getY())) {

            if (!questionnaireDeclenche) {

                gestionnaireProgression.lancerQuestionnaire();

                questionnaireDeclenche = true;
                questionnaireEnAttente = true;

                System.out.println("Zone de questionnaire atteinte !");
            }
        }
    }
    private void verifierTransition() {

        int x = heros.getX();
        int y = heros.getY();

        Chambre chambreActuelle = labyrinthe.getChambreActuelle();

        // Vérifier si le héros se trouve sur une porte // la porte existe, mais tant que le joueur ne récupère pas la clé, la porte n'est pas affiché et son interaction est impossible
        if (chambreActuelle.estPorte(x, y)) {

            // Le passage est autorisé uniquement si le questionnaire
            // a été validé et que la progression autorise la transition
            if (gestionnaireProgression.estQuestionnaireReussi()
                    && gestionnaireProgression.autoriserTransition()) {

                int idChambreActuelle = chambreActuelle.getId();

                if (idChambreActuelle < 3) {

                    int nouvelId = idChambreActuelle + 1;

                    boolean progressionValidee =
                            gestionnaireProgression.passerChambreSuivante();

                    if (progressionValidee) {

                        labyrinthe.changerChambre(nouvelId);

                        heros.setPosition(1, 1);    
                        if (idChambreActuelle == 2) {
                            resetInventaire();
                        }    

                        questionnaireDeclenche = false;
                        questionnaireEnAttente = false;

                        //simulerMissionTerminee();
                    }
                }
            }
        }
    }
    //on reset l'inventaire pour retirer les cristaux de l'inventaire
    private void resetInventaire () {
	    int quantiteCristaux = heros.getMineralsQuantity();
	  
    	heros.getInventaire().retirerCristauxInventaire();
    	heros.retirerCristal(quantiteCristaux);

    }
    private void verifierHeroMort() {

        if (heros.getHealth() > 0) {
            return;
        }

        int idChambreActuelle =
                labyrinthe.getChambreActuelle().getId();

        // Revenir à la chambre précédente
        int nouvelId = Math.max(0, idChambreActuelle - 1);

        // Synchroniser et réinitialiser la progression
        gestionnaireProgression.revenirApresMort(nouvelId);

        // Changer de chambre
        labyrinthe.changerChambre(nouvelId);

        // Réinitialiser la mission de cette chambre
        Chambre chambreRetour = labyrinthe.getChambreActuelle();

        Mission mission = chambreRetour.getMission();

        if (mission != null) {
            mission.reinitialiser();
        }

        // Réinitialiser le héros
        heros.setPosition(1, 1);
        heros.soigner(4);

        // Réinitialiser l'état du questionnaire
        questionnaireDeclenche = false;
        questionnaireEnAttente = false;

        System.out.println(
            "Le héros est mort ! Retour à la chambre "
            + nouvelId + ". Mission et questionnaire à refaire."
        );
    }
    protected boolean InteractionRessource () {
            
        int x = heros.getX();
        int y = heros.getY();
        int health = heros.getHealth();
        int cristalQuantity = heros.getMineralsQuantity();
    
        
        Chambre chambreActuelle = labyrinthe.getChambreActuelle();
        boolean cleObtenus = chambreActuelle.estCle(x,y);
        Ressource ressourceObtenus = chambreActuelle.estRessource(x,y);
        TypeRessource type = (ressourceObtenus != null) ? ressourceObtenus.getType() : null;
        
        boolean potionObtenus = chambreActuelle.estPotionVie(x, y); 
        boolean potionEmpoisonneeObtenus = chambreActuelle.estPotionEmpoisonnee(x, y); 
        boolean cristalObtenus = chambreActuelle.estCristal(x, y); 
        boolean armeObtenus = chambreActuelle.estArme(x, y); 
          
            
            
            if(potionObtenus || armeObtenus) {
                if (heros.getInventaire().estPlein()) {
                    return false;
                }
            }
            
            
            if(chambreActuelle.RetirerRessource(x, y)) {
                
                //interaction clé
                if(cleObtenus) {
                System.out.println("Heros a toucher clé");
                
                //SetAffichePorte(true);
                return true;
                
                }
                
                //interaction cristaux
                                
            if (cristalObtenus) {
                System.out.println("Heros a toucher cristal !");

                // Ajouter le cristal à l'inventaire du héros
                //heros.getInventaire().ajouterItem(type);
                heros.ajouterCristal(1);

                // Mettre à jour la progression de MissionVolcan
                if (chambreActuelle.getId() == 2) {
                    Mission mission = chambreActuelle.getMission();

                    if (mission instanceof MissionVolcan) {
                        ((MissionVolcan) mission).enregistrerCristalCollecte();
                        heros.getInventaire().ajouterItem(type);
                    }
                }

                System.out.println(heros.getMineralsQuantity());
                return true;
            }
                
            
                
                //interaction vie
                if(potionObtenus) {
                    System.out.println("Heros a toucher une potion de vie !");
                    heros.getInventaire().ajouterItem(type);
                    System.out.println(heros.getInventaire());
                
                }
                
                
                if (potionEmpoisonneeObtenus) {
                    System.out.println("Héros a touché une potion empoisonnée !");

                    // La potion ne retire pas de vie.
                    // Elle fait perdre un cristal si le héros en possède un.
                    boolean cristalRetire = heros.getInventaire().retirerCristal();

                    if (cristalRetire) {
                        heros.retirerCristal(1);

                        // Mettre à jour la mission uniquement dans la chambre volcanique.
                        if (chambreActuelle.getId() == 2) {
                            Mission mission = chambreActuelle.getMission();

                            if (mission instanceof MissionVolcan) {
                                ((MissionVolcan) mission).retirerCristaux(1);
                            }
                        }
                        

                        System.out.println("Un cristal a été perdu !");
                    } else {
                        System.out.println("Aucun cristal à retirer.");
                        heros.recevoirDegats(1);
                    }

                    System.out.println("Cristaux restants : "
                            + heros.getMineralsQuantity());
                }

                if(armeObtenus) {
                    System.out.println("heros a toucher une arme !");
                    heros.getInventaire().ajouterItem(type);
                    System.out.println(heros.getInventaire());
                }
                
                System.out.println("Heros a toucher ressource");
                return true;
            }
            return false;
        }
        
    public void utiliserItem(int index) {
        TypeRessource type = heros.getInventaire().getRessource(index);
        System.out.println("3. utiliserItem index=" + index
                + " type=" + heros.getInventaire().getRessource(index));
        if (type == null) return;

        switch (type) {
            case POTION:
                if (heros.getHealth() < 4) {
                    heros.soigner(1);
                    heros.getInventaire().retirerIndexItem(index);
                }
                break;
            case ARME :
                heros.getInventaire().retirerIndexItem(index);
                break;
            case POTION_EMPOISONNEE:
                heros.getInventaire().retirerIndexItem(index);
            	
            	heros.getMineralsQuantity();

                // Retirer les cristaux de l'inventaire du héros
                // et récupérer la quantité réellement perdue.

                // Mettre à jour le compteur de MissionVolcan
                break;
            default:
                break;
        }
    }
    private boolean verifierChuteDansTrou() {
        Chambre chambre = labyrinthe.getChambreActuelle();
        int health = heros.getHealth();
        if (chambre.getId() != 2) {
            return false;
        }

        if (chambre.estTrou(heros.getX(), heros.getY())) {
            heros.setPosition(1, 1);
            System.out.println("Le héros est tombé dans un trou !");
            System.out.println("Vie héros :" + health);
            heros.recevoirDegats(1);
            return true;
        }

        return false;
    }
    @Override
    public void evolve(Cmd userCmd) {

        switch (userCmd) {

            case UP:
                heros.deplacer(0, -1, labyrinthe);
                break;

            case DOWN:
                heros.deplacer(0, 1, labyrinthe);
                break;

            case LEFT:
                heros.deplacer(-1, 0, labyrinthe);
                break;

            case RIGHT:
                heros.deplacer(1, 0, labyrinthe);
                break;

            case ATTACK:

                // Priorité à la destruction d'un obstacle devant le héros
                if (!detruireObstacleDevant()) {

                    // S'il n'y a pas d'obstacle, attaquer un monstre
                    attaquerMonstre();
                }

                break;

            case IDLE:
            default:
                break;
        }
        verifierChuteDansTrou();
        // Vérifier si le héros est entré dans la zone de questionnaire
        verifierZoneQuestionnaire();

        // Vérifier ensuite la porte
        verifierTransition();

        // Vérifier l'interaction avec les ressources
        InteractionRessource();

        verifierVagues();

        verifierSauvetagePrincesse();
        // Vérifier si la mission de la chambre est terminée
        verifierMissionActuelle();
        //verifier si le héros n'as plus de vie
        verifierHeroMort();
        deplacerMonstres();
    }

    public Heros getHeros() {
        return heros;
    }

    public Labyrinthe getLabyrinthe() {
        return labyrinthe;
    }

    private void deplacerMonstres() {
        compteurTours++;

        if (compteurTours >= 5) {

            for (Monstre monstre : labyrinthe.getMonstres()) {

                if (monstre.estElimine()) {
                    continue;
                }

                // Si le monstre est déjà adjacent au héros,
                // il attaque sans se déplacer.
                if (gestionnaireCombat.estAPortee(heros, monstre)) {

                    gestionnaireCombat.subitDegats(heros, monstre);

                } else {

                    // Sinon, il se déplace vers le héros
                    // ou aléatoirement.
                    monstre.agir(heros, labyrinthe);
                }
            }

            compteurTours = 0;
        }
    }

    private void verifierVagues() {
        Chambre chambre = labyrinthe.getChambreActuelle();

        if (chambre.getId() != 3){
            return;
        }

        Mission mission = chambre.getMission();

        if(!(mission instanceof MissionFinale)) {
            return;
        }

        MissionFinale missionFinale = (MissionFinale) mission;

        //Passage à la deuxième vague : 

        if (vagueActuelle==1
            && missionFinale.getMonstresFacilesElimines() >=5) {
                vagueActuelle = 2;

                ConstructeurChambres.ajouterVague(chambre,2,heros);

                System.out.println("Vague 2 : monstres intermédiaires !");
            }
        
        //Passage à la troisième vague :

        else if (vagueActuelle == 2
                && missionFinale.getMonstresIntermediairesElimines() >=3) {
                    vagueActuelle = 3;

                    ConstructeurChambres.ajouterVague(chambre, 3, heros);
                    System.out.println("Vague 3 : monstres difficiles !");
                }
        
        //Apparition du chevalier et de la princesse :
    
        else if (vagueActuelle == 3 
                && missionFinale.groupesMonstresElimines()) {

                    int px = chambre.getLargeur() - 2;
                    int py = chambre.getHauteur() -2;

                    //attend que le héros quitte les cases d'apparition

                    if (heros.getY() == py
                        && (heros.getX() == px || heros.getX() == px -1)) {
                            return;
                        }

                    ConstructeurChambres.ajouterBossFinal(chambre);

                    vagueActuelle = 4;

                    System.out.println("Combat final contre le chevalier !");
                }
    }

    private void attaquerMonstre() {

        for (Monstre monstre : labyrinthe.getMonstres()) {

            if (monstre.estElimine()) {
                continue;
            }

            if (!gestionnaireCombat.estAPortee(heros, monstre)) {
                continue;
            }

            // Chambre 4 : suivi des éliminations pour la mission finale
            if (labyrinthe.getChambreActuelle().getId() == 3) {

                boolean elimination =
                        gestionnaireCombat.attaquerEtVerifierElimination(
                                heros, monstre
                        );

                if (elimination) {

                    Mission mission =
                            labyrinthe.getChambreActuelle().getMission();

                    if (mission instanceof MissionFinale) {
                        ((MissionFinale) mission)
                                .enregistrerMonstreElimine(monstre);
                    }
                }

            } else {
                // Les autres chambres conservent leur ancien système de combat.
                gestionnaireCombat.attaquer(heros, monstre);
            }

            // Une seule attaque par commande
            break;
        }
    }
    // Indique au contrôleur qu'un questionnaire doit être affiché
    public boolean estQuestionnaireEnAttente() {
        return questionnaireEnAttente;
    }

    // Récupérer la question actuelle
    public Question getQuestionActuelle() {
        return gestionnaireProgression.getQuestionActuelle();
    }

    // Transmettre la réponse du joueur au gestionnaire
    public boolean repondreQuestionnaire(String reponse) {

        return gestionnaireProgression.repondreQuestionnaire(reponse);
    }

    // Vérifier si le questionnaire est réussi
    public boolean estQuestionnaireReussi() {
        return gestionnaireProgression.estQuestionnaireReussi();
    }

    // Terminer l'affichage du questionnaire
    public void terminerQuestionnaire() {
        questionnaireEnAttente = false;
    }
    private void verifierMissionActuelle() {

        Chambre chambre = labyrinthe.getChambreActuelle();

        Mission mission = chambre.getMission();

        if (mission == null ) {
            return;
        }
        // Mise à jour de la mission de la chambre 0
        if (mission instanceof MissionDestructionObstacles) {

            ((MissionDestructionObstacles) mission)
                    .verifierPosition(heros, chambre);
        }

        // Mise à jour de la mission de la chambre 1
        else if (mission instanceof MissionEliminationMonstres) {

            ((MissionEliminationMonstres) mission)
                    .verifierEliminations(chambre);
        }
        // Vérifier si la mission est terminée
        if (!mission.estTerminee()) {
            return;
        }
        // Chambre 4 : la fin du jeu dépend de la mission finale.
        if (chambre.getId() == 3) {
            victoire = true;
            return;
        }

        // Chambres précédentes : on valide la mission une seule fois.
        if (!gestionnaireProgression.estMissionTerminee()) {
            validerMissionActuelle();
        }
    }
   
    private void verifierSauvetagePrincesse() {
        Chambre chambre = labyrinthe.getChambreActuelle();

        if (chambre.getId() !=3 || !chambre.aPrincesse()) {
            return;
        }
        int distance = Math.abs(heros.getX() - chambre.getPrincesseX())
                    + Math.abs(heros.getY() - chambre.getPrincesseY());
        
        if (distance <=1) {
            libererPrincesse();
        }
    }

    public void libererPrincesse() {

        Chambre chambre = labyrinthe.getChambreActuelle();

        if (chambre.getId() != 3) {
            return;
        }

        Mission mission = chambre.getMission();

        if (!(mission instanceof MissionFinale)) {
            return;
        }

        MissionFinale missionFinale = (MissionFinale) mission;

        if (missionFinale.libererPrincesse()) {
            verifierMissionActuelle();
        }
    }

    @Override
    public boolean isFinished() {
        return victoire;
    }

    public String getMessageVictoire() {

        Chambre chambre = labyrinthe.getChambreActuelle();

        MissionFinale mission =
                (MissionFinale) chambre.getMission();

        return mission.getMessageVictoire();
    }
    private boolean detruireObstacleDevant() {

        Chambre chambre = labyrinthe.getChambreActuelle();

        // Coordonnées de la case située devant le héros
        int xObstacle = heros.getX() + heros.getDirectionX();
        int yObstacle = heros.getY() + heros.getDirectionY();

        // Vérifier s'il y a un obstacle devant le héros
        if (chambre.estObstacle(xObstacle, yObstacle)) {

            chambre.detruireObstacle(xObstacle, yObstacle);

            System.out.println("Obstacle détruit !");

            return true;
        }

        return false;
    }
}
