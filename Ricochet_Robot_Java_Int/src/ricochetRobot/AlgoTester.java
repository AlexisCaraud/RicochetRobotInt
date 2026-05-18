package ricochetRobot;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import ricochetRobot.Algo.BFS.BFS;
import ricochetRobot.Algo.BFS.BFSQueue;
import ricochetRobot.Deplacements.Chemin;
import ricochetRobot.GestionMap.FichierLecteur;
import ricochetRobot.ObjetsDuJeu.Plateau;

public class AlgoTester {

    private static final String DOSSIER_TEST =
            "C:/Users/alexi/OneDrive/Documents/Ricochet Robot/DossierRicochetRobot/Test_4_16/";
            // "C:/Users/alexi/OneDrive/Documents/Ricochet Robot/DossierRicochetRobot/Test_4_32/";
            // "C:/Users/alexi/OneDrive/Documents/Ricochet Robot/DossierRicochetRobot/Test_8_16/";

    public static void main(String[] args) {

        // 👉 Choisir l’algo ici
        // runAll("BFS", plateau -> new BFS(plateau).solveOpt());
        // runAll("BFS2", plateau -> new BFS(plateau).solve2());
        // runAll("BFS", plateau -> new BFSQueue(plateau).solveOpt());
        runAll("BFS2", plateau -> new BFSQueue(plateau).solve2());
        // runAll("BFSRewritten", plateau -> new BFSRewritten(plateau).solveOpt());
        // runAll("BFS", plateau -> new BFS(plateau).solveOpt());
        // runAll("A*", plateau -> new Astar(plateau, new HeuristiqueManhattan()).aStarSearch());
    }

    public static void runAll(String name, Solver solver) {

        File folder = new File(DOSSIER_TEST);
        File[] files = folder.listFiles();

        if (files == null) {
            System.out.println("Dossier test introuvable");
            return;
        }

        int total = 0;
        int success = 0;
        long totalTime = 0;

        List<String> failedTests = new ArrayList<>();

        for (File file : files) {

            if (!file.getName().endsWith(".txt")) continue;

            String fileName = file.getName();

            int expected = extractExpectedMoves(fileName);

            Plateau plateau = new Plateau();
            FichierLecteur.lireFichier(file.getAbsolutePath(), plateau);

            long start = System.currentTimeMillis();

            Chemin result = solver.solve(plateau);

            long end = System.currentTimeMillis();

            totalTime += (end - start);
            total++;

            int real = result.getLongueur();

            boolean ok = (real == expected);

            if (ok) {
                success++;
            } else {
                failedTests.add(
                        fileName + " | expected=" + expected + " | got=" + real
                );
            }

            System.out.println("-----------------------------------");
            System.out.println("Fichier : " + fileName);
            System.out.println("Attendu : " + expected);
            System.out.println("Trouvé  : " + real);
            System.out.println("Résultat: " + (ok ? "OK" : "FAIL"));
        }

        System.out.println("\n=========== SUMMARY ===========");
        System.out.println("Algo : " + name);
        System.out.println("Tests : " + total);
        System.out.println("Succès : " + success + "/" + total);
        System.out.println("Taux : " + (100.0 * success / total) + "%");
        System.out.println("Temps total : " + totalTime / 1000.0 + " sec");

        System.out.println("\n=========== FAILURES ===========");

        if (failedTests.isEmpty()) {
            System.out.println("Aucun test échoué 🎉");
        } else {
            for (String fail : failedTests) {
                System.out.println(fail);
            }
        }
    }

    private static int extractExpectedMoves(String fileName) {

        Pattern pattern = Pattern.compile("(\\d+)_");
        Matcher matcher = pattern.matcher(fileName);

        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }

        return -1;
    }

    @FunctionalInterface
    public interface Solver {
        Chemin solve(Plateau plateau);
    }
}