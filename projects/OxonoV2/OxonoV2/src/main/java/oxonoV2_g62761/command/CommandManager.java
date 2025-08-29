package oxonoV2_g62761.command;

import java.util.ArrayDeque;
import java.util.Deque;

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
