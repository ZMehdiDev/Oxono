// GamePort.java
package oxonoV2_g62761.model.api;

import oxonoV2_g62761.model.core.Position;
import oxonoV2_g62761.model.core.Symbol;
import oxonoV2_g62761.model.core.Token;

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
