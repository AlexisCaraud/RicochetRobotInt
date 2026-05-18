package ricochetRobot.Etats.GestionEtat;

import java.util.HashSet;
import java.util.Set;
import ricochetRobot.Etats.EncodeurEtat.EncodeurEtatLong;
import ricochetRobot.Etats.EtatPlateau;

public class GestionEtatLongSet implements GestionEtatInterface {

    private final Set<Long> etatsRencontres;

    public GestionEtatLongSet() {
        etatsRencontres = new HashSet<>();
    }

    @Override
    public void ajouterEtat(EtatPlateau etat) {
        long code = EncodeurEtatLong.encoderEtatPlateau(etat, etat.getPlateau().getObjective().getCouleur());
        etatsRencontres.add(code);
    }

    @Override
    public boolean estDejaRencontre(EtatPlateau etat) {
        long code = EncodeurEtatLong.encoderEtatPlateau(etat, etat.getPlateau().getObjective().getCouleur());
        return etatsRencontres.contains(code);
    }

    @Override
    public int size() {
        return etatsRencontres.size();
    }

    public void clear() {
        etatsRencontres.clear();
    }
}
