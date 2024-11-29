package oxono_g62761.Model.Command;

import java.util.Stack;

public class CommandMgr {

    private final Stack<Command> undoStack;
    private final Stack<Command> redoStack;

    public CommandMgr(Stack<Command> undoStack, Stack<Command> redoStack) {
        this.undoStack = undoStack;
        this.redoStack = redoStack;
    }

    public void Do(Command command){
        command.execute();
        undoStack.add(command);
        redoStack.clear();
        System.out.println("Command add to undoStack: "+ command);
    }

    public void undo(){
        if (!undoStack.isEmpty()){
            Command command = undoStack.pop();
            command.unexecute();
            redoStack.add(command);
            System.out.println("Command move to redoStack: "+ command);
        }else {
            System.out.println("No command to cancel");
        }
    }

    public void redo(){
        if (!redoStack.isEmpty()){
            Command command = redoStack.pop();
            command.execute();
            undoStack.add(command);
            System.out.println("Command redo and add on undoStack: "+ command);
        }else{
            throw new IllegalArgumentException("The redoStack is empty");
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
