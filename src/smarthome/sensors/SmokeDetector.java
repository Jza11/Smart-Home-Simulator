package smarthome.sensors;

import smarthome.strategies.ReadingStrategy;

/**
 * Smoke detector for the Smart Home.
 * 
 */
public class SmokeDetector extends BaseSensor<Boolean>{
     /**
     * Constructor of the class
     * @param id is the id of the sensor
     * @param location is the location where this sensor is located
     * @param strategy how the readings are generated
     * 
     */
    public SmokeDetector(String id, String location, ReadingStrategy<Boolean> strategy){
        super(id, location, strategy);
    }

    /**
     * Return the reading from the sensor
     * @return getSensorValue() returns the reading from this sensor
     */
    public boolean isSmokeDetected(){
        return getSensorValue();
    }
}