package smarthome.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import smarthome.commands.Command;
import smarthome.commands.CommandListener;
import smarthome.controller.SmartHomeController;
import smarthome.devices.Device;
import smarthome.devices.DeviceFactory;
import smarthome.model.ModelListener;
import smarthome.model.SmartHomeModel;
import smarthome.sensors.DoorSensor;
import smarthome.sensors.MotionSensor;
import smarthome.sensors.Sensor;
import smarthome.sensors.SensorFactory;
import smarthome.sensors.SmokeDetector;
import smarthome.sensors.TemperatureSensor;

/**
 * View of the MVC architecture: the main dashboard (the real subject behind DashboardProxy).
 * - Top: Undo, Pause/Resume, and the "Add component" form.
 * - Left: one DevicePanel per device (observes the device).
 * - Right: one SensorPanel per sensor (observes the sensor).
 * - Bottom: log of executed/undone commands and alerts.
 *
 * The view reads from the model, observes it for new components,
 * and sends every user request to the controller.
 */
public class SmartHomeView extends JFrame implements Dashboard, CommandListener, ModelListener {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final Color OK_COLOR = new Color(0x2E7D32);
    private static final Color ERROR_COLOR = new Color(0xC62828);

    // Text scaling: at the reference window size, text is BASE_SCALE times the
    // normal Swing size. A bigger window (e.g. maximized) scales it up further.
    private static final float BASE_SCALE = 1.35f;
    private static final float MAX_SCALE = 3.0f;
    private static final int REF_WIDTH = 1080;
    private static final int REF_HEIGHT = 760;

    private float textScale = BASE_SCALE;

    private final SmartHomeController controller;
    private final List<SensorPanel<?>> sensorPanels = new ArrayList<>();
    private final JPanel devicesPanel = new JPanel(new GridLayout(0, 1));
    private final JPanel sensorsPanel = new JPanel(new GridLayout(0, 1));
    private final JTextArea logArea = new JTextArea(8, 60);
    private final JButton undoButton = new JButton("Undo");
    private final JButton simButton = new JButton("Pause simulation");

    // "Add component" form
    private final JComboBox<Object> typeBox = new JComboBox<>();
    private final JTextField idField = new JTextField(6);
    private final JTextField locationField = new JTextField(12);
    private final JLabel addStatus = new JLabel(" ");

    public SmartHomeView(SmartHomeModel model, SmartHomeController controller, String username) {
        super("Smart Home Control Panel  -  signed in as " + username);
        this.controller = controller;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        // ---- top: toolbar + add form ----
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(buildToolbar());
        top.add(buildAddPanel());
        add(top, BorderLayout.NORTH);

        // ---- devices and sensors already in the model ----
        for (Device d : model.getDevices()) onDeviceAdded(d);
        for (Sensor<?> s : model.getSensors()) onSensorAdded(s);

        JPanel center = new JPanel(new GridLayout(1, 2, 8, 0));
        center.add(scrollable(devicesPanel, "Devices"));
        center.add(scrollable(sensorsPanel, "Sensors"));
        add(center, BorderLayout.CENTER);

        // ---- log ----
        logArea.setEditable(false);
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createTitledBorder("Event log"));
        add(logScroll, BorderLayout.SOUTH);

        controller.addCommandListener(this);
        model.addListener(this);

        // Start at 80% of the screen (never smaller than the reference size)
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setSize(Math.max(REF_WIDTH, (int) (screen.width * 0.8)),
                Math.max(REF_HEIGHT, (int) (screen.height * 0.8)));
        setLocationRelativeTo(null);

