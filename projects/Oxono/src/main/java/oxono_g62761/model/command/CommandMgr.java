package oxono_g62761.model.command;

import java.util.Stack;

/**
 * Manages the execution and history of commands in a Command design pattern.
 * This class maintains two stacks to support undo and redo functionality.
 */
public class CommandMgr {

    private final Stack<Command> undoStack;
    private final Stack<Command> redoStack;

    /**
     * Constructs a Command Manager with specified undo and redo stacks.
     *
     * @param undoStack the stack to store commands for undo operations.
     * @param redoStack the stack to store commands for redo operations.
     */
    public CommandMgr(Stack<Command> undoStack, Stack<Command> redoStack) {
        this.undoStack = undoStack;
        this.redoStack = redoStack;
    }

    /**
     * Executes a command and adds it to the undo stack.
     * Clears the redo stack to maintain the integrity of the command sequence.
     *
     * @param command the command to execute.
     */
    public void Do(Command command) {
        command.execute();
        undoStack.add(command);
        redoStack.clear();
        System.out.println("Command added to undoStack: " + command);
    }

    /**
     * Undoes the most recent command from the undo stack.
     * The undone command is moved to the redo stack.
     */
    public void undo() {
        if (!undoStack.isEmpty()) {
            Command command = undoStack.pop();
            command.unexecute();
            redoStack.add(command);
            System.out.println("Command moved to redoStack: " + command);
        } else {
            System.out.println("No command to undo");
        }
    }

    /**
     * Redoes the most recent undone command from the redo stack.
     * The redone command is moved back to the undo stack.
     *
     * @throws IllegalArgumentException if the redo stack is empty.
     */
    public void redo() {
        if (!redoStack.isEmpty()) {
            Command command = redoStack.pop();
            command.execute();
            undoStack.add(command);
            System.out.println("Command redone and added to undoStack: " + command);
        } else {
            throw new IllegalArgumentException("The redoStack is empty");
        }
    }

    /**
     * Returns a string representation of the Command Manager.
     *
     * @return a string detailing the contents of the undo and redo stacks.
     */
    @Override
    public String toString() {
        return "CommandMgr{" +
                "undoStack=" + undoStack +
                ", redoStack=" + redoStack +
                '}';
    }
}
