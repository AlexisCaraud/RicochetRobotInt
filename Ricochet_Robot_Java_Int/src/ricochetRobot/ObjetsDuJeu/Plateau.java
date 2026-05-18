package ricochetRobot.ObjetsDuJeu;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import ricochetRobot.Constants;
import ricochetRobot.Deplacements.Chemin;
import ricochetRobot.Deplacements.Deplacement;

public final class Plateau {
    Case[][] plateau;
    int taille;
    int central;
    Objective objective;
    private int coordInit;    
    List<List<Integer>> murs_verticaux = new ArrayList<>();
    List<List<Integer>> murs_horizontaux = new ArrayList<>();
    CaseDep[][] tableauDeplacement;


    
    public Plateau() {
    }

    public Plateau(int taille) {
        this.taille = taille;
    
        // Initialisation des cases
        initialiseCase(taille);
    
        // Ajouter les murs extérieurs
        ajoutBordure();

        // Ajouter le carré central 2x2
        int centre = taille / 2;
        plateau[centre - 1][centre - 2].setMurDroite(true);
        plateau[centre][centre - 2].setMurDroite(true);
        plateau[centre - 1][centre+1].setMurGauche(true);
        plateau[centre][centre+1].setMurGauche(true);
        plateau[centre+1][centre - 1].setMurHaut(true);
        plateau[centre+1][centre].setMurHaut(true);
        plateau[centre-2][centre - 1].setMurBas(true);
        plateau[centre-2][centre].setMurBas(true);
    }

    public Plateau(int taille, int central) {
        this.taille = taille;
        this.central = central;
    
        // Initialisation des cases
        initialiseCase(taille);
    
        // Ajouter les murs extérieurs
        ajoutBordure();

        // Ajouter le carré central central * central
        ajoutBlockCentral();
    }

