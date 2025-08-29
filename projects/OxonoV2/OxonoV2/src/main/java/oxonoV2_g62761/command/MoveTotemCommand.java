package oxonoV2_g62761.command;

import oxonoV2_g62761.model.core.Position;
import oxonoV2_g62761.model.core.Symbol;
import oxonoV2_g62761.model.api.GamePort;
import oxonoV2_g62761.model.api.UndoToken;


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
