package fr.ul.acl;

import fr.ul.acl.model.BanqueQuestions;
import fr.ul.acl.model.Chambre;
import fr.ul.acl.model.ConstructeurChambres;
import fr.ul.acl.model.GestionnaireProgression;
import fr.ul.acl.model.Heros;
import fr.ul.acl.model.LabyrintheGame;
import fr.ul.acl.model.Mission;
import fr.ul.acl.model.MissionDestructionObstacles;
import fr.ul.acl.model.MissionEliminationMonstres;
import fr.ul.acl.model.Monstre;
import fr.ul.acl.model.Zombie;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class MissionTest {

    @Test
    public void missionForetNeDebloqueLaProgressionQuApresDestructionDesObstacles() {
        List<Chambre> chambres = ConstructeurChambres.creerChambresParDefaut();
        Chambre foret = chambres.get(0);
        Heros heros = new Heros(1, 1);
        GestionnaireProgression progression =
                new GestionnaireProgression(new BanqueQuestions());

        assertFalse(progression.verifierMission(heros, foret));
        assertFalse(progression.estPorteAccessible());
        assertFalse(progression.estZoneQuestionnaireAccessible());

        for (int y = 0; y < foret.getHauteur(); y++) {
            for (int x = 0; x < foret.getLargeur(); x++) {
                foret.detruireObstacle(x, y);
            }
        }

        assertTrue(progression.verifierMission(heros, foret));
        assertTrue(progression.estPorteAccessible());
        assertTrue(progression.estZoneQuestionnaireAccessible());
        assertTrue(foret.getMission().estReussie());
    }

    @Test
    public void jeuDebloqueLaPorteEtLaZoneApresLaDerniereDestruction() {
        LabyrintheGame jeu = new LabyrintheGame();
        Chambre foret = jeu.getLabyrinthe().getChambreActuelle();

        assertFalse(foret.estPorteAccessible());
        for (int y = 0; y < foret.getHauteur(); y++) {
            for (int x = 0; x < foret.getLargeur(); x++) {
                jeu.detruireObstacle(x, y);
            }
        }

        assertTrue(foret.estPorteAccessible());
        assertTrue(foret.getZoneQuestionnaire().estAccessible());
    }

    @Test
    public void missionZombiesCompteChaqueZombieElimineUneSeuleFois() {
        Chambre territoireZombies =
                ConstructeurChambres.creerChambresParDefaut().get(1);
        Mission mission = territoireZombies.getMission();
        Heros heros = new Heros(1, 1);
        int zombies = 0;

        assertTrue(mission instanceof MissionEliminationMonstres);
        assertFalse(mission.verifierObjectif(heros, territoireZombies));

        for (Monstre monstre : territoireZombies.getMonstres()) {
            if (monstre instanceof Zombie) {
                zombies++;
                if (zombies < 10) {
                    monstre.recevoirDegats(monstre.getPointsDeVie());
                }
            }
        }

        assertEquals(10, zombies);
        assertFalse(mission.verifierObjectif(heros, territoireZombies));
        assertEquals(9, ((MissionEliminationMonstres) mission)
                .getNombreZombiesElimines());

        for (Monstre monstre : territoireZombies.getMonstres()) {
            if (monstre instanceof Zombie && !monstre.estElimine()) {
                monstre.recevoirDegats(monstre.getPointsDeVie());
            }
        }

        assertTrue(mission.verifierObjectif(heros, territoireZombies));
        assertTrue(mission.verifierObjectif(heros, territoireZombies));
        assertEquals(10, ((MissionEliminationMonstres) mission)
                .getNombreZombiesElimines());
    }

    @Test
    public void obstacleHorsDeLaChambreOuNonBloquantNePeutPasEtreDetruit() {
        Chambre foret = ConstructeurChambres.creerChambresParDefaut().get(0);
        MissionDestructionObstacles mission =
                (MissionDestructionObstacles) foret.getMission();
        int obstaclesAvant = foret.getNombreObstacles();

        assertFalse(foret.detruireObstacle(-1, 0));
        assertFalse(foret.detruireObstacle(1, 1));
        assertEquals(obstaclesAvant, foret.getNombreObstacles());
        assertFalse(mission.estReussie());
    }
}
