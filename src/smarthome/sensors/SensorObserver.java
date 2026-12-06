package smarthome.sensors;

/**
 * Observer for sensors
 * 
 */
public interface SensorObserver<T>{
    void onReading(Sensor<T> source, T value);
}