package smarthome.sensors;

import smarthome.strategies.ReadingStrategy;


/**
 * A sensor for the lock of a door.
 * 
 */
public class DoorSensor extends BaseSensor<Boolean>{
    /**
     * Constructor of the class
     * @param id is the id of the sensor
     * @param location is the location where this sensor is located
     * @param strategy how the readings are generated
     * 
     */
    public DoorSensor(String id, String location, ReadingStrategy<Boolean> strategy){
        super(id, location, strategy);
    }

    /**
     * Check whenever the door is closed
     * @return getSensorValue() the actual reading
     */
    public boolean isDoorClosed(){
        return getSensorValue();
    }

    /**
     * Check whenever the door is open
     *  @return !getSensorValue()
     */
    public boolean isDoorOpen(){
        return !getSensorValue();
    }
}