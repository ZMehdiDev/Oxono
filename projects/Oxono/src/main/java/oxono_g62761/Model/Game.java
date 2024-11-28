package oxono_g62761.Model;

import oxono_g62761.Model.Command.CommandMgr;
import oxono_g62761.View.GameViewConsole;

/**
 * Represents the main game logic for Oxono, managing players, the board,
 * and game state transitions.
 */
public class Game {

    //Attributes====================================================
    private final Player currentPlayer; // The player whose turn it is to play
    private final Board board;         // The game board
    private final GamePlaying gamePlaying;
    private final GameViewConsole gameViewConsole = new GameViewConsole();
    private boolean win;
    private CommandMgr commandMgr;
    //==============================================================
    // Constructor==================================================
    /**
     * Initializes a new game with two players (black and pink),
     * two totems (X and O), and an empty board.
     */
    public Game() {
        this.currentPlayer = new Player(Color.PINK);
        this.board = new Board();
        this.gamePlaying = new GamePlaying(board, commandMgr);
        this.win = false;
    }
    //==============================================================
    //Methods=======================================================
    public void displayBoard(){
        gameViewConsole.displayBoard(board.getBoardRepresentation());
    }

    public void displayMessage(String msg){
        gameViewConsole.printMessage(msg);
    }

    /**
     * Moves a totem to the specified position on the board.
     *
     * @param totem The totem to move.
     * @param pos The position to move the totem to.
     * @throws IllegalArgumentException if the move is invalid.
     */
    public void moveTotem(Totem totem, Position pos) {
        board.moveTotem(totem, pos);
    }

    /**
     * Places a token into the board at the specified position.
     * Decreases the token count of the current player.
     *
     * @param token The token to place.
     * @param pos The position to place the token.
     * @throws IllegalArgumentException if the insertion is invalid.
     */
    public void insertToken(Token token, Position pos) {
        board.insertToken(token, pos);
        currentPlayer.decreaseToken(token);
    }

    /**
     * @return True if the game has been won, false otherwise.
     */
    public boolean isWin() {
        return win;
    }

    public void play(){
        if(gamePlaying.play(board.getCurrentPlayer())){
            win = true;
        }
    }
}
