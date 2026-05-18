package ricochetRobot.Etats.GestionEtat;

import java.math.BigInteger;
import java.util.HashSet;
import java.util.Set;
import ricochetRobot.Etats.EncodeurEtat.EncodeurEtatFlexFast;
import ricochetRobot.Etats.EtatPlateau;

/**
 * Implémentation de GestionEtat utilisant BigInteger
 * pour les encodeurs qui dépassent 64 bits.
 */
public class GestionEtatBigInteger implements GestionEtatInterface {

    private final Set<BigInteger> etatsRencontres;

    public GestionEtatBigInteger() {
        etatsRencontres = new HashSet<>();
    }

    @Override
    public void ajouterEtat(EtatPlateau etat) {
        BigInteger code = EncodeurEtatFlexFast.encoderEtatPlateau(etat, etat.getPlateau().getObjective().getCouleur());
        etatsRencontres.add(code);
    }

    @Override
    public boolean estDejaRencontre(EtatPlateau etat) {
        BigInteger code = EncodeurEtatFlexFast.encoderEtatPlateau(etat, etat.getPlateau().getObjective().getCouleur());
        return etatsRencontres.contains(code);
    }

    @Override
    public int size() {
        return etatsRencontres.size();
    }
}
