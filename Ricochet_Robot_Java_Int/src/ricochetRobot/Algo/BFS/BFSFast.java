package ricochetRobot.Algo.BFS;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import ricochetRobot.Constants;
import ricochetRobot.Deplacements.Chemin;
import ricochetRobot.Etats.EtatPlateau;
import ricochetRobot.Etats.GestionEtat.GestionEtatIntSet;
import ricochetRobot.Etats.GestionEtat.GestionEtatInterface;
import ricochetRobot.ObjetsDuJeu.Plateau;
import ricochetRobot.ObjetsDuJeu.RobotsEncoding;

public class BFSFast {
    Plateau plateau;
    GestionEtatInterface listEtatsVisites;
    List<EtatPlateau> listEtatsATraiter;
    ThreadLocalRandom random = ThreadLocalRandom.current();
    boolean dec;
    /*
    * Cache enums pour éviter values() en boucle BFS
    */
    Constants.Robot[] ROBOTS = Constants.Robot.values();
    Constants.Direction[] DIRECTIONS = Constants.Direction.values();

    public BFSFast(Plateau plateau, boolean dec) {
        this.plateau = plateau;
        this.dec = dec;
    }


    public void reset_memory() {
        listEtatsVisites = new GestionEtatIntSet();
        listEtatsATraiter = new ArrayList<>();
    }

public Chemin solveInTime(double proba, int maxIterParEtat, long runTime) {

    long start = System.currentTimeMillis();

    reset_memory();

    String couleur = plateau.getObjective().getCouleur();
    int couleurId = Integer.parseInt(couleur);

    int objX = plateau.getObjective().getPosX();
    int objY = plateau.getObjective().getPosY();

    int initRobots = plateau.getCoordInit();

    Chemin meilleurChemin = new Chemin();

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
    
    Chemin[][] cheminPourFinir = plateau.tableauDistanceBFS(objX, objY, couleurId, initRobots, true);

    /*
     * =========================
     * BFS init
     * =========================
     */
    listEtatsVisites.ajouterEtat(etatInit, couleurId);
    listEtatsATraiter.add(etatInit);

    int iterParEtat = maxIterParEtat;

    while (!listEtatsATraiter.isEmpty()) {

        long end = System.currentTimeMillis();

        if (end - start > runTime * 1000.0) {
            return meilleurChemin;
        }

        List<EtatPlateau> next = new ArrayList<>();

        for (EtatPlateau courant : listEtatsATraiter) {

            for (int i = 0; i < iterParEtat; i++) {

                int state = courant.getRobots();

                Constants.Direction direction =
                    DIRECTIONS[random.nextInt(DIRECTIONS.length)];

                int robotId;

                if (random.nextDouble() < proba) {

                    /*
                    * Robot principal
                    */
                    robotId = couleurId;

                } else {

                    /*
                    * Uniforme sur les autres robots
                    */
                    int nbAutres = ROBOTS.length - 1;

                    int r = random.nextInt(nbAutres);

                    /*
                    * Skip du robot principal
                    */
                    if (r >= couleurId) {
                        r++;
                    }

                    robotId = r;
                }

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
                        // System.out.println("Nombre coup avant: " + chemin.getLongueur());

                        // System.out.println(chemin);

                        Chemin testChemin = clean(initRobots, chemin);

                        if (testChemin.getLongueur() < meilleurChemin.getLongueur()) {
                            meilleurChemin = testChemin;
                        }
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
                        // System.out.println("Nombre coup avant: " + chemin.getLongueur());

                        // System.out.println(chemin);


                        Chemin testChemin = clean(initRobots, chemin);

                        if (testChemin.getLongueur() < meilleurChemin.getLongueur()) {
                            meilleurChemin = testChemin;
                        }
                    }
                }
            }
        }
        listEtatsATraiter = next;
        if (dec && iterParEtat > 1) {
            iterParEtat --;
        }
    }

    System.out.println("reset");
    long end2 = System.currentTimeMillis();
    return solveInTime(proba, 2 * maxIterParEtat, runTime * 1000 - (end2 - start));
}

public Chemin solve(double proba, int maxIterParEtat) {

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
    
    Chemin[][] cheminPourFinir = plateau.tableauDistanceBFS(objX, objY, couleurId, initRobots, true);

    /*
     * =========================
     * BFS init
     * =========================
     */
    listEtatsVisites.ajouterEtat(etatInit, couleurId);
    listEtatsATraiter.add(etatInit);

    int iterParEtat = maxIterParEtat;

    while (!listEtatsATraiter.isEmpty()) {

        List<EtatPlateau> next = new ArrayList<>();

        for (EtatPlateau courant : listEtatsATraiter) {

            for (int i = 0; i < iterParEtat; i++) {

                int state = courant.getRobots();

                Constants.Direction direction =
                    DIRECTIONS[random.nextInt(DIRECTIONS.length)];

                int robotId;

                if (random.nextDouble() < proba) {

                    /*
                    * Robot principal
                    */
                    robotId = couleurId;

                } else {

                    /*
                    * Uniforme sur les autres robots
                    */
                    int nbAutres = ROBOTS.length - 1;

                    int r = random.nextInt(nbAutres);

                    /*
                    * Skip du robot principal
                    */
                    if (r >= couleurId) {
                        r++;
                    }

                    robotId = r;
                }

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
                        // System.out.println("Nombre coup avant: " + chemin.getLongueur());

                        // System.out.println(chemin);

                        return clean(initRobots, chemin);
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
                        // System.out.println("Nombre coup avant: " + chemin.getLongueur());

                        // System.out.println(chemin);


                        return clean(initRobots, chemin);
                    }
                }
            }
        }
        listEtatsATraiter = next;
        if (dec && iterParEtat > 1) {
            iterParEtat --;
        }
    }

    // System.out.println("reset");
    return solve(proba, 2 * maxIterParEtat);
}

public Chemin clean(int initRobots, Chemin chemin) {

    // TODO: supprimer les cycles

    int objX = plateau.getObjective().getPosX();
    int objY = plateau.getObjective().getPosY();

    String couleur = plateau.getObjective().getCouleur();
    int couleurId = Integer.parseInt(couleur);

    
    
    Chemin newChemin = chemin.copy();
    
    boolean reduce = true;
    
    while (reduce) {
        
        int i = 0;
        reduce = false;

        while (true) {
        
            Chemin testChemin = newChemin.cheminSansIemeDep(i);
            
            int state = plateau.simulateMoves(initRobots, testChemin);

            int robotPos = RobotsEncoding.getRobot(state, couleurId);
            int rX = RobotsEncoding.getX(robotPos);
            int rY = RobotsEncoding.getY(robotPos);
            if (rX == objX && rY == objY) {
                newChemin = testChemin;
                reduce = true;
            } else {
                i++;
            }
            if (i == newChemin.getLongueur()) {
                break;
            }
        }
    }
    return newChemin;
}

}