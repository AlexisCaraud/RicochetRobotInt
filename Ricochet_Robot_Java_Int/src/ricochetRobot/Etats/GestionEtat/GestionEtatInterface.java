package ricochetRobot.Etats.GestionEtat;

import ricochetRobot.Etats.EtatPlateau;

/**
 * Interface commune pour gérer les états visités
 * que ce soit avec un long ou un BigInteger.
 */
public interface GestionEtatInterface {
    
    /**
     * Ajoute un état à la structure.
     * @param etat l'état à ajouter
     */
    void ajouterEtat(EtatPlateau etat, int couleurId);

    /**
     * Vérifie si un état a déjà été rencontré.
     * @param etat l'état à vérifier
     * @return true si déjà rencontré, false sinon
     */
    boolean estDejaRencontre(EtatPlateau etat, int couleurId);

    /**
     * Nombre d'états déjà rencontrés
     * @return taille de la structure
     */
    int size();
}
