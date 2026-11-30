import java.util.Scanner;
import java.util.ArrayList;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        // =====================================
        // 1. INITIALIZE SYSTEM MANAGERS AND DATA
        // =====================================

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
            scanner.close();
            return;
        }

        // Array of superclass references holding different User subclasses.
        // getRole() is called polymorphically for each object.
        User[] accounts = new User[students.size() + 1];
        accounts[0] = admin;

        for (int i = 0; i < students.size(); i++) {
            accounts[i + 1] = students.get(i);
        }

        displayAccountSummary(accounts);

        // =====================================
        // 2. LOGIN SESSION LOOP
        // =====================================

        boolean running = true;

        while (running) {

            System.out.println("\n======================================");
            System.out.println("              USER LOGIN");
            System.out.println("======================================");
            System.out.println("1. Login");
            System.out.println("2. Exit System");
            System.out.print("Choose an option: ");

            String menuChoice = scanner.nextLine().trim();

            if (menuChoice.equals("2")) {
                running = false;
                continue;
            }

            if (!menuChoice.equals("1")) {
                System.out.println("Invalid choice!");
                continue;
            }

            System.out.print("\nUsername: ");
            String username = ValidationUtils.trimToNull(scanner.nextLine());

            System.out.print("Password: ");
            String password = scanner.nextLine();

            if (username == null || ValidationUtils.isBlank(password)) {
                System.out.println("\nUsername and password cannot be blank.");
                continue;
            }

            User loggedInUser =
                loginManager.authenticate(username, password);

            if (loggedInUser == null) {
                System.out.println("\nInvalid username or password.");
                continue;
            }

            printWelcomeMessage(loggedInUser);

            // =====================================
            // 3. OPEN USER DASHBOARD
            // =====================================

            if (loggedInUser instanceof Administrator) {

                AdminMenu adminMenu = new AdminMenu();

                adminMenu.run(
                    scanner,
                    roomManager,
                    waitingList,
                    students,
                    transferManager,
                    loginManager
                );

            } else if (loggedInUser instanceof Student) {

                Student loggedInStudent = (Student) loggedInUser;

                StudentMenu studentMenu = new StudentMenu();

                studentMenu.run(
                    scanner,
                    loggedInStudent,
                    roomManager,
                    transferManager
                );
            }

            // Save changes after each dashboard session
            fileManager.saveData(
                students,
                roomManager,
                transferManager,
                waitingList
            );

            System.out.println("\nYou have been logged out.");
        }

        // =====================================
        // 4. SAVE AND TERMINATE PROGRAM
        // =====================================

        System.out.println("\n======================================");
        System.out.println("       SYSTEM SHUTTING DOWN");
        System.out.println("======================================");

        fileManager.saveData(
            students,
            roomManager,
            transferManager,
            waitingList
        );

        System.out.println("All saved records have been updated.");
        System.out.println("Goodbye!");

        scanner.close();
    }

    private static void displayAccountSummary(User[] users) {

        System.out.println("\n===== LOADED ACCOUNTS =====");

        if (users == null || users.length == 0) {
            System.out.println("No accounts loaded.");
            return;
        }

        for (User user : users) {
            if (user == null) {
                continue;
            }
            System.out.println(
                "- " + user.getRole() + " | "
                + user.getName() + " | "
                + user.getUserId()
            );
        }
    }

    private static void printWelcomeMessage(User user) {

        System.out.println("\nLogin successful!");
        System.out.println(
            "Welcome, " + user.getRole() + " " + user.getName()
        );
    }
}