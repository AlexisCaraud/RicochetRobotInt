package ricochetRobot.Deplacements;

import java.util.ArrayDeque;
import java.util.Deque;

public class Chemin {

    int longueur;
    Deque<Deplacement> depList;

    // maintenant encodé en int
    Deque<Integer> caseRebond;

    // =========================
    // CONSTRUCTEUR
    // =========================
    public Chemin() {
        this.depList = new ArrayDeque<>();
        this.caseRebond = new ArrayDeque<>();
        this.longueur = Integer.MAX_VALUE;
    }

    public Chemin(Deque<Deplacement> depList) {
        this.depList = depList;
        this.caseRebond = new ArrayDeque<>();
        this.longueur = depList.size();
    }

    public Chemin cheminSansIemeDep(int i) {

        Chemin nouveau = new Chemin();

        int index = 0;

        for (Deplacement dep : depList) {

            if (index != i) {
                nouveau.depList.addLast(dep);
            }

            index++;
        }

        nouveau.longueur = nouveau.depList.size();

        return nouveau;
    }

    // =========================
    // COPY
    // =========================
    public Chemin copy() {
        Chemin copie = new Chemin();
        copie.longueur = this.longueur;
        copie.depList = new ArrayDeque<>(this.depList);
        copie.caseRebond = new ArrayDeque<>(this.caseRebond);
        return copie;
    }

    public void setLongueur(int longueur) {
        this.longueur = longueur;
    }

    // =========================
    // GETTERS
    // =========================
    public int getLongueur() {
        return longueur;
    }

    public Deque<Deplacement> getDepList() {
        return depList;
    }

    public Deque<Integer> getCaseRebond() {
        return caseRebond;
    }

    // =========================
    // REBOND (int version)
    // =========================
    public void addCaseRobond(int pos) {
        caseRebond.add(pos);
    }

    // =========================
    // AJOUTS
    // =========================
    public void addDepDebut(Deplacement dep){
        depList.addFirst(dep);
        if (longueur == Integer.MAX_VALUE){ // si le chemin était vide, on met sa longueur sur 1 en ajoutant le déplacement
            longueur = 1;
        }
        else{
            longueur += 1;
        }
    }

    public void addDepFin(Deplacement dep){
        depList.add(dep);
        if (longueur == Integer.MAX_VALUE) {// si le chemin était vide, on met sa longueur sur 1 en ajoutant le déplacement
            longueur = 1;
        }
        else{
            longueur += 1;
        }
    }

    // =========================
    // CONCAT
    // =========================
    public void ajoutCheminFin(Chemin chemin) {
        this.depList.addAll(chemin.depList);
        this.caseRebond.addAll(chemin.caseRebond);
        this.longueur += chemin.longueur;
    }

    // =========================
    // DEBUG
    // =========================
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("nbr_coups:").append(longueur).append(" deplacements:");

        for (Deplacement dep : depList) {
            sb.append(" ")
              .append(dep.getRobot())
              .append(" ")
              .append(dep.getDirection());
        }

        return sb.toString();
    }
}