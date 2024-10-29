package g62761.dev.ascii.model.command;

import java.util.Stack;

public class CommandManager {

    private final Stack<Command> undoStack;
    private final Stack<Command> redoStack;

    public CommandManager(Stack<Command> undoStack, Stack<Command> redoStack) {
        this.undoStack = undoStack;
        this.redoStack = redoStack;
    }



    public void Do(Command command) {
        command.execute();
        undoStack.add(command);
        redoStack.clear();
        System.out.println("Commande ajoutée à undoStack: " + command);
    }


    public void undo() {
        if (!undoStack.isEmpty()) {
            Command command = undoStack.pop();
            command.unexecute();
            redoStack.add(command);
            System.out.println("Commande déplacée vers redoStack: " + command);
        } else {
            System.out.println("Pas de commande à annuler.");
        }
    }


    public void redo() {
        if (!redoStack.isEmpty()) {
            Command command = redoStack.pop();
            command.execute();
            undoStack.add(command);
            System.out.println("Commande refaite et ajoutée à undoStack: " + command);
        } else {
            System.out.println("Pas de commande à refaire.");
        }
    }

    @Override
    public String toString() {
        return "CommandManager{" +
                "undoStack=" + undoStack +
                ", redoStack=" + redoStack +
                '}';
    }
}
