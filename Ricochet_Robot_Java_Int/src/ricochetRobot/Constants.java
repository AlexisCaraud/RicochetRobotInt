package ricochetRobot;

public final class Constants {

    private Constants() {
        // Empêche l’instanciation
    }

    /*
     * Constantes de jeu
     */
    public static final int NBR_COIN = 1;
    public static final int NBR_BARRE = 1;

    /*
     * Directions du jeu
     * Chaque direction contient son déplacement (dx, dy)
     */
    public enum Direction {

        HAUT(-1, 0),
        BAS(1, 0),
        GAUCHE(0, -1),
        DROITE(0, 1);

        public final int dx;
        public final int dy;

        Direction(int dx, int dy) {
            this.dx = dx;
            this.dy = dy;
        }

        public Direction opposee() {
            return switch (this) {
                case HAUT -> BAS;
                case BAS -> HAUT;
                case GAUCHE -> DROITE;
                case DROITE -> GAUCHE;
            };
        }
    }

   public enum Robot {
    ROUGE(0),
    BLEU(1),
    VERT(2),
    JAUNE(3);

    private final int valeur;

    Robot(int valeur) {
        this.valeur = valeur;
    }

    public int getValeur() {
        return valeur;
    }
}
}