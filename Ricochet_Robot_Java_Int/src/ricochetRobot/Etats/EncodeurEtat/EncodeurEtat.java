package ricochetRobot.Etats.EncodeurEtat;

import ricochetRobot.Constants;
import ricochetRobot.Etats.EtatPlateau;
import ricochetRobot.ObjetsDuJeu.Coordonnees;

 /**
     Classe qui encode chaque état en lui associant un long à partir des coordonnées de ses robots
     Pour une grille 16*16, fonctionne pour maximum 8 robots
     */

public class EncodeurEtat {

    /**
     * Encode un état de plateau en long.
     * Chaque robot occupe 8 bits (x*16 + y).
     */
    public static long encoderEtatPlateau(EtatPlateau etat) {

        var robots = etat.getRobots();

        long code = 0;

        Constants.Robot[] ROBOTS = Constants.Robot.values();

        for (int i = 0; i < ROBOTS.length; i++) {

            Constants.Robot robot = ROBOTS[i];

            Coordonnees c = robots.get(robot.name());

            int pos = c.getX() * 16 + c.getY(); // 0 à 255

            code |= ((long) pos << (i * 8));
        }

        return code;
    }
}
