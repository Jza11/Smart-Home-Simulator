package smarthome.view;

import java.awt.Component;
import java.awt.Container;
import java.awt.Font;

import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.TitledBorder;

public final class SwingUtil {
    private SwingUtil() {}

    // Where each component remembers its original (unscaled) font
    private static final String BASE_FONT = "smarthome.baseFont";
    private static final String BASE_TITLE_FONT = "smarthome.baseTitleFont";

    public static void onEdt(Runnable r) {
        if (SwingUtilities.isEventDispatchThread()) r.run();
        else SwingUtilities.invokeLater(r);
    }

    /**
     * Sets the font of root and every component inside it to its original size
     * times scale. The original font is remembered the first time a component is
     * seen, so calling this again with another scale never compounds.
     * Titles of titled borders are scaled too.
     */
    public static void scaleFonts(Component root, float scale) {
        if (root instanceof JComponent) {
            JComponent c = (JComponent) root;

            Font base = (Font) c.getClientProperty(BASE_FONT);
            if (base == null && c.getFont() != null) {
                base = c.getFont();
                c.putClientProperty(BASE_FONT, base);
            }
            if (base != null) {
                c.setFont(base.deriveFont(base.getSize2D() * scale));
            }

            TitledBorder titled = findTitledBorder(c.getBorder());
            if (titled != null) {
                Font baseTitle = (Font) c.getClientProperty(BASE_TITLE_FONT);
                if (baseTitle == null && titled.getTitleFont() != null) {
                    baseTitle = titled.getTitleFont();
                    c.putClientProperty(BASE_TITLE_FONT, baseTitle);
                }
                if (baseTitle != null) {
                    titled.setTitleFont(baseTitle.deriveFont(baseTitle.getSize2D() * scale));
                }
            }
        }

        if (root instanceof Container) {
            for (Component child : ((Container) root).getComponents()) {
                scaleFonts(child, scale);
            }
        }
    }

    private static TitledBorder findTitledBorder(Border border) {
        if (border instanceof TitledBorder) return (TitledBorder) border;
        if (border instanceof CompoundBorder) {
            CompoundBorder cb = (CompoundBorder) border;
            TitledBorder outside = findTitledBorder(cb.getOutsideBorder());
            return outside != null ? outside : findTitledBorder(cb.getInsideBorder());
        }
        return null;
    }
}
