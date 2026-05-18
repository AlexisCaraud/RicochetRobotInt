package ricochetRobot.Etats.EncodeurEtat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;
import ricochetRobot.Constants;
import ricochetRobot.Etats.EtatPlateau;
import ricochetRobot.ObjetsDuJeu.Coordonnees;

/**
 * Version 32 bits de l'encodeur d'état pour les petits plateaux
 */
public class EncodeurEtatInt {

    public static int encoderEtatPlateauInt(EtatPlateau etat, String couleur) {
        Map<String, Coordonnees> robots = etat.getRobots();
        int code = 0;

        String[] ROBOT = Constants.ROBOT;
        ArrayList<String> list = new ArrayList<>(Arrays.asList(ROBOT));
        list.remove(couleur);
        String[] ROBOT_SECONDAIRE = list.toArray(String[]::new);

        // 1. Robot principal (bits 0-7)
        Coordonnees principal = robots.get(couleur);
        int posPrincipal = principal.getX() * 16 + principal.getY();
        code |= posPrincipal;

        // 2. Robots secondaires (triés, ordre non significatif)
        int[] secondaryPositions = new int[Constants.ROBOT.length - 1];
        int pos = 0;
        for (String rob_sec : ROBOT_SECONDAIRE) {
            Coordonnees c = robots.get(rob_sec);
            secondaryPositions[pos] = c.getX() * 16 + c.getY();
            pos++;
        }

        Arrays.sort(secondaryPositions);

        for (int i = 0; i < secondaryPositions.length; i++) {
            code |= secondaryPositions[i] << ((i + 1) * 8); // bits 8-31
        }

        return code;
    }
}
