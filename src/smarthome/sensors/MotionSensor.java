package smarthome.sensors;

import smarthome.strategies.ReadingStrategy;

/**
 * Motion sensor for the Smart Home.
 * 
 */
public class MotionSensor extends BaseSensor<Boolean>{
     /**
     * Constructor of the class
     * @param id is the id of the sensor
     * @param location is the location where this sensor is located
     * @param strategy how the readings are generated
     * 
     */
    public MotionSensor(String id, String location, ReadingStrategy<Boolean> strategy){
        super(id, location, strategy);
    }

     /**
     * Return the reading from the sensor
     * @return getSensorValue() returns the reading from this sensor
     */
    public boolean isThereMovement(){
        return getSensorValue();
    }
}