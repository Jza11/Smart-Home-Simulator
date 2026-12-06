package smarthome.commands;

import smarthome.sensors.Sensor;


/**
 * Command to activate a sensor
 * 
 */
public class DeactivateSensorCommand implements Command {
    private final Sensor<?> sensor;
    private boolean wasActive;

    /**
     * Constructor of the class
     * 
     */
    public DeactivateSensorCommand(Sensor<?> sensor) {
        this.sensor = sensor; 
    }

    /**
     * Execute the command (Deactivate the sensor)
     * 
     */
    public void execute(){
        wasActive = sensor.isActive();
        sensor.deactivate();
        
    }

    /**
     * Undo the command (Deactivate the sensor)
     * 
     */
    public void undo(){
        if(wasActive) {
            sensor.activate();
        }
    }

    /**
     * Returns a small description of what happened.
     * 
     */
    public String getDescription(){
        return "Deactivate " + sensor;
    }
}