
package fr.ul.acl.controller;

import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

import engine.Cmd;
import engine.GameController;
import fr.ul.acl.model.LabyrintheGame;
import fr.ul.acl.view.LabyrinthePainter;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import fr.ul.acl.model.Question;
public class LabyrintheController implements GameController {

    // Mémorise les touches actuellement maintenues
    private final List<Integer> touchesAppuyees = new ArrayList<>();

    private boolean attaqueDemandee = false;

    private final LabyrintheGame game;

    public LabyrintheController() {
        this(null);
    }

    public LabyrintheController(LabyrintheGame game) {
        this.game = game;
    }

    @Override
    public synchronized void keyPressed(KeyEvent event) {

        int touche = event.getKeyCode();

        // Évite les doublons dus à la répétition automatique du clavier
        if (!touchesAppuyees.contains(touche)) {
            touchesAppuyees.add(touche);

            if (touche == KeyEvent.VK_SPACE){
                attaqueDemandee = true;
            }
        }
    }

    @Override
    public synchronized void keyReleased(KeyEvent event) {

        // On retire uniquement la touche relâchée
        touchesAppuyees.remove(Integer.valueOf(event.getKeyCode()));
    }

    @Override
    public Cmd getCommand() {
        synchronized (this) {
            if (attaqueDemandee) {
                attaqueDemandee = false;
                return Cmd.ATTACK;
            }
        }

        if (game != null && game.estQuestionnaireEnAttente()) {
            afficherQuestionnaire();
        }

        synchronized (this) {
            // On parcourt les touches de la plus récente à la plus ancienne
            for (int i = touchesAppuyees.size() - 1; i >= 0; i--) {

                int touche = touchesAppuyees.get(i);

                switch (touche) {

                    case KeyEvent.VK_LEFT:
                    case KeyEvent.VK_Q:
                        return Cmd.LEFT;

                    case KeyEvent.VK_RIGHT:
                    case KeyEvent.VK_D:
                        return Cmd.RIGHT;

                    case KeyEvent.VK_UP:
                    case KeyEvent.VK_Z:
                    case KeyEvent.VK_W:
                        return Cmd.UP;

                    case KeyEvent.VK_DOWN:
                    case KeyEvent.VK_S:
                        return Cmd.DOWN;
                }
            }
        }

        return Cmd.IDLE;
    }

    @Override
    public void keyTyped(KeyEvent event) {
    }
    private void afficherQuestionnaire() {
        if (SwingUtilities.isEventDispatchThread()) {
            afficherQuestionnaireSurEdt();
            return;
        }

        try {
            SwingUtilities.invokeAndWait(this::afficherQuestionnaireSurEdt);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "L'affichage du questionnaire a été interrompu.", e);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException(
                    "Impossible d'afficher le questionnaire.", e.getCause());
        }
    }

    private void afficherQuestionnaireSurEdt() {
        while (game.estQuestionnaireEnAttente()
                && !game.estQuestionnaireReussi()) {

            Question question = game.getQuestionActuelle();

            if (question == null) {
                game.terminerQuestionnaire();
                throw new IllegalStateException(
                        "Aucune question n'est disponible pour le questionnaire.");
            }

            // Préparer les choix de réponses
            Object[] choix;

            if (question.getType() == Question.TypeQuestion.VRAI_FAUX) {

                choix = new Object[]{"Vrai", "Faux"};

            } else {

                choix = question.getPropositions().toArray();
            }

            if (choix.length == 0) {
                game.terminerQuestionnaire();
                throw new IllegalStateException(
                        "La question ne contient aucun choix de réponse.");
            }

            // Afficher la question
            Object reponse = JOptionPane.showInputDialog(
                    null,
                    question.getEnonce(),
                    "Questionnaire",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    choix,
                    choix[0]
            );

            // Fermer la fenêtre suspend le questionnaire jusqu'au prochain passage.
            if (reponse == null) {
                game.terminerQuestionnaire();
                return;
            }

            // Transmettre la réponse au modèle
            boolean correcte = game.repondreQuestionnaire(reponse.toString());

            if (correcte) {

                JOptionPane.showMessageDialog(
                        null,
                        "Bravo ! Bonne réponse.\n"
                        + "La porte est déverrouillée.",
                        "Questionnaire réussi",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } else {

                JOptionPane.showMessageDialog(
                        null,
                        "Mauvaise réponse ! Essaie la question suivante.",
                        "Réponse incorrecte",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        }

        game.terminerQuestionnaire();
    }
    
    public synchronized void mouseClicked(int px, int py) {
 
    	if (game == null) return;

        int slot = LabyrinthePainter.posSlot(px, py);
        if (slot != -1) {
            game.utiliserItem(slot);
            
        }
    }
}
