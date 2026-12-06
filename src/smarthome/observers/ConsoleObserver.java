package smarthome.observers;

import smarthome.sensors.Sensor;
import smarthome.sensors.SensorObserver;

public class ConsoleObserver implements SensorObserver<Double>{
    public void onReading(Sensor<Double> source, Double value){
        System.out.printf("[%s @ %s] %.2f%n", source.getSensorId(), source.getLocation(), value);
    }
}