    public void initialiseCase(int size) {
        // Initialisation des cases
        setTaille(size);
        plateau = new Case[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                plateau[i][j] = new Case(false, false, false, false);
            }
        }
    }

    public void ajoutBordure() {
        for (int i = 0; i < taille; i++) {
            plateau[0][i].setMurHaut(true);
            plateau[taille - 1][i].setMurBas(true);
            plateau[i][0].setMurGauche(true);
            plateau[i][taille - 1].setMurDroite(true);
        }
    }

    public void ajoutBlockCentral() {
        int centre = taille / 2;
        int dcentre = central / 2;
        for (int i = centre - dcentre; i < centre + dcentre; i++) {
            plateau[i][centre + dcentre - 1].setMurDroite(true);
            plateau[i][centre - dcentre].setMurGauche(true);
        }
        for (int j = centre - dcentre; j < centre + dcentre; j++) {
            plateau[centre + dcentre - 1][j].setMurBas(true);
            plateau[centre - dcentre][j].setMurGauche(true);
        }
    }
    
    public Objective getObjective() {
        return objective;
    }

    public Case[][] getPlateau() {
        return plateau;
    }

    public int getTaille() {
        return taille;
    }

    public void setTaille(int taille) {
        this.taille = taille;
    }

    public void setCentral(int central) {
        this.central = central;
    }

    public List<List<Integer>> getMurs_verticaux() {
        return murs_verticaux;
    }

    public List<List<Integer>> getMurs_horizontaux() {
        return murs_horizontaux;
    }

    public void add_coin_h_d(int x, int y) {    // Mur en haut et à droite
        addCoin(x, y, true, false, false, true);
    }
    
    public void add_coin_b_d(int x, int y) {    // Mur en bas et à droite
        addCoin(x, y, false, true, false, true);
    }
    
    public void add_coin_b_g(int x, int y) {    // Mur en bas et à gauche
        addCoin(x, y, false, true, true, false);
    }
    
    public void add_coin_h_g(int x, int y) {    // Mur en haut et à gauche
        addCoin(x, y, true, false, true, false);
    }

    public void addCoin(int x, int y, boolean haut, boolean bas, boolean gauche, boolean droite) {
        if (haut) {
            this.plateau[x-1][y].setMurBas(true); // Mur au-dessus de la case courante
            this.plateau[x][y].setMurHaut(true);
        }
        if (bas) {
            this.plateau[x+1][y].setMurHaut(true); // Mur en dessous de la case courante
            this.plateau[x][y].setMurBas(true);
        }
        if (gauche) {
            this.plateau[x][y-1].setMurDroite(true); // Mur à gauche de la case courante
            this.plateau[x][y].setMurGauche(true);
        }
        if (droite) {
            this.plateau[x][y+1].setMurGauche(true); // Mur à droite de la case courante
            this.plateau[x][y].setMurDroite(true);
        }
    }
    

    public void add_barrev(int x, int y){   // barre verticale à droite
        this.plateau[x][y].setMurDroite(true);
        this.plateau[x][y+1].setMurGauche(true);
    }

    public void add_barreh(int x, int y){   // barre horizontale en bas
        this.plateau[x][y].setMurBas(true);
        this.plateau[x+1][y].setMurHaut(true);
    }

    public void add_objective(Objective objective){
        this.plateau[objective.getPosX()][objective.getPosY()].objective = objective.getCouleur();
        this.objective = objective;
    }

    public void setRobots(Coordonnees[] robots) {

        if (robots == null) {
            throw new IllegalArgumentException(
                    "Le tableau de robots ne peut pas être null"
            );
        }

        int state = 0;

        for (int i = 0; i < robots.length; i++) {

            Coordonnees c = robots[i];

            if (c == null) {
                throw new IllegalArgumentException(
                        "Robot null à l'index " + i
                );
            }

            int x = c.getX();
            int y = c.getY();

            // position sur 1 octet : XXXX YYYY
            int pos = (x << 4) | y;

            // place l'octet du robot dans le int global
            state |= (pos & 0xFF) << (i * 8);
        }

        this.coordInit = state;
    }

    public int getCoordInit() {
        return coordInit;
    }

    /**
     * Methode qui crée les listes de murs verticaux et horizontaux
     */

    public void cree_list_murs() {
        for (int i = 0; i <= taille; i++) {
            murs_verticaux.add(new ArrayList<>());
            murs_horizontaux.add(new ArrayList<>());
        }
        for (int i = 0; i < taille; i++) {
            for (int j = 0; j < taille; j++) {
                Case c = plateau[i][j];
                if (c.isMurGauche()) {
                    murs_verticaux.get(i).add(j);
                } 
                if (c.isMurHaut()) {
                    murs_horizontaux.get(j).add(i);
                }
            }
        }
        for (int i = 0; i <= taille; i++) {
            murs_verticaux.get(i).add(taille);
            murs_horizontaux.get(i).add(taille);
        }
    }

     /**
 * Renvoie la distance jusqu'au premier obstacle
 * (mur ou robot secondaire)
 */
public int distanceObstacleRobSec(
        int posXInit,
        int posYInit,
        Constants.Direction direction,
        int robots,
        int robotIgnore
) {

    int coord = tableauDeplacement[posXInit][posYInit]
            .getDeplacement(direction);

    int newPosX = coord >> 4;
    int newPosY = coord & 0xF;

    for (int i = 0; i < 4; i++) {

        if (i == robotIgnore) {
            continue;
        }

        // récupère l'octet du robot i
        int rob = (robots >>> (i * 8)) & 0xFF;

        int robX = rob >> 4;
        int robY = rob & 0xF;

        switch (direction) {

            case HAUT -> {

                if (posYInit == robY
                        && posXInit > robX) {

                    newPosX = Math.max(
                            newPosX,
                            robX + 1
                    );
                }
            }

            case BAS -> {

                if (posYInit == robY
                        && posXInit < robX) {

                    newPosX = Math.min(
                            newPosX,
                            robX - 1
                    );
                }
            }

            case GAUCHE -> {

                if (posXInit == robX
                        && posYInit > robY) {

                    newPosY = Math.max(
                            newPosY,
                            robY + 1
                    );
                }
            }

            case DROITE -> {

                if (posXInit == robX
                        && posYInit < robY) {

                    newPosY = Math.min(
                            newPosY,
                            robY - 1
                    );
                }
            }
        }
    }

    return switch (direction) {

        case HAUT ->
                posXInit - newPosX;

        case BAS ->
                newPosX - posXInit;

        case GAUCHE ->
                posYInit - newPosY;

        case DROITE ->
                newPosY - posYInit;
    };
}
    
    
    /**
 * Methode qui renvoie un tableau de chemin entre une case et la case(x,y)
 *
 * Version optimisée :
 * - robots encodés en int
 * - queue en int
 * - positions encodées sur 1 octet
 *
 * Encodage :
 * pos = (x << 4) | y
 */
