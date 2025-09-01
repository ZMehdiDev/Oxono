// GamePort.java
package oxonoV2_g62761.model.api;

import oxonoV2_g62761.model.core.Position;
import oxonoV2_g62761.model.core.Symbol;
import oxonoV2_g62761.model.core.Token;


/**
 * Public API for controlling an Oxono game.
 * Defines the main actions that can be performed on a game instance,
 * whether by a human or AI, and ensures the model stays consistent.
 *
 * Responsibilities:
 * - Moving totems and undoing those moves.
 * - Placing tokens and undoing placements.
 * - Handling turns (next/previous).
 * - Allowing a player to resign.
 * - Checking if the game is over.
 *
 * This interface acts as the entry point for the controller/view,
 * hiding the internal complexity of the game model.
 */
public interface GamePort {

    // Move
    UndoToken moveTotem(Symbol s, Position to);
    void undoMoveTotem(UndoToken token);

    // Place
    Token placeToken(Position pos);
    void removeToken(Position pos, Token token);

    // Turn
    void nextTurn();
    void previousTurn();

    void resignCurrentPlayer();
    boolean isGameOver();
}
