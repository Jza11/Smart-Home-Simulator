package smarthome.commands;

/**
 * Command pattern: Encapsulates a request to a device or sensor as an object, 
 * so the controller can execute, log and undo it without knowing the receiver's details
 * 
 */
public interface Command {

    /**
     * Perform the action on the receiver
     */
    void execute();

    /**
     * Reverse the command that was performed
     * 
     */
    void undo(); 

    /**
     * Description of the command
     * 
     */
    String getDescription();

    /**
     * Wheter the command should be stored in the undo history
     * All comnmands should be stored in the undo history
     */
    default boolean isUndoable(){
        return true; 
    }
}