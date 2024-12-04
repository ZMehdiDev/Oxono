package oxono_g62761.model.command;

/**
 * Represents a command in the Command design pattern.
 * Commands encapsulate a request as an object, allowing you to parameterize
 * objects with different requests, delay or queue requests, and support undoable operations.
 */
public interface Command {

    /**
     * Executes the command.
     * This method encapsulates the action to be performed.
     */
    void execute();

    /**
     * Undoes the command.
     * This method reverts the action performed by the execute method.
     */
    void unexecute();
}
