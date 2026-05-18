package ricochetRobot.Algo.BFS;
import java.util.ArrayList;
import java.util.List;
import ricochetRobot.Constants;
import ricochetRobot.Deplacements.Chemin;
import ricochetRobot.Deplacements.Deplacement;
import ricochetRobot.Etats.EtatPlateau;
import ricochetRobot.Etats.GestionEtat.GestionEtatIntSet;
import ricochetRobot.Etats.GestionEtat.GestionEtatInterface;
import ricochetRobot.ObjetsDuJeu.Plateau;
import ricochetRobot.ObjetsDuJeu.RobotsEncoding;

public class BFS {
    Plateau plateau;
    GestionEtatInterface listEtatsVisites;
    List<EtatPlateau> listEtatsATraiter;
    /*
    * Cache enums pour éviter values() en boucle BFS
    */
    Constants.Robot[] ROBOTS = Constants.Robot.values();
    Constants.Direction[] DIRECTIONS = Constants.Direction.values();

    public BFS(Plateau plateau) {
        this.plateau = plateau;
    }


    public void reset_memory() {
        listEtatsVisites = new GestionEtatIntSet();
        listEtatsATraiter = new ArrayList<>();
    }

    /**
     * Methode qui renvoie le plus court chemin pour atteindre l'objectif en faisant un BFS
     * Algorithme optimal car on s'arrête quand le robot principal est à 1 déplacement de l'objectif
     */

