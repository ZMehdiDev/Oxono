package oxono_g62761.model.command;

import java.util.Stack;

/**
 * Manages the execution, undo, and redo of commands in the game.
 */
public class CommandMgr {

    private final Stack<Command> undoStack;
    private final Stack<Command> redoStack;

    /**
     * Constructs a new Command Manager with provided undo and redo stacks.
     *
     * @param undoStack The stack for storing commands that can be undone.
     * @param redoStack The stack for storing commands that can be redone.
     */
    public CommandMgr(Stack<Command> undoStack, Stack<Command> redoStack) {
        this.undoStack = undoStack;
        this.redoStack = redoStack;
    }

    /**
     * Executes a command and adds it to the undo stack.
     * Clears the redo stack to ensure only valid redos exist.
     *
     * @param command The command to execute.
     */
    public void Do(Command command) {
        command.execute();
        undoStack.add(command);
        redoStack.clear();
        System.out.println("Command added to undoStack: " + command);
    }

    /**
     * Undoes the last executed command, moving it to the redo stack.
     * If no commands exist to undo, a message is displayed.
     */
    public void undo() {
        if (!undoStack.isEmpty()) {
            Command command = undoStack.pop();
            command.unexecute();
            redoStack.add(command);
            System.out.println("Command moved to redoStack: " + command);
        } else {
            throw new IllegalArgumentException("No action to undo");
        }
    }

    /**
     * Redoes the last undone command, moving it back to the undo stack.
     * If no commands exist to redo, an exception is thrown.
     */
    public void redo() {
        if (!redoStack.isEmpty()) {
            Command command = redoStack.pop();
            command.execute();
            undoStack.add(command);
            System.out.println("Command redone and added to undoStack: " + command);
        } else {
            throw new IllegalArgumentException("The redoStack is empty.");
        }
    }

    @Override
    public String toString() {
        return "CommandMgr{" +
                "undoStack=" + undoStack +
                ", redoStack=" + redoStack +
                '}';
    }
}
