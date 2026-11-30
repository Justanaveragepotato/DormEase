import java.util.ArrayList;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * GUI entry point.
 * Shares startup and persistence logic with the console Main.java.
 */
public class GuiMain {

    public static void main(String[] args) {

        ArrayList<Student> students = new ArrayList<>();

        LoginManager loginManager = new LoginManager();
        RoomManager roomManager = new RoomManager();
        WaitingListManager waitingList = new WaitingListManager();
        TransferRequestManager transferManager = new TransferRequestManager();
        FileManager fileManager = new FileManager();

        Administrator admin = SystemInitializer.initialize(
            students,
            loginManager,
            roomManager,
            waitingList,
            transferManager,
            fileManager
        );

        if (admin == null) {
            return;
        }

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Keep the default look and feel if the system theme is unavailable.
            }

            new DormEaseGUI(
                students,
                loginManager,
                roomManager,
                waitingList,
                transferManager,
                fileManager
            ).setVisible(true);
        });
    }
}
