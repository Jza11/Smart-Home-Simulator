package smarthome.view;

import javax.swing.*;
import java.awt.*;

import smarthome.controller.SmartHomeController;
import smarthome.devices.Device;
import smarthome.devices.DeviceObserver;
import smarthome.devices.DoorLockDevice;

/**
 * View component for one device. It observes the device (the ground truth)
 * and redraws its status whenever the device really changes state.
 * Button clicks go to the controller, never to the device itself.
 */
public class DevicePanel extends JPanel implements DeviceObserver {

    private static final Color ON_COLOR  = new Color(0x2E7D32);
    private static final Color OFF_COLOR = new Color(0x757575);

    private final Device device;
    private final JLabel statusLabel = new JLabel();
    private final JButton onButton;
    private final JButton offButton;
    private final boolean isLock;

    public DevicePanel(Device device, SmartHomeController controller) {
        this.device = device;
        this.isLock = device instanceof DoorLockDevice;

        setLayout(new BorderLayout(8, 0));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xDDDDDD)),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));

        JLabel name = new JLabel(device.getDeviceId() + "  ·  " + device.getLocation()
                + "  (" + device.getClass().getSimpleName().replace("Device", "") + ")");
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.BOLD));

        JPanel text = new JPanel(new GridLayout(2, 1));
        text.setOpaque(false);
        text.add(name);
        text.add(statusLabel);

        onButton  = new JButton(isLock ? "Lock" : "On");
        offButton = new JButton(isLock ? "Unlock" : "Off");
        onButton.addActionListener(e -> controller.turnOn(device));
        offButton.addActionListener(e -> controller.turnOff(device));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        buttons.setOpaque(false);
        buttons.add(onButton);
        buttons.add(offButton);

        add(text, BorderLayout.CENTER);
        add(buttons, BorderLayout.EAST);

        device.attachObserver(this);
        refresh(device.isOn());
    }

    @Override
    public void onStatusChange(Device source, boolean on) {
        SwingUtil.onEdt(() -> refresh(on));
    }

    private void refresh(boolean on) {
        String text = isLock ? (on ? "LOCKED" : "UNLOCKED") : (on ? "ON" : "OFF");
        statusLabel.setText(text);
        statusLabel.setForeground(on ? ON_COLOR : OFF_COLOR);
        onButton.setEnabled(!on);
        offButton.setEnabled(on);
    }

    public Device getDevice() {
        return device;
    }
}