package smarthome.commands;

/**
 * Notified by CommandInvoker whenever a comman is executed or undone
 * 
 */
public interface CommandListener{
    void onExecuted(Command command);
    void onUndone(Command command);
}