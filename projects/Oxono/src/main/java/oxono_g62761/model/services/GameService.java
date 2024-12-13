package oxono_g62761.model.services;

import oxono_g62761.model.entities.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Implements the core game logic and rules.
 */
public class GameService {

    private boolean totemHasBeenMoved = false;
    private boolean tokenHasBeenMoved = false;
    private boolean isFirstMoveOfTheGame = true;
    private boolean undo = false;
    private final Board board;

    /**
     * Constructs a GameService instance with the specified board.
     *
     * @param board The game board on which the rules will be applied.
     */
    public GameService(Board board) {
        this.board = board;
    }

    public void setUndo(boolean undo) {
        this.undo = undo;
    }

    /**
     * Checks if moving a totem to a target position is valid.
     *
     * @param totem     The totem being moved.
     * @param targetPos The target position for the move.
     * @return True if the move is valid, false otherwise.
     */
    public boolean isValidMoveTotem(Totem totem, Position targetPos) {
        Position currentPos = board.whereIsTotem(totem);

        if (board.isPosOut(targetPos)) {
            throw new IllegalArgumentException("Position out of bounds: (" + targetPos.x() + ", " + targetPos.y() + ")");
        }

        if (board.isEnclave(currentPos)) {
            Position firstEmpty = board.findFirstEmptyAfterObstacles(currentPos, targetPos);
            if (firstEmpty == null || !firstEmpty.equals(targetPos)) {
                throw new IllegalArgumentException("The totem must stop at the first free cell after obstacles.");
            }
            return true;
        }

        if (!board.isPathClear(targetPos, totem)) {
            throw new IllegalArgumentException("Path is not clear to the target position.");
        }

        if (!board.isEmpty(targetPos)) {
            throw new IllegalArgumentException("Target position is already occupied.");
        }

        return true;
    }

    /**
     * Checks if inserting a token at the target position is valid.
     *
     * @param token     The token to be inserted.
     * @param targetPos The position where the token will be placed.
     * @return True if the insertion is valid, false otherwise.
     */
    public boolean isValidInsertToken(Token token, Position targetPos) {

        if (board.isPosOut(targetPos)) {
            throw new IllegalArgumentException("Position is not valid");
        } else if (!board.isEmpty(targetPos)) {
            throw new IllegalArgumentException("Position isn't empty");
        } else if (board.getLastMovedTotem().getSymbol() != token.getSymbol()) {
            throw new IllegalArgumentException("The symbol of the token is not the same as the last moved totem.");
        } else if (board.isTotemAround(targetPos)) {
            throw new IllegalArgumentException("There's no totem around this target position.");
        } else if (!totemHasBeenMoved) {
            throw new IllegalArgumentException("No totem has been moved.");
        } else {
            return true;
        }
    }

    /**
     * Switches the current player to the other player.
     */
    public void switchPlayer() {
        if (tokenHasBeenMoved) {
            Player currentPlayer = board.getCurrentPlayer();
            if (currentPlayer.getColor() == Color.PINK) {
                board.setCurrentPlayer(board.getPlayerBlack());
            } else {
                board.setCurrentPlayer(board.getPlayerPink());
            }
        }
    }

    /**
     * Moves a totem to a target position if the move is valid.
     *
     * @param totem     The totem to move.
     * @param targetPos The target position for the move.
     */
    public void moveTotem(Totem totem, Position targetPos) {
        if (tokenHasBeenMoved || isFirstMoveOfTheGame || undo) {
            if (isValidMoveTotem(totem, targetPos)) {
                board.moveTotem(totem, targetPos);
                board.setLastMovedTotem(totem);
                totemHasBeenMoved = true;
                isFirstMoveOfTheGame = false;
            } else {
                throw new IllegalArgumentException("The conditions to move a totem are not met.");
            }
        }else {
            throw new IllegalArgumentException("No token has been moved just before");
        }
    }

