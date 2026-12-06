package smarthome.observers;

import smarthome.sensors.Sensor;
import smarthome.sensors.SensorObserver;


public class DoorObserver implements SensorObserver<Boolean>{
    public void onReading(Sensor<Boolean> source, Boolean value){
        String status = value ? "Door is closed" : "Door is currently open!";

        System.out.printf("[%s @ %s] %s%n", source.getSensorId(), source.getLocation(), status);
    }
}