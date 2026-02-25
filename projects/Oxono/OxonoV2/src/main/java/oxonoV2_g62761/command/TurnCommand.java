package oxonoV2_g62761.command;

import oxonoV2_g62761.model.api.GamePort;
import java.util.Objects;


/**
 * Command that represents a full Oxono turn.
 *
 * Two flavors:
 * - Full turn: move a totem, then place a token, then advance to next turn.
 * - Move-only: just move a totem (used when no placement is possible).
 *
 * Execution flow:
 * 1) Executes the move (but won’t re-execute it if it already ran).
 * 2) If not move-only, executes the placement.
 *    - If placement fails, it rolls back the move (only if this command applied it).
 * 3) If the game isn’t over, calls {@code nextTurn()} and remembers it advanced.
 *
 * Undo flow:
 * - If the command had advanced the turn, first call {@code previousTurn()}.
 * - If not move-only, undo the placement.
 * - Undo the move.
 *
 * Safety/consistency:
 * - Transaction-like: placement failure restores the previous state.
 * - {@code advancedTurn} ensures turn counters stay correct on undo.
 * - Null-checks and factory method enforce correct construction (full vs move-only).
 */
public final class TurnCommand implements Command {
    private final GamePort game;
    private final MoveTotemCommand move;
    private final PlaceTokenCommand place; // null si move-only
    private final boolean moveOnly;

    // Exécution: move -> place -> (si pas game over) nextTurn
    public TurnCommand(GamePort game, MoveTotemCommand move, PlaceTokenCommand place) {
        this.game = Objects.requireNonNull(game);
        this.move = Objects.requireNonNull(move);
        this.place = Objects.requireNonNull(place);
        this.moveOnly = false;
    }

    // Fabrique pour un tour “move-only” (aucun placement possible)
    public static TurnCommand moveOnly(GamePort game, MoveTotemCommand move) {
        return new TurnCommand(game, move);
    }
    private TurnCommand(GamePort game, MoveTotemCommand move) {
        this.game = Objects.requireNonNull(game);
        this.move = Objects.requireNonNull(move);
        this.place = null;
        this.moveOnly = true;
    }

    private boolean advancedTurn = false; // vrai si on a appelé nextTurn() en execute()

    @Override
    public void execute() {
        boolean weAppliedMoveNow = false;

        if (!move.isExecuted()) {        // ne rejoue pas si déjà exécuté
            move.execute();
            weAppliedMoveNow = true;
        }

        if (!moveOnly) {
            try {
                assert place != null;
                place.execute();
            } catch (RuntimeException ex) {
                if (weAppliedMoveNow) {  // rollback seulement si on l’a fait ici
                    move.undo();
                }
                throw ex;
            }
        }

        if (!game.isGameOver()) {
            game.nextTurn();
            advancedTurn = true;
        }
    }

    @Override
    public void undo() {
        // On ne revient au joueur précédent que si on avait avancé le tour
        if (advancedTurn) {
            game.previousTurn();
        }
        if (!moveOnly) {
            assert place != null;
            place.undo();
        }
        move.undo();
    }
}
