package oxono_g62761.Model;

import java.util.ArrayList;
import java.util.List;


/**
 * This class who manage all the logistic
 * of the rules on the board:
 * the totems, the tokens and the movement
 * who are valid or no
 *
 * @author Zak
 */
public class Board {

    //Attributes
    //---------
    /**
     *Grid representing the board of the game
     */
    private final Pawn[][] grid;
    /**
     * This attributes keep always the last totem
     * who has move
     */
    private Totem lastMovedTotem;

    //Constructor
    //------------
    /**
     * Initialize the game board and the starting position
     * of the totems
     *
     * @param totemX The totem with the symbol 'X'
     * @param totemO The totem with the symbol 'O'
     */
    public Board(Totem totemX, Totem totemO) {
        this.grid = new Pawn[6][6];
        grid[2][2] = totemX;
        grid[3][3] = totemO;
    }

    public Pawn[][] getGrid() {
        return grid;
    }

    //Methods
    //--------
    /**
     * This method check if a case is empty
     * or occupied
     *
     * @param pos The position that we want to chekc
     * @return return true if the case is empty and false else if
     */
    public boolean isEmpty(Position pos){
        return grid[pos.x()][pos.y()] == null;
    }

    /**
     * This method check if the position that we receive
     * in parameters is out of the game board
     *
     * @param pos The position that we want to check
     * @return return true if the pos is out and false else if
     */
    public boolean isPosOut(Position pos){
        if (pos.x() < 0 || pos.x() >= 6 ||
                pos.y() < 0 || pos.y() >= 6) {
            throw new IllegalArgumentException("The position is out of bound");
        }
        return false;
    }

