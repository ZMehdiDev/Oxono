package oxono_g62761.model.entities;

import oxono_g62761.model.observer.Observable;
import oxono_g62761.model.observer.Observer;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages all the logistics of the rules on the board:
 * the totems, the tokens, and the validation of movements.
 * This class implements {@link Observable} to allow updates
 * to observers when significant changes occur in the game state.
 *
 * @author Zak
 */
public class Board{

    // Attributes===================================================
    private final Pawn[][] grid; // The grid representing the game board
    private Totem lastMovedTotem; // Keeps track of the last moved totem
    private final Player playerPink;
    private final Player playerBlack;
    private Player currentPlayer; // The current player
    private Player otherPlayer;
    private final Totem totemX = new Totem(Symbol.X, ConsoleColors.CYAN);
    private final Totem totemO = new Totem(Symbol.O, ConsoleColors.CYAN);
    //==============================================================
    // Constructor==================================================
    /**
     * Initializes the game board and the starting position of the totems
     */
    public Board(int size) {
        if (size <= 3) {
            throw new IllegalArgumentException("Board size must be at least 3x3.");
        }

        this.grid = new Pawn[size][size];
        int mid = size / 2;

        // Place the totems at initial positions
        grid[mid - 1][mid - 1] = totemX; // Adjust positions for dynamic size
        grid[mid][mid] = totemO;

        this.playerPink = new Player(Color.PINK);
        this.playerBlack = new Player(Color.BLACK);
        this.currentPlayer = playerPink;
        this.otherPlayer = playerBlack;
    }
    //==============================================================

    /**
     * Creates a deep copy of the game board grid.
     *
     * @return A copy of the grid.
     */
    public Pawn[][] getGridCopy() {
        int rows = grid.length;
        int cols = grid[0].length;

        Pawn[][] gridCopy = new Pawn[rows][cols];
        for (int i = 0; i < rows; i++) {
            System.arraycopy(grid[i], 0, gridCopy[i],
                    0, cols);
        }
        return gridCopy;
    }

    /**
     * Retrieves a totem based on its symbol.
     *
     * @param symbol The symbol of the totem (X or O).
     * @return The corresponding totem.
     * @throws IllegalArgumentException If the symbol is invalid.
     */
    public Totem getTotemBySymbol(Symbol symbol) {
        if (symbol == Symbol.X) {
            return getTotemX();
        } else if (symbol == Symbol.O) {
            return getTotemO();
        }
        throw new IllegalArgumentException("Invalid symbol for a totem: " + symbol);
    }

    // Getters for Totems and Players ==============================
    public Totem getTotemX() {
        return totemX;
    }

    public Totem getTotemO() {
        return totemO;
    }

