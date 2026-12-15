package controller;

import javax.swing.SwingUtilities;
import model.CrapsModel;
import view.CrapsView;

/**
 *
 *@author dakota johnson
 *@version Fall 2026
 *
 * Entry point and controller launcher for the Game of Craps.
 */
public final class CrapsMain {

    private CrapsMain() {
        // Utility main class
    }

    /**
     * Main method that starts the Game of Craps GUI.
     *
     * @param theArgs command line arguments
     */
    public static void main(final String[] theArgs) {
        SwingUtilities.invokeLater(() -> {
            final CrapsModel model = new CrapsModel();
            final CrapsView view = new CrapsView(model);
            view.setVisible(true);
        });
    }
}