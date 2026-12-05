package fr.ul.acl;

import engine.Cmd;
import fr.ul.acl.model.Chambre;
import fr.ul.acl.model.Heros;
import fr.ul.acl.model.Labyrinthe;
import fr.ul.acl.model.LabyrintheGame;
import fr.ul.acl.model.MissionDestructionObstacles;
import fr.ul.acl.model.Question;
import fr.ul.acl.model.Ressource;
import fr.ul.acl.model.TypeRessource;
import fr.ul.acl.model.ZoneQuestionnaire;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class RoomZeroQuestionnaireTest {

    @Test
    public void missionRequiresTheHeroToReachTheQuestionnaireTile() {
        Chambre chambre = new Labyrinthe().getChambre(0);
        ZoneQuestionnaire zone = chambre.getZoneQuestionnaire();
        MissionDestructionObstacles mission =
                (MissionDestructionObstacles) chambre.getMission();
        Heros heros = new Heros(zone.getX(), zone.getY() - 1);

        assertFalse(mission.verifierObjectif(heros, chambre));

        heros.setPosition(zone.getX(), zone.getY());

        assertTrue(mission.verifierObjectif(heros, chambre));
    }

    @Test
    public void spaceDestroysFacingObstacleBlockingTheQuestionnaire() {
        LabyrintheGame game = new LabyrintheGame();
        Labyrinthe labyrinthe = game.getLabyrinthe();
        Chambre chambre = labyrinthe.getChambreActuelle();
        ZoneQuestionnaire zone = chambre.getZoneQuestionnaire();
        int[] target = trouverObstacleQuestionnaire(chambre, zone);

        assertNotNull("La zone doit être protégée par un obstacle destructible.", target);

        int dx = Integer.compare(target[0], zone.getX());
        int dy = Integer.compare(target[1], zone.getY());
        int heroX = target[0] + dx;
        int heroY = target[1] + dy;

        game.getHeros().setPosition(heroX, heroY);
        game.evolve(getCommand(-dx, -dy));
        game.evolve(Cmd.ATTACK);

        assertEquals(Chambre.CASE_LIBRE, chambre.getGrille()[target[1]][target[0]]);

        Cmd towardQuestionnaire = getCommand(-dx, -dy);
        game.evolve(towardQuestionnaire);
        game.evolve(towardQuestionnaire);
        assertEquals(zone.getX(), game.getHeros().getX());
        assertEquals(zone.getY(), game.getHeros().getY());
        assertTrue(game.estQuestionnaireEnAttente());
    }

    @Test
    public void exitDoorAppearsOnArrivalAndUnlocksAfterCorrectAnswer() {
        LabyrintheGame game = new LabyrintheGame();
        Chambre chambre = game.getLabyrinthe().getChambreActuelle();
        ZoneQuestionnaire zone = chambre.getZoneQuestionnaire();

        game.getHeros().setPosition(zone.getX(), zone.getY());
        game.evolve(Cmd.IDLE);

        assertTrue(game.estQuestionnaireEnAttente());
        assertTrue(zone.estAccessible());
        assertTrue(chambre.estPorteVisible());
        assertFalse(chambre.estPorteAccessible());
        assertFalse(game.getLabyrinthe().estPorte(
                chambre.getPorte().getX(), chambre.getPorte().getY()));
        Question question = game.getQuestionActuelle();
        assertNotNull(question);
        assertFalse(question.getEnonce().trim().isEmpty());
        assertFalse(question.getPropositions().isEmpty());

        assertFalse(game.repondreQuestionnaire("réponse incorrecte"));
        assertFalse(chambre.estPorteAccessible());

        question = game.getQuestionActuelle();
        assertTrue(game.repondreQuestionnaire(question.getBonneReponse()));
        assertTrue(chambre.estPorteAccessible());
    }

    @Test
    public void closingQuestionnaireAllowsReopeningAfterReturningToTheTile() {
        LabyrintheGame game = new LabyrintheGame();
        Chambre chambre = game.getLabyrinthe().getChambreActuelle();
        ZoneQuestionnaire zone = chambre.getZoneQuestionnaire();

        game.getHeros().setPosition(zone.getX(), zone.getY());
        game.evolve(Cmd.IDLE);
        Question originalQuestion = game.getQuestionActuelle();
        assertNotNull(originalQuestion);

        game.terminerQuestionnaire();
        assertFalse(game.estQuestionnaireEnAttente());

        int sortieY = zone.getY() - 1;
        if (chambre.estObstacle(zone.getX(), sortieY)) {
            assertTrue(game.detruireObstacle(zone.getX(), sortieY));
        }
        game.evolve(Cmd.UP);
        game.evolve(Cmd.DOWN);

        assertTrue(game.estQuestionnaireEnAttente());
        assertSame(originalQuestion, game.getQuestionActuelle());
    }

    @Test
    public void correctAnswerAllowsCrossingWithoutPhysicalKey() {
        LabyrintheGame game = new LabyrintheGame();
        Chambre chambre = game.getLabyrinthe().getChambreActuelle();
        ZoneQuestionnaire zone = chambre.getZoneQuestionnaire();

        game.getHeros().setPosition(zone.getX(), zone.getY());
        game.evolve(Cmd.IDLE);
        assertTrue(game.repondreQuestionnaire(
                game.getQuestionActuelle().getBonneReponse()));
        assertTrue(chambre.estPorteAccessible());
        assertFalse(game.getHeros().getInventaire()
                .contient(TypeRessource.CLE));

        game.getHeros().setPosition(
                chambre.getPorte().getX(), chambre.getPorte().getY());
        game.evolve(Cmd.IDLE);
        assertEquals(1, game.getLabyrinthe().getChambreActuelle().getId());
    }

    @Test
    public void extraObstaclesBlockTheRouteAndCanBeDestroyed() {
        Chambre chambre = new Labyrinthe().getChambre(0);
        ZoneQuestionnaire zone = chambre.getZoneQuestionnaire();
        List<int[]> chemin = trouverChemin(chambre, zone);
        int obstaclesSurChemin = 0;

        for (int[] position : chemin) {
            if (chambre.estObstacle(position[0], position[1])) {
                obstaclesSurChemin++;
                assertFalse(chambre.deplacementPossible(
                        position[0], position[1]));
                assertTrue(chambre.detruireObstacle(
                        position[0], position[1]));
            }
        }

        assertTrue("Des obstacles supplémentaires doivent bloquer le chemin.",
                obstaclesSurChemin >= 3);
        for (int[] position : chemin) {
            assertTrue(chambre.deplacementPossible(
                    position[0], position[1]));
        }
    }

    @Test
    public void everyRoomWithAnExitHasACollectibleKey() {
        Labyrinthe labyrinthe = new Labyrinthe();

        for (int id = 0; id < 3; id++) {
            assertNotNull("La chambre " + id + " doit contenir une clé.",
                    trouverCle(labyrinthe.getChambre(id)));
        }
    }

    private int[] trouverObstacleQuestionnaire(
            Chambre chambre, ZoneQuestionnaire zone) {
        int[] dx = {0, 0, -1, 1};
        int[] dy = {-1, 1, 0, 0};

        for (int i = 0; i < dx.length; i++) {
            int x = zone.getX() + dx[i];
            int y = zone.getY() + dy[i];
            int heroX = x + dx[i];
            int heroY = y + dy[i];

            if (chambre.estObstacle(x, y)
                    && chambre.deplacementPossible(heroX, heroY)) {
                return new int[] {x, y};
            }
        }

        return null;
    }

    private List<int[]> trouverChemin(
            Chambre chambre, ZoneQuestionnaire zone) {
        int hauteur = chambre.getHauteur();
        int largeur = chambre.getLargeur();
        boolean[][] visitees = new boolean[hauteur][largeur];
        int[][] precedentX = new int[hauteur][largeur];
        int[][] precedentY = new int[hauteur][largeur];
        int[][] file = new int[hauteur * largeur][2];
        int[] dx = {0, 0, -1, 1};
        int[] dy = {-1, 1, 0, 0};

        int debut = 0;
        int fin = 0;
        file[fin++] = new int[] {1, 1};
        visitees[1][1] = true;

        while (debut < fin && !visitees[zone.getY()][zone.getX()]) {
            int[] position = file[debut++];
            for (int direction = 0; direction < dx.length; direction++) {
                int x = position[0] + dx[direction];
                int y = position[1] + dy[direction];
                if (x < 0 || x >= largeur || y < 0 || y >= hauteur
                        || visitees[y][x]
                        || (chambre.getGrille()[y][x] != Chambre.CASE_LIBRE
                        && chambre.getGrille()[y][x] != Chambre.OBSTACLE)) {
                    continue;
                }

                visitees[y][x] = true;
                precedentX[y][x] = position[0];
                precedentY[y][x] = position[1];
                file[fin++] = new int[] {x, y};
            }
        }

        List<int[]> chemin = new ArrayList<>();
        int x = zone.getX();
        int y = zone.getY();
        while (x != 1 || y != 1) {
            chemin.add(new int[] {x, y});
            int suivantX = precedentX[y][x];
            int suivantY = precedentY[y][x];
            x = suivantX;
            y = suivantY;
        }
        chemin.add(new int[] {1, 1});
        Collections.reverse(chemin);
        return chemin;
    }

    private Cmd getCommand(int dx, int dy) {
        if (dx == 1) {
            return Cmd.RIGHT;
        }
        if (dx == -1) {
            return Cmd.LEFT;
        }
        if (dy == 1) {
            return Cmd.DOWN;
        }
        return Cmd.UP;
    }

    private Ressource trouverCle(Chambre chambre) {
        for (Ressource ressource : chambre.getRessources()) {
            if (ressource.getType() == TypeRessource.CLE) {
                return ressource;
            }
        }
        return null;
    }
}
