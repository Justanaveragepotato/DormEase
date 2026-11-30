import java.util.ArrayList;

/**
 * Shared startup logic for both the console and GUI entry points.
 */
public final class SystemInitializer {

    private SystemInitializer() {
    }

    public static Administrator initialize(
        ArrayList<Student> students,
        LoginManager loginManager,
        RoomManager roomManager,
        WaitingListManager waitingList,
        TransferRequestManager transferManager,
        FileManager fileManager
    ) {

        System.out.println("======================================");
        System.out.println("       STUDENT DORMITORY SYSTEM");
        System.out.println("======================================");

        Administrator admin = new Administrator(
            "A001",
            "Dormitory Admin",
            "admin",
            "admin123",
            "Dormitory Manager"
        );

        if (!loginManager.addUser(admin)) {
            System.out.println("Default administrator account could not be created.");
            return null;
        }

        if (fileManager.hasSavedData()) {
            System.out.println("\nLoading saved system data...");

            fileManager.loadData(
                students,
                roomManager,
                loginManager,
                transferManager,
                waitingList
            );

            return admin;
        }

        System.out.println("\nFirst-time system setup...");
        System.out.println("Creating default records...");

        Student[] newStudents = {
            new Student(
                "S001", "Juan Dela Cruz", "juan123",
                "student123", "BSIT", "2nd Year", "Double"
            ),
            new Student(
                "S002", "Pedro Santos", "pedro123",
                "student123", "BSCS", "1st Year", "Double"
            ),
            new Student(
                "S003", "Ana Reyes", "ana123",
                "student123", "BSIT", "2nd Year", "Double"
            )
        };

        for (Student student : newStudents) {
            if (loginManager.addUser(student)) {
                students.add(student);
            }
        }

        roomManager.addRoom(new Room("101", "Double", 2));
        roomManager.addRoom(new Room("102", "Single", 1));
        roomManager.addRoom(new Room("103", "Shared", 4));

        System.out.println("\nInitializing room assignments...");

        for (Student student : students) {
            if (!roomManager.assignRoom(student)) {
                waitingList.addToWaitingList(student);
            }
        }

        fileManager.saveData(
            students,
            roomManager,
            transferManager,
            waitingList
        );

        return admin;
    }
}