public Chemin[][] tableauDistanceBFS(
        int x,
        int y,
        int robotPrincipal,
        int state,
        boolean minimum
) {

    int rows = plateau.length;
    int cols = plateau[0].length;

    // =====================================
    // Initialisation matrice chemins
    // =====================================
    Chemin[][] chemins = new Chemin[rows][cols];

    Chemin start = new Chemin();
    start.setLongueur(0);

    chemins[x][y] = start;

    // =====================================
    // BFS init
    // =====================================
    Queue<Integer> queue = new LinkedList<>();

    queue.add((x << 4) | y);

    // =====================================
    // BFS
    // =====================================
    while (!queue.isEmpty()) {

        int current = queue.poll();

        int cx = current >> 4;
        int cy = current & 15;

        Chemin currentChemin = chemins[cx][cy];

        // =====================================
        // Exploration directions
        // =====================================
        for (Constants.Direction dir : Constants.Direction.values()) {

            int dx = dir.dx;
            int dy = dir.dy;

            // =====================================
            // MODE NORMAL :
            // le robot doit pouvoir s'arrêter
            // =====================================
            if (!minimum) {

                boolean obstacle =
                        plateau[cx][cy].getMur(dir.name())
                        || robotSurCase(
                                cx + dx,
                                cy + dy,
                                state,
                                robotPrincipal
                        );

                if (!obstacle) {
                    continue;
                }
            }

            // =====================================
            // Distance maximale remontable
            // =====================================
            int dist;

            if (minimum) {

                // déplacement pré-calculé sans robots

                int cible =
                        tableauDeplacement[cx][cy]
                                .getDeplacement(dir.opposee());

                int tx = cible >> 4;
                int ty = cible & 15;

                dist = Math.abs(tx - cx) + Math.abs(ty - cy);

            } else {

                // déplacement réel avec robots
                dist = distanceObstacleRobSec(
                        cx,
                        cy,
                        dir.opposee(),
                        state,
                        robotPrincipal
                );
            }

            // =====================================
            // Relaxation BFS
            // =====================================
            for (int t = 1; t <= dist; t++) {

                int nx = cx - t * dx;
                int ny = cy - t * dy;

                Chemin voisin = chemins[nx][ny];

                // =====================================
                // Nouveau chemin
                // =====================================
                Chemin nouveau = currentChemin.copy();

                nouveau.addDepDebut(
                        new Deplacement(
                                robotPrincipal,
                                dir
                        )
                );

                // =====================================
                // Cas rebond sur robot
                // =====================================
                if (!minimum
                        && !plateau[cx][cy].getMur(dir.name())) {

                    int rebondPos = ((cx + dx) << 4) | (cy + dy);

                    nouveau.addCaseRobond(rebondPos);
                }

                // =====================================
                // Mise à jour meilleur chemin
                // =====================================
                if (voisin == null
                        || voisin.getLongueur()
                        > nouveau.getLongueur()) {

                    chemins[nx][ny] = nouveau;

                    queue.add((nx << 4) | ny);
                }
            }
        }
    }

    return chemins;
}

        public Chemin cheminBFS(
        int xDepart,
        int yDepart,
        int xArrivee,
        int yArrivee,
        int robotPrincipal,
        int state,
        boolean minimum
) {

    // =========================
    // Vérifie occupation objectif
    // =========================
    for (Constants.Robot r : Constants.Robot.values()) {

        int id = r.ordinal();

        if (id == robotPrincipal) {
            continue;
        }

        // récupère le robot depuis l'int compacté
        int pos = (state >>> (id * 8)) & 0xFF;

        int rx = pos >> 4;
        int ry = pos & 0xF;

        if (rx == xArrivee && ry == yArrivee) {
            return new Chemin();
        }
    }

    int rows = plateau.length;
    int cols = plateau[0].length;

    Chemin[][] chemins = new Chemin[rows][cols];

    Queue<Integer> queue = new LinkedList<>();

    // encode (x,y)
    int startPos = (xArrivee << 4) | yArrivee;

    queue.add(startPos);

    Chemin start = new Chemin();
    start.setLongueur(0);

    chemins[xArrivee][yArrivee] = start;

    if (xDepart == xArrivee && yDepart == yArrivee) {
        return start;
    }

    // =========================
    // BFS
    // =========================
    while (!queue.isEmpty()) {

        int current = queue.poll();

        int cx = current >> 4;
        int cy = current & 0xF;

        Chemin currentChemin = chemins[cx][cy];

        for (Constants.Direction dir : Constants.Direction.values()) {

            int dx = dir.dx;
            int dy = dir.dy;

            if (!minimum
                    && !plateau[cx][cy].getMur(dir.name())
                    && !robotSurCase(
                            cx + dx,
                            cy + dy,
                            state,
                            robotPrincipal
                    )) {
                continue;
            }

            int dist = distanceObstacleRobSec(
                    cx,
                    cy,
                    dir.opposee(),
                    state,
                    robotPrincipal
            );

            for (int t = 1; t <= dist; t++) {

                int nx = cx - t * dx;
                int ny = cy - t * dy;

                Chemin newChemin = currentChemin.copy();

                newChemin.addDepDebut(
                        new Deplacement(
                                robotPrincipal,
                                dir
                        )
                );

                // =========================
                // arrivée
                // =========================
                if (nx == xDepart && ny == yDepart) {
                    return newChemin;
                }

                // =========================
                // relaxation
                // =========================
                if (chemins[nx][ny] == null
                        || chemins[nx][ny].getLongueur()
                        > newChemin.getLongueur()) {

                    chemins[nx][ny] = newChemin;

                    int nextPos = (nx << 4) | ny;

                    queue.add(nextPos);
                }
            }
        }
    }

    return new Chemin();
}


        public Chemin cheminBFS(int xDepart, int yDepart, int xArrivee, int yArrivee, int robotPrincipal, int state) {
            return cheminBFS(xDepart, yDepart, xArrivee, yArrivee, robotPrincipal, state, false);
        }


        public Chemin cheminBFSMaxKMoves(int xDepart, int yDepart, int xArrivee, int yArrivee, int robotPrincipal, int state, int k) {
            return cheminBFSMaxKMoves(xDepart, yDepart, xArrivee, yArrivee, robotPrincipal, state, false, k);
        }


    /**
 * Methode qui renvoie le plus court chemin entre la case
 * (xDepart, yDepart) et (xArrivee, yArrivee)
 * Renvoie un chemin vide si aucun n'existe en moins de k déplacements
 *
 * Version optimisée avec robots encodés en int
 *
 * Encodage :
 * pos = (x << 4) | y
 */
