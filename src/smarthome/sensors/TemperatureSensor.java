package smarthome.sensors;

import smarthome.strategies.ReadingStrategy;

/**
 * Temperature sensor for the Smart Home.
 * 
 */
public class TemperatureSensor extends BaseSensor<Double>{
     /**
     * Constructor of the class
     * @param id is the id of the sensor
     * @param location is the location where this sensor is located
     * @param strategy how the readings are generated
     * 
     */
    public TemperatureSensor(String id, String location, ReadingStrategy<Double> strategy){
        super(id, location, strategy);
    }
}