package oxonoV2_g62761.model.ia;

import oxonoV2_g62761.model.core.Symbol;
import oxonoV2_g62761.model.core.Position;
import oxonoV2_g62761.model.core.Board;
import oxonoV2_g62761.model.core.Color;

public interface MoveStrategy {

    /**
     * Strategy interface for AI players.
     *
     * Decides both:
     * - where to move the chosen totem (X or O),
     * - and where to place the token right after.
     *
     * @param board  current game board (read/write as needed by the strategy)
     * @param symbol symbol of the totem to play (X or O)
     * @param color  player color (PINK or BLACK)
     * @return an array of two positions: [totemTarget, tokenTarget]
     */
    Position[] chooseMove(Board board, Symbol symbol, Color color);
}
