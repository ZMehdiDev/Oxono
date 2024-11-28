package oxono_g62761.Model;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * This class manages all the logistics of the rules on the board:
 * the totems, the tokens, and the movement that are valid or not.
 *
 * @author Zak
 */
public class Board {

    // Attributes===================================================
    private final Pawn[][] grid;
    private Totem lastMovedTotem;
    private final Player playerPink;
    private final Player playerBlack;
    private Player currentPlayer;
    private final Totem totemX = new Totem(Symbol.X, ConsoleColors.CYAN);
    private final Totem totemO = new Totem(Symbol.O, ConsoleColors.CYAN);
    //==============================================================
    // Constructor==================================================
    /**
     * Initializes the game board and the starting position of the totems
     */
    public Board() {
        int size = 6;
        this.grid = new Pawn[size][size];
        grid[2][2] = this.totemX;
        grid[3][3] = this.totemO;
        this.playerPink = new Player(Color.PINK);
        this.playerBlack = new Player(Color.BLACK);
        this.currentPlayer = playerPink;
    }
    //==============================================================
    //Getters
    /**
     * @return The current player.
     */
    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Returns a representation of the board as a string that can be used by the view for display.
     *
     * @return A representation of the board.
     */
    public String getBoardRepresentation() {
        StringBuilder representation = new StringBuilder();

        // Add column numbers
        representation.append("   ");
        for (int col = 0; col < grid.length; col++) {
            representation.append(String.format(" %d  ", col + 1));
        }
        representation.append("\n  ");

        // Add initial line separator
        representation.append("----".repeat(grid.length));
        representation.append("-\n");

        // Add rows with content
        for (int i = 0; i < grid.length; i++) {
            representation.append(i + 1).append(" "); // Row number
            for (int j = 0; j < grid[i].length; j++) {
                if (grid[i][j] == null) {
                    representation.append("|   "); // Empty cell
                } else {
                    representation.append("| ").append(grid[i][j].toString()).append(" ");
                }
            }
            representation.append("|\n  ");

            // Add line separator between rows
            representation.append("----".repeat(grid.length));
            representation.append("-\n");
        }
        return representation.toString();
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

    /**
     * Sets the last moved totem.
     *
     * @param lastMovedTotem The totem that was last moved.
     */
    public void setLastMovedTotem(Totem lastMovedTotem) {
        this.lastMovedTotem = lastMovedTotem;
    }

    // Methods
    // --------
    /**
     * Checks if a given position is empty.
     *
     * @param pos The position to check.
     * @return True if the cell is empty, false otherwise.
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
        return pos.x() < 0 || pos.x() >= grid.length || pos.y() < 0 || pos.y() >= grid[0].length;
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
     * Switches the current player to the other player.
     */
    public void switchPlayer() {
        if (currentPlayer.equals(playerPink)) {
            currentPlayer = playerBlack;
        } else {
            currentPlayer = playerPink;
        }
    }

    /**
     * Checks if the current player has won the game by aligning four tokens starting from the given position.
     *
     * @param position The position to check for a winning alignment.
     * @return True if the current player has won, false otherwise.
     */
    public boolean won(Position position) {
        return checkFourLine(position);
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
        // Diagonal movement is not allowed
        else {
            throw new IllegalArgumentException("Diagonal moves are not allowed");
        }

        return true;
    }

    /**
     * Checks if the given position is enclosed, meaning all four directions
     * (up, down, left, right) are blocked.
     *
     * @param pos The position to check.
     * @return True if the position is enclosed, false otherwise.
     */
    public boolean isEnclaved(Position pos) {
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
     * @param totemPos The starting position of the totem.
     * @param targetPos The target position to check.
     * @return True if the target position is the first empty cell after an obstacle, false otherwise.
     */
    public boolean isFirstEmptyAfterObstacle(Position totemPos, Position targetPos) {
        int dx = Integer.signum(targetPos.x() - totemPos.x());
        int dy = Integer.signum(targetPos.y() - totemPos.y());

        int x = totemPos.x() + dx;
        int y = totemPos.y() + dy;

        while (x >= 0 && x < grid.length && y >= 0 && y < grid[0].length) {
            if (grid[x][y] == null) {
                return x == targetPos.x() && y == targetPos.y();
            }
            x += dx;
            y += dy;
        }

        return false;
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

    /**
     * Reads and validates user input as an integer.
     * This method prompts the user to enter a valid integer. If the input is not a valid integer,
     * it will continue to prompt the user until a valid integer is provided.
     *
     * @param scanner The scanner object used to read user input from the console.
     * @return The valid integer entered by the user.
     */
    public static int getValidInteger(Scanner scanner) {
        int validNumber = 0;
        boolean isValid = false;

        while (!isValid) {
            String input = scanner.nextLine(); // Lire toute la ligne
            try {
                validNumber = Integer.parseInt(input); // Tente de convertir en entier
                isValid = true; // Sort de la boucle si la conversion réussit
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid integer.");
            }
        }

        return validNumber;
    }

    /**
     * This method will insert a token on the pos that we
     * recieve in parameters if all the rules for the insertion
     * of a token are respected
     *
     * @param token Token that we'll insert
     * @param pos Position where we'll insert the token
     */
    public void insertToken(Token token, Position pos) {
        if (isValidInsert(pos, token)) {
            grid[pos.x()][pos.y()] = token;

            // Decrease the token count for the current player
            getCurrentPlayer().decreaseToken(token);

            // Switch to the next player
            switchPlayer();
        } else {
            throw new IllegalArgumentException("The insert's not valid");
        }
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
            setLastMovedTotem(totem);


            System.out.println("Totem move from {" + (currentPos.x()+1) +"," + (currentPos.y()+1) +
                    "} to {" + (pos.x()+1)+","+(pos.y()+1) + "}");
        } else {
            throw new IllegalArgumentException("The movement is not valid");
        }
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
     * Checks if there are four consecutive tokens of the same symbol in a line (horizontal or vertical).
     *
     * @param pos The starting position to check.
     * @return True if there are four consecutive tokens in a line, false otherwise.
     */
    private boolean checkFourLine(Position pos) {
        if (isEmpty(pos)) {
            return false; // No piece at this position
        }

        Symbol symbol = grid[pos.x()][pos.y()].getSymbol();

        int countX = 1; // Include the starting position
        countX += countInDirection(pos.x(), pos.y(), -1, 0, symbol); // Left
        countX += countInDirection(pos.x(), pos.y(), 1, 0, symbol);  // Right

        int countY = 1; // Include the starting position
        countY += countInDirection(pos.x(), pos.y(), 0, -1, symbol); // Up
        countY += countInDirection(pos.x(), pos.y(), 0, 1, symbol);  // Down

        return countX >= 4 || countY >= 4; // Win if 4 in a row horizontally or vertically
    }

    /**
     * Counts the number of consecutive tokens of the same symbol in a specific direction from a starting position.
     *
     * @param startX The x-coordinate of the starting position.
     * @param startY The y-coordinate of the starting position.
     * @param deltaX The change in x-coordinate for the direction.
     * @param deltaY The change in y-coordinate for the direction.
     * @param symbol The symbol of the tokens to count.
     * @return The count of consecutive tokens in the specified direction.
     */
    private int countInDirection(int startX, int startY, int deltaX, int deltaY, Symbol symbol) {
        int count = 0;
        int x = startX + deltaX;
        int y = startY + deltaY;

        while (x >= 0 && x < grid.length && y >= 0 && y < grid[0].length) {
            if (grid[x][y] == null || !grid[x][y].getSymbol().equals(symbol) || !(grid[x][y] instanceof Token)) {
                break; // Stop if the cell is empty or doesn't match the symbol
            }

            count++;
            x += deltaX;
            y += deltaY;
        }

        return count;
    }

    /**
     * Checks if a move is valid according to the game rules.
     *
     * @param targetPos The position the totem is moving to.
     * @param totem The totem being moved.
     * @return True if the move is valid, false otherwise.
     */
    public boolean isValidMove(Position targetPos, Totem totem) {

        // Check if the target position is out of bounds
        if (isPosOut(targetPos)) {
            throw new IllegalArgumentException("Position out of bound " +
                    "(" + targetPos.x() + ", " + targetPos.y() + ")");
        }

        if (!isEmpty(targetPos)) {
            throw new IllegalArgumentException("Target position (" +
                    targetPos.x() + ", " + targetPos.y() + ") is already occupied");
        }

        // Check if the path is clear
        if (!isPathClear(targetPos, totem)) {
            throw new IllegalArgumentException("Path not clear to the position " +
                    "(" + targetPos.x() + ", " + targetPos.y() + ")");
        }

        return true;
    }

    /**
     * Checks if the insertion of a token is valid based on the game rules.
     *
     * @param pos Position where we want to insert the token.
     * @param token The token to be inserted.
     * @return True if all the rules are respected, false otherwise.
     */
    public boolean isValidInsert(Position pos, Token token) {
        Position totemPos = whereIsTotem(lastMovedTotem);

        if (isPosOut(pos)) {
            throw new IllegalArgumentException("Position is not valid");
        } else if (!isEmpty(pos)) {
            throw new IllegalArgumentException("Position isn't empty");
        } else if (totemPos == null) {
            throw new IllegalArgumentException("No totem has been moved yet");
        } else if (lastMovedTotem.getSymbol() != token.getSymbol()) {
            throw new IllegalArgumentException("The symbol of the token is not " +
                    "the same as the one of the last totem moved");
        } else if (isEnclaved(totemPos)) {
            if (isFirstEmptyAfterObstacle(totemPos, pos)) {
                return true;
            } else {
                throw new IllegalArgumentException("Invalid position: only the " +
                        "first free cell after obstacles is allowed");
            }
        } else if (isTotemAround(pos)) {
            throw new IllegalArgumentException("There's no totem around this position");
        } else {
            return true;
        }
    }

}
