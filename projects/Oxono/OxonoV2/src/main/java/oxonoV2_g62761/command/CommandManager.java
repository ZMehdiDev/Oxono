package oxonoV2_g62761.command;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Central manager for handling commands with Undo/Redo support.
 *
 * How it works:
 * - Keeps two stacks:
 *   • undoStack → stores executed commands,
 *   • redoStack → stores undone commands.
 * - Whenever a new command is executed, it’s added to the undoStack
 *   and the redoStack is cleared.
 * - Undo pops from undoStack, calls undo() on the command, and pushes it to redoStack.
 * - Redo pops from redoStack, re-executes the command, and pushes it back to undoStack.
 *
 * Features:
 * - Single-step undo/redo via {@code undo()} and {@code redo()}.
 * - Multi-step undo/redo with {@code undo(n)} and {@code redo(n)}.
 * - Quick checks: {@code canUndo()} and {@code canRedo()}.
 * - {@code clear()} wipes both stacks (used e.g. when leaving a game).
 *
 * This class makes sure game actions can be undone/redone cleanly,
 * without mixing the game logic into the controller or model.
 */
public class CommandManager {

    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();

    public void executeCommand(Command cmd){
        cmd.execute();
        undoStack.push(cmd);
        redoStack.clear();
    }

    public void undo(){
        if (!undoStack.isEmpty()){
            Command cmd = undoStack.pop();
            cmd.undo();
            redoStack.push(cmd);
        }
    }

    public void redo(){
        if (!redoStack.isEmpty()){
            Command cmd = redoStack.pop();
            cmd.execute();
            undoStack.push(cmd);
        }
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }


    public int undo(int n) {
        int done = 0;
        for (int i = 0; i < n && canUndo(); i++) {
            undo();
            done++;
        }
        return done;
    }

    public int redo(int n) {
        int done = 0;
        for (int i = 0; i < n && canRedo(); i++) {
            redo();
            done++;
        }
        return done;
    }

    public void clear() {
        undoStack.clear();
        redoStack.clear();
    }



}
