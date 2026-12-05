package fr.ul.acl;

import engine.Cmd;
import fr.ul.acl.model.Chambre;
import fr.ul.acl.model.Heros;
import fr.ul.acl.model.Labyrinthe;
import fr.ul.acl.model.LabyrintheGame;
import fr.ul.acl.model.MissionEliminationMonstres;
import fr.ul.acl.model.Monstre;
import fr.ul.acl.model.Question;
import fr.ul.acl.model.Ressource;
import fr.ul.acl.model.TypeRessource;
import fr.ul.acl.model.ZoneQuestionnaire;
import fr.ul.acl.model.Zombie;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class RoomOneProgressionTest {

    @Test
    public void missionRequiresAllTenZombiesToBeEliminated() {
        Chambre chambre = new Labyrinthe().getChambre(1);
        MissionEliminationMonstres mission =
                (MissionEliminationMonstres) chambre.getMission();
        List<Zombie> zombies = obtenirZombies(chambre);
        Heros heros = new Heros(1, 1);

        assertEquals(10, zombies.size());

        for (int i = 0; i < zombies.size() - 1; i++) {
            zombies.get(i).recevoirDegats(zombies.get(i).getPointsDeVie());
        }

        assertFalse(mission.verifierObjectif(heros, chambre));
        assertEquals(9, mission.getNombreZombiesElimines());

        Zombie dernierZombie = zombies.get(zombies.size() - 1);
        dernierZombie.recevoirDegats(dernierZombie.getPointsDeVie());

        assertTrue(mission.verifierObjectif(heros, chambre));
        assertEquals(10, mission.getNombreZombiesElimines());
    }

    @Test
    public void roomOneDoorWaitsForCorrectQuestionnaireAnswer() {
        LabyrintheGame game = new LabyrintheGame();
        Chambre chambreZero = game.getLabyrinthe().getChambre(0);
        ZoneQuestionnaire questionnaireZero =
                chambreZero.getZoneQuestionnaire();

        game.getHeros().setPosition(
                questionnaireZero.getX(), questionnaireZero.getY());
        game.evolve(Cmd.IDLE);
        assertTrue(game.estQuestionnaireEnAttente());
        assertTrue(game.repondreQuestionnaire(
                game.getQuestionActuelle().getBonneReponse()));

        Ressource cle = trouverCle(chambreZero);
        assertNotNull(cle);
        game.getHeros().setPosition(cle.getX(), cle.getY());
        game.evolve(Cmd.IDLE);
        assertTrue(game.getHeros().getInventaire().contient(TypeRessource.CLE));

        game.getHeros().setPosition(
                chambreZero.getPorte().getX(), chambreZero.getPorte().getY());
        game.evolve(Cmd.IDLE);
        assertEquals(1, game.getLabyrinthe().getChambreActuelle().getId());

        Chambre chambreUn = game.getLabyrinthe().getChambreActuelle();
        List<Zombie> zombies = obtenirZombies(chambreUn);
        ZoneQuestionnaire questionnaireUn =
                chambreUn.getZoneQuestionnaire();

        for (int i = 0; i < zombies.size() - 1; i++) {
            zombies.get(i).recevoirDegats(zombies.get(i).getPointsDeVie());
        }
        game.evolve(Cmd.IDLE);

        assertFalse(questionnaireUn.estAccessible());
        assertFalse(chambreUn.estPorteAccessible());

        Zombie dernierZombie = zombies.get(zombies.size() - 1);
        dernierZombie.recevoirDegats(dernierZombie.getPointsDeVie());
        game.evolve(Cmd.IDLE);

        assertTrue(questionnaireUn.estAccessible());
        assertFalse(chambreUn.estPorteAccessible());

        game.getHeros().setPosition(
                questionnaireUn.getX(), questionnaireUn.getY());
        game.evolve(Cmd.IDLE);

        assertTrue(game.estQuestionnaireEnAttente());
        assertFalse(chambreUn.estPorteAccessible());
        assertFalse(game.repondreQuestionnaire("réponse incorrecte"));
        assertFalse(chambreUn.estPorteAccessible());

        Question question = game.getQuestionActuelle();
        assertTrue(game.repondreQuestionnaire(question.getBonneReponse()));
        assertTrue(chambreUn.estPorteAccessible());

        assertTrue(game.getHeros().getInventaire().retirerItem(TypeRessource.CLE));
        game.getHeros().setPosition(
                chambreUn.getPorte().getX(), chambreUn.getPorte().getY());
        game.evolve(Cmd.IDLE);
        assertEquals(1, game.getLabyrinthe().getChambreActuelle().getId());

        Ressource cleUn = trouverCle(chambreUn);
        assertNotNull(cleUn);
        game.getHeros().setPosition(cleUn.getX(), cleUn.getY());
        game.evolve(Cmd.IDLE);
        assertTrue(game.getHeros().getInventaire().contient(TypeRessource.CLE));

        game.getHeros().setPosition(
                chambreUn.getPorte().getX(), chambreUn.getPorte().getY());
        game.evolve(Cmd.IDLE);
        assertEquals(2, game.getLabyrinthe().getChambreActuelle().getId());
    }

    private List<Zombie> obtenirZombies(Chambre chambre) {
        List<Zombie> zombies = new ArrayList<>();
        for (Monstre monstre : chambre.getMonstres()) {
            if (monstre instanceof Zombie) {
                zombies.add((Zombie) monstre);
            }
        }
        return zombies;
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
