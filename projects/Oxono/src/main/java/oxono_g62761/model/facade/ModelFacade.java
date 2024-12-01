package oxono_g62761.model.facade;

import oxono_g62761.model.entities.*;
import oxono_g62761.model.services.GameService;

/**
 * Represents the main game logic for Oxono, managing players, the board,
 * and game state transitions. Without exposing all the complicated
 * logic of internal methods
 */
public class ModelFacade {

    //Attributes====================================================
    private final Board board;
    private final GameService gameService;

    //==============================================================
    // Constructor==================================================
    /**
     * Initializes a new game with two players (black and pink),
     * two totems (X and O), and an empty board.
     */
    public ModelFacade() {
        this.board = new Board();
        this.gameService = new GameService(board);
    }
    //==============================================================
    //Methods=======================================================

    public Pawn[][] getBoardState(){
        return  board.getGridCopy();
    }

    /**
     * Moves a totem to the specified position on the board.
     *
     * @param totem The totem to move.
     * @param pos The position to move the totem to.
     * @throws IllegalArgumentException if the move is invalid.
     */
    public void moveTotem(Totem totem, Position pos) {
        gameService.moveTotem(totem, pos);
    }

    public Totem getLastMovedTotem(){
        return board.getLastMovedTotem();
    }

    /**
     * Places a token into the board at the specified position.
     * Decreases the token count of the current player.
     *
     * @param pos The position to place the token.
     * @throws IllegalArgumentException if the insertion is invalid.
     */
    public void insertToken(Position pos) {
        gameService.insertToken(pos);
    }

    public void switchPlayer(){
        gameService.switchPlayer();
    }

    public Player getCurrentPlayer(){
        return board.getCurrentPlayer();
    }

    public boolean isBoardFull(){
        return board.isBoardFull();
    }

    public Totem getTotemX(){
        return board.getTotemX();
    }

    public Totem getTotemO(){
        return board.getTotemO();
    }

    public boolean checkWin(Position pos){
        return gameService.won(pos);
    }

    public Pawn getPawnAt(Position position){
        return board.getPawnAt(position);
    }

    public void removeToken(Position pos){
        board.removeToken(pos);
    }

    public Position whereIsTotem(Totem totem){
        return  board.whereIsTotem(totem);
    }
}
