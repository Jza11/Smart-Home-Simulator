package smarthome.devices;

/**
 * Factory for devices
 * 
 */
public class DeviceFactory {
    private DeviceFactory() {}

    public enum Type {
        LIGHT("Light"),
        DOOR_LOCK("Door Lock");

        private final String label;

        Type(String label) {
            this.label = label;
        }

        @Override 
        public String toString() {
            return label;
        }
    }

    /**
     * Method to create a new light
     * @param id is the id of the device
     * @param location is the location where the device is installed
     * @return new light with the given id, and location
     */
    public static Device createLight(String id, String location) {
        return new LightDevice(id, location);
    }

     /**
     * Method to create a new door lock
     * @param id is the id of the device
     * @param location is the location where the device is installed
     * @return new lock for a door with the given id, and location
     */
    public static DoorLockDevice createDoorLock(String id, String location){
        return new DoorLockDevice(id, location);
    }

    /**
     * Method to create devices, depending on the type, a given type of device is created
     * @throws IllegalArgumentException is the user implements a type that is not recognized.
     */
    public static Device create(Type type, String id, String location){
        switch(type) {
            case LIGHT: return createLight(id, location);
            case DOOR_LOCK: return createDoorLock(id, location);
            default: throw new IllegalArgumentException("Unknown device type: " + type);
        }
    }
}