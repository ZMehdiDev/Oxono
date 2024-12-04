package oxono_g62761.model.strategy;

import oxono_g62761.model.entities.Position;
import oxono_g62761.model.entities.Symbol;
import oxono_g62761.model.entities.Totem;
import oxono_g62761.model.facade.ModelFacade;

import java.util.List;
import java.util.Random;

/**
 * Implements a random strategy for an automated player.
 * This strategy selects moves at random, including totem selection, totem movement,
 * and token placement, ensuring the moves comply with the game rules.
 */
public class RandomStrategy implements Strategy {

    // Attributes
    private final ModelFacade modelFacade; // Access to the game state and valid moves
    private final Random random;          // Random generator for making random decisions

    /**
     * Constructs a RandomStrategy using the given model facade.
     *
     * @param modelFacade Provides access to the game state and rules.
     */
    public RandomStrategy(ModelFacade modelFacade) {
        this.modelFacade = modelFacade;
        this.random = new Random();
    }

    /**
     * Randomly selects a totem for the move.
     *
     * @return The randomly chosen totem.
     */
    @Override
    public Totem chooseTotem() {
        List<Totem> totems = List.of(
                modelFacade.getTotemBySymbol(Symbol.X),
                modelFacade.getTotemBySymbol(Symbol.O)
        );
        return totems.get(random.nextInt(totems.size()));
    }

    /**
     * Randomly selects a valid position to move the given totem.
     *
     * @param totem The totem to move.
     * @return A valid position for the totem's movement.
     */
    @Override
    public Position chooseTotemPosition(Totem totem) {
        List<Position> validPos = modelFacade.getValidTotemPos(totem);
        if (validPos.isEmpty()) {
            throw new IllegalStateException("No valid positions available for moving the totem.");
        }
        return validPos.get(random.nextInt(validPos.size()));
    }

    /**
     * Randomly selects a valid position to place a token.
     *
     * @return A valid position for placing the token.
     * @throws IllegalStateException If no valid positions are available.
     */
    @Override
    public Position chooseTokenPosition() {
        List<Position> validPositions = modelFacade.getValidInsertPos();
        if (validPositions.isEmpty()) {
            throw new IllegalStateException("No valid positions available to insert a token.");
        }
        return validPositions.get(random.nextInt(validPositions.size()));
    }
}
