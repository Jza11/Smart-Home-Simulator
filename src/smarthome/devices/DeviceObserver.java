package smarthome.devices;

public interface DeviceObserver{
    void onStatusChange(Device source, boolean on);
}