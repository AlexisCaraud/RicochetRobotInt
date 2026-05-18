package ricochetRobot.ObjetsDuJeu;

import ricochetRobot.Constants;

public class RobotsEncoding {

    public static int getRobot(int state, int robotId) {
        return (state >>> (robotId * 8)) & 0xFF;
    }

    public static int setRobot(int state, int robotId, int value) {
        int mask = 0xFF << (robotId * 8);
        state &= ~mask; // efface les anciens bits
        state |= (value & 0xFF) << (robotId * 8);
        return state;
    }

    public static int createState(int[] robots) {
        int state = 0;

        for (int i = 0; i < 4; i++) {
            state = setRobot(state, i, robots[i]);
        }

        return state;
    }

        public static int getX(int coord) {
        return coord >> 4;
    }

    public static int getY(int coord) {
        return coord & 0xF;
    }

    public static byte encodeMove(int robotId, Constants.Direction dir) {
        return (byte) ((robotId << 3) | dir.ordinal());
    }
}