    public Chemin solveOpt() {

        reset_memory();

        /*
        * Etat initial
        */
        int initRobots = plateau.getCoordInit();
        String couleur = plateau.getObjective().getCouleur();
        int couleurId = Integer.parseInt(couleur);

        EtatPlateau etatInit = new EtatPlateau(initRobots);


        listEtatsVisites.ajouterEtat(etatInit, couleurId);
        listEtatsATraiter.add(etatInit);

        int robotPos = RobotsEncoding.getRobot(initRobots, couleurId);

        int objX = plateau.getObjective().getPosX();
        int objY = plateau.getObjective().getPosY();
        int rXInit = RobotsEncoding.getX(robotPos);
        int rYInit = RobotsEncoding.getY(robotPos);

        /*
        * Cas trivial (on le garde côté plateau car logique métier)
        */

        Chemin initChemin = plateau.cheminBFS(
                rXInit,
                rYInit,
                objX,
                objY,
                couleurId,
                etatInit.getRobots()
        );

        if (initChemin.getLongueur() <= 2) {
            return initChemin;
        }

        Chemin[][] cheminPourFinir = plateau.tableauDistanceBFS(objX, objY, couleurId, initRobots, true);

        int count = 0;

        while (!listEtatsATraiter.isEmpty()) {

            List<EtatPlateau> newlistEtat = new ArrayList<>();

            for (EtatPlateau courant : listEtatsATraiter) {

                int state = courant.getRobots();

                for (Constants.Direction direction : DIRECTIONS) {
                    for (Constants.Robot robot : ROBOTS) {

                    int robotId = robot.getValeur();


                        int newState = plateau.simulateMove(
                                state,
                                robotId,
                                direction
                        );

                        if (state == newState) {
                            continue;
                        }

                        EtatPlateau voisin =
                                new EtatPlateau(
                                        newState,
                                        courant,
                                        RobotsEncoding.encodeMove(robotId, direction)
                                );

                        if (listEtatsVisites.estDejaRencontre(voisin, couleurId)) {
                            continue;
                        }

                        listEtatsVisites.ajouterEtat(voisin, couleurId);
                        newlistEtat.add(voisin);

                        int main = RobotsEncoding.getRobot(newState, couleurId);

                        int robX = RobotsEncoding.getX(main);
                        int robY = RobotsEncoding.getY(main);

                        if (cheminPourFinir[robX][robY].getLongueur() == 1) {
                            Chemin versObjectif = plateau.cheminBFSMaxKMoves(robX, robY, objX, objY, couleurId, newState, 1);
                            if (versObjectif.getLongueur() == 1) {
                                Chemin chemin = voisin.rebuildPath();
                                chemin.ajoutCheminFin(cheminPourFinir[robX][robY]);
                                return chemin;
                            }
                        }
                    }
                }
            }

            count++;
            listEtatsATraiter = newlistEtat;
            // System.out.println("Chemins parcourus à " + count + " coups");
        }

        return null;
    }

public Chemin solve2() {

    reset_memory();

    String couleur = plateau.getObjective().getCouleur();
    int couleurId = Integer.parseInt(couleur);

    int objX = plateau.getObjective().getPosX();
    int objY = plateau.getObjective().getPosY();

    int initRobots = plateau.getCoordInit();

    /*
     * =========================
     * Etat initial
     * =========================
     */
    EtatPlateau etatInit = new EtatPlateau(initRobots);

    /*
     * =========================
     * Distance finale pré-calculée
     * =========================
    */

    int robotPos = RobotsEncoding.getRobot(initRobots, couleurId);

    int rXInit = RobotsEncoding.getX(robotPos);
    int rYInit = RobotsEncoding.getY(robotPos);
    
    Chemin[][] cheminPourFinir = plateau.tableauDistanceBFS(objX, objY, couleurId, initRobots, true);

    
    Chemin initChemin = plateau.cheminBFSMaxKMoves(
                    rXInit,
                    rYInit,
                    objX,
                    objY,
                    couleurId,
                    etatInit.getRobots(),
                    2
            );

    int distanceInit = initChemin.getLongueur();

if (distanceInit <= 2) {
    return initChemin;
}

/*
 * =========================
 * Essai 1 coup robot secondaire
 * =========================
 */
for (Constants.Direction dir : Constants.Direction.values()) {

    for (Constants.Robot robSec : Constants.Robot.values()) {

        int robId = robSec.getValeur();

        if (robId == couleurId) {
            continue; // on ignore le robot principal
        }

        int testState =
                plateau.simulateMove(initRobots, robId, dir);

        if (initRobots == testState) {
            continue;
        }

        Chemin testChemin =
                plateau.cheminBFSMaxKMoves(
                        rXInit,
                        rYInit,
                        objX,
                        objY,
                        couleurId,
                        testState,
                        1
                );

        if (testChemin.getLongueur() == 1) {
            testChemin.addDepFin(
                    new Deplacement(
                            robId,
                            dir
                    )
            );

            return testChemin;
        }
    }
}

    /*
     * =========================
     * BFS init
     * =========================
     */
    listEtatsVisites.ajouterEtat(etatInit, couleurId);
    listEtatsATraiter = new ArrayList<>();
    listEtatsATraiter.add(etatInit);

    int count = 0;

    int skipSame = 0;
    int skipVisited = 0;

    while (!listEtatsATraiter.isEmpty()) {

        List<EtatPlateau> next = new ArrayList<>();

        for (EtatPlateau courant : listEtatsATraiter) {

            int state = courant.getRobots();

            for (Constants.Robot robot : ROBOTS) {

                int robotId = robot.getValeur();

                for (Constants.Direction direction : DIRECTIONS) {

                    int newState =
                            plateau.simulateMove(state, robotId, direction);

                    if (state == newState) {
                        continue;
                    }

                    EtatPlateau voisin =
                            new EtatPlateau(
                                    newState,
                                    courant,
                                    RobotsEncoding.encodeMove(robotId, direction)
                            );

                    if (listEtatsVisites.estDejaRencontre(voisin, couleurId)) {
                        continue;
                    }

                    listEtatsVisites.ajouterEtat(voisin, couleurId);
                    next.add(voisin);

                    /*
                     * =========================
                     * Robot principal
                     * =========================
                     */
                    int main = RobotsEncoding.getRobot(newState, couleurId);
                    int robX = RobotsEncoding.getX(main);
                    int robY = RobotsEncoding.getY(main);

                    int distance = cheminPourFinir[robX][robY].getLongueur();

                    /*
                     * =========================
                     * CAS 1
                     * =========================
                     */
                    if (distance == 1) {

                        Chemin versObj =
                                plateau.cheminBFSMaxKMoves(
                                        robX,
                                        robY,
                                        objX,
                                        objY,
                                        couleurId,
                                        newState,
                                        1
                                );

                        if (versObj.getLongueur() <= 1) {

                            Chemin chemin = voisin.rebuildPath();
                            chemin.ajoutCheminFin(
                                    cheminPourFinir[robX][robY]
                            );

                            // System.out.println(listEtatsVisites.size());

                            return chemin;
                        }
                    }

                    /*
                     * =========================
                     * CAS 2
                     * =========================
                     */
                    else if (distance == 2) {
                        Chemin versObj =
                                plateau.cheminBFSMaxKMoves(
                                        robX,
                                        robY,
                                        objX,
                                        objY,
                                        couleurId,
                                        newState,
                                        2
                                );

                        if (versObj.getLongueur() == 2) {

                            Chemin chemin = voisin.rebuildPath();
                            chemin.ajoutCheminFin(versObj);
                            // System.out.println(listEtatsVisites.size());

                            return chemin;
                        }
                    }
                }
            }
        }

        count++;
        listEtatsATraiter = next;
        // System.out.println("Chemins parcourus à " + count + " coups");
    }

    return null;
}

}