package smarthome.model;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;


import smarthome.devices.Device;
import smarthome.sensors.Sensor;

/**
 * Model that holds every device and sensor in the house.
 * Listeners are told when a component is added
 * 
 */
public class SmartHomeModel {
    private final List<Device> devices = new CopyOnWriteArrayList<>();
    private final List<Sensor<?>> sensors = new CopyOnWriteArrayList<>();
    private final List<ModelListener> listeners = new CopyOnWriteArrayList<>();

    /**
     * Add a device to the model 
     * @param d device to be added
     * 
     */
    public void addDevice(Device d) {
        devices.add(d);

        for (ModelListener l : listeners) {
            l.onDeviceAdded(d);
        }
    }
    /**
     * Add a sensor to the model
     * @param s sensor to be added
     * 
     */
    public void addSensor(Sensor<?> s) {
        sensors.add(s);

        for (ModelListener l : listeners){
            l.onSensorAdded(s);
        }
    }

    /**
     * Get all devices of the model
     * @return a list with all devices with the collection format
     * 
     */
    public List<Device> getDevices() {
        return Collections.unmodifiableList(devices);
    }

    /**
     * Get all sensors of the model
     * @return a list with all sensors with the collection format
     * 
     */
    public List<Sensor<?>> getSensors() {
        return Collections.unmodifiableList(sensors);
    }

    /**
     * Check if the string of a device to be added is already on the devices or sensors lists
     * @param id is the id that is needed for checking
     * @return true if the id is used
     * @return false if the id is not used
     */
    public boolean containsId(String id) {
        for (Device d : devices) {
            if (d.getDeviceId().equalsIgnoreCase(id)) {
                return true;
            }
        }
       
        for (Sensor<?> s : sensors) {
            if (s.getSensorId().equalsIgnoreCase(id)) {
                return true;
            }
        }
        
        return false;

    }

    /**
     * Update all sensors inside the sensors list
     * 
     */
    public void updateAllSensors(){
        for (Sensor<?> s : sensors) {
            s.update();
        }
    }

    /**
     * Add a given listener to the model
     * @param listener is the one to be added
     * 
     */
    public void addListener(ModelListener listener) {
        listeners.add(listener);
    }
     /**
     * Remove a given listener to the model
     * @param listener is the one to be removed
     * 
     */
    public void removeListener(ModelListener listener) {
        listeners.remove(listener);
    }
}