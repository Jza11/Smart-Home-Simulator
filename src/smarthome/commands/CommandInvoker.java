package smarthome.commands;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class CommandInvoker {
    
    private final List<Command> history = new ArrayList<>();
    private final List<CommandListener> listeners = new CopyOnWriteArrayList<>(); 

    /**
     *  Execute a given command and if possible add them to the undo list
     *  @param command  command to execute
     */
    public void execute(Command command) {
        command.execute();
        if (command.isUndoable()){
            history.add(command);
        }
        for (CommandListener l : listeners) {
            l.onExecuted(command);
        }
    }

    /**
     * Undo the most recent command. 
     * @return false if there no undo
     * @return true if an undo operation was done
     * 
     */
    public boolean undo() {
        if (history.isEmpty()) return false;

        Command command = history.remove(history.size() - 1);
        command.undo();

        for (CommandListener l : listeners) {
            l.onUndone(command);
        }
     
       return true;
    }

    /**
     * Check whenever there is Undo available
     *  @return true if the history arraylist is not empty. Else false
     */
    public boolean canUndo() {
        return !history.isEmpty();
    }

    /**
     * Add a listener/Observer to the command
     * @param listener      The listener to be added 
     * 
     */
    public void addListener(CommandListener listener) {
        listeners.add(listener);
    }

    /**
     * Remove a listener/Observer to the command
     * @param listener      The listener to be removed 
     * 
     */
    public void removeListener(CommandListener listener) {
        listeners.remove(listener);
    }

}