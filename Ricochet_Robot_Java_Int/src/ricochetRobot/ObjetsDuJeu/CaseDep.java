package ricochetRobot.ObjetsDuJeu;

import ricochetRobot.Constants;

public class CaseDep {

    /*
     * index :
     * HAUT   = 0
     * BAS    = 1
     * GAUCHE = 2
     * DROITE = 3
     */
    private final int[] mouvements;

    public CaseDep() {

        mouvements = new int[4];
    }

    public void setDeplacement(
            Constants.Direction direction,
            int coord
    ) {

        mouvements[direction.ordinal()] = coord;
    }

    public int getDeplacement(
            Constants.Direction direction
    ) {

        return mouvements[direction.ordinal()];
    }

    @Override
    public String toString() {

        StringBuilder sb = new StringBuilder();

        for (Constants.Direction d : Constants.Direction.values()) {

            int pos = mouvements[d.ordinal()];

            int x = pos >> 4;
            int y = pos & 0xF;

            sb.append(d.name())
              .append("=")
              .append("(")
              .append(x)
              .append(",")
              .append(y)
              .append(") ");
        }

        return sb.toString();
    }
}