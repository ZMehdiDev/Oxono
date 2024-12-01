package oxono_g62761.model.services;

import oxono_g62761.model.entities.*;


/**
 *
 * Implements the logic game rules
 *
 */
public class GameService {

    private boolean tokenHasBeenMoved = false;
    private boolean totemHasBeenMoved = false;
    private final Board board;

    public GameService(Board board) {
        this.board = board;
    }

    /**
     * Checks if a move is valid according to the game rules.
     *
     * @param targetPos The targetPosition the totem is moving to.
     * @param totem The totem being moved.
     * @return True if the move is valid, false otherwise.
     */
    public boolean isValidMoveTotem(Totem totem, Position targetPos) {
        Position currentPos = board.whereIsTotem(totem);

        // Vérifie si la position est hors limites
        if (board.isPosOut(targetPos)) {
            throw new IllegalArgumentException("Position out of bounds: (" + targetPos.x() + ", " + targetPos.y() + ")");
        }

        // Vérifie si le totem est enclavé
        if (board.isEnclave(currentPos)) {
            Position firstEmpty = board.findFirstEmptyAfterObstacles(currentPos, targetPos);
            if (firstEmpty == null || !firstEmpty.equals(targetPos)) {
                throw new IllegalArgumentException("The totem must stop at the first free cell after obstacles.");
            }
            return true; // Le saut est valide
        }

        // Vérifie le chemin dégagé
        if (!board.isPathClear(targetPos, totem)) {
            throw new IllegalArgumentException("Path is not clear to the target position.");
        }

        // Vérifie que la position cible est vide
        if (!board.isEmpty(targetPos)) {
            throw new IllegalArgumentException("Target position is already occupied.");
        }

        return true;
    }


    /**
     * Checks if the insertion of a token is valid based on the game rules.
     *
     * @param targetPos Position where we want to insert the token.
     * @param token The token to be inserted.
     * @return True if all the rules are respected, false otherwise.
     */
    public boolean isValidInsertToken(Token token, Position targetPos) {

        if (board.isPosOut(targetPos)) {
            throw new IllegalArgumentException("Position is not valid");
        } else if (!board.isEmpty(targetPos)) {
            throw new IllegalArgumentException("Position isn't empty");
        } else if (board.getLastMovedTotem().getSymbol() != token.getSymbol()) {
            throw new IllegalArgumentException("The symbol of the token is not " +
                    "the same as the one of the last totem moved");
        } else if (board.isTotemAround(targetPos)) {
            throw new IllegalArgumentException("There's no totem around this targetPosition");
        } else if (!totemHasBeenMoved) {
            throw new IllegalArgumentException("No one totem has been moved");
        }else{
            return true;
        }
    }

    /**
     * This method switch the current player with the other one
     */
    public void switchPlayer() {
        Player currentPlayer = board.getCurrentPlayer();
        if (currentPlayer.getColor() == Color.PINK) {
            board.setCurrentPlayer(board.getPlayerBlack());
        } else {
            board.setCurrentPlayer(board.getPlayerPink());
        }
    }

    /**
     * This method move the totem on the board if all the conditions are required
     *
     * @param totem Totem to move
     * @param targetPos Position that the player want to reach
     */
    public void moveTotem(Totem totem, Position targetPos){
        if (isValidMoveTotem(totem, targetPos)){
            board.moveTotem(totem, targetPos);
            board.setLastMovedTotem(totem);
            totemHasBeenMoved = true;
        }else{
            throw new IllegalArgumentException("The condition to move a totem are not required");
        }
    }

    /**
     * This method insert a token on the board if all the condition are required
     *
     * @param targetPos Position that we want to reach
     */
    public void insertToken(Position targetPos){
            Player currentPlayer = board.getCurrentPlayer();
            Totem lastMovedTotem = board.getLastMovedTotem();



            // Récupérer un jeton correspondant au symbole du totem déplacé
            Symbol requiredSymbol = lastMovedTotem.getSymbol();
            Token tokenToInsert = currentPlayer.getNbTokens().stream()
                    .filter(token -> token.getSymbol().equals(requiredSymbol))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("No tokens of symbol '" + requiredSymbol + "' available."));

            // Valider et insérer le jeton
            if (isValidInsertToken(tokenToInsert, targetPos)) {
                board.insertToken(tokenToInsert, targetPos); // Insérer le jeton sur le plateau
                currentPlayer.decreaseToken(tokenToInsert); // Retirer le jeton du joueur
            } else {
                throw new IllegalArgumentException("Invalid token placement.");
            }
        }

    public boolean won(Position lastMove){
        return board.checkFourLine(lastMove);
    }



}
