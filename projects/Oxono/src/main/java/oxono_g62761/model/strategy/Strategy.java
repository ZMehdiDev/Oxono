package oxono_g62761.model.strategy;

import oxono_g62761.model.entities.Position;
import oxono_g62761.model.entities.Totem;

/**
 * Represents the strategy pattern for automated player logic.
 * Defines methods for choosing moves such as selecting a totem, determining its movement,
 * and deciding where to place a token.
 */
public interface Strategy {

    /**
     * Selects a totem for the current move.
     *
     * @return The chosen totem.
     */
    Totem chooseTotem();

    /**
     * Determines the target position to move the selected totem.
     *
     * @param totem The totem to be moved.
     * @return The target position for the totem.
     */
    Position chooseTotemPosition(Totem totem);

    /**
     * Determines the position to place a token.
     *
     * @return The position where the token will be placed.
     */
    Position chooseTokenPosition();
}
