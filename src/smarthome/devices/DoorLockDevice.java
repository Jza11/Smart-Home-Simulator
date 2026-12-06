package smarthome.devices;

/**
 * A lock for a door. It checks whenever the door is locked or not
 * 
 */
public class DoorLockDevice extends BaseDevice {

    /**
     * Constructor of the class
     * 
     */
    public DoorLockDevice(String deviceId, String location){
        super(deviceId, location);
    }
    
    @Override 
    protected void performTurnOn(){
        System.out.println("Locked");
    }

    @Override 
    protected void performTurnOff(){
        System.out.println("Unlocked");
    }


    public boolean isLocked() {
        // Where we consider on to be locked. 
        return isOn();
    }
}