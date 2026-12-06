package smarthome.commands;

import smarthome.sensors.Sensor;


/**
 * Command to activate a sensor
 * 
 */
public class ActivateSensorCommand implements Command {
    private final Sensor<?> sensor;
    private boolean wasActive;

    /**
     * Constructor of the class
     * 
     */
    public ActivateSensorCommand(Sensor<?> sensor) {
        this.sensor = sensor; 
    }

    /**
     * Execute the command (Activate the sensor)
     * 
     */
    public void execute(){
        wasActive = sensor.isActive();
        sensor.activate();
    }

    /**
     * Undo the command (Deactivate the sensor)
     * 
     */
    public void undo(){
        if(!wasActive) {
            sensor.deactivate();
        }
    }

    /**
     * Returns a small description of what happened.
     * 
     */
    public String getDescription(){
        return "Activate " + sensor;
    }
}