package smarthome;

import javax.swing.SwingUtilities;

import smarthome.controller.SmartHomeController;
import smarthome.devices.DeviceFactory;
import smarthome.devices.DoorLockDevice;
import smarthome.model.SmartHomeModel;
import smarthome.security.DashboardProxy;
import smarthome.sensors.SensorFactory;
import smarthome.view.Dashboard;

/**
 * Entry point of the GUI version. Builds the model, the controller, and the
 * dashboard. The dashboard is reached through a protection proxy, so the user
 * must sign in first. (Simulator.java is still the console demo.)
 *
 * Demo accounts: admin / admin123   and   user / home2026
 */
public class SmartHomeView {

    public static void main(String[] args) {
        // ---- Model (all components are built by the factories) ----
        SmartHomeModel model = new SmartHomeModel();

        DoorLockDevice mainDoorLock = DeviceFactory.createDoorLock("D-01", "Main Door");
        model.addDevice(DeviceFactory.createLight("L-01", "Bedroom 1"));
        model.addDevice(DeviceFactory.createLight("L-02", "Living Room"));
        model.addDevice(mainDoorLock);

        model.addSensor(SensorFactory.createTempSensor("T1", "Living Room"));
        model.addSensor(SensorFactory.createSmokeDetector("S1", "Kitchen"));
        model.addSensor(SensorFactory.createMotionSensor("M1", "Living Room"));
        model.addSensor(SensorFactory.createDoorSensor("D1", "Back Door"));
        // This one reads the lock's state, so locking the main door shows up as "Closed"
        model.addSensor(SensorFactory.createDoorSensor("D2", "Entrance Door", mainDoorLock));

        // ---- Controller ----
        SmartHomeController controller = new SmartHomeController(model, 1000);

        // ---- Dashboard behind the protection proxy (Swing code runs on the EDT) ----
        Dashboard dashboard = new DashboardProxy(model, controller);
        SwingUtilities.invokeLater(dashboard::open);
    }
}