    /**
     * Inserts a token at the specified position if the insertion is valid.
     *
     * @param targetPos The position where the token will be placed.
     */
    public void insertToken(Position targetPos) {
        Player currentPlayer = board.getCurrentPlayer();
        Totem lastMovedTotem = board.getLastMovedTotem();

        // Vérification si le totem est enclavé
        boolean isEnclaveMove = board.isEnclave(board.whereIsTotem(lastMovedTotem));

        Symbol requiredSymbol = lastMovedTotem.getSymbol();
        Token tokenToInsert = currentPlayer.getNbTokens().stream()
                .filter(token -> token.getSymbol().equals(requiredSymbol))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No tokens of symbol '" + requiredSymbol + "' available."));

        // Si le totem est enclavé, toutes les cases libres sont valides
        if (isEnclaveMove && board.isEmpty(targetPos)) {
            board.insertToken(tokenToInsert, targetPos);
            currentPlayer.decreaseToken(tokenToInsert);
            tokenHasBeenMoved = true;
            return; // Terminer ici pour les mouvements enclavés
        }

        // Pour les mouvements normaux, on vérifie avec la méthode `isValidInsertToken`
        if (isValidInsertToken(tokenToInsert, targetPos)) {
            board.insertToken(tokenToInsert, targetPos);
            currentPlayer.decreaseToken(tokenToInsert);
            tokenHasBeenMoved = true;
        } else {
            throw new IllegalArgumentException("Invalid token placement.");
        }
    }


    /**
     * Checks if the current move results in a win.
     *
     * @param lastMove The position of the last move.
     * @return True if the move results in a win, false otherwise.
     */
    public boolean won(Position lastMove) {
        return board.checkFourLine(lastMove);
    }

    /**
     * Retrieves all valid positions where the specified totem can move.
     *
     * @param totem The totem for which valid positions are being calculated.
     * @return A list of valid positions.
     */
    public List<Position> getValidTotemPositions(Totem totem) {
        List<Position> validPositions = new ArrayList<>();
        Position totemPosition = board.whereIsTotem(totem);

        if (board.isEnclave(totemPosition)) {
            int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
            for (int[] dir : directions) {
                int x = totemPosition.x();
                int y = totemPosition.y();
                boolean encounteredObstacle = false;

                while (true) {
                    x += dir[0];
                    y += dir[1];
                    Position currentPos = new Position(x, y);

                    if (board.isPosOut(currentPos)) {
                        break;
                    }

                    if (board.isEmpty(currentPos)) {
                        if (encounteredObstacle) {
                            validPositions.add(currentPos);
                        }
                        break;
                    } else {
                        encounteredObstacle = true;
                    }
                }
            }
            return validPositions;
        }

        for (int x = 0; x < board.getGridCopy().length; x++) {
            for (int y = 0; y < board.getGridCopy()[0].length; y++) {
                Position targetPosition = new Position(x, y);
                try {
                    if (isValidMoveTotem(totem, targetPosition)) {
                        validPositions.add(targetPosition);
                    }
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        return validPositions;
    }

    /**
     * Retrieves all valid positions where a token can be inserted.
     *
     * @return A list of valid positions.
     */
    public List<Position> getValidTokenPositions() {
        List<Position> validPositions = new ArrayList<>();
        Player currentPlayer = board.getCurrentPlayer();
        Totem lastMovedTotem = board.getLastMovedTotem();

        Symbol requiredSymbol = lastMovedTotem.getSymbol();
        boolean isEnclaveMove = board.isEnclave(board.whereIsTotem(lastMovedTotem));

        for (int x = 0; x < board.getGridCopy().length; x++) {
            for (int y = 0; y < board.getGridCopy()[0].length; y++) {
                Position targetPosition = new Position(x, y);

                if (isEnclaveMove) {
                    // Si le totem est enclavé, toutes les cases libres sont valides
                    if (board.isEmpty(targetPosition)) {
                        validPositions.add(targetPosition);
                    }
                } else {
                    // Vérification normale pour les mouvements standards
                    try {
                        Token tokenToInsert = currentPlayer.getNbTokens().stream()
                                .filter(token -> token.getSymbol().equals(requiredSymbol))
                                .findFirst()
                                .orElseThrow();
                        if (isValidInsertToken(tokenToInsert, targetPosition)) {
                            validPositions.add(targetPosition);
                        }
                    } catch (IllegalArgumentException ignored) {
                    }
                }
            }
        }
        return validPositions;
    }

}
