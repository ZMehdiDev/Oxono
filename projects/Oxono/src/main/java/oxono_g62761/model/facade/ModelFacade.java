package oxono_g62761.model.facade;

import oxono_g62761.model.command.Command;
import oxono_g62761.model.command.CommandMgr;
import oxono_g62761.model.command.InsertCmd;
import oxono_g62761.model.command.MoveCmd;
import oxono_g62761.model.entities.*;
import oxono_g62761.model.observer.Observer;
import oxono_g62761.model.services.GameService;
import oxono_g62761.model.observer.Observable;
import oxono_g62761.model.strategy.Strategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/**
 * The ModelFacade acts as a bridge between the controller and the model layers,
 * centralizing access to the game logic, board state, and observer notifications.
 */
public class ModelFacade implements Observable {

    // Attributes
    private final Board board;
    private final GameService gameService;
    private final CommandMgr commandMgr;
    private final List<Observer> observers;

    /**
     * Constructs a new ModelFacade and initializes its components.
     */
    public ModelFacade(int boardSize) {
        this.commandMgr = new CommandMgr(new Stack<>(), new Stack<>());
        this.board = new Board(boardSize);
        this.gameService = new GameService(board);
        this.observers = new ArrayList<>();
    }

    // Observable Methods
    @Override
    public void addObserver(Observer observer) {
        observers.add(observer);
        System.out.println("Observer added: " + observer.getClass().getSimpleName());
    }

    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
        System.out.println("Observer removed: " + observer.getClass().getSimpleName());
    }

    @Override
    public void notifyObservers() {
        System.out.println("Notifying observers...");
        for (Observer observer : observers) {
            observer.update(getBoardState());
        }
    }

    // Game Logic Methods
    /**
     * Retrieves the current state of the game board.
     *
     * @return A copy of the game board's grid.
     */
    public Pawn[][] getBoardState() {
        return board.getGridCopy();
    }

    /**
     * Gets the current position of a specified totem on the board.
     *
     * @param totem The totem whose position is requested.
     * @return The position of the totem.
     */
    public Position getTotemPosition(Totem totem) {
        return board.whereIsTotem(totem);
    }

    /**
     * Retrieves a totem based on its symbol (X or O).
     *
     * @param symbol The symbol of the totem.
     * @return The corresponding totem.
     */
    public Totem getTotemBySymbol(Symbol symbol) {
        return board.getTotemBySymbol(symbol);
    }

    /**
     * Moves a specified totem to a target position on the board.
     *
     * @param totem The totem to be moved.
     * @param pos The target position.
     */
    public void moveTotem(Totem totem, Position pos) {
        MoveCmd moveCmd = new MoveCmd(gameService, getTotemPosition(totem), pos, totem);
        commandMgr.Do(moveCmd);
        notifyObservers();
    }

    /**
     * Inserts a token at the specified position on the board.
     *
     * @param pos The position where the token will be placed.
     */
    public void insertToken(Position pos) {
        System.out.println("Inserting token at position: " + pos);
        InsertCmd insertCmd = new InsertCmd(gameService, board,pos);
        commandMgr.Do(insertCmd);
        notifyObservers();
    }

    /**
     * Switches the current player to the next player.
     * Notifies observers after switching.
     */
    public void switchPlayer() {
        gameService.switchPlayer();
        notifyObservers();
    }

    /**
     * Retrieves the current player.
     *
     * @return The current player.
     */
    public Player getCurrentPlayer() {
        return board.getCurrentPlayer();
    }

    public Player getOtherPlayer(){
        return board.getOtherPlayer();
    }

    /**
     * Checks if the game board is full.
     *
     * @return True if the board is full, false otherwise.
     */
    public boolean isBoardFull() {
        return board.isBoardFull();
    }

    /**
     * Checks if the current move results in a win.
     *
     * @param pos The position of the last move.
     * @return True if the move results in a win, false otherwise.
     */
    public boolean checkWin(Position pos) {
        return gameService.won(pos);
    }

    /**
     * Retrieves all valid positions where a given totem can be moved.
     *
     * @param totem The totem to analyze.
     * @return A list of valid positions for the totem.
     */
    public List<Position> getValidTotemPos(Totem totem) {
        return gameService.getValidTotemPositions(totem);
    }

    /**
     * Retrieves all valid positions where a token can be inserted.
     *
     * @return A list of valid positions for token placement.
     */
    public List<Position> getValidInsertPos() {
        return gameService.getValidTokenPositions();
    }

    // Command Management Methods

    /**
     * Undoes the last command in the command manager.
     * Notifies observers after undoing.
     */
    public void undoAction() {
        commandMgr.undo();
        notifyObservers();
    }

    /**
     * Redoes the last undone command in the command manager.
     * Notifies observers after redoing.
     */
    public void redoAction() {
        commandMgr.redo();
        notifyObservers();
    }

    /**
     * Retrieves the pawn at a specified position on the board.
     *
     * @param position The position to check.
     * @return The pawn at the specified position.
     */
    public Pawn getPawnAt(Position position) {
        return board.getPawnAt(position);
    }

    public void isUndo(boolean undo){
        gameService.setUndo(undo);
    }

    public void assignStrategyToBot(Strategy strategy) {
        board.getOtherPlayer().setStrategy(strategy);
    }

    public List<Token> getPlayerTokens(Player player){
        return player.getNbTokens();
    }

    public Player getPlayerPink(){
        return board.getPlayerPink();
    }
    public Player getPlayerBlack(){
        return board.getPlayerBlack();
    }


}
