package smarthome.commands;

import smarthome.devices.device;
import smarthome.devices.DoorLockDevice;

/**
 * 
 * The command to turn a device on (light on, door locked)
 * 
 */
public class TurnOffCommand implements Command {
    private final Device device;
    private final String reason; 
    private boolean wasOn;

    /**
     * Default Constructor of the class
     * @param device it is the device that the command is constrolling
     * 
     */
    public TurnOffCommand(Device device) {
        this(device, null);
    }
    /**
     * Custom constructor of the class
     * 
     */
    public TurnOffCommand(Device device, String reason){
        this.device = device;
        this.reason = reason;
    }

    /**
     * Execute the command
     * 
     */
    public void execute() {
        wasOn = device.isOn();
        device.turnOff();
    }

    /**
     * Undo the command
     * 
     */
    public void undo(){
        if (wasOn) {
            device.turnOn();
        }
    }

    /**
     * Return a string with the description of what the command did
     * @return the description
     * 
     */
    public String getDescription(){
        String action = (device instanceof DoorLockDevice) ? "Unlock" : "Turn Off";
        return action + " " + device + (reason == null ? "" : " [auto: " + reason + "]");
    }
}