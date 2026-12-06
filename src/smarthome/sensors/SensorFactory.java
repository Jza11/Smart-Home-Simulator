package smarthome.sensors;

import smarthome.devices.DoorLockDevice;
import smarthome.strategies.LockStateStrategy;
import smarthome.strategies.ProbStrategy;
import smarthome.strategies.RandomReadingStrategy;

public class SensorFactory {
    private SensorFactory() {}

    /**
     * Types of Sensors currently available inside the system
     * 
     */
    public enum Type {
    TEMPERATURE("Temperature sensor"),
    SMOKE("Smoke detector"),
    MOTION("Motion sensor"),
    DOOR("Door sensor");

    private final String label;
    Type(String label) { this.label = label; }
    @Override public String toString() { return label; }
    }
    
    public static Sensor<Double> createTempSensor(String id, String location){
        return new TemperatureSensor(id, location, new RandomReadingStrategy(20.0, 0.3));
    }

    public static Sensor<Boolean> createSmokeDetector(String id, String location){
        return new SmokeDetector(id, location, new ProbStrategy(0.2));
    }

    public static Sensor<Boolean> createDoorSensor(String id, String location){
        return new DoorSensor(id, location, new ProbStrategy(0.1));
    }

    public static Sensor<Boolean> createDoorSensor(String id, String location, DoorLockDevice doorLock) {
    return new DoorSensor(id, location, new LockStateStrategy(doorLock));
    }

    public static Sensor<Boolean> createMotionSensor(String id, String location){
        return new MotionSensor(id, location, new ProbStrategy(0.8));
    }

    public static Sensor<?> create(Type type, String id, String location){
        switch(type) {
            case TEMPERATURE: return createTempSensor(id, location);
            case MOTION: return createMotionSensor(id, location);
            case SMOKE: return createSmokeDetector(id, location);
            case DOOR: return createDoorSensor(id, location);
            default: throw new IllegalArgumentException("Unknown sensor type: " + type);
        }
    }


}