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

        while (game.getHeros().getX() != heroX) {
            int nextX = game.getHeros().getX()
                    + Integer.compare(heroX, game.getHeros().getX());
            assertTrue(labyrinthe.deplacementPossible(
                    nextX, game.getHeros().getY()));
            game.evolve(game.getHeros().getX() < heroX
                    ? Cmd.RIGHT : Cmd.LEFT);
        }
        while (game.getHeros().getY() != heroY) {
            int nextY = game.getHeros().getY()
                    + Integer.compare(heroY, game.getHeros().getY());
            assertTrue(labyrinthe.deplacementPossible(
                    game.getHeros().getX(), nextY));
            game.evolve(game.getHeros().getY() < heroY
                    ? Cmd.DOWN : Cmd.UP);
        }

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
    public void exitDoorAppearsOnlyAfterCorrectQuestionnaireAnswer() {
        LabyrintheGame game = new LabyrintheGame();
        Chambre chambre = game.getLabyrinthe().getChambreActuelle();
        ZoneQuestionnaire zone = chambre.getZoneQuestionnaire();

        game.getHeros().setPosition(zone.getX(), zone.getY());
        game.evolve(Cmd.IDLE);

        assertTrue(game.estQuestionnaireEnAttente());
        assertTrue(zone.estAccessible());
        assertFalse(chambre.estPorteAccessible());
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
    public void crossingDoorRequiresCollectingTheMapKey() {
        LabyrintheGame game = new LabyrintheGame();
        Chambre chambre = game.getLabyrinthe().getChambreActuelle();
        ZoneQuestionnaire zone = chambre.getZoneQuestionnaire();

        game.getHeros().setPosition(zone.getX(), zone.getY());
        game.evolve(Cmd.IDLE);
        assertTrue(game.repondreQuestionnaire(
                game.getQuestionActuelle().getBonneReponse()));
        assertTrue(chambre.estPorteAccessible());

        int porteX = chambre.getPorte().getX();
        int porteY = chambre.getPorte().getY();
        game.getHeros().setPosition(porteX, porteY);
        game.evolve(Cmd.IDLE);
        assertEquals(0, game.getLabyrinthe().getChambreActuelle().getId());

        Ressource cle = trouverCle(chambre);
        assertNotNull(cle);
        for (int i = 0;
                i < game.getHeros().getInventaire().getCapacite(); i++) {
            assertTrue(game.getHeros().getInventaire()
                    .ajouterItem(TypeRessource.POTION));
        }
        game.getHeros().setPosition(cle.getX(), cle.getY());
        game.evolve(Cmd.IDLE);
        assertTrue(chambre.estCle(cle.getX(), cle.getY()));
        assertFalse(game.getHeros().getInventaire().contient(TypeRessource.CLE));

        game.getHeros().getInventaire().retirerIndexItem(0);
        game.evolve(Cmd.IDLE);
        assertFalse(chambre.estCle(cle.getX(), cle.getY()));
        assertTrue(game.getHeros().getInventaire().contient(TypeRessource.CLE));

        game.getHeros().setPosition(porteX, porteY);
        game.evolve(Cmd.IDLE);
        assertEquals(1, game.getLabyrinthe().getChambreActuelle().getId());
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
