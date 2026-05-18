package ricochetRobot.Launcher.AlgoLauncher;

import ricochetRobot.Algo.BFS.BFS;
import ricochetRobot.Algo.BFS.BFSFast;
import ricochetRobot.Deplacements.Chemin;
import ricochetRobot.Launcher.AbstractLauncher;
import ricochetRobot.ObjetsDuJeu.Plateau;

public class BFSFastLauncher extends AbstractLauncher {

    @Override
    protected Chemin runAlgorithm(Plateau plateau) {
        BFSFast algoBFS = new BFSFast(plateau, false);
        // return algoBFS.solve(0.95, 20);
        // return algoBFS.solve(0.25, 5);
        return algoBFS.solve(0.95, 5);
    }

    @Override
    protected String getDescription() {
        return "solution BFS";
    }

    public static void main(String[] args) {
        new BFSFastLauncher().run();
    }
}
