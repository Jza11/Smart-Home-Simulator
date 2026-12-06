package smarthome.commands;

import smarthome.devices.device;
import smarthome.devices.DoorLockDevice;

/**
 * 
 * The command to turn a device on (light on, door locked)
 * 
 */
public class TurnOnCommand implements Command {
    private final Device device;
    private final String reason; 
    private boolean wasOn;

    /**
     * Default Constructor of the class
     * @param device it is the device that the command is constrolling
     * 
     */
    public TurnOnCommand(Device device) {
        this(device, null);
    }
    /**
     * Custom constructor of the class
     * 
     */
    public TurnOnCommand(Device device, String reason){
        this.device = device;
        this.reason = reason;
    }
    /**
     * Execute the command
     * 
     */
    public void execute() {
        wasOn = device.isOn();
        device.turnOn();
    }
     /**
     * Undo the command
     * 
     */
    public void undo(){
        if (!wasOn) {
            device.turnOff();
        }
    }
    /**
     * Get a description of the command
     * 
     */
    public String getDescription(){
        String action = (device instanceof DoorLockDevice) ? "Lock" : "Turn On";
        return action + " " + device + (reason == null ? "" : " [auto: " + reason + "]");
    }
}