        // Re-scale the text whenever the window changes size (including maximize)
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                rescaleText();
            }
        });
        rescaleText();
    }

    // ---- Dashboard (Proxy pattern: real subject) ----

    @Override
    public void open() {
        setVisible(true);
        controller.startSimulation();
        log("Dashboard opened");
    }

    // ---- layout helpers ----

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        undoButton.setEnabled(false);
        undoButton.addActionListener(e -> controller.undo());
        simButton.addActionListener(e -> toggleSimulation());
        toolbar.add(undoButton);
        toolbar.add(simButton);
        return toolbar;
    }

    private JPanel buildAddPanel() {
        for (DeviceFactory.Type t : DeviceFactory.Type.values()) typeBox.addItem(t);
        for (SensorFactory.Type t : SensorFactory.Type.values()) typeBox.addItem(t);

        JButton addButton = new JButton("Add");
        addButton.addActionListener(e -> addComponent());
        locationField.addActionListener(e -> addComponent());   // Enter in the last field adds too

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setBorder(BorderFactory.createTitledBorder("Add component"));
        form.add(new JLabel("Type"));
        form.add(typeBox);
        form.add(new JLabel("ID"));
        form.add(idField);
        form.add(new JLabel("Location"));
        form.add(locationField);
        form.add(addButton);
        form.add(addStatus);
        return form;
    }

    private static JComponent scrollable(JComponent content, String title) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(content, BorderLayout.NORTH);          // keep rows at the top
        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(BorderFactory.createTitledBorder(title));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    // ---- text scaling ----

    /** Computes the text scale from the window size and applies it to every component. */
    private void rescaleText() {
        float bySize = Math.min((float) getWidth() / REF_WIDTH, (float) getHeight() / REF_HEIGHT);
        float scale = Math.min(MAX_SCALE, BASE_SCALE * Math.max(1f, bySize));
        textScale = scale;
        SwingUtil.scaleFonts(getContentPane(), textScale);
        getContentPane().revalidate();
        getContentPane().repaint();
    }

    // ---- user actions ----

    /** Send the form to the controller, which builds the component with the right factory. */
    private void addComponent() {
        Object type = typeBox.getSelectedItem();
        String id = idField.getText();
        String location = locationField.getText();
        try {
            Object created = (type instanceof DeviceFactory.Type)
                    ? controller.addDevice((DeviceFactory.Type) type, id, location)
                    : controller.addSensor((SensorFactory.Type) type, id, location);
            addStatus.setForeground(OK_COLOR);
            addStatus.setText("Added " + created);
            log("Added " + created);
            idField.setText("");
            idField.requestFocusInWindow();
        } catch (IllegalArgumentException ex) {
            addStatus.setForeground(ERROR_COLOR);
            addStatus.setText(ex.getMessage());
        }
    }

    private void toggleSimulation() {
        if (controller.isSimulationRunning()) {
            controller.stopSimulation();
            simButton.setText("Resume simulation");
            log("Simulation paused");
        } else {
            controller.startSimulation();
            simButton.setText("Pause simulation");
            log("Simulation resumed");
        }
    }

    // ---- ModelListener: draw components as they are added ----

    @Override
    public void onDeviceAdded(Device device) {
        DevicePanel panel = new DevicePanel(device, controller);
        SwingUtil.scaleFonts(panel, textScale);       // match the current text size
        devicesPanel.add(panel);
        devicesPanel.revalidate();
        devicesPanel.repaint();
    }

    @Override
    public void onSensorAdded(Sensor<?> sensor) {
        SensorPanel<?> panel = createSensorPanel(sensor);
        SwingUtil.scaleFonts(panel, textScale);       // match the current text size
        sensorPanels.add(panel);
        sensorsPanel.add(panel);
        sensorsPanel.revalidate();
        sensorsPanel.repaint();
    }

    /**
     * Chooses how each kind of sensor is displayed and what counts as an alarm.
     * Generic helper so the SensorPanel gets the sensor's real type T.
     */
    private <T> SensorPanel<T> createSensorPanel(Sensor<T> sensor) {
        if (sensor instanceof TemperatureSensor) {
            return new SensorPanel<>(sensor, controller,
                    v -> String.format("%.2f °C", (Double) v),
                    v -> (Double) v > 30.0,
                    this::log);
        }
        if (sensor instanceof SmokeDetector) {
            return new SensorPanel<>(sensor, controller,
                    v -> (Boolean) v ? "SMOKE DETECTED!" : "Clear",
                    v -> (Boolean) v,
                    this::log);
        }
        if (sensor instanceof DoorSensor) {
            return new SensorPanel<>(sensor, controller,
                    v -> (Boolean) v ? "Closed" : "OPEN",
                    v -> !(Boolean) v,
                    this::log);
        }
        if (sensor instanceof MotionSensor) {
            return new SensorPanel<>(sensor, controller,
                    v -> (Boolean) v ? "Motion detected" : "No movement",
                    v -> false,          // motion is informative, not an alarm
                    this::log);
        }
        return new SensorPanel<>(sensor, controller, String::valueOf, v -> false, this::log);
    }

    // ---- CommandListener ----

    @Override
    public void onExecuted(Command command) {
        SwingUtil.onEdt(() -> {
            log(command.getDescription());
            afterCommand();
        });
    }

    @Override
    public void onUndone(Command command) {
        SwingUtil.onEdt(() -> {
            log("Undo: " + command.getDescription());
            afterCommand();
        });
    }

    private void afterCommand() {
        undoButton.setEnabled(controller.canUndo());
        for (SensorPanel<?> p : sensorPanels) p.refreshActiveState();
    }

    public void log(String message) {
        SwingUtil.onEdt(() -> {
            logArea.append("[" + LocalTime.now().format(TIME) + "] " + message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }
}