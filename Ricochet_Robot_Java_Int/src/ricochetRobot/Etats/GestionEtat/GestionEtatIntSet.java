package ricochetRobot.Etats.GestionEtat;

import java.util.HashSet;
import java.util.Set;
import ricochetRobot.Etats.EncodeurEtat.EncodeurEtatIntFast;
import ricochetRobot.Etats.EtatPlateau;

public class GestionEtatIntSet implements GestionEtatInterface {

    private final Set<Integer> etatsRencontres = new HashSet<>();

    @Override
    public void ajouterEtat(EtatPlateau etat, int couleurId) {
        int code = EncodeurEtatIntFast.encoderEtatPlateauInt(
                etat,
                couleurId
        );
        etatsRencontres.add(code);
    }

    @Override
    public boolean estDejaRencontre(EtatPlateau etat, int couleurId) {
        int code = EncodeurEtatIntFast.encoderEtatPlateauInt(
                etat,
                couleurId
        );
        return etatsRencontres.contains(code);
    }

    @Override
    public int size() {
        return etatsRencontres.size();
    }
}