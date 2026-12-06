package smarthome.view;

import javax.swing.SwingUtilities; 

public final class SwingUtil {
    private SwingUtil() {}

    public static void onEdt(Runnable r) {
        if (SwingUtilities.isEventDispatchThread()) r.run();
        else SwingUtilities.invokeLater(r);
    }
}