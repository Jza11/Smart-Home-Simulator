package smarthome.view;

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

import smarthome.controller.SmartHomeController;
import smarthome.sensors.Sensor;
import smarthome.sensors.SensorObserver;

/**
 * View component for one sensor. Therefore it is a SensorObserver, and every new reading is pushed
 * and shown
 * 
 */
public class SensorPanel<T> extends JPanel implements SensorObserver<T> {

    private static final Color NORMAL = new Color(0x212121);
    private static final Color ALARM  = new Color(0xC62828);
    private static final Color MUTED  = new Color(0x9E9E9E);

    private final Sensor<T> sensor;
    private final Function<? super T, String> formatter;
    private final Predicate<? super T> alarmCondition;
    private final Consumer<String> alarmLog;

    private final JLabel valueLabel = new JLabel();
    private final JLabel activeLabel = new JLabel();
    private final JButton activateButton = new JButton("Activate");
    private final JButton deactivateButton = new JButton("Deactivate");

    private boolean inAlarm = false; 

    public SensorPanel(Sensor<T> sensor, SmartHomeController controller, 
                        Function<? super T, String> formatter, Predicate<? super T> alarmCondition,
                        Consumer<String> alarmLog) {
            this.sensor = sensor;
            this.formatter = formatter;
            this.alarmCondition = alarmCondition;
            this.alarmLog = alarmLog;

    setLayout(new BorderLayout(8, 0));
    setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xDDDDDD)),
        BorderFactory.createEmptyBorder(6, 8, 6, 8)));

    JLabel name = new JLabel(sensor.getSensorId() + " . " + sensor.getLocation()
            + " (" + sensor.getClass().getSimpleName() + ")");
    
    valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD, 14f));
    activeLabel.setFont(activeLabel.getFont().deriveFont(Font.ITALIC, 11f));

    JPanel text = new JPanel(new GridLayout(3, 1));
    text.setOpaque(false);
    text.add(name);
    text.add(valueLabel);
    text.add(activeLabel);

    activateButton.addActionListener(e -> controller.activate(sensor));
    deactivateButton.addActionListener(e -> controller.deactivate(sensor)); 

    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT,4,0));

        buttons.setOpaque(false);
        buttons.add(activateButton);
        buttons.add(deactivateButton);

        add(text, BorderLayout.CENTER);
        add(buttons, BorderLayout.EAST);

        sensor.attachObserver(this);
        showValue(sensor.getSensorValue());
        refreshActiveState();
    }

    @Override
    public void onReading(Sensor<T> source, T value) {
        SwingUtil.onEdt( () -> showValue(value));
    }

    private void showValue(T value) {
        boolean alarm = value != null && alarmCondition.test(value);
        valueLabel.setText(value == null ? "-" : formatter.apply(value));
        valueLabel.setForeground(sensor.isActive() ? (alarm ? ALARM : NORMAL) : MUTED);

        if (alarm && !inAlarm) {
            alarmLog.accept("ALERT" + sensor + ": " + formatter.apply(value));
        }
        inAlarm = alarm;
    }

    public void refreshActiveState() {
        boolean active = sensor.isActive();
        activeLabel.setText(active ? "active" : "inactive (readings paused)");
        activeLabel.setForeground(active ? new Color(0x2E7D32) : MUTED);
        activateButton.setEnabled(!active);
        deactivateButton.setEnabled(active);
        showValue(sensor.getSensorValue());
    }
}