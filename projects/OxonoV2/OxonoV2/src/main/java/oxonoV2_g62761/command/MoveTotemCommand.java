package oxonoV2_g62761.command;

import oxonoV2_g62761.model.core.Position;
import oxonoV2_g62761.model.core.Symbol;
import oxonoV2_g62761.model.api.GamePort;
import oxonoV2_g62761.model.api.UndoToken;

/**
 * Command that moves a totem on the board.
 *
 * Workflow:
 * - On {@code execute()}, it asks the game to move the given totem
 *   (identified by its symbol) to the target position.
 *   The game returns an {@code UndoToken} that makes rollback possible.
 * - On {@code undo()}, it calls back into the game with that token to
 *   restore the totem’s previous position.
 *
 * Safety:
 * - A command won’t execute twice in a row (guarded by the {@code executed} flag).
 * - Undo only works if the command was executed first.
 *
 * Usage:
 * - Typically created for each move attempt,
 * - then pushed into the CommandManager to allow clean undo/redo.
 */
public final class MoveTotemCommand implements Command {
    private final GamePort game;
    private final Symbol symbol;
    private final Position target;
    private UndoToken undoToken;
    private boolean executed = false;

    public MoveTotemCommand(GamePort game, Symbol symbol, Position target) {
        this.game = game; this.symbol = symbol; this.target = target;
    }

    @Override public void execute() {
        if (executed) return;                 // évite la double exécution
        undoToken = game.moveTotem(symbol, target);
        executed = true;
    }

    @Override public void undo() {
        if (!executed) return;                // rien à annuler
        game.undoMoveTotem(undoToken);
        undoToken = null;
        executed = false;
    }

    public boolean isExecuted() { return executed; }
}