public Chemin cheminBFSMaxKMoves(
        int xDepart,
        int yDepart,
        int xArrivee,
        int yArrivee,
        int robotPrincipal,
        int robots,
        boolean minimum,
        int k
) {

    int rows = plateau.length;
    int cols = plateau[0].length;

    // =========================
    // check obstacle final
    // =========================
    for (int i = 0; i < 4; i++) {

        if (i == robotPrincipal) {
            continue;
        }

        // extraction robot i
        int pos = (robots >>> (i * 8)) & 0xFF;

        int rx = pos >> 4;
        int ry = pos & 0xF;

        if (rx == xArrivee && ry == yArrivee) {
            return new Chemin();
        }
    }

    // =========================
    // BFS structures
    // =========================
    Chemin[][] chemins = new Chemin[rows][cols];

    Queue<Integer> queue = new LinkedList<>();

    int startPos = (xArrivee << 4) | yArrivee;

    queue.add(startPos);

    Chemin start = new Chemin();
    start.setLongueur(0);

    chemins[xArrivee][yArrivee] = start;

    // =========================
    // cas trivial
    // =========================
    if (xArrivee == xDepart && yArrivee == yDepart) {
        return start;
    }

    // =========================
    // BFS
    // =========================
    while (!queue.isEmpty()) {

        int current = queue.poll();

        int cx = current >> 4;
        int cy = current & 0xF;

        Chemin currentChemin = chemins[cx][cy];

        if (currentChemin.getLongueur() >= k) {
            continue;
        }

        for (Constants.Direction direction : Constants.Direction.values()) {

            int dx = direction.dx;
            int dy = direction.dy;

            boolean canStop =
                    minimum
                    || plateau[cx][cy].getMur(direction.name())
                    || robotSurCase(
                            cx + dx,
                            cy + dy,
                            robots,
                            robotPrincipal
                    );

            if (!canStop) {
                continue;
            }

            int dist = distanceObstacleRobSec(
                    cx,
                    cy,
                    direction.opposee(),
                    robots,
                    robotPrincipal
            );

            for (int t = 1; t <= dist; t++) {

                int nx = cx - t * dx;
                int ny = cy - t * dy;

                Chemin nouveau = currentChemin.copy();

                nouveau.addDepDebut(
                        new Deplacement(
                                robotPrincipal,
                                direction
                        )
                );

                if (nouveau.getLongueur() > k) {
                    continue;
                }

                // =========================
                // arrivée
                // =========================
                if (nx == xDepart && ny == yDepart) {
                    return nouveau;
                }

                // =========================
                // relaxation BFS
                // =========================
                if (chemins[nx][ny] == null
                        || chemins[nx][ny].getLongueur()
                        > nouveau.getLongueur()) {

                    chemins[nx][ny] = nouveau;

                    queue.add((nx << 4) | ny);
                }
            }
        }
    }

    return new Chemin();
}

    private boolean robotSurCase(
        int x,
        int y,
        int robots,
        int robotIgnore
) {

    for (int i = 0; i < 4; i++) {

        if (i == robotIgnore) {
            continue;
        }

        // extrait le robot i
        int pos = (robots >>> (i * 8)) & 0xFF;

        int rx = pos >> 4;
        int ry = pos & 0xF;

        if (rx == x && ry == y) {
            return true;
        }
    }

    return false;
}



        public int indiceEncadrant(List<Integer> t, int a) {
            int gauche = 0;
            int droite = t.size() - 2; // car on cherche i tel que t[i] <= a < t[i+1]
        
            while (gauche <= droite) {
                int milieu = (gauche + droite) / 2;
                int val = t.get(milieu);
                int valSuivant = t.get(milieu + 1);
        
                if (val <= a && a < valSuivant) {
                    return milieu;
                } else if (a < val) {
                    droite = milieu - 1;
                } else {
                    gauche = milieu + 1;
                }
            }
        
            // Si on est ici, les préconditions sont violées
            throw new IllegalArgumentException("a ne vérifie pas : t[0] <= a < t[t.size()-1]");
        }

        public int deplacer_case(
        int x,
        int y,
        Constants.Direction direction
) {

    int newPosX = x;
    int newPosY = y;

    int indice;

    switch (direction) {

        case HAUT -> {

            indice =
                    indiceEncadrant(
                            murs_horizontaux.get(y),
                            x
                    );

            newPosX =
                    murs_horizontaux.get(y)
                            .get(indice);
        }

        case BAS -> {

            indice =
                    indiceEncadrant(
                            murs_horizontaux.get(y),
                            x
                    );

            newPosX =
                    murs_horizontaux.get(y)
                            .get(indice + 1) - 1;
        }

        case GAUCHE -> {

            indice =
                    indiceEncadrant(
                            murs_verticaux.get(x),
                            y
                    );

            newPosY =
                    murs_verticaux.get(x)
                            .get(indice);
        }

        case DROITE -> {

            indice =
                    indiceEncadrant(
                            murs_verticaux.get(x),
                            y
                    );

            newPosY =
                    murs_verticaux.get(x)
                            .get(indice + 1) - 1;
        }
    }

    // encodage compact
    return (newPosX << 4) | newPosY;
}

        public void calcule_deplacement() {

    CaseDep[][] resultat = new CaseDep[taille][taille];

    Constants.Direction[] directions =
            Constants.Direction.values();

    for (int i = 0; i < taille; i++) {

        for (int j = 0; j < taille; j++) {

            CaseDep dep = new CaseDep();

            for (Constants.Direction direction : directions) {

                dep.setDeplacement(
                        direction,
                        deplacer_case(i, j, direction)
                );
            }

            resultat[i][j] = dep;
        }
    }

    tableauDeplacement = resultat;
}

    public int simulateMove(
        int state,
        int robotId,
        Constants.Direction direction
        ) {

    int pos = (state >>> (robotId * 8)) & 0xFF;

    int x = pos >> 4;
    int y = pos & 0xF;

    int target = tableauDeplacement[x][y]
            .getDeplacement(direction);

    int newX = target >> 4;
    int newY = target & 0xF;

    // collisions avec autres robots
    for (int i = 0; i < 4; i++) {

        if (i == robotId) {
            continue;
        }

        int o = (state >>> (i * 8)) & 0xFF;

        int ox = o >> 4;
        int oy = o & 0xF;

        switch (direction) {

            case HAUT -> {

                if (y == oy && x > ox) {
                    newX = Math.max(newX, ox + 1);
                }
            }

            case BAS -> {

                if (y == oy && x < ox) {
                    newX = Math.min(newX, ox - 1);
                }
            }

            case GAUCHE -> {

                if (x == ox && y > oy) {
                    newY = Math.max(newY, oy + 1);
                }
            }

            case DROITE -> {

                if (x == ox && y < oy) {
                    newY = Math.min(newY, oy - 1);
                }
            }
        }
    }

    int newPos = (newX << 4) | newY;

    // remplace uniquement le robot déplacé
    int mask = 0xFF << (robotId * 8);

    return (state & ~mask)
            | (newPos << (robotId * 8));
}

