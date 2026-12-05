package fr.ul.acl.model;

public class MissionDestructionObstacles extends Mission {

    public MissionDestructionObstacles() {
        super();
    }

    @Override
    public boolean verifierObjectif(Heros heros, Chambre chambre) {
        if (heros == null || chambre == null) {
            throw new IllegalArgumentException("Le héros et la chambre ne peuvent pas être nuls.");
        }

        if (chambre.getId() != 0) {
            return false;
        }

        if (estReussie()) {
            return true;
        }

        ZoneQuestionnaire zone = chambre.getZoneQuestionnaire();
        if (zone != null) {
            if (heros.getX() == zone.getX()
                    && heros.getY() == zone.getY()) {
                marquerReussie();
            }
        }

        return estReussie();
    }
}