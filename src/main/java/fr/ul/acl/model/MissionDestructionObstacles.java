package fr.ul.acl.model;

import java.awt.Point;
import java.util.HashSet;
import java.util.Set;

public class MissionDestructionObstacles extends Mission {

    private final int nombreObstaclesRequis;
    private final Set<Point> obstaclesDetruits = new HashSet<>();

    public MissionDestructionObstacles(int nombreObstaclesRequis) {
        if (nombreObstaclesRequis < 0) {
            throw new IllegalArgumentException(
                    "Le nombre d'obstacles requis ne peut pas être négatif.");
        }

        this.nombreObstaclesRequis = nombreObstaclesRequis;
        if (nombreObstaclesRequis == 0) {
            marquerReussie();
        }
    }

    void enregistrerObstacleDetruit(int x, int y) {
        obstaclesDetruits.add(new Point(x, y));
        if (obstaclesDetruits.size() >= nombreObstaclesRequis) {
            marquerReussie();
        }
    }

    @Override
    public boolean verifierObjectif(Heros heros, Chambre chambre) {
        if (heros == null || chambre == null) {
            throw new IllegalArgumentException(
                    "Le héros et la chambre ne peuvent pas être nuls.");
        }

        if (chambre.getId() != 0) {
            return false;
        }

        if (chambre.getNombreObstacles() == 0
                || obstaclesDetruits.size() >= nombreObstaclesRequis) {
            marquerReussie();
        }
        return estReussie();
    }
}