public int simulateMoves(int state, Chemin chemin) {
    for (Deplacement dep : chemin.getDepList()) {
        state = simulateMove(state, dep.getRobot(), dep.getDirection());
    }
    return state;
}

public int simulateIfCanMove(
        int state,
        int robotId,
        Constants.Direction direction
) {

    int pos = (state >>> (robotId * 8)) & 0xFF;

    int x = pos >> 4;
    int y = pos & 0xF;

    int target =
            tableauDeplacement[x][y]
                    .getDeplacement(direction);

    int newX = target >> 4;
    int newY = target & 0xF;

    // collisions
    for (int i = 0; i < 4; i++) {

        if (i == robotId) {
            continue;
        }

        int o = (state >>> (i * 8)) & 0xFF;

        int ox = o >> 4;
        int oy = o & 0xF;

        switch (direction) {

            case HAUT -> {

                if (y == oy && x > ox) {
                    newX = Math.max(newX, ox + 1);
                }
            }

            case BAS -> {

                if (y == oy && x < ox) {
                    newX = Math.min(newX, ox - 1);
                }
            }

            case GAUCHE -> {

                if (x == ox && y > oy) {
                    newY = Math.max(newY, oy + 1);
                }
            }

            case DROITE -> {

                if (x == ox && y < oy) {
                    newY = Math.min(newY, oy - 1);
                }
            }
        }
    }

    int newPos = (newX << 4) | newY;

    // PAS DE MOUVEMENT
    if (newPos == pos) {
        return -1;
    }

    // remplace uniquement ce robot
    int mask = 0xFF << (robotId * 8);

    return (state & ~mask)
            | (newPos << (robotId * 8));
}
    }
