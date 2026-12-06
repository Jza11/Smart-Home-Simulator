package smarthome.security;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import smarthome.controller.SmartHomeController;
import smarthome.model.SmartHomeModel;
import smarthome.view.Dashboard;
import smarthome.view.SmartHomeView;

/**
 * Protection Proxy for the dashboard.
 *
 * It implements the same Dashboard interface as the real SmartHomeView, but
 * open() first shows the login window. The real dashboard is only created
 * (and the simulation only started) after the user gives valid credentials.
 */
public class DashboardProxy implements Dashboard {

    // Demo accounts. A real system would store salted password hashes, not plain text.
    private static final Map<String, String> USERS = new HashMap<>();
    static {
        USERS.put("admin", "admin123");
        USERS.put("user", "home2026");
    }

    private final SmartHomeModel model;
    private final SmartHomeController controller;
    private Dashboard realDashboard;   // created lazily, only after a successful login

    public DashboardProxy(SmartHomeModel model, SmartHomeController controller) {
        this.model = model;
        this.controller = controller;
    }

    @Override
    public void open() {
        if (realDashboard != null) {        // already authenticated
            realDashboard.open();
            return;
        }
        new LoginView(this::authenticate).setVisible(true);
    }

    /** Called by the login window. Returns true (and opens the dashboard) if the credentials are valid. */
    private boolean authenticate(String username, char[] password) {
        String expected = USERS.get(username);
        boolean ok = expected != null && Arrays.equals(expected.toCharArray(), password);
        if (ok) {
            realDashboard = new SmartHomeView(model, controller, username);
            realDashboard.open();
        }
        return ok;
    }
}