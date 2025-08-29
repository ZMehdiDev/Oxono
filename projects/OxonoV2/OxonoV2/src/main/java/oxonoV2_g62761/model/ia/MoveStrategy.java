package oxonoV2_g62761.model.ia;

import oxonoV2_g62761.model.core.Symbol;
import oxonoV2_g62761.model.core.Position;
import oxonoV2_g62761.model.core.Board;
import oxonoV2_g62761.model.core.Color;

public interface MoveStrategy {
    /**
     * Choisit une position de totem et une position de jeton à placer
     * @param board le plateau de jeu courant
     * @param symbol le symbole du totem à jouer (X ou O)
     * @param color la couleur du joueur (rose ou noir)
     * @return un tableau de 2 positions : [posTotem, posToken]
     */
    Position[] chooseMove(Board board, Symbol symbol, Color color);
}
