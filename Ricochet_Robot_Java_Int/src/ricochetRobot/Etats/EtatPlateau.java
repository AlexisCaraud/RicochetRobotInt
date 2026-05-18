package ricochetRobot.Etats;

import ricochetRobot.Constants;
import ricochetRobot.Deplacements.Chemin;
import ricochetRobot.Deplacements.Deplacement;

public class EtatPlateau {

    /*
     * =========================
     * ETAT (robots encodés)
     * =========================
     * 4 robots => 4 octets dans un int
     */
    private final int robots;

    /*
     * =========================
     * BFS TREE
     * =========================
     */
    private final EtatPlateau parent;
    private final byte move;

    /*
     * =========================
     * CONSTANTE MOVE NULL
     * =========================
     */
    private static final byte NO_MOVE = (byte) 0xFF;

    /*
     * =========================
     * ETAT INITIAL
     * =========================
     */
    public EtatPlateau(int robots) {

        this.robots = robots;
        this.parent = null;
        this.move = NO_MOVE;
    }

    /*
     * =========================
     * ETAT FILS
     * =========================
     */
    public EtatPlateau(
            int robots,
            EtatPlateau parent,
            byte move
    ) {

        this.robots = robots;
        this.parent = parent;
        this.move = move;
    }

    /*
     * =========================
     * GETTERS
     * =========================
     */
    public int getRobots() {
        return robots;
    }

    public EtatPlateau getParent() {
        return parent;
    }

    public byte getMove() {
        return move;
    }

    /*
     * =========================
     * OUTILS COORDONNEES
     * =========================
     */
    public static int encode(int x, int y) {
        return (x << 4) | y;
    }

    public static int getX(int pos) {
        return (pos >>> 4) & 0xF;
    }

    public static int getY(int pos) {
        return pos & 0xF;
    }

    /*
     * =========================
     * DECODE MOVE
     * =========================
     */
    public static int getRobotFromMove(byte m) {
        return (m >> 3) & 0x7;
    }

    public static int getDirFromMove(byte m) {
        return m & 0x7;
    }

    /*
     * =========================
     * REBUILD PATH
     * =========================
     */
    public Chemin rebuildPath() {

        Chemin chemin = new Chemin();

        EtatPlateau courant = this;

        while (courant != null && courant.getMove() != NO_MOVE) {

            byte m = courant.getMove();

            int robotId = getRobotFromMove(m);
            int dirId = getDirFromMove(m);

            Deplacement dep =
                    new Deplacement(
                            robotId,
                            Constants.Direction.values()[dirId]
                    );

            chemin.addDepDebut(dep);

            courant = courant.getParent();
        }

        return chemin;
    }
}