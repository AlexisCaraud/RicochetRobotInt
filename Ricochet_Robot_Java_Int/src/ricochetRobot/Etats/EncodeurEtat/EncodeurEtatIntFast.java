package ricochetRobot.Etats.EncodeurEtat;

import ricochetRobot.Etats.EtatPlateau;

public class EncodeurEtatIntFast {

    public static int encoderEtatPlateauInt(
            EtatPlateau etat,
            int couleurId
    ) {

        int robots = etat.getRobots();

        int code = 0;

        // =========================
        // 1. Robot principal
        // =========================
        int principal = getRobot(robots, couleurId);

        code |= principal;

        // =========================
        // 2. Robots secondaires
        // =========================
        int[] secondaires = new int[3];

        int idx = 0;

        for (int i = 0; i < 4; i++) {

            if (i == couleurId) {
                continue;
            }

            secondaires[idx++] = getRobot(robots, i);
        }

        // ordre indépendant
        java.util.Arrays.sort(secondaires);

        // =========================
        // 3. Packing dans int
        // =========================
        int shift = 8;

        for (int val : secondaires) {

            code |= (val << shift);

            shift += 8;
        }

        return code;
    }

    // =========================
    // utilitaires positions
    // =========================
    public static int encodeCoord(int x, int y) {
        return (x << 4) | y;
    }

    public static int x(int pos) {
        return pos >> 4;
    }

    public static int y(int pos) {
        return pos & 0xF;
    }

    // =========================
    // utilitaires état compacté
    // =========================
    public static int getRobot(int state, int robotId) {
        return (state >>> (robotId * 8)) & 0xFF;
    }

    public static int setRobot(int state, int robotId, int pos) {

        int mask = 0xFF << (robotId * 8);

        return (state & ~mask)
                | ((pos & 0xFF) << (robotId * 8));
    }
}