package smarthome.model;

import smarthome.devices.Device;
import smarthome.sensors.Sensor;

/**
 * Observer on the model, it is notified when a given component is added
 * 
 */
public interface ModelListener {
    void onDeviceAdded(Device device);
    void onSensorAdded(Sensor<?> sensor);

}