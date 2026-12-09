package app;

import database.DatabaseConnection;
import database.DatabaseInitializer;
import ui.PersonnelFrame;

import java.sql.Connection;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Main entry point.
 *
 * <p>
 * Sample usage of Personnel class.
 * </p>
 *
 * @author CSCC 20 class of 2026-2027
 * @version 1.0
 */
public class Main {

    public static void main(String[] args) {
        try {
            try (Connection connection = DatabaseConnection.getConnection()) {
                DatabaseInitializer.initialize(connection);
            }

            SwingUtilities.invokeLater(() -> {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored) {
                }

                PersonnelFrame frame = new PersonnelFrame();
                frame.setVisible(true);
            });
        } catch (Exception exception) {
            exception.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Unable to start the HRIS: " + exception.getMessage(),
                    "Startup Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}