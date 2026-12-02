import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.PrintStream;
import java.util.ArrayList;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Swing interface for DormEase.
 * It reuses the existing managers and does not change the console program.
 */
public class DormEaseGUI extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final String[] ROOM_TYPES = {"Single", "Double", "Shared"};

    private static final String[] ADMIN_NAV_LABELS = {
        "Dashboard", "Rooms", "Students", "Waiting List", "Transfer Requests"
    };
    private static final String[] ADMIN_NAV_CARDS = {
        "overview", "rooms", "students", "waiting", "requests"
    };
    private static final String[] STUDENT_NAV_LABELS = {
        "My Profile", "My Room", "Submit Transfer", "My Requests"
    };
    private static final String[] STUDENT_NAV_CARDS = {
        "profile", "room", "transfer", "requests"
    };

    private final ArrayList<Student> students;
    private final LoginManager loginManager;
    private final RoomManager roomManager;
    private final WaitingListManager waitingList;
    private final TransferRequestManager transferManager;
    private final FileManager fileManager;

    private final PrintStream originalOut;
    private final JTextArea logArea;

    private final JPanel cards = new JPanel(new CardLayout());
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel loginMessage;

    private DefaultTableModel roomModel;
    private DefaultTableModel studentModel;
    private DefaultTableModel waitingModel;
    private DefaultTableModel requestModel;
    private DefaultTableModel myRequestModel;

    private JTable roomTable;
    private JTable studentTable;
    private JTable waitingTable;
    private JTable requestTable;
    private JTable myRequestTable;
    private JCheckBox showAllRequestsCheck;

    private final ArrayList<Integer> visibleRequestIndices = new ArrayList<>();

    private JComboBox<String> transferTypeCombo;
    private JTextField transferReasonField;

    private JLabel adminUserLabel;
    private JLabel studentUserLabel;

    private CardLayout adminContentLayout;
    private JPanel adminContentPanel;
    private CardLayout studentContentLayout;
    private JPanel studentContentPanel;

    private final ArrayList<UiTheme.NavButton> adminNavButtons = new ArrayList<>();
    private final ArrayList<String> adminNavCards = new ArrayList<>();
    private final ArrayList<UiTheme.NavButton> studentNavButtons = new ArrayList<>();
    private final ArrayList<String> studentNavCards = new ArrayList<>();

    private UiTheme.KpiCard totalRoomsCard;
    private UiTheme.KpiCard availableBedsCard;
    private UiTheme.KpiCard studentsCard;
    private UiTheme.KpiCard waitingCard;
    private UiTheme.KpiCard pendingCard;

    private UiTheme.Avatar profileAvatar;
    private JLabel profileNameValue;
    private JLabel profileIdValue;
    private JLabel profileUsernameValue;
    private JLabel profileCourseValue;
    private JLabel profileYearValue;
    private JLabel profilePreferredValue;
    private JLabel profileRoomValue;

    private JLabel roomNumberValue;
    private JLabel roomTypeValue;
    private JLabel roomCapacityValue;
    private JLabel roomAvailableValue;
    private JLabel roomOccupantsValue;
    private UiTheme.PillLabel roomStatusPill;

    private JPanel activityPanel;
    private JComponent activityBody;
    private JButton activityToggle;

    private User currentUser;

    public DormEaseGUI(
        ArrayList<Student> students,
        LoginManager loginManager,
        RoomManager roomManager,
        WaitingListManager waitingList,
        TransferRequestManager transferManager,
        FileManager fileManager
    ) {

        super("DormEase - Room Assignment & Transfer System");

        this.students = students;
        this.loginManager = loginManager;
        this.roomManager = roomManager;
        this.waitingList = waitingList;
        this.transferManager = transferManager;
        this.fileManager = fileManager;
        this.originalOut = System.out;

        UiTheme.install();

        this.logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);

        System.setOut(new PrintStream(new GuiOutput(logArea), true));

        Rectangle screen = GraphicsEnvironment
            .getLocalGraphicsEnvironment()
            .getMaximumWindowBounds();

        setSize(
            Math.min(1180, Math.max(980, screen.width - 60)),
            Math.min(780, Math.max(680, screen.height - 60))
        );
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new SaveOnClose());

        buildUi();
        printStartupSummary();
    }

    // =====================================
    // UI CONSTRUCTION
    // =====================================

    private void buildUi() {

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.BACKGROUND);

        cards.setOpaque(false);
        cards.add(buildLoginPanel(), "login");
        cards.add(buildAdminPanel(), "admin");
        cards.add(buildStudentPanel(), "student");
        root.add(cards, BorderLayout.CENTER);

        activityPanel = buildActivityPanel();
        activityPanel.setVisible(false);
        root.add(activityPanel, BorderLayout.SOUTH);

        setContentPane(root);
        showCard("login");
    }

    private JPanel buildLoginPanel() {

        JPanel panel = new JPanel(new GridLayout(1, 2));
        panel.setBackground(UiTheme.BACKGROUND);
        panel.add(buildBrandPanel());
        panel.add(buildLoginFormPanel());
        return panel;
    }

    private JPanel buildBrandPanel() {

        UiTheme.GradientPanel panel = new UiTheme.GradientPanel(
            new BorderLayout(),
            UiTheme.NAVY,
            UiTheme.NAVY_LIGHT
        );
        panel.setBorder(new EmptyBorder(56, 52, 44, 52));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("DormEase");
        logo.setFont(UiTheme.font(Font.BOLD, 42));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel tagline = new JLabel("Room Assignment & Transfer System");
        tagline.setFont(UiTheme.font(Font.PLAIN, 16));
        tagline.setForeground(new Color(153, 246, 228));
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel intro = new JLabel("A cleaner way to manage dormitory operations.");
        intro.setFont(UiTheme.font(Font.PLAIN, 13));
        intro.setForeground(new Color(203, 213, 225));
        intro.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel featureOne = featureLabel("•  Smart room assignment");
        JLabel featureTwo = featureLabel("•  Automated waiting list");
        JLabel featureThree = featureLabel("•  Transfer request workflow");

        JLabel groupLabel = new JLabel("JAVA SWING  |  GROUP 4");
        groupLabel.setFont(UiTheme.font(Font.BOLD, 10));
        groupLabel.setForeground(UiTheme.GOLD);
        groupLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(Box.createVerticalGlue());
        content.add(logo);
        content.add(Box.createVerticalStrut(8));
        content.add(tagline);
        content.add(Box.createVerticalStrut(28));
        content.add(intro);
        content.add(Box.createVerticalStrut(30));
        content.add(featureOne);
        content.add(Box.createVerticalStrut(10));
        content.add(featureTwo);
        content.add(Box.createVerticalStrut(10));
        content.add(featureThree);
        content.add(Box.createVerticalGlue());
        content.add(groupLabel);

        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    private JLabel featureLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(UiTheme.font(Font.PLAIN, 14));
        label.setForeground(new Color(226, 232, 240));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JPanel buildLoginFormPanel() {

        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(UiTheme.BACKGROUND);
        right.setBorder(new EmptyBorder(40, 40, 40, 40));

        UiTheme.CardPanel card = UiTheme.card(new BorderLayout());
        card.setPreferredSize(new Dimension(430, 500));

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel welcome = new JLabel("Welcome back");
        welcome.setFont(UiTheme.font(Font.BOLD, 28));
        welcome.setForeground(UiTheme.NAVY);
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel instruction = UiTheme.subtitle(
            "Sign in to manage dormitory operations."
        );
        instruction.setAlignmentX(Component.LEFT_ALIGNMENT);

        usernameField = new JTextField();
        UiTheme.styleInput(usernameField);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        passwordField = new JPasswordField();
        UiTheme.styleInput(passwordField);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        passwordField.addActionListener(e -> login());

        loginMessage = new JLabel(" ");
        loginMessage.setFont(UiTheme.font(Font.BOLD, 12));
        loginMessage.setForeground(UiTheme.DANGER);
        loginMessage.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton loginButton = UiTheme.primaryButton("Sign In to DormEase");
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginButton.addActionListener(e -> login());

        JLabel hint = new JLabel(
            "<html>Default administrator: <b>admin</b> / <b>admin123</b><br>"
            + "Students use their registered username and password.</html>"
        );
        hint.setFont(UiTheme.font(Font.PLAIN, 11));
        hint.setForeground(UiTheme.MUTED);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(welcome);
        form.add(Box.createVerticalStrut(5));
        form.add(instruction);
        form.add(Box.createVerticalStrut(28));
        form.add(fieldLabel("Username"));
        form.add(Box.createVerticalStrut(6));
        form.add(usernameField);
        form.add(Box.createVerticalStrut(16));
        form.add(fieldLabel("Password"));
        form.add(Box.createVerticalStrut(6));
        form.add(passwordField);
        form.add(Box.createVerticalStrut(10));
        form.add(loginMessage);
        form.add(Box.createVerticalStrut(8));
        form.add(loginButton);
        form.add(Box.createVerticalStrut(18));
        form.add(hint);

        card.add(form, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        right.add(card, gbc);

        return right;
    }

    private JPanel buildTopBar(String roleText, boolean admin) {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiTheme.NAVY);
        header.setBorder(new EmptyBorder(14, 24, 14, 24));
        header.setPreferredSize(new Dimension(0, 76));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("DormEase");
        brand.setFont(UiTheme.font(Font.BOLD, 22));
        brand.setForeground(Color.WHITE);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel role = new JLabel(roleText);
        role.setFont(UiTheme.font(Font.PLAIN, 12));
        role.setForeground(new Color(148, 163, 184));
        role.setAlignmentX(Component.LEFT_ALIGNMENT);

        left.add(brand);
        left.add(Box.createVerticalStrut(2));
        left.add(role);

        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);

        JLabel userLabel = new JLabel("Signed in");
        userLabel.setFont(UiTheme.font(Font.BOLD, 13));
        userLabel.setForeground(Color.WHITE);

        JButton saveButton = UiTheme.secondaryButton("Save Now");
        saveButton.addActionListener(e -> {
            saveData();
            showInfo("All records were saved.");
        });

        JButton logoutButton = UiTheme.ghostButton(
            "Logout",
            new Color(203, 213, 225)
        );
        logoutButton.addActionListener(e -> logout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.insets = new Insets(0, 12, 0, 0);

        gbc.gridx = 0;
        right.add(userLabel, gbc);
        gbc.gridx = 1;
        right.add(saveButton, gbc);
        gbc.gridx = 2;
        right.add(logoutButton, gbc);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        if (admin) {
            adminUserLabel = userLabel;
        } else {
            studentUserLabel = userLabel;
        }

        return header;
    }

    private JPanel buildSidebar(
        String sectionTitle,
        String[] labels,
        String[] cardNames,
        boolean admin
    ) {

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(248, 250, 252));
        sidebar.setBorder(new EmptyBorder(24, 16, 20, 16));
        sidebar.setPreferredSize(new Dimension(220, 0));

        JLabel section = new JLabel(sectionTitle.toUpperCase());
        section.setFont(UiTheme.font(Font.BOLD, 10));
        section.setForeground(UiTheme.MUTED);
        section.setAlignmentX(Component.LEFT_ALIGNMENT);
        section.setBorder(new EmptyBorder(0, 8, 0, 0));

        sidebar.add(section);
        sidebar.add(Box.createVerticalStrut(14));

        for (int i = 0; i < labels.length; i++) {
            final String cardName = cardNames[i];
            UiTheme.NavButton button = new UiTheme.NavButton(labels[i]);
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.addActionListener(e -> {
                if (admin) {
                    showAdminCard(cardName);
                } else {
                    showStudentCard(cardName);
                }
            });

            sidebar.add(button);
            sidebar.add(Box.createVerticalStrut(4));

            if (admin) {
                adminNavButtons.add(button);
                adminNavCards.add(cardName);
            } else {
                studentNavButtons.add(button);
                studentNavCards.add(cardName);
            }
        }

        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("DormEase v1.0");
        footer.setFont(UiTheme.font(Font.PLAIN, 11));
        footer.setForeground(UiTheme.MUTED);
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        footer.setBorder(new EmptyBorder(0, 8, 0, 0));
        sidebar.add(footer);

        return sidebar;
    }

    private JPanel buildAdminPanel() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UiTheme.BACKGROUND);
        panel.add(buildTopBar("Administrator Workspace", true), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(UiTheme.BACKGROUND);
        body.add(
            buildSidebar("Admin Workspace", ADMIN_NAV_LABELS, ADMIN_NAV_CARDS, true),
            BorderLayout.WEST
        );

        adminContentLayout = new CardLayout();
        adminContentPanel = new JPanel(adminContentLayout);
        adminContentPanel.setBackground(UiTheme.BACKGROUND);
        adminContentPanel.setBorder(new EmptyBorder(24, 24, 18, 24));

        adminContentPanel.add(buildAdminOverview(), "overview");
        adminContentPanel.add(buildRoomsTab(), "rooms");
        adminContentPanel.add(buildStudentsTab(), "students");
        adminContentPanel.add(buildWaitingTab(), "waiting");
        adminContentPanel.add(buildRequestsTab(), "requests");

        body.add(adminContentPanel, BorderLayout.CENTER);
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildAdminOverview() {

        JPanel page = new JPanel(new BorderLayout(0, 20));
        page.setBackground(UiTheme.BACKGROUND);
        page.add(
            UiTheme.pageHeader(
                "Dashboard Overview",
                "Monitor room capacity, students, and transfer activity at a glance."
            ),
            BorderLayout.NORTH
        );

        JPanel stats = new JPanel(new GridLayout(1, 5, 12, 0));
        stats.setOpaque(false);

        totalRoomsCard = new UiTheme.KpiCard("Total Rooms", UiTheme.TEAL);
        availableBedsCard = new UiTheme.KpiCard("Available Beds", UiTheme.SUCCESS);
        studentsCard = new UiTheme.KpiCard("Students", UiTheme.INFO);
        waitingCard = new UiTheme.KpiCard("Waiting List", UiTheme.WARNING);
        pendingCard = new UiTheme.KpiCard("Pending Transfers", UiTheme.DANGER);

        stats.add(totalRoomsCard);
        stats.add(availableBedsCard);
        stats.add(studentsCard);
        stats.add(waitingCard);
        stats.add(pendingCard);

        JPanel quickGrid = new JPanel(new GridLayout(2, 2, 12, 12));
        quickGrid.setOpaque(false);

        JButton manageRooms = UiTheme.secondaryButton("Manage Rooms");
        manageRooms.addActionListener(e -> showAdminCard("rooms"));

        JButton registerStudent = UiTheme.secondaryButton("Register Student");
        registerStudent.addActionListener(e -> showAdminCard("students"));

        JButton processWaiting = UiTheme.secondaryButton("Process Waiting List");
        processWaiting.addActionListener(e -> showAdminCard("waiting"));

        JButton reviewTransfers = UiTheme.secondaryButton("Review Transfer Requests");
        reviewTransfers.addActionListener(e -> showAdminCard("requests"));

        quickGrid.add(manageRooms);
        quickGrid.add(registerStudent);
        quickGrid.add(processWaiting);
        quickGrid.add(reviewTransfers);

        JPanel quickContent = new JPanel(new BorderLayout(0, 16));
        quickContent.setOpaque(false);
        quickContent.add(quickGrid, BorderLayout.NORTH);

        JLabel tip = UiTheme.subtitle(
            "Tip: the sidebar keeps every admin screen one click away during the demo."
        );
        tip.setVerticalAlignment(SwingConstants.TOP);
        quickContent.add(tip, BorderLayout.CENTER);

        JPanel quickCard = UiTheme.sectionCard(
            "Quick Actions",
            "Jump straight to the most common administrative tasks.",
            quickContent
        );

        JPanel body = new JPanel(new BorderLayout(0, 20));
        body.setOpaque(false);
        body.add(stats, BorderLayout.NORTH);
        body.add(quickCard, BorderLayout.CENTER);

        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildRoomsTab() {

        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setBackground(UiTheme.BACKGROUND);
        page.add(
            UiTheme.pageHeader(
                "Rooms",
                "Add rooms, update capacity, and monitor availability."
            ),
            BorderLayout.NORTH
        );

        JPanel form = UiTheme.formPanel();
        GridBagConstraints gbc = baseConstraints();

        JTextField numberField = new JTextField(12);
        JComboBox<String> typeCombo = new JComboBox<>(ROOM_TYPES);
        JSpinner capacitySpinner =
            new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));

        UiTheme.styleInput(numberField);
        UiTheme.styleInput(typeCombo);
        UiTheme.styleInput(capacitySpinner);

        addFormPair(
            form, gbc, 0,
            "Room Number:", numberField,
            "Room Type:", typeCombo
        );
        addFormRow(form, gbc, 1, "Capacity:", capacitySpinner);

        JPanel formCard = UiTheme.sectionCard(
            "Add New Room",
            "New room types can immediately pull students from the waiting list.",
            form
        );
        formCard.setVisible(false);

        JButton newRoomButton = UiTheme.primaryButton("New Room");
        newRoomButton.addActionListener(e -> {
            boolean showForm = !formCard.isVisible();
            formCard.setVisible(showForm);
            newRoomButton.setText(showForm ? "Hide Form" : "New Room");

            if (showForm) {
                numberField.requestFocusInWindow();
            }

            page.revalidate();
            page.repaint();
        });

        JButton addButton = UiTheme.primaryButton("Add Room");
        addButton.addActionListener(e -> {
            String number = numberField.getText().trim();

            if (!ValidationUtils.isValidField(number)) {
                showError("Enter a valid room number.");
                return;
            }

            String type = (String) typeCombo.getSelectedItem();
            int capacity = (Integer) capacitySpinner.getValue();

            if (roomManager.addRoom(new Room(number, type, capacity))) {
                waitingList.processWaitingList(roomManager);
                numberField.setText("");
                saveData();
                formCard.setVisible(false);
                newRoomButton.setText("New Room");
                page.revalidate();
                page.repaint();
            }

            refreshRooms();
            refreshStudents();
            refreshWaitingList();
        });

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        form.add(addButton, gbc);

        roomModel = readOnlyModel(new String[]{
            "Room No", "Type", "Capacity", "Occupants",
            "Available Beds", "Status"
        });
        roomTable = new JTable(roomModel);
        roomTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UiTheme.styleTable(roomTable);
        roomTable.getColumnModel().getColumn(5).setCellRenderer(
            UiTheme.statusRenderer()
        );

        JPanel actions = UiTheme.actionRow();

        JButton editButton = UiTheme.secondaryButton("Edit Selected Room");
        editButton.addActionListener(e -> editSelectedRoom());

        JButton deleteButton = UiTheme.dangerButton("Delete Selected Room");
        deleteButton.addActionListener(e -> deleteSelectedRoom());

        actions.add(newRoomButton);
        actions.add(editButton);
        actions.add(deleteButton);

        JPanel tableBody = new JPanel(new BorderLayout());
        tableBody.setOpaque(false);
        tableBody.add(UiTheme.tableScroll(roomTable), BorderLayout.CENTER);

        JPanel tableCard = UiTheme.sectionCard(
            "Room Inventory",
            "All registered rooms and their current occupancy.",
            tableBody,
            actions
        );

        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setOpaque(false);
        content.add(formCard, BorderLayout.NORTH);
        content.add(tableCard, BorderLayout.CENTER);

        page.add(content, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildStudentsTab() {

        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setBackground(UiTheme.BACKGROUND);
        page.add(
            UiTheme.pageHeader(
                "Students",
                "Register students and manage room assignments."
            ),
            BorderLayout.NORTH
        );

        JPanel form = UiTheme.formPanel();
        GridBagConstraints gbc = baseConstraints();

        JTextField idField = new JTextField(12);
        JTextField nameField = new JTextField(16);
        JTextField usernameFieldNew = new JTextField(14);
        JPasswordField passwordFieldNew = new JPasswordField(14);
        JTextField courseField = new JTextField(12);
        JTextField yearField = new JTextField(12);
        JComboBox<String> typeCombo = new JComboBox<>(ROOM_TYPES);

        UiTheme.styleInput(idField);
        UiTheme.styleInput(nameField);
        UiTheme.styleInput(usernameFieldNew);
        UiTheme.styleInput(passwordFieldNew);
        UiTheme.styleInput(courseField);
        UiTheme.styleInput(yearField);
        UiTheme.styleInput(typeCombo);

        addFormPair(
            form, gbc, 0,
            "Student ID:", idField,
            "Full Name:", nameField
        );
        addFormPair(
            form, gbc, 1,
            "Username:", usernameFieldNew,
            "Password:", passwordFieldNew
        );
        addFormPair(
            form, gbc, 2,
            "Course:", courseField,
            "Year Level:", yearField
        );
        addFormRow(form, gbc, 3, "Preferred Room Type:", typeCombo);

        JPanel formCard = UiTheme.sectionCard(
            "Register New Student",
            "Assign a room automatically, or place the student on the waiting list.",
            form
        );
        formCard.setVisible(false);

        JButton newStudentButton = UiTheme.primaryButton("New Student");
        newStudentButton.addActionListener(e -> {
            boolean showForm = !formCard.isVisible();
            formCard.setVisible(showForm);
            newStudentButton.setText(showForm ? "Hide Form" : "New Student");

            if (showForm) {
                idField.requestFocusInWindow();
            }

            page.revalidate();
            page.repaint();
        });

        JButton registerButton = UiTheme.primaryButton("Create Student");
        registerButton.addActionListener(e -> {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String username = usernameFieldNew.getText().trim();
            String password = new String(passwordFieldNew.getPassword());
            String course = courseField.getText().trim();
            String year = yearField.getText().trim();
            String type = (String) typeCombo.getSelectedItem();

            if (!ValidationUtils.isValidField(id) ||
                !ValidationUtils.isValidField(name) ||
                !ValidationUtils.isValidField(username) ||
                !ValidationUtils.isValidField(password) ||
                !ValidationUtils.isValidField(course) ||
                !ValidationUtils.isValidField(year) ||
                type == null) {

                showError("Please complete all fields with valid values.");
                return;
            }

            if (findStudentById(id) != null) {
                showError("That student ID already exists.");
                return;
            }

            if (loginManager.usernameExists(username)) {
                showError("That username already exists.");
                return;
            }

            Student student = new Student(
                id, name, username, password, course, year, type
            );

            if (!loginManager.addUser(student)) {
                showError("The student login could not be created.");
                return;
            }

            students.add(student);

            if (!roomManager.assignRoom(student)) {
                waitingList.addToWaitingList(student);
            }

            idField.setText("");
            nameField.setText("");
            usernameFieldNew.setText("");
            passwordFieldNew.setText("");
            courseField.setText("");
            yearField.setText("");

            saveData();
            formCard.setVisible(false);
            newStudentButton.setText("New Student");
            page.revalidate();
            page.repaint();
            refreshStudents();
            refreshRooms();
            refreshWaitingList();
        });

        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        form.add(registerButton, gbc);

        studentModel = readOnlyModel(new String[]{
            "Student ID", "Name", "Username", "Course", "Year Level",
            "Preferred", "Assigned Room"
        });
        studentTable = new JTable(studentModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UiTheme.styleTable(studentTable);

        JPanel actions = UiTheme.actionRow();

        JButton autoButton = UiTheme.secondaryButton("Auto Assign");
        autoButton.addActionListener(e -> autoAssignSelectedStudent());

        JButton manualButton = UiTheme.secondaryButton("Manual Assign");
        manualButton.addActionListener(e -> manuallyAssignSelectedStudent());

        JButton editButton = UiTheme.secondaryButton("Edit Selected");
        editButton.addActionListener(e -> editSelectedStudent());

        JButton deleteButton = UiTheme.dangerButton("Delete Selected");
        deleteButton.addActionListener(e -> deleteSelectedStudent());

        actions.add(newStudentButton);
        actions.add(autoButton);
        actions.add(manualButton);
        actions.add(editButton);
        actions.add(deleteButton);

        JPanel tableBody = new JPanel(new BorderLayout());
        tableBody.setOpaque(false);
        tableBody.add(UiTheme.tableScroll(studentTable), BorderLayout.CENTER);

        JPanel tableCard = UiTheme.sectionCard(
            "Student Records",
            "Selected students can be assigned, edited, or removed.",
            tableBody,
            actions
        );

        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setOpaque(false);
        content.add(formCard, BorderLayout.NORTH);
        content.add(tableCard, BorderLayout.CENTER);

        page.add(content, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildWaitingTab() {

        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setBackground(UiTheme.BACKGROUND);
        page.add(
            UiTheme.pageHeader(
                "Waiting List",
                "Students are processed in first-in, first-out order."
            ),
            BorderLayout.NORTH
        );

        waitingModel = readOnlyModel(new String[]{
            "#", "Student ID", "Name", "Preferred Room Type"
        });
        waitingTable = new JTable(waitingModel);
        waitingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UiTheme.styleTable(waitingTable);

        JPanel actions = UiTheme.actionRow();

        JButton processButton = UiTheme.primaryButton("Process Waiting List");
        processButton.addActionListener(e -> {
            waitingList.processWaitingList(roomManager);
            saveData();
            refreshRooms();
            refreshStudents();
            refreshWaitingList();
        });

        JButton removeButton = UiTheme.dangerButton("Remove Selected");
        removeButton.addActionListener(e -> {
            Student student = selectedWaitingStudent();

            if (student == null) {
                showError("Select a student from the waiting list.");
                return;
            }

            waitingList.removeFromWaitingList(student);
            saveData();
            refreshWaitingList();
        });

        actions.add(processButton);
        actions.add(removeButton);

        JPanel tableBody = new JPanel(new BorderLayout());
        tableBody.setOpaque(false);
        tableBody.add(UiTheme.tableScroll(waitingTable), BorderLayout.CENTER);

        JPanel tableCard = UiTheme.sectionCard(
            "Waiting Students",
            "Process the queue when beds become available.",
            tableBody,
            actions
        );

        page.add(tableCard, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildRequestsTab() {

        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setBackground(UiTheme.BACKGROUND);
        page.add(
            UiTheme.pageHeader(
                "Transfer Requests",
                "Review pending transfers and keep a clear record of decisions."
            ),
            BorderLayout.NORTH
        );

        showAllRequestsCheck = new JCheckBox("Show all requests");
        showAllRequestsCheck.setOpaque(false);
        showAllRequestsCheck.setFont(UiTheme.font(Font.PLAIN, 13));
        showAllRequestsCheck.setForeground(UiTheme.TEXT);
        showAllRequestsCheck.addActionListener(e -> refreshRequests());

        JPanel filter = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        filter.setOpaque(false);
        filter.add(showAllRequestsCheck);

        requestModel = readOnlyModel(new String[]{
            "#", "Student ID", "Student", "Current Room",
            "Requested Type", "Reason", "Status"
        });
        requestTable = new JTable(requestModel);
        requestTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UiTheme.styleTable(requestTable);
        requestTable.getColumnModel().getColumn(6).setCellRenderer(
            UiTheme.statusRenderer()
        );

        JPanel tableBody = new JPanel(new BorderLayout(0, 10));
        tableBody.setOpaque(false);
        tableBody.add(filter, BorderLayout.NORTH);
        tableBody.add(UiTheme.tableScroll(requestTable), BorderLayout.CENTER);

        JPanel actions = UiTheme.actionRow();

        JButton approveButton = UiTheme.successButton("Approve Selected");
        approveButton.addActionListener(e -> reviewSelectedRequest(true));

        JButton rejectButton = UiTheme.dangerButton("Reject Selected");
        rejectButton.addActionListener(e -> reviewSelectedRequest(false));

        actions.add(approveButton);
        actions.add(rejectButton);

        JPanel tableCard = UiTheme.sectionCard(
            "Request Queue",
            "Pending requests are shown by default.",
            tableBody,
            actions
        );

        page.add(tableCard, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildStudentPanel() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UiTheme.BACKGROUND);
        panel.add(buildTopBar("Student Portal", false), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(UiTheme.BACKGROUND);
        body.add(
            buildSidebar(
                "Student Portal",
                STUDENT_NAV_LABELS,
                STUDENT_NAV_CARDS,
                false
            ),
            BorderLayout.WEST
        );

        studentContentLayout = new CardLayout();
        studentContentPanel = new JPanel(studentContentLayout);
        studentContentPanel.setBackground(UiTheme.BACKGROUND);
        studentContentPanel.setBorder(new EmptyBorder(24, 24, 18, 24));

        studentContentPanel.add(buildProfileTab(), "profile");
        studentContentPanel.add(buildMyRoomTab(), "room");
        studentContentPanel.add(buildTransferTab(), "transfer");
        studentContentPanel.add(buildMyRequestsTab(), "requests");

        body.add(studentContentPanel, BorderLayout.CENTER);
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildProfileTab() {

        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setBackground(UiTheme.BACKGROUND);
        page.add(
            UiTheme.pageHeader(
                "My Profile",
                "Review your student information and current housing status."
            ),
            BorderLayout.NORTH
        );

        JPanel content = new JPanel(new BorderLayout(0, 18));
        content.setOpaque(false);

        UiTheme.CardPanel headerCard = UiTheme.card(new BorderLayout(18, 0));

        profileAvatar = new UiTheme.Avatar();
        profileAvatar.setText("--");

        JPanel identity = new JPanel();
        identity.setOpaque(false);
        identity.setLayout(new BoxLayout(identity, BoxLayout.Y_AXIS));

        profileNameValue = valueLabel(" ");
        profileNameValue.setFont(UiTheme.font(Font.BOLD, 24));

        profileIdValue = UiTheme.subtitle(" ");
        profileIdValue.setAlignmentX(Component.LEFT_ALIGNMENT);
        profileNameValue.setAlignmentX(Component.LEFT_ALIGNMENT);

        UiTheme.PillLabel rolePill = UiTheme.pill("STUDENT");
        rolePill.setColors(UiTheme.INFO_SOFT, UiTheme.INFO);
        rolePill.setAlignmentX(Component.LEFT_ALIGNMENT);

        identity.add(profileNameValue);
        identity.add(Box.createVerticalStrut(4));
        identity.add(profileIdValue);
        identity.add(Box.createVerticalStrut(10));
        identity.add(rolePill);

        headerCard.add(profileAvatar, BorderLayout.WEST);
        headerCard.add(identity, BorderLayout.CENTER);

        JPanel details = UiTheme.formPanel();
        GridBagConstraints gbc = baseConstraints();

        profileUsernameValue = valueLabel(" ");
        profileCourseValue = valueLabel(" ");
        profileYearValue = valueLabel(" ");
        profilePreferredValue = valueLabel(" ");
        profileRoomValue = valueLabel(" ");

        addInfoPair(
            details, gbc, 0,
            "Username", profileUsernameValue,
            "Course", profileCourseValue
        );
        addInfoPair(
            details, gbc, 1,
            "Year Level", profileYearValue,
            "Preferred Room Type", profilePreferredValue
        );
        addInfoPair(
            details, gbc, 2,
            "Assigned Room", profileRoomValue,
            "", null
        );

        JPanel detailsCard = UiTheme.sectionCard(
            "Student Details",
            "Your registered account and housing information.",
            details
        );

        content.add(headerCard, BorderLayout.NORTH);
        content.add(detailsCard, BorderLayout.CENTER);

        page.add(content, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildMyRoomTab() {

        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setBackground(UiTheme.BACKGROUND);
        page.add(
            UiTheme.pageHeader(
                "My Room",
                "Your current room assignment and occupant details."
            ),
            BorderLayout.NORTH
        );

        UiTheme.CardPanel roomCard = UiTheme.card(new BorderLayout(0, 18));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel roomIdentity = new JPanel();
        roomIdentity.setOpaque(false);
        roomIdentity.setLayout(new BoxLayout(roomIdentity, BoxLayout.Y_AXIS));

        JLabel roomCaption = UiTheme.subtitle("ASSIGNED ROOM");
        roomCaption.setFont(UiTheme.font(Font.BOLD, 10));
        roomCaption.setAlignmentX(Component.LEFT_ALIGNMENT);

        roomNumberValue = valueLabel("—");
        roomNumberValue.setFont(UiTheme.font(Font.BOLD, 34));
        roomNumberValue.setAlignmentX(Component.LEFT_ALIGNMENT);

        roomIdentity.add(roomCaption);
        roomIdentity.add(Box.createVerticalStrut(2));
        roomIdentity.add(roomNumberValue);

        roomStatusPill = UiTheme.pill("Not Assigned");
        roomStatusPill.setColors(UiTheme.INFO_SOFT, UiTheme.INFO);

        JPanel statusWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        statusWrap.setOpaque(false);
        statusWrap.add(roomStatusPill);

        header.add(roomIdentity, BorderLayout.WEST);
        header.add(statusWrap, BorderLayout.EAST);

        JPanel details = UiTheme.formPanel();
        GridBagConstraints gbc = baseConstraints();

        roomTypeValue = valueLabel("—");
        roomCapacityValue = valueLabel("—");
        roomAvailableValue = valueLabel("—");
        roomOccupantsValue = valueLabel("—");

        addInfoPair(
            details, gbc, 0,
            "Room Type", roomTypeValue,
            "Capacity", roomCapacityValue
        );
        addInfoPair(
            details, gbc, 1,
            "Available Beds", roomAvailableValue,
            "Occupants", roomOccupantsValue
        );

        roomCard.add(header, BorderLayout.NORTH);
        roomCard.add(details, BorderLayout.CENTER);

        page.add(roomCard, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildTransferTab() {

        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setBackground(UiTheme.BACKGROUND);
        page.add(
            UiTheme.pageHeader(
                "Submit Transfer Request",
                "Request a room change and track the result in My Requests."
            ),
            BorderLayout.NORTH
        );

        JPanel form = UiTheme.formPanel();
        GridBagConstraints gbc = baseConstraints();

        transferTypeCombo = new JComboBox<>(ROOM_TYPES);
        transferReasonField = new JTextField(30);
        UiTheme.styleInput(transferTypeCombo);
        UiTheme.styleInput(transferReasonField);

        addFormRow(form, gbc, 0, "Preferred Room Type:", transferTypeCombo);
        addFormRow(form, gbc, 1, "Reason for Transfer:", transferReasonField);

        JButton submitButton = UiTheme.primaryButton("Submit Transfer Request");
        submitButton.addActionListener(e -> submitTransferRequest());

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        form.add(submitButton, gbc);

        JLabel note = UiTheme.subtitle(
            "The administrator reviews each request. Approval needs an available "
            + "room of the requested type."
        );
        note.setBorder(new EmptyBorder(8, 0, 0, 0));
        gbc.gridx = 1;
        gbc.gridy = 3;
        form.add(note, gbc);

        JPanel formCard = UiTheme.sectionCard(
            "Transfer Details",
            "Choose your preferred room type and explain the reason.",
            form
        );

        JPanel steps = new JPanel();
        steps.setOpaque(false);
        steps.setLayout(new BoxLayout(steps, BoxLayout.Y_AXIS));

        steps.add(stepLabel("1", "Choose your preferred room type."));
        steps.add(Box.createVerticalStrut(12));
        steps.add(stepLabel("2", "Add a short reason for the transfer."));
        steps.add(Box.createVerticalStrut(12));
        steps.add(stepLabel("3", "Wait for administrator review."));
        steps.add(Box.createVerticalStrut(12));
        steps.add(stepLabel("4", "Approval depends on exact room availability."));

        JPanel infoCard = UiTheme.sectionCard(
            "How It Works",
            "A simple workflow keeps every request traceable.",
            steps
        );

        JPanel content = new JPanel(new GridLayout(1, 2, 18, 0));
        content.setOpaque(false);
        content.add(formCard);
        content.add(infoCard);

        page.add(content, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildMyRequestsTab() {

        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setBackground(UiTheme.BACKGROUND);
        page.add(
            UiTheme.pageHeader(
                "My Requests",
                "Track every transfer request you have submitted."
            ),
            BorderLayout.NORTH
        );

        myRequestModel = readOnlyModel(new String[]{
            "#", "Requested Type", "Reason", "Status", "Current Room"
        });
        myRequestTable = new JTable(myRequestModel);
        UiTheme.styleTable(myRequestTable);
        myRequestTable.getColumnModel().getColumn(3).setCellRenderer(
            UiTheme.statusRenderer()
        );

        JPanel tableBody = new JPanel(new BorderLayout());
        tableBody.setOpaque(false);
        tableBody.add(UiTheme.tableScroll(myRequestTable), BorderLayout.CENTER);

        JPanel tableCard = UiTheme.sectionCard(
            "Request History",
            "Statuses update automatically after administrator review.",
            tableBody
        );

        page.add(tableCard, BorderLayout.CENTER);
        return page;
    }

    private JLabel stepLabel(String number, String text) {

        JLabel label = new JLabel(
            "<html><b style='color:#0d9488'>" + number + ".</b>&nbsp; "
            + text + "</html>"
        );
        label.setFont(UiTheme.font(Font.PLAIN, 13));
        label.setForeground(UiTheme.TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JPanel buildActivityPanel() {

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UiTheme.BACKGROUND);
        wrapper.setBorder(new EmptyBorder(0, 20, 16, 20));
        wrapper.setPreferredSize(new Dimension(0, 58));

        UiTheme.CardPanel card = new UiTheme.CardPanel(
            new BorderLayout(0, 8),
            UiTheme.NAVY,
            UiTheme.NAVY,
            16
        );
        card.setBorder(new EmptyBorder(10, 16, 12, 16));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Activity Log");
        title.setFont(UiTheme.font(Font.BOLD, 13));
        title.setForeground(Color.WHITE);

        activityToggle = UiTheme.ghostButton(
            "Show",
            new Color(203, 213, 225)
        );
        activityToggle.addActionListener(e -> toggleActivityLog());

        header.add(title, BorderLayout.WEST);
        header.add(activityToggle, BorderLayout.EAST);

        logArea.setBackground(new Color(8, 22, 40));
        logArea.setForeground(new Color(203, 213, 225));
        logArea.setCaretColor(Color.WHITE);
        logArea.setFont(new java.awt.Font("Consolas", Font.PLAIN, 12));
        logArea.setBorder(new EmptyBorder(6, 8, 6, 8));

        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(new Color(8, 22, 40));
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        activityBody = scroll;
        activityBody.setVisible(false);

        card.add(header, BorderLayout.NORTH);
        card.add(activityBody, BorderLayout.CENTER);
        wrapper.add(card, BorderLayout.CENTER);

        return wrapper;
    }

    private void toggleActivityLog() {

        boolean visible = activityBody.isVisible();
        activityBody.setVisible(!visible);
        activityToggle.setText(visible ? "Show" : "Hide");
        activityPanel.setPreferredSize(
            new Dimension(0, visible ? 58 : 158)
        );
        activityPanel.revalidate();
        activityPanel.repaint();
    }

    // =====================================
    // ACTIONS
    // =====================================

    private void login() {

        String username = ValidationUtils.trimToNull(usernameField.getText());
        String password = new String(passwordField.getPassword());

        if (username == null || ValidationUtils.isBlank(password)) {
            loginMessage.setText("Username and password are required.");
            return;
        }

        User user = loginManager.authenticate(username, password);

        if (user == null) {
            loginMessage.setText("Invalid username or password.");
            return;
        }

        currentUser = user;
        loginMessage.setText(" ");
        passwordField.setText("");
        updateHeaderLabels();

        System.out.println("\nLogin successful!");
        System.out.println("Welcome, " + user.getRole() + " " + user.getName());

        if (user instanceof Administrator) {
            refreshAllAdmin();
            showAdminCard("overview");
            showCard("admin");
        } else if (user instanceof Student) {
            setCurrentStudent((Student) user);
            showStudentCard("profile");
            showCard("student");
        }
    }

    private void logout() {

        saveData();
        currentUser = null;
        usernameField.setText("");
        passwordField.setText("");
        loginMessage.setText(" ");
        System.out.println("\nUser logged out. Data saved.");
        showCard("login");
    }

    private void submitTransferRequest() {

        Student student = currentStudent();

        if (student == null) {
            showError("No student is logged in.");
            return;
        }

        String type = (String) transferTypeCombo.getSelectedItem();
        String reason = transferReasonField.getText();

        transferManager.submitRequest(student, type, reason);
        transferReasonField.setText("");

        saveData();
        refreshMyRequests();
        refreshStudentView(student);
        refreshRequests();
    }

    private void editSelectedRoom() {

        Room room = selectedRoom();

        if (room == null) {
            showError("Select a room to edit.");
            return;
        }

        String type = (String) JOptionPane.showInputDialog(
            this,
            "Room type:",
            "Edit Room",
            JOptionPane.QUESTION_MESSAGE,
            null,
            ROOM_TYPES,
            room.getRoomType()
        );

        if (type == null) {
            return;
        }

        Integer capacity = ValidationUtils.parseInt(
            JOptionPane.showInputDialog(
                this,
                "Capacity:",
                room.getCapacity()
            )
        );

        if (capacity == null) {
            showError("Enter a valid capacity.");
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
            this,
            "Should this room be available?",
            "Edit Room",
            JOptionPane.YES_NO_OPTION
        );

        boolean available = answer == JOptionPane.YES_OPTION;

        if (roomManager.editRoom(room.getRoomNumber(), type, capacity, available)) {
            saveData();
        }

        refreshRooms();
        refreshStudents();
        refreshWaitingList();
    }

    private void deleteSelectedRoom() {

        Room room = selectedRoom();

        if (room == null) {
            showError("Select a room to delete.");
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
            this,
            "Delete room " + room.getRoomNumber() + "?",
            "Delete Room",
            JOptionPane.YES_NO_OPTION
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        if (roomManager.deleteRoom(room.getRoomNumber())) {
            saveData();
        }

        refreshRooms();
        refreshStudents();
    }

    private void autoAssignSelectedStudent() {

        Student student = selectedStudent();

        if (student == null) {
            showError("Select a student to assign.");
            return;
        }

        if (roomManager.assignRoom(student)) {
            waitingList.removeFromWaitingList(student);
            saveData();
        }

        refreshStudents();
        refreshRooms();
        refreshWaitingList();
        refreshRequests();
        refreshStudentView(student);
    }

    private void manuallyAssignSelectedStudent() {

        Student student = selectedStudent();

        if (student == null) {
            showError("Select a student to assign.");
            return;
        }

        ArrayList<String> availableRooms = new ArrayList<>();

        for (Room room : roomManager.getRooms()) {
            if (room.isAvailable()) {
                availableRooms.add(room.getRoomNumber());
            }
        }

        if (availableRooms.isEmpty()) {
            showError("There are no available rooms.");
            return;
        }

        String roomNumber = (String) JOptionPane.showInputDialog(
            this,
            "Choose an available room:",
            "Manual Assignment",
            JOptionPane.QUESTION_MESSAGE,
            null,
            availableRooms.toArray(new String[0]),
            null
        );

        if (roomNumber == null) {
            return;
        }

        if (roomManager.manuallyAssignRoom(student, roomNumber)) {
            waitingList.removeFromWaitingList(student);
            saveData();
        }

        refreshStudents();
        refreshRooms();
        refreshWaitingList();
        refreshStudentView(student);
    }

    private void editSelectedStudent() {

        Student student = selectedStudent();

        if (student == null) {
            showError("Select a student to edit.");
            return;
        }

        String name = prompt("New full name:", student.getName());
        if (name == null) return;

        String username = prompt("New username:", student.getUsername());
        if (username == null) return;

        String course = prompt("New course:", student.getCourse());
        if (course == null) return;

        String year = prompt("New year level:", student.getYearLevel());
        if (year == null) return;

        String type = (String) JOptionPane.showInputDialog(
            this,
            "New preferred room type:",
            "Edit Student",
            JOptionPane.QUESTION_MESSAGE,
            null,
            ROOM_TYPES,
            student.getPreferredRoomType()
        );

        if (type == null) {
            return;
        }

        if (!ValidationUtils.isValidField(name) ||
            !ValidationUtils.isValidField(username) ||
            !ValidationUtils.isValidField(course) ||
            !ValidationUtils.isValidField(year)) {

            showError("Please enter valid information.");
            return;
        }

        if (!username.equalsIgnoreCase(student.getUsername()) &&
            loginManager.usernameExists(username)) {

            showError("That username already exists.");
            return;
        }

        student.setName(name);
        student.setUsername(username);
        student.setCourse(course);
        student.setYearLevel(year);
        student.setPreferredRoomType(type);

        System.out.println("Student record updated: " + student.getUserId());
        saveData();
        refreshStudents();
        refreshStudentView(student);
    }

    private void deleteSelectedStudent() {

        Student student = selectedStudent();

        if (student == null) {
            showError("Select a student to delete.");
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
            this,
            "Delete " + student.getName() + " (" + student.getUserId() + ")?",
            "Delete Student",
            JOptionPane.YES_NO_OPTION
        );

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        if (!roomManager.removeStudentFromRoom(student)) {
            showError("Deletion cancelled because the room could not be updated.");
            return;
        }

        waitingList.removeFromWaitingList(student);
        transferManager.removeStudentRequests(student);
        loginManager.removeUser(student);
        students.remove(student);

        System.out.println("\nStudent deleted successfully!");
        waitingList.processWaitingList(roomManager);
        saveData();

        refreshStudents();
        refreshRooms();
        refreshWaitingList();
        refreshRequests();

        if (currentUser == student) {
            logout();
        }
    }

    private void reviewSelectedRequest(boolean approve) {

        int row = requestTable.getSelectedRow();

        if (row < 0 || row >= visibleRequestIndices.size()) {
            showError("Select a transfer request.");
            return;
        }

        int requestIndex = visibleRequestIndices.get(row);
        transferManager.reviewRequest(requestIndex, approve, roomManager);

        if (approve) {
            waitingList.processWaitingList(roomManager);
        }

        saveData();

        refreshRequests();
        refreshStudents();
        refreshRooms();
        refreshWaitingList();
        refreshMyRequests();

        Student student = currentStudent();
        if (student != null) {
            refreshStudentView(student);
        }
    }

    // =====================================
    // TABLE REFRESH
    // =====================================

    private void refreshAllAdmin() {
        refreshRooms();
        refreshStudents();
        refreshWaitingList();
        refreshRequests();
        refreshDashboardStats();
    }

    private void refreshRooms() {

        roomModel.setRowCount(0);

        for (Room room : roomManager.getRooms()) {
            roomModel.addRow(new Object[]{
                room.getRoomNumber(),
                room.getRoomType(),
                room.getCapacity(),
                room.getOccupants().size(),
                room.getAvailableBeds(),
                room.isAvailable() ? "Available" : "Full / Unavailable"
            });
        }

        refreshDashboardStats();
    }

    private void refreshStudents() {

        studentModel.setRowCount(0);

        for (Student student : students) {
            studentModel.addRow(new Object[]{
                student.getUserId(),
                student.getName(),
                student.getUsername(),
                student.getCourse(),
                student.getYearLevel(),
                student.getPreferredRoomType(),
                student.getAssignedRoom()
            });
        }

        refreshDashboardStats();
    }

    private void refreshWaitingList() {

        waitingModel.setRowCount(0);

        int position = 1;

        for (Student student : waitingList.getWaitingStudents()) {
            waitingModel.addRow(new Object[]{
                position++,
                student.getUserId(),
                student.getName(),
                student.getPreferredRoomType()
            });
        }

        refreshDashboardStats();
    }

    private void refreshRequests() {

        requestModel.setRowCount(0);
        visibleRequestIndices.clear();

        boolean showAll = showAllRequestsCheck != null &&
            showAllRequestsCheck.isSelected();

        for (int i = 0; i < transferManager.getRequestCount(); i++) {

            TransferRequest request = transferManager.getRequests().get(i);

            if (!showAll && !"Pending".equalsIgnoreCase(request.getStatus())) {
                continue;
            }

            visibleRequestIndices.add(i);
            Student student = request.getStudent();

            requestModel.addRow(new Object[]{
                i + 1,
                student == null ? "" : student.getUserId(),
                student == null ? "" : student.getName(),
                student == null ? "" : student.getAssignedRoom(),
                request.getPreferredRoomType(),
                request.getReason(),
                request.getStatus()
            });
        }

        refreshDashboardStats();
    }

    private void refreshMyRequests() {

        myRequestModel.setRowCount(0);

        Student student = currentStudent();

        if (student == null) {
            return;
        }

        int number = 1;

        for (TransferRequest request : transferManager.getRequests()) {
            Student owner = request.getStudent();

            if (owner == null ||
                !owner.getUserId().equalsIgnoreCase(student.getUserId())) {
                continue;
            }

            myRequestModel.addRow(new Object[]{
                number++,
                request.getPreferredRoomType(),
                request.getReason(),
                request.getStatus(),
                owner.getAssignedRoom()
            });
        }
    }

    private void refreshDashboardStats() {

        if (totalRoomsCard == null) {
            return;
        }

        int totalRooms = roomManager.getRooms().size();
        int availableBeds = 0;

        for (Room room : roomManager.getRooms()) {
            availableBeds += room.getAvailableBeds();
        }

        int waiting = waitingList.getWaitingStudents().size();
        int pending = 0;

        for (TransferRequest request : transferManager.getRequests()) {
            if ("Pending".equalsIgnoreCase(request.getStatus())) {
                pending++;
            }
        }

        totalRoomsCard.setValue(String.valueOf(totalRooms));
        availableBedsCard.setValue(String.valueOf(availableBeds));
        studentsCard.setValue(String.valueOf(students.size()));
        waitingCard.setValue(String.valueOf(waiting));
        pendingCard.setValue(String.valueOf(pending));
    }

    private void setCurrentStudent(Student student) {
        currentUser = student;
        refreshStudentView(student);
    }

    private void refreshStudentView(Student student) {

        if (student == null) {
            return;
        }

        profileNameValue.setText(student.getName());
        profileAvatar.setText(initials(student.getName()));
        profileIdValue.setText("Student ID: " + student.getUserId());
        profileUsernameValue.setText(student.getUsername());
        profileCourseValue.setText(student.getCourse());
        profileYearValue.setText(student.getYearLevel());
        profilePreferredValue.setText(student.getPreferredRoomType());
        profileRoomValue.setText(student.getAssignedRoom());

        Room room = roomManager.findRoom(student.getAssignedRoom());

        if (room == null) {
            roomNumberValue.setText("Not assigned");
            roomTypeValue.setText("—");
            roomCapacityValue.setText("—");
            roomAvailableValue.setText("—");
            roomOccupantsValue.setText("—");
            roomStatusPill.setText("Not Assigned");
            roomStatusPill.setColors(UiTheme.INFO_SOFT, UiTheme.INFO);
        } else {
            roomNumberValue.setText("Room " + room.getRoomNumber());
            roomTypeValue.setText(room.getRoomType());
            roomCapacityValue.setText(String.valueOf(room.getCapacity()));
            roomAvailableValue.setText(String.valueOf(room.getAvailableBeds()));

            StringBuilder occupants = new StringBuilder();
            for (Student occupant : room.getOccupants()) {
                if (occupants.length() > 0) {
                    occupants.append(", ");
                }
                occupants.append(occupant.getName());
            }

            roomOccupantsValue.setText(
                occupants.length() == 0 ? "No occupants yet" : occupants.toString()
            );

            boolean available = room.isAvailable();
            roomStatusPill.setText(available ? "Available" : "Full / Unavailable");
            roomStatusPill.setColors(
                available ? UiTheme.SUCCESS_SOFT : UiTheme.DANGER_SOFT,
                available ? UiTheme.SUCCESS_DARK : UiTheme.DANGER_DARK
            );
        }

        refreshMyRequests();
    }

    // =====================================
    // HELPERS
    // =====================================

    private void printStartupSummary() {

        System.out.println("======================================");
        System.out.println("       DORMEASE GUI READY");
        System.out.println("======================================");
        System.out.println("Default administrator: admin / admin123");
    }

    private Student currentStudent() {
        return currentUser instanceof Student ? (Student) currentUser : null;
    }

    private Student selectedStudent() {

        int row = studentTable.getSelectedRow();

        if (row < 0 || row >= students.size()) {
            return null;
        }

        return students.get(row);
    }

    private Room selectedRoom() {

        int row = roomTable.getSelectedRow();

        if (row < 0 || row >= roomManager.getRooms().size()) {
            return null;
        }

        return roomManager.getRooms().get(row);
    }

    private Student selectedWaitingStudent() {

        int row = waitingTable.getSelectedRow();

        if (row < 0) {
            return null;
        }

        Student[] waiting = waitingList.getWaitingStudents().toArray(new Student[0]);
        return row < waiting.length ? waiting[row] : null;
    }

    private Student findStudentById(String id) {

        if (ValidationUtils.isBlank(id)) {
            return null;
        }

        for (Student student : students) {
            if (student.getUserId().equalsIgnoreCase(id.trim())) {
                return student;
            }
        }

        return null;
    }

    private String prompt(String message, String initial) {
        return JOptionPane.showInputDialog(this, message, initial);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
            this, message, "DormEase", JOptionPane.ERROR_MESSAGE
        );
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(
            this, message, "DormEase", JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void saveData() {
        fileManager.saveData(
            students,
            roomManager,
            transferManager,
            waitingList
        );
    }

    private void showCard(String name) {
        CardLayout layout = (CardLayout) cards.getLayout();
        layout.show(cards, name);

        if (activityPanel != null) {
            activityPanel.setVisible(!"login".equals(name));
        }

        revalidate();
        repaint();
    }

    private void showAdminCard(String name) {
        adminContentLayout.show(adminContentPanel, name);

        for (int i = 0; i < adminNavButtons.size(); i++) {
            adminNavButtons.get(i).setActive(
                adminNavCards.get(i).equals(name)
            );
        }
    }

    private void showStudentCard(String name) {
        studentContentLayout.show(studentContentPanel, name);

        for (int i = 0; i < studentNavButtons.size(); i++) {
            studentNavButtons.get(i).setActive(
                studentNavCards.get(i).equals(name)
            );
        }
    }

    private void updateHeaderLabels() {

        if (adminUserLabel != null) {
            adminUserLabel.setText(
                currentUser instanceof Administrator
                    ? "Dormitory Admin"
                    : "Administrator"
            );
        }

        if (studentUserLabel != null) {
            studentUserLabel.setText(
                currentUser instanceof Student
                    ? currentUser.getName()
                    : "Student"
            );
        }
    }

    private GridBagConstraints baseConstraints() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    private void addFormRow(
        JPanel panel,
        GridBagConstraints gbc,
        int row,
        String label,
        JComponent field
    ) {

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(fieldLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, gbc);
    }

    private void addFormPair(
        JPanel panel,
        GridBagConstraints gbc,
        int row,
        String leftLabel,
        JComponent leftField,
        String rightLabel,
        JComponent rightField
    ) {

        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(fieldLabel(leftLabel), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.5;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(leftField, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(fieldLabel(rightLabel), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.5;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(rightField, gbc);
    }

    private void addInfoPair(
        JPanel panel,
        GridBagConstraints gbc,
        int row,
        String leftLabel,
        JLabel leftValue,
        String rightLabel,
        JLabel rightValue
    ) {

        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(fieldLabel(leftLabel), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.5;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(leftValue, gbc);

        if (rightLabel != null && !rightLabel.isEmpty() && rightValue != null) {
            gbc.gridx = 2;
            gbc.weightx = 0;
            gbc.fill = GridBagConstraints.NONE;
            panel.add(fieldLabel(rightLabel), gbc);

            gbc.gridx = 3;
            gbc.weightx = 0.5;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            panel.add(rightValue, gbc);
        }
    }

    private JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UiTheme.font(Font.BOLD, 12));
        label.setForeground(new Color(71, 85, 105));
        return label;
    }

    private JLabel valueLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UiTheme.font(Font.BOLD, 14));
        label.setForeground(UiTheme.NAVY);
        return label;
    }

    private DefaultTableModel readOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {

            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private String initials(String name) {

        if (name == null || name.trim().isEmpty()) {
            return "?";
        }

        String[] parts = name.trim().split("\\s+");
        String first = parts[0].substring(0, 1);
        String last = parts.length > 1
            ? parts[parts.length - 1].substring(0, 1)
            : "";

        return (first + last).toUpperCase();
    }

    private class SaveOnClose extends WindowAdapter {

        private static final long serialVersionUID = 1L;
        private boolean closing = false;

        @Override
        public void windowClosing(WindowEvent e) {
            if (closing) {
                return;
            }

            closing = true;
            try {
                saveData();
            } finally {
                System.setOut(originalOut);
                dispose();
            }
        }
    }
}