    public Totem getLastMovedTotem() {
        return lastMovedTotem;
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public Player getOtherPlayer() {
        return otherPlayer;
    }

    public void setCurrentPlayer(Player currentPlayer) {
        this.currentPlayer = currentPlayer;
    }

    public Player getPlayerPink() {
        return playerPink;
    }
    /**
     * This method return the totem by a char whit who can be determinate
     * the right totem
     *
     * @param symbol The symbol of the totem
     * @return the right totem
     */
    public Totem getTotemBySymbol(char symbol) {
        if (symbol == 'X') {
            return totemX;
        } else if (symbol == 'O') {
            return totemO;
        } else {
            throw new IllegalArgumentException("Invalid totem symbol: " + symbol);
        }
    }

    public Player getPlayerBlack() {
        return playerBlack;
    }

    // Board Validation Methods ====================================
    /**
     * Checks if a given position is empty.
     *
     * @param pos The position to check.
     * @return True if the position is empty, false otherwise.
     */
    public boolean isEmpty(Position pos) {
        return grid[pos.x()][pos.y()] == null;
    }

    /**
     * Checks if the given position is out of the board.
     *
     * @param pos The position to check.
     * @return True if the position is out of bounds, false otherwise.
     */
    public boolean isPosOut(Position pos) {
        return pos.x() < 0 || pos.x() >= grid.length
                || pos.y() < 0 || pos.y() >= grid[0].length;
    }

    /**
     * Finds the current position of a given totem on the board.
     *
     * @param totem The totem to find.
     * @return The position of the totem.
     */
    public Position whereIsTotem(Totem totem) {
        for (int i = 0; i < grid.length; i++) {
            for (int j = 0; j < grid[i].length; j++) {
                if (grid[i][j] == totem) {
                    return new Position(i, j);
                }
            }
        }
        throw new IllegalArgumentException("The totem is not on the board");
    }

    /**
     * Finds the neighboring positions of a given position.
     *
     * @param pos The position for which neighbors are to be found.
     * @return A list of neighboring positions.
     */
    public List<Position> neighbors(Position pos) {
        List<Position> neighbors = new ArrayList<>();

        if (pos.x() + 1 < grid.length) {
            neighbors.add(new Position(pos.x() + 1, pos.y()));
        }
        if (pos.y() + 1 < grid[0].length) {
            neighbors.add(new Position(pos.x(), pos.y() + 1));
        }
        if (pos.x() - 1 >= 0) {
            neighbors.add(new Position(pos.x() - 1, pos.y()));
        }
        if (pos.y() - 1 >= 0) {
            neighbors.add(new Position(pos.x(), pos.y() - 1));
        }
        return neighbors;
    }

    /**
     * Checks if a path is clear for the totem to move.
     *
     * @param targetPos The position the totem is moving to.
     * @param totem The totem being moved.
     * @return True if the path is clear, false otherwise.
     */
    public boolean isPathClear(Position targetPos, Totem totem) {
        Position currentPos = whereIsTotem(totem);

        // Horizontal movement
        if (currentPos.x() == targetPos.x()) {
            int minY = Math.min(currentPos.y(), targetPos.y());
            int maxY = Math.max(currentPos.y(), targetPos.y());
            for (int y = minY + 1; y < maxY; y++) {
                if (!isEmpty(new Position(currentPos.x(), y))) {
                    return false;
                }
            }
        }
        // Vertical movement
        else if (currentPos.y() == targetPos.y()) {
            int minX = Math.min(currentPos.x(), targetPos.x());
            int maxX = Math.max(currentPos.x(), targetPos.x());
            for (int x = minX + 1; x < maxX; x++) {
                if (!isEmpty(new Position(x, currentPos.y()))) {
                    return false;
                }
            }
        }
        else {
            throw new IllegalArgumentException("Diagonal moves are not allowed");
        }
        return true;
    }

    // Movement Methods ============================================
    public void setLastMovedTotem(Totem lastMovedTotem) {
        this.lastMovedTotem = lastMovedTotem;
    }

    /**
     * Checks if the given position is enclosed, meaning all four directions
     * (up, down, left, right) are blocked.
     *
     * @param pos The position to check.
     * @return True if the position is enclosed, false otherwise.
     */
    public boolean isEnclave(Position pos) {
        // Directions to check: up, down, left, right
        int[][] directions = {
                {-1, 0}, // up
                {1, 0},  // down
                {0, -1}, // left
                {0, 1}   // right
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
     * Checks if the given position is the first empty cell after an obstacle
     * from the totem's current position.
     *
     * @return The first empty position after an obstacle
     */
    public Position findFirstEmptyAfterObstacles(Position start, Position target) {
        int directionX = Integer.signum(target.x() - start.x());
        int directionY = Integer.signum(target.y() - start.y());

        int x = start.x() + directionX;
        int y = start.y() + directionY;

        boolean encounteredPawns = false;

        while (x >= 0 && x < grid.length && y >= 0 && y < grid[0].length) {
            Position current = new Position(x, y);

            if (isEmpty(current)) {
                if (encounteredPawns) {
                    return current; // Première case libre après des pions
                } else {
                    return null; // Aucune rangée de pions rencontrée avant la case libre
                }
            } else {
                encounteredPawns = true;
            }

            x += directionX;
            y += directionY;
        }

        return null; // Aucune case libre trouvée
    }


    /**
     * Checks if there is a totem around the given position.
     *
     * @param pos The position to check.
     * @return True if there is a totem around the position, false otherwise.
     */
    public boolean isTotemAround(Position pos) {
        List<Position> neighbors = neighbors(pos);

        for (Position neighbor : neighbors) {
            if (grid[neighbor.x()][neighbor.y()] instanceof Totem
                    && neighbor.equals(whereIsTotem(lastMovedTotem))) {
                return false;
            }
        }
        return true;
    }


    //Research and alignment
    /**
     * Checks if there are four consecutive tokens of the same symbol or color in a line (horizontal or vertical).
     *
     * @param pos The starting position to check.
     * @return True if there are four consecutive tokens in a line with the same symbol or color, false otherwise.
     */
    public boolean checkFourLine(Position pos) {
        if (isEmpty(pos) || !(grid[pos.x()][pos.y()] instanceof Token)) {
            return false; // No token at this position
        }

        // Retrieve the symbol and color at the given position
        Symbol symbol = grid[pos.x()][pos.y()].getSymbol();
        Color color = ((Token) grid[pos.x()][pos.y()]).getColor();

        // Check horizontally
        int countXSymbol = 1; // Include the starting position
        countXSymbol += countInDirection(pos.x(), pos.y(), -1, 0, symbol, null); // Left by symbol
        countXSymbol += countInDirection(pos.x(), pos.y(), 1, 0, symbol, null);  // Right by symbol

        int countXColor = 1; // Include the starting position
        countXColor += countInDirection(pos.x(), pos.y(), -1, 0, null, color); // Left by color
        countXColor += countInDirection(pos.x(), pos.y(), 1, 0, null, color);  // Right by color

        // Check vertically
        int countYSymbol = 1; // Include the starting position
        countYSymbol += countInDirection(pos.x(), pos.y(), 0, -1, symbol, null); // Up by symbol
        countYSymbol += countInDirection(pos.x(), pos.y(), 0, 1, symbol, null);  // Down by symbol

        int countYColor = 1; // Include the starting position
        countYColor += countInDirection(pos.x(), pos.y(), 0, -1, null, color); // Up by color
        countYColor += countInDirection(pos.x(), pos.y(), 0, 1, null, color);  // Down by color

        // Return true if 4 or more tokens are aligned by symbol or by color
        return countXSymbol >= 4 || countXColor >= 4 || countYSymbol >= 4 || countYColor >= 4;
    }

    /**
     * Counts the number of consecutive tokens of the same symbol or color in a specific direction from a starting position.
     *
     * @param startX The x-coordinate of the starting position.
     * @param startY The y-coordinate of the starting position.
     * @param deltaX The change in x-coordinate for the direction.
     * @param deltaY The change in y-coordinate for the direction.
     * @param symbol The symbol of the tokens to count (null if counting by color).
     * @param color The color of the tokens to count (null if counting by symbol).
     * @return The count of consecutive tokens in the specified direction.
     */
    public int countInDirection(int startX, int startY, int deltaX, int deltaY, Symbol symbol, Color color) {
        int count = 0;
        int x = startX + deltaX;
        int y = startY + deltaY;

        while (x >= 0 && x < grid.length && y >= 0 && y < grid[0].length) {
            Pawn currentPawn = grid[x][y];

            // Stop if the cell is empty or not a Token
            if (!(currentPawn instanceof Token token)) {
                break;
            }

            // Check if the token matches the symbol or the color
            if ((token.getSymbol().equals(symbol)) ||
                    (token.getColor().equals(color))) {
                count++;
            } else {
                break; // Stop if it doesn't match
            }

            x += deltaX;
            y += deltaY;
        }
        return count;
    }

    // Movement Methods ============================================
    /**
     * Moves a totem to a specified position.
     *
     * @param totem The totem to move.
     * @param pos   The target position.
     */
    public void moveTotem(Totem totem, Position pos){
        Position previousPos = whereIsTotem(totem);
        grid[pos.x()][pos.y()] = totem;
        grid[previousPos.x()][previousPos.y()] = null;
    }

    /**
     * Inserts a token at a specified position.
     *
     * @param token The token to insert.
     * @param pos   The target position.
     */
    public void insertToken(Token token, Position pos){
        grid[pos.x()][pos.y()] = token;

    }

    /**
     * Renvoie le prochain jeton disponible pour le joueur et le retire de l'inventaire.
     *
     * @return Le prochain jeton.
     * @throws IllegalStateException si le joueur n'a plus de jetons disponibles.
     */
    public Token getNextToken() {
        if (currentPlayer.getNbTokens().isEmpty()) {
            throw new IllegalStateException("No more tokens available for this player.");
        }
        return currentPlayer.getNbTokens().removeFirst(); // Retourne et supprime le premier jeton
    }


    /**
     * This method check each cases of the board to see
     * if it's full
     *
     * @return True if the board is full, false otherwise
     */
    public boolean isBoardFull(){
        for (int col = 0; col < grid.length; col++) {
            for (Pawn[] pawn : grid) {
                if (pawn == null) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * This method return the pawn at the give position
     *
     * @param position Position where we want to check the pawn
     * @return The pawn at this position
     */
    public Pawn getPawnAt(Position position){
        return grid[position.x()][position.y()];
    }

    /**
     * Removes a token from a specified position.
     *
     * @param pos The position to remove the token from.
     * @throws IllegalArgumentException If the position is out of bounds or empty.
     */
    public void removeToken(Position pos) {
        if (isPosOut(pos)) {
            throw new IllegalArgumentException("Position out of bounds.");
        }
        if (isEmpty(pos)) {
            throw new IllegalArgumentException("No token to remove at position (" + pos.x() + ", " + pos.y() + ").");
        }
        grid[pos.x()][pos.y()] = null; // Enlève le token de la position
    }


}
