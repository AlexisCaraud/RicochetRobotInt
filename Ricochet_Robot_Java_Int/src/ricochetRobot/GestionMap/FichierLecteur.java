package ricochetRobot.GestionMap;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import ricochetRobot.ObjetsDuJeu.Coordonnees;
import ricochetRobot.ObjetsDuJeu.Objective;
import ricochetRobot.ObjetsDuJeu.Plateau;

public class FichierLecteur {

    public static void lireFichier(String cheminFichier, Plateau plateau) {

        String section = "";

        int tailleGrille = 0;
        int tailleCaseCentral = 0;

        List<Coordonnees> robotsTemp = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(cheminFichier))) {

            String ligne;

            while ((ligne = br.readLine()) != null) {

                ligne = ligne.trim();
                if (ligne.isEmpty()) continue;

                // =========================
                // GESTION SECTIONS
                // =========================
                if (ligne.equals("OBJECTIF") ||
                    ligne.startsWith("NOMBRE_ROBOTS") ||
                    ligne.equals("COIN_HAUT_DROIT") ||
                    ligne.equals("COIN_HAUT_GAUCHE") ||
                    ligne.equals("COIN_BAS_DROIT") ||
                    ligne.equals("COIN_BAS_GAUCHE") ||
                    ligne.equals("BARRE_VERTICALE") ||
                    ligne.equals("BARRE_HORIZONTALE")) {

                    section = ligne.startsWith("NOMBRE_ROBOTS")
                            ? "NOMBRE_ROBOTS"
                            : ligne;

                    continue;
                }

                // =========================
                // GRILLE
                // =========================
                if (ligne.startsWith("TAILLE_DE_LA_GRILLE")) {

                    String[] parts = ligne.split("\\s+");

                    tailleGrille = Integer.parseInt(parts[1]);

                    plateau.initialiseCase(tailleGrille);
                    plateau.ajoutBordure();

                    continue;
                }

                if (ligne.startsWith("TAILLE_CASE_CENTRALE")) {

                    String[] parts = ligne.split("\\s+");

                    tailleCaseCentral = Integer.parseInt(parts[1]);

                    plateau.setCentral(tailleCaseCentral);
                    plateau.ajoutBlockCentral();

                    continue;
                }

                // =========================
                // TRAITEMENT PAR SECTION
                // =========================
                switch (section) {

                    case "OBJECTIF" -> traiterObjectif(ligne, plateau);

                    case "NOMBRE_ROBOTS" -> {
                        if (ligne.matches("\\d+")) {
                            // nombre robots (optionnel)
                        } else if (ligne.startsWith("rob")) {
                            traiterRobot(ligne, robotsTemp);
                        }
                    }

                    case "COIN_HAUT_DROIT" -> traiterCoin(ligne, plateau, "haut_droite");
                    case "COIN_HAUT_GAUCHE" -> traiterCoin(ligne, plateau, "haut_gauche");
                    case "COIN_BAS_DROIT" -> traiterCoin(ligne, plateau, "bas_droite");
                    case "COIN_BAS_GAUCHE" -> traiterCoin(ligne, plateau, "bas_gauche");

                    case "BARRE_VERTICALE" -> traiterBarre(ligne, plateau, true);
                    case "BARRE_HORIZONTALE" -> traiterBarre(ligne, plateau, false);
                }
            }

            // =========================
            // FINALISATION ROBOTS
            // =========================
            Coordonnees[] robots = new Coordonnees[robotsTemp.size()];

            for (int i = 0; i < robotsTemp.size(); i++) {
                Coordonnees c = robotsTemp.get(i);
                robots[i] = new Coordonnees(c.getX(), c.getY());
            }

            plateau.setRobots(robots);

            // =========================
            // INITIALISATION PLATEAU
            // =========================
            plateau.cree_list_murs();
            plateau.calcule_deplacement();

        } catch (IOException e) {
            System.err.println("Erreur lecture fichier : " + e.getMessage());
        }
    }

    // =========================
    // OBJECTIF
    // =========================
    private static void traiterObjectif(String ligne, Plateau plateau) {

        String[] parts = ligne.split("\\s+");

        if (parts.length == 3 && parts[0].startsWith("obj")) {

            String objId = parts[0].substring(3);

            int x = Integer.parseInt(parts[1]);
            int y = Integer.parseInt(parts[2]);

            plateau.add_objective(new Objective(objId, x, y));

        } else {
            System.err.println("OBJECTIF invalide : " + ligne);
        }
    }

    // =========================
    // ROBOTS (NOW COORD ONLY)
    // =========================
    private static void traiterRobot(String ligne, List<Coordonnees> robots) {

        String[] parts = ligne.split("\\s+");

        if (parts.length == 3 && parts[0].startsWith("rob")) {

            int x = Integer.parseInt(parts[1]);
            int y = Integer.parseInt(parts[2]);

            robots.add(new Coordonnees(x, y));

        } else {
            System.err.println("ROBOT invalide : " + ligne);
        }
    }

    // =========================
    // COINS
    // =========================
    private static void traiterCoin(String ligne, Plateau plateau, String type) {

        String[] parts = ligne.split("\\s+");

        if (parts.length == 2) {

            int x = Integer.parseInt(parts[0]);
            int y = Integer.parseInt(parts[1]);

            switch (type) {
                case "haut_droite" -> plateau.add_coin_h_d(x, y);
                case "haut_gauche" -> plateau.add_coin_h_g(x, y);
                case "bas_droite" -> plateau.add_coin_b_d(x, y);
                case "bas_gauche" -> plateau.add_coin_b_g(x, y);
            }

        } else {
            System.err.println("COIN invalide : " + ligne);
        }
    }

    // =========================
    // BARRES
    // =========================
    private static void traiterBarre(String ligne, Plateau plateau, boolean verticale) {

        String[] parts = ligne.split("\\s+");

        if (parts.length == 2) {

            int x = Integer.parseInt(parts[0]);
            int y = Integer.parseInt(parts[1]);

            if (verticale) {
                plateau.add_barrev(x, y);
            } else {
                plateau.add_barreh(x, y);
            }

        } else {
            System.err.println("BARRE invalide : " + ligne);
        }
    }
}