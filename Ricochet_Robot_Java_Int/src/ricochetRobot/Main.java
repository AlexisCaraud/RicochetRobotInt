package ricochetRobot;

import java.util.function.Supplier;
import ricochetRobot.Algo.BFS.BFS;
import ricochetRobot.Algo.BFS.BFSFast;
import ricochetRobot.Deplacements.Chemin;
import ricochetRobot.GestionMap.FichierLecteur;
import ricochetRobot.ObjetsDuJeu.Plateau;

public class Main {

    private static final String DOSSIER =
            "C:/Users/alexi/OneDrive/Documents/Ricochet Robot/DossierRicochetRobot/Map/";
    // private static final String FICHIER = "8rob31sec.txt";
    // private static final String FICHIER = "3_31.txt";
    // private static final String FICHIER = "1_11.txt";
    // private static final String FICHIER = "3_333.txt";
    // private static final String FICHIER = "10_113.txt";
    // private static final String FICHIER = "10_116.txt";
    // private static final String FICHIER = "2_100.txt";
    // private static final String FICHIER = "0_200.txt";
    // private static final String FICHIER = "taille128.txt";
    // private static final String FICHIER = "150secondes8robots.txt";
    // private static final String FICHIER = "long_21coups_17secondes.txt";
    // private static final String FICHIER = "long_15coups_50secondes.txt";
    private static final String FICHIER = "long_18coups_67secondes.txt";
    // private static final String FICHIER = "ici.txt";
    // private static final String FICHIER = "Java36secondes.txt";
    // private static final String FICHIER = "long_12coups_5secondes.txt";

    public static void main(String[] args) throws Exception {

        Plateau plateau = new Plateau();
        FichierLecteur.lireFichier(DOSSIER + FICHIER, plateau);

        // run("BFS", () -> new BFS(plateau).solveOpt());
        // run("BFS2", () -> new BFS(plateau).solve2());

        // run("BFSFast", () -> new BFSFast(plateau, true).solve(0.99, 1));
        // run("BFSFast", () -> new BFSFast(plateau, true).solve(0.99, 1));     // bon pour long_15coups_50secondes.txt
        // run("BFSFast", () -> new BFSFast(plateau, false).solve(0.95, 5));   // rapide pour long_18coups_67secondes.txt
        run("BFSFast", () -> new BFSFast(plateau, true).solve(0.95, 1));   // rapide pour long_18coups_67secondes.txt
        // run("BFSFast", () -> new BFSFast(plateau, false).solve(0.75, 5));
        }

    private static void run(String name, Supplier<Chemin> algo) {
        long start = System.currentTimeMillis();

        Chemin chemin = algo.get();

        long end = System.currentTimeMillis();

        System.out.println("\n=== " + name + " ===");
        System.out.println("Coups : " + chemin.getLongueur());
        System.out.println("Chemin : " + chemin);
        System.out.println("Temps : " + (end - start) / 1000.0 + " sec");
    }
}