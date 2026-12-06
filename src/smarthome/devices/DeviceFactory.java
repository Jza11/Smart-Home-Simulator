package smarthoime.devices;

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

        @Override 
        public String toString() {
            return label;
        }
    }

    public static Device createLight(String id, String location) {
        return new LightDevice(id, location);
    }

    public static DoorLockDevice createDoorLock(String id, String location){
        return new DoorLockDevice(id, location);
    }

    public static Device create(Type type, String id, String location){
        switch(type) {
            case LIGHT: return createLight(id, location);
            case DOOR_LOCK: return createDoorLock(id, location);
            default: throw new IllegalArgumentException("Unknown device type: " + type);
        }
    }
}