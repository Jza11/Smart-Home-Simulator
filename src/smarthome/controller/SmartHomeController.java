package smarthome.controller;

import java.util.HashMap;
import java.util.Map;

import javax.swing.Timer;

import smarthome.commands.ActivateSensorCommand;
import smarthome.commands.DeactivateSensorCommand;
import smarthome.commands.Command;
import smarthome.commands.CommandInvoker;
import smarthome.commands.CommandListener;
import smarthome.commands.DeactivateSensorCommand;
import smarthome.commands.TurnOffCommand;
import smarthome.commands.TurnOnCommand;
import smarthome.devices.Device;
import smarthome.devices.DeviceFactory;
import smarthome.devices.DoorLockDevice;
import smarthome.devices.LightDevice;
import smarthome.model.ModelListener;
import smarthome.model.SmartHomeModel;
import smarthome.sensors.MotionSensor;
import smarthome.sensors.Sensor;
import smarthome.sensors.SensorFactory;
import smarthome.sensors.SensorObserver;
import smarthome.sensors.SmokeDetector;

/**
 * Controller of the Smart Home
 * 
 * 
 */
public class SmartHomeController implements SensorObserver<Boolean>, ModelListener {
    private final SmartHomeModel model; 
    private final CommandInvoker invoker = new CommandInvoker();
    private final Timer simulationTimer;

    // Last reading from all sensors, so it only reacts when an event starts.
    private final Map<Sensor<Boolean>, Boolean> lastReading = new HashMap<>();

    public SmartHomeController(SmartHomeModel model, int tickMillis) {
        this.model = model;
        this.simulationTimer = new Timer(tickMillis, e -> model.updateAllSensors());

        for (Sensor<?> s : model.getSensors()) {
            watch(s);
        }
        model.addListener(this);
    }

    /**
     * Observer a sensor is one automation rule applies
     * 
     */
    private void watch(Sensor<?> s) {
        if (s instanceof MotionSensor) ((MotionSensor) s).attachObserver(this);
        if (s instanceof SmokeDetector) ((SmokeDetector) s).attachObserver(this);
    }

    /**
     * Add devices to the model
     * @param type is the type from the types of devices
     * @param id is the id of the device
     * @param location is the location where the device will be
     * 
     * @return device to add
     * 
     */
    public Device addDevice(DeviceFactory.Type type, String id, String location){
        validate(id, location);
        Device device = DeviceFactory.create(type, id.trim(), location.trim());
        model.addDevice(device);

        return device;
    }

    /**
     * Add sensor to the model
     * @param type is the type from the types of sensors
     * @param id is the id of the sensor
     * @param location is the location where the sensor will be
     * 
     * @return sensor to add
     * 
     */
    public Sensor<?> addSensor(SensorFactory.Type type, String id, String location){
        validate(id, location);
        Sensor<?> sensor = SensorFactory.create(type, id.trim(), location.trim());
        model.addSensor(sensor);
        return sensor;
    }

    /**
     * Validate the input from user
     * @param id is the id for a sensor or device
     * @param location is the location where the component is going to be added
     * 
     */
    private void validate(String id, String location) {
        if (id == null || id.trim().isEmpty() || location == null || location.trim().isEmpty()){
            throw new IllegalArgumentException("ID and location are required");
        }

        if (model.containsId(id.trim())){
            throw new IllegalArgumentException("ID \"" + id.trim() + "\" is already in use");
        }
    }

    /** Override some functions from the model*/
    @Override
    /**
     * The devices do not need to be watched
     * @param device is a device
     */
    public void onDeviceAdded(Device device){}

    @Override
     /**
     * The sensors need to be watched
     * @param sensor is a sensor on the system
     */
    public void onSensorAdded(Sensor<?> sensor) {
        watch(sensor);
    }

    /** Actions performed by the user */
    /**
     * Use the invoker to turn on the device
     * @param device is the device that is set as on
     */
    public void turnOn(Device device) {
        invoker.execute(new TurnOnCommand(device));
    }

    /**
     * Use the invoker to turn off the device
     * @param device is the device that is set as off
     */
    public void turnOff(Device device) {
        invoker.execute(new TurnOffCommand(device));
    }

    /**
     * Use the invoker to activate a sensor
     * @param sensor is the sensor that is activated
     */
    public void activate(Sensor<?> sensor){
        invoker.execute(new ActivateSensorCommand(sensor));
    }
    
      /**
     * Use the invoker to deactivate a sensor
     * @param sensor is the sensor that is deactivated
     */
    public void deactivate(Sensor<?> sensor) {
        invoker.execute(new DeactivateSensorCommand(sensor));
    }

    @Override
    /**
     * Some small automation when smoke is detected or when light is detected
     * Motion detected --> Turn on lights
     * Smoke detected ---> Turn on lights and unlock door
     * 
     */
    public void onReading(Sensor<Boolean> source, Boolean value){
        Boolean previous = lastReading.put(source, value);
        boolean started = value && !Boolean.TRUE.equals(previous);

        if (!started) return;

        if (source instanceof MotionSensor){
            String reason = "motion detected by " + source.getSensorId();
            for (Device d : model.getDevices()) {
                if (d instanceof LightDevice && d.getLocation().equalsIgnoreCase(source.getLocation()) && !d.isOn()) {
                    invoker.execute(new TurnOnCommand(d, reason));
                }
            }
        } else if (source instanceof SmokeDetector) {
            String reason = "smoke detected by " + source.getSensorId();
            for (Device d : model.getDevices()) {
                Command c = null;
                if (d instanceof LightDevice && !d.isOn()) {
                    c = new TurnOnCommand(d, reason);
                } else if (d instanceof DoorLockDevice && d.isOn()) {
                    c = new TurnOffCommand(d, reason);
                }

                if (c != null) {
                    invoker.execute(c);
                }
            }
        }
    }
    
    /**
     * Undo a commands using the invoker 
     */
    public void undo() {
        invoker.undo();
    }
    /**
     * Check if controller can undo by using the invoker
     * 
     */
    public boolean canUndo(){
        return invoker.canUndo();
    }

    /**
     * Register a listener that is notified when commands are executed or undone
     * @param listener the listener to add
     */
    public void addCommandListener(CommandListener listener) {
        invoker.addListener(listener);
    }

    /**
     * Remove a previously registered command listener
     * @param listener the listener to remove
     */
    public void removeCommandListener(CommandListener listener) {
        invoker.removeListener(listener);
    }

    /** Simulations */
    /**
     * Set the start of the simulation
     * 
     */
    public void startSimulation(){
        simulationTimer.start();
    }
    /**
     * Stop the simulation
     * 
     */
    public void stopSimulation(){
        simulationTimer.stop();
    }

    /**
     * Check whenever the simulation is running
     */
    public boolean isSimulationRunning() {
        return simulationTimer.isRunning();
    }


}