    /**
     * This method find where is the totem on the board
     *
     * @param totem The totem that we want to find
     * @return return the position  of the totem
     */
    public Position whereIsTotem(Totem totem){
        Position currentPos = null;
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[i].length; j++) {
                if (grid[i][j] == totem) {
                    currentPos = new Position(i, j);
                    break;
                }
            }
        }
        if (currentPos == null) {
            throw new IllegalArgumentException("The totem is not on the board");
        }
        return currentPos;
    }

    /**
     * This method have to find on dependence of the direction,
     * the first empty case when a totem is enclave
     *
     * @param targetPos The pos that we want to go
     * @param totem The totem that we want to move
     * @return return true if the position that we want to is the first empty
     * case when the totem was enclave on dependence of the direction
     */
    public Position firstEmptyAfterObstacle(Position targetPos, Totem totem) {
        Position currentPos = whereIsTotem(totem);

        int dx = Integer.signum(targetPos.x() - currentPos.x()); //Mouvement vers le bas ou le haut
        int dy = Integer.signum(targetPos.y() - currentPos.y());//Mouvement vers la gauche ou la droite
        //Signum va retourner 1 si la valeur est positive,
        //                   -1 si ell est négative et
        //                    0 si la valeur est nulle (donc 0)

        int x = currentPos.x() + dx;
        int y = currentPos.y() + dy;
        //x et y déterminent la première case à explorer après la position actuelle du totem

        // Parcourir les cases jusqu'à la cible ou sortir des limites
        while (x >= 0 && x < grid.length && y >= 0 && y < grid[0].length) {
            if (grid[x][y] == null) {
                return new Position(x, y); // Retourne la première case vide
            }
            x += dx;
            y += dy;
        }
        return null;
    }

    /**
     * This method have to find if a position is enclave,
     * so if a position have a pawn on all of his direction
     * (left, right, down, up)
     *
     * @param pos The position that we wnt to check
     * @return return true if the pos is enclave and flase else if
     */
    public boolean isEnclaved(Position pos) {
        // Directions possibles (haut, bas, gauche, droite)
        int[][] directions = {
                {-1, 0}, // haut
                {1, 0},  // bas
                {0, -1}, // gauche
                {0, 1}   // droite
        };

        for (int[] dir : directions) {
            int newX = pos.x() + dir[0];
            int newY = pos.y() + dir[1];

            if (newX >= 0 && newX < grid.length && newY >= 0 && newY < grid[0].length) {
                if (grid[newX][newY] == null) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * This method check if the path between
     * the actual pos end the target pos is free
     *
     * @param targetPos The pos that we want to go
     * @param totem The totem that we want to move
     * @return return true if the path is free and false else if
     */
    public boolean isPathClear(Position targetPos, Totem totem) {
        Position currentPos = whereIsTotem(totem);

        if (isEnclaved(currentPos)){
            return true;
        }

        // Mouvement horizontal
        if (currentPos.x() == targetPos.x()) {
            //calculent les limites de la colonne (y) entre
            // la position actuelle et la position cible :
            int minY = Math.min(currentPos.y(), targetPos.y());
            int maxY = Math.max(currentPos.y(), targetPos.y());
            for (int y = minY + 1; y < maxY; y++) {
                if (!isEmpty(new Position(currentPos.x(), y))) {
                    return false;
                }
            }
        }
        // Mouvement vertical
        else if (currentPos.y() == targetPos.y()) {
            //calculent les limites de la colonne (y) entre
            // la position actuelle et la position cible :
            int minX = Math.min(currentPos.x(), targetPos.x());
            int maxX = Math.max(currentPos.x(), targetPos.x());
            for (int x = minX + 1; x < maxX; x++) {
                if (!isEmpty(new Position(x, currentPos.y()))) {
                    return false;
                }
            }
        }
        // Si ce n'est ni horizontal ni vertical, c'est un problème
        else {
            throw new IllegalArgumentException("Diagonal are mot allowed");
        }
        return true;
    }

    /**
     * This methode check if all the rules that a move
     * have to respect are respected
     *
     * @param targetPos The pos that we want to go
     * @param totem The totem that we want to move
     * @return return true if the move is ok and false else if
     */
    public boolean isValidMove(Position targetPos, Totem totem) {
        Position currentPos = whereIsTotem(totem);

        // Vérifie si la position cible est hors limites
        if (isPosOut(targetPos)) {
            throw new IllegalArgumentException("Position out of bound " +
                    "(" + targetPos.x() + ", " + targetPos.y() + ")");
        }

        if (!isEmpty(targetPos)) {
            throw new IllegalArgumentException("Target position (" +
                    targetPos.x() + ", " + targetPos.y() + ") is already occupied");
        }

        // Vérifie si le totem est enclavé
        if (isEnclaved(currentPos)) {
            // Autoriser uniquement les mouvements horizontaux ou verticaux
            if (currentPos.x() != targetPos.x() && currentPos.y() != targetPos.y()) {
                throw new IllegalArgumentException("A totem who is enclave can not go on diagonal");
            }

            // Vérifie si la position cible est la première case vide dans la direction choisie
            Position firstEmpty = firstEmptyAfterObstacle(targetPos, totem);
            if (firstEmpty == null || !firstEmpty.equals(targetPos)) {
                throw new IllegalArgumentException("The enclosed totem can only reach " +
                        "the first empty cell in the chosen direction.");
            }
            return true; // Mouvement valide pour un totem enclavé
        }

        // Vérifie si le chemin est dégagé
        if (!isPathClear(targetPos, totem)) {
            throw new IllegalArgumentException("Path not clear to the position " +
                    "(" + targetPos.x() + ", " + targetPos.y() + ")");
        }
        return true;
    }

    /**
     * This method will move the totem if all the rules are
     * respected
     *
     * @param totem Totem that we want to move
     * @param pos Position that we want to go
     */
    public void moveTotem(Totem totem, Position pos) {
        if (isValidMove(pos, totem)) {
            Position currentPos = whereIsTotem(totem);

            grid[currentPos.x()][currentPos.y()] = null;
            grid[pos.x()][pos.y()] = totem;
            lastMovedTotem = totem;

            System.out.println("Totem move from " + currentPos + " to " + pos);
        } else {
            throw new IllegalArgumentException("The movement is not valid");
        }
    }

    /**
     * This method find if there's a totem on the neighbors
     * of the position
     *
     * @param pos Position that we want to check
     * @return return true if there's a totem on the neighbors
     * and false else if
     */
    public boolean isTotemAround(Position pos) {
        List<Position> neighbors = neighbors(pos);

        for (Position neighbor : neighbors) {
            if (grid[neighbor.x()][neighbor.y()] instanceof Totem
                    && neighbor.equals(whereIsTotem(lastMovedTotem))) {
                return true; // Un totem est trouvé parmi les voisins
            }
        }
        return false;
    }

    /**
     * This method find the neighbors of a position
     *
     * @param pos Position that we want the neighbors
     * @return return a list of the positions of the neighbors
     */
    public List<Position> neighbors(Position pos) {
        List<Position> neighbors = new ArrayList<>();

        // Vérifier les limites pour chaque voisin
        if (pos.x() + 1 < grid.length) {
            neighbors.add(new Position(pos.x() + 1, pos.y())); // Voisin du bas
        }
        if (pos.y() + 1 < grid[0].length) {
            neighbors.add(new Position(pos.x(), pos.y() + 1)); // Voisin de droite
        }
        if (pos.x() - 1 >= 0) {
            neighbors.add(new Position(pos.x() - 1, pos.y())); // Voisin du haut
        }
        if (pos.y() - 1 >= 0) {
            neighbors.add(new Position(pos.x(), pos.y() - 1)); // Voisin de gauche
        }
        return neighbors;
    }

    /**
     * Checks if a given position is the first empty cell after an obstacle
     * from a specified starting position.
     *
     * @param totemPos The start position of the totem
     * @param targetPos The target position to check
     * @return true if the target position is the first empty cell
     * after the obstacle and false else if
     */
    private boolean isFirstEmptyAfterObstacle(Position totemPos, Position targetPos) {
        int dx = Integer.signum(targetPos.x() - totemPos.x());
        int dy = Integer.signum(targetPos.y() - totemPos.y());

        int x = totemPos.x() + dx;
        int y = totemPos.y() + dy;

        // Parcourir les cases dans la direction choisie
        while (x >= 0 && x < grid.length && y >= 0 && y < grid[0].length) {
            if (grid[x][y] == null) {
                return x == targetPos.x() && y == targetPos.y(); // Vérifie si c'est la bonne position
            }
            x += dx;
            y += dy;
        }

        return false; // Aucun obstacle ou position incorrecte
    }


    /**
     * This method check if the insert of a token is valid
     * base on the rules
     *
     * @param pos Position where we want to insert the token
     * @return return true if all the rules are respected
     */
    public boolean isValidInsert(Position pos, Token token){
        Position totemPos = whereIsTotem(lastMovedTotem);

        if (isPosOut(pos)){
            throw new IllegalArgumentException("Position is not valid");
        } else if (!isEmpty(pos)) {
            throw new IllegalArgumentException("Position isn't empty");
        } else if (totemPos == null) {
            throw new IllegalArgumentException("No totem has been moved yet");
        }else if(lastMovedTotem.getSymbol() != token.getSymbol()){
            throw new IllegalArgumentException("The symbol of the token is not " +
                    "the same as the one of the last totem moved");
        }else if (isEnclaved(totemPos)){
            if (isFirstEmptyAfterObstacle(totemPos, pos)){
                return true;
            }else {
                throw new IllegalArgumentException("Invalid position: only the " +
                        "first free cell after obstacles is allowed");
            }
        } else if (!isTotemAround(pos)) {
            throw new IllegalArgumentException("There's no totem around this position");
        }else {
            return true;
        }
    }

    /**
     * This method will insert a token on the pos that we
     * recieve in parameters if all the rules for the insertion
     * of a token are respected
     *
     * @param token Token that we'll insert
     * @param pos Position where we'll insert the token
     */
    public void insertToken(Token token, Position pos){
        if (isValidInsert(pos, token)){
            grid[pos.x()][pos.y()] = token;
        }else {
            throw new IllegalArgumentException("The insert's not valid");
        }
    }

    /**
     * Checks if there are four consecutive tokens of the same symbol
     * in a line (horizontal or vertical) starting from the given position.
     *
     * @param pos The starting position to check
     * @return true if there are four consecutive tokens in a line, false otherwise
     */
    public boolean checkFourLine(Position pos) {
        if (isEmpty(pos)) {
            return false; // Pas de pièce à cette position
        }

        Symbol symbol = grid[pos.x()][pos.y()].getSymbol();

        int countX = 1; // Inclure la position initiale
        countX += countInDirection(pos.x(), pos.y(), -1, 0, symbol); // Vers la gauche
        countX += countInDirection(pos.x(), pos.y(), 1, 0, symbol);  // Vers la droite

        int countY = 1; // Inclure la position initiale
        countY += countInDirection(pos.x(), pos.y(), 0, -1, symbol); // Vers le haut
        countY += countInDirection(pos.x(), pos.y(), 0, 1, symbol);  // Vers le bas

        return countX >= 4 || countY >= 4; // Gagner si 4 alignées horizontalement ou verticalement
    }

    /**
     * Counts the number of consecutive tokens of the same symbol
     * in a specific direction from a starting position.
     *
     * @param startX The x-coordinate of the starting position
     * @param startY The y-coordinate of the starting position
     * @param deltaX The change in x-coordinate for the direction
     * @param deltaY The change in y-coordinate for the direction
     * @param symbol The symbol of the tokens to count
     * @return The count of consecutive tokens in the specified direction
     */
    private int countInDirection(int startX, int startY, int deltaX, int deltaY, Symbol symbol) {
        int count = 0;
        int x = startX + deltaX;
        int y = startY + deltaY;

        // Parcourt dans la direction donnée jusqu'à une case invalide ou une autre pièce
        while (x >= 0 && x < grid.length && y >= 0 && y < grid[0].length) {
            if (grid[x][y] == null || !grid[x][y].getSymbol().equals(symbol)
            || !(grid[x][y] instanceof Token)) {
                break; // Arrête si la case est vide ou ne correspond pas au symbole
            }

            count++;
            x += deltaX;
            y += deltaY;
        }

        return count;
    }


}



