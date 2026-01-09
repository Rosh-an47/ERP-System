package edu.univ.erp.ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import edu.univ.erp.auth.SessionManager;
import edu.univ.erp.service.StudentService;
import edu.univ.erp.domain.Course;
import edu.univ.erp.domain.Section;

public class StudentDashboard extends JFrame {
    private JPanel contentPanel;
    private String currentSectionId = null;

    public StudentDashboard() {
        initializeUI();
        showWelcomeContent();
    }

    private void initializeUI() {
        setTitle("Student Dashboard - University ERP");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Theme.BACKGROUND);
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.setOpaque(false);

        if (edu.univ.erp.access.AccessControl.isMaintenanceMode()) {
            JLabel maintenanceBanner = new JLabel("SYSTEM UNDER MAINTENANCE - Read Only Mode", JLabel.CENTER);
            maintenanceBanner.setBackground(Theme.WARNING);
            maintenanceBanner.setOpaque(true);
            maintenanceBanner.setForeground(Color.BLACK);
            maintenanceBanner.setFont(new Font("Segoe UI", Font.BOLD, 14));
            maintenanceBanner.setBorder(new EmptyBorder(10, 10, 10, 10));
            topContainer.add(maintenanceBanner, BorderLayout.NORTH);
        }

        topContainer.add(createHeaderPanel(), BorderLayout.CENTER);

        JPanel navPanel = createNavigationPanel();

        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Color.WHITE);
        contentPanel.setBorder(BorderFactory.createLineBorder(Theme.BORDER_LIGHT));

        mainPanel.add(topContainer, BorderLayout.NORTH);
        mainPanel.add(navPanel, BorderLayout.WEST);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        add(mainPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_LIGHT),
                new EmptyBorder(15, 20, 15, 20)));

        JLabel titleLabel = new JLabel("Student Dashboard");
        titleLabel.setFont(Theme.FONT_TITLE);
        titleLabel.setForeground(Theme.PRIMARY);

        String userInfo;
        if (SessionManager.getCurrentStudent() != null) {
            userInfo = "   Welcome, " + SessionManager.getCurrentStudent().getFullName() + " | Roll No: "+ SessionManager.getCurrentStudent().getRollNo();
        } else {
            userInfo = "   Welcome, User";
        }

        JLabel userLabel = new JLabel(userInfo);
        userLabel.setFont(Theme.FONT_REGULAR);
        userLabel.setForeground(Theme.TEXT_MEDIUM);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(userLabel, BorderLayout.CENTER);

        return headerPanel;
    }

    private JPanel createNavigationPanel() {
        JPanel navPanel = new JPanel();
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setBackground(Theme.NAV_BG);
        navPanel.setBorder(new EmptyBorder(30, 20, 30, 20));
        navPanel.setPreferredSize(new Dimension(220, 0));

        JLabel menuTitle = new JLabel("MENU");
        menuTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        menuTitle.setForeground(Theme.TEXT_MEDIUM);
        menuTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        navPanel.add(menuTitle);
        navPanel.add(Box.createVerticalStrut(15));

        String[] buttons = {
                "Course Catalog", "My Registrations", "Timetable",
                "Grades", "Transcript", "Change Password", "Logout"
        };

        NavigationListener navListener = new NavigationListener();

        for (String text : buttons) {
            JButton btn = new JButton(text);
            btn.setFont(Theme.FONT_BUTTON);
            btn.setBackground(Color.WHITE);
            btn.setForeground(Theme.TEXT_DARK);
            btn.setFocusPainted(false);
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
            btn.setAlignmentX(Component.LEFT_ALIGNMENT);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.addActionListener(navListener);

            btn.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    btn.setBackground(Theme.NAV_HOVER);
                }

                public void mouseExited(java.awt.event.MouseEvent evt) {
                    btn.setBackground(Color.WHITE);
                }
            });

            navPanel.add(btn);
            navPanel.add(Box.createVerticalStrut(10));
        }

        navPanel.add(Box.createVerticalGlue());
        return navPanel;
    }

    private class NavigationListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String action = e.getActionCommand();
            handleNavigation(action);
        }
    }

    private void handleNavigation(String action) {
        boolean isMaintenance = edu.univ.erp.access.AccessControl.isMaintenanceMode();

        if (isMaintenance && (action.equals("Course Catalog") || action.equals("Change Password"))) {
            JOptionPane.showMessageDialog(this,
                    "Action unavailable in maintenance mode.", "Maintenance", JOptionPane.WARNING_MESSAGE);
            return;
        }

        switch (action) {
            case "Logout":
                SessionManager.endSession();
                dispose();
                new LoginWindow().setVisible(true);
                break;
            case "Course Catalog":
                showCourseCatalog();
                break;
            case "My Registrations":
                showMyRegistrations();
                break;
            case "Timetable":
                showTimetable();
                break;
            case "Grades":
                showGrades();
                break;
            case "Transcript":
                downloadTranscript();
                break;
            case "Change Password":
                changePassword();
                break;
        }
    }

    private void showWelcomeContent() {
        contentPanel.removeAll();

        JPanel welcomePanel = new JPanel(new BorderLayout());
        welcomePanel.setBackground(Theme.PRIMARY_LIGHT);
        welcomePanel.setBorder(new EmptyBorder(40, 40, 40, 40));

        JLabel title = new JLabel("Welcome to Student Dashboard", JLabel.CENTER);
        title.setFont(Theme.FONT_WELCOME);
        title.setForeground(Theme.PRIMARY);

        String name = SessionManager.getCurrentStudent() != null ? SessionManager.getCurrentStudent().getFullName()
                : "Student";
        JLabel subtitle = new JLabel("Hello, " + name + "!", JLabel.CENTER);
        subtitle.setFont(Theme.FONT_SUBTITLE);
        subtitle.setForeground(Theme.TEXT_MEDIUM);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.add(title, BorderLayout.NORTH);
        centerPanel.add(subtitle, BorderLayout.CENTER);

        welcomePanel.add(centerPanel, BorderLayout.NORTH);

        JPanel featuresPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        featuresPanel.setBackground(Color.WHITE);
        featuresPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        String[] feats = {
                "Course Catalog - Browse and register for courses",
                "My Registrations - Manage your enrolled sections",
                "Timetable - View your weekly schedule",
                "Grades - Track your academic performance"
        };

        for (String f : feats) {
            JLabel l = new JLabel("• " + f);
            l.setFont(Theme.FONT_REGULAR);
            featuresPanel.add(l);
        }

        welcomePanel.add(featuresPanel, BorderLayout.CENTER);

        contentPanel.add(welcomePanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showCourseCatalog() {
        List<Course> courses = StudentService.getCourseCatalog();
        List<Section> sections = StudentService.getAvailableSections();

        CourseCatalogModel model = new CourseCatalogModel(courses, sections);
        JTable table = new JTable(model);
        styleTable(table);

        TableRowSorter<CourseCatalogModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        JPanel searchPanel = createSearchPanel(sorter);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomPanel.setBackground(Color.WHITE);

        JButton registerBtn = createStyledButton("Register Selected", Theme.PRIMARY);
        registerBtn.setEnabled(false);

        JButton refreshBtn = createStyledButton("Refresh", Theme.TEXT_LIGHT);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int viewRow = table.getSelectedRow();
                int modelRow = table.convertRowIndexToModel(viewRow);
                String courseCode = (String) model.getValueAt(modelRow, 0);
                String avail = (String) model.getValueAt(modelRow, 3);

                if ("YES".equals(avail)) {
                    registerBtn.setEnabled(true);
                    registerBtn.setText("Register for " + courseCode);
                    for (Section s : sections) {
                        if (s.getCourseCode().equals(courseCode)) {
                            currentSectionId = s.getSectionId();
                            break;
                        }
                    }
                } else {
                    registerBtn.setEnabled(false);
                    registerBtn.setText("Not Available");
                }
            }
        });

        registerBtn.addActionListener(e -> {
            if (currentSectionId != null) {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Confirm registration for section " + currentSectionId + "?",
                        "Register", JOptionPane.YES_NO_OPTION);

                if (confirm == JOptionPane.YES_OPTION) {
                    String result = StudentService.registerForSection(currentSectionId);
                    JOptionPane.showMessageDialog(this, result);
                    showCourseCatalog(); 
                }
            }
        });

        refreshBtn.addActionListener(e -> showCourseCatalog());

        bottomPanel.add(registerBtn);
        bottomPanel.add(refreshBtn);

        updateContent("Course Catalog", table, searchPanel, bottomPanel);
    }

    private void showMyRegistrations() {
        List<Section> registrations = StudentService.getMyRegistrations();

        RegistrationTableModel model = new RegistrationTableModel(registrations);
        JTable table = new JTable(model);
        styleTable(table);

        TableRowSorter<RegistrationTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        JPanel searchPanel = createSearchPanel(sorter);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomPanel.setBackground(Color.WHITE);

        JButton dropBtn = createStyledButton("Drop Course", Theme.ERROR);
        dropBtn.setEnabled(false);

        if (edu.univ.erp.access.AccessControl.isMaintenanceMode()) {
            dropBtn.setText("Drop Disabled (Maintenance)");
            dropBtn.setEnabled(false);
        }

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int viewRow = table.getSelectedRow();
                int modelRow = table.convertRowIndexToModel(viewRow);
                currentSectionId = (String) model.getValueAt(modelRow, 0); // Section ID is col 0

                if (!edu.univ.erp.access.AccessControl.isMaintenanceMode()) {
                    dropBtn.setEnabled(true);
                }
            }
        });

        dropBtn.addActionListener(e -> {
            if (currentSectionId != null) {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Are you sure you want to drop section " + currentSectionId + "?",
                        "Confirm Drop", JOptionPane.YES_NO_OPTION);

                if (confirm == JOptionPane.YES_OPTION) {
                    String res = StudentService.dropSection(currentSectionId);
                    JOptionPane.showMessageDialog(this, res);
                    showMyRegistrations();
                }
            }
        });

        bottomPanel.add(dropBtn);
        updateContent("My Registrations", table, searchPanel, bottomPanel);
    }

    private void showTimetable() {
        String timetableData = StudentService.generateTimetable();
        JTextArea area = new JTextArea(timetableData);
        area.setFont(new Font("Monospaced", Font.PLAIN, 14));
        area.setEditable(false);
        area.setBorder(new EmptyBorder(20, 20, 20, 20));

        JScrollPane scroll = new JScrollPane(area);

        contentPanel.removeAll();
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("My Weekly Timetable");
        title.setFont(Theme.FONT_SECTION);
        title.setForeground(Theme.PRIMARY);
        title.setBorder(new EmptyBorder(10, 10, 10, 10));

        panel.add(title, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showGrades() {
        Map<String, edu.univ.erp.service.StudentService.CourseGradeInfo> grades = StudentService.getMyGradesByCourse();

        contentPanel.removeAll();
        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.setBackground(Color.WHITE);
        mainContainer.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("My Grades");
        title.setFont(Theme.FONT_SECTION);
        title.setForeground(Theme.PRIMARY);
        title.setBorder(new EmptyBorder(10, 10, 20, 10));
        mainContainer.add(title, BorderLayout.NORTH);

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(Color.WHITE);

        if (grades.isEmpty()) {
            listPanel.add(new JLabel("No grades available yet."));
        } else {
            for (var entry : grades.values()) {
                JPanel coursePanel = new JPanel(new BorderLayout());
                coursePanel.setBackground(new Color(245, 250, 255));
                coursePanel.setBorder(BorderFactory.createLineBorder(Theme.BORDER_LIGHT));
                coursePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

                JLabel nameLabel = new JLabel("  " + entry.getCourseCode() + ": " + entry.getCourseTitle());
                nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

                String gradeTxt = entry.getFinalGrade() != null ? "Grade: " + entry.getFinalGrade() : "Ongoing";
                JLabel gradeLabel = new JLabel(gradeTxt + "  ");
                gradeLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
                if (entry.getFinalGrade() != null)
                    gradeLabel.setForeground(new Color(0, 150, 0));

                coursePanel.add(nameLabel, BorderLayout.WEST);
                coursePanel.add(gradeLabel, BorderLayout.EAST);

                listPanel.add(coursePanel);
                listPanel.add(Box.createVerticalStrut(10));
            }
        }

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(null);
        mainContainer.add(scroll, BorderLayout.CENTER);

        contentPanel.add(mainContainer, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void changePassword() {
        showChangePasswordDialog();
    }

    private void downloadTranscript() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save Transcript");
        fileChooser.setSelectedFile(new java.io.File("transcript.csv"));
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV Files", "csv"));

        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == JFileChooser.APPROVE_OPTION) {
            String path = fileChooser.getSelectedFile().getAbsolutePath();
            if (!path.toLowerCase().endsWith(".csv")) {
                path += ".csv";
            }
            String res = StudentService.downloadTranscript(path);
            JOptionPane.showMessageDialog(this, res);
        }
    }

    private void updateContent(String title, JTable table, JPanel topPanel, JPanel bottomPanel) {
        contentPanel.removeAll();
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(Theme.FONT_SECTION);
        titleLbl.setForeground(Theme.PRIMARY);
        titleLbl.setBorder(new EmptyBorder(10, 15, 10, 15));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.add(titleLbl, BorderLayout.WEST);
        if (topPanel != null)
            header.add(topPanel, BorderLayout.EAST);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        panel.add(header, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        if (bottomPanel != null)
            panel.add(bottomPanel, BorderLayout.SOUTH);

        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(Theme.FONT_BUTTON);
        btn.setBackground(bg);
        btn.setForeground(bg == Theme.TEXT_LIGHT ? Color.BLACK : Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        return btn;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(50);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setSelectionBackground(new Color(232, 242, 254));
        table.setSelectionForeground(Color.BLACK);
        table.setGridColor(Theme.BORDER_LIGHT);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(248, 249, 250));
        table.getTableHeader().setPreferredSize(new Dimension(0, 50));
    }

    private JPanel createSearchPanel(TableRowSorter<?> sorter) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.setBackground(Color.WHITE);

        panel.add(new JLabel("Search: "));
        JTextField field = new JTextField(20);
        panel.add(field);

        field.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                filter();
            }

            public void removeUpdate(DocumentEvent e) {
                filter();
            }

            public void changedUpdate(DocumentEvent e) {
                filter();
            }

            private void filter() {
                String text = field.getText();
                if (text.trim().length() == 0)
                    sorter.setRowFilter(null);
                else
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
            }
        });
        return panel;
    }

    class CourseCatalogModel extends AbstractTableModel {
        private String[] columns = { "Code", "Title", "Credits", "Available", "Time", "Room" };
        private List<Course> courses;
        private Map<String, Section> sectionMap;

        public CourseCatalogModel(List<Course> courses, List<Section> sections) {
            this.courses = courses;
            this.sectionMap = new HashMap<>();
            for (Section s : sections)
                sectionMap.put(s.getCourseCode(), s);
        }

        @Override
        public int getRowCount() {
            return courses.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int col) {
            return columns[col];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Course c = courses.get(rowIndex);
            Section s = sectionMap.get(c.getCode());

            switch (columnIndex) {
                case 0:
                    return c.getCode();
                case 1:
                    return c.getTitle();
                case 2:
                    return c.getCredits();
                case 3:
                    return s != null ? "YES" : "NO";
                case 4:
                    return s != null ? s.getDayTime() : "-";
                case 5:
                    return s != null ? s.getRoom() : "-";
            }
            return null;
        }
    }

    class RegistrationTableModel extends AbstractTableModel {
        private String[] columns = { "Section ID", "Course", "Time", "Room", "Status" };
        private List<Section> data;

        public RegistrationTableModel(List<Section> data) {
            this.data = data;
        }

        @Override
        public int getRowCount() {
            return data.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int col) {
            return columns[col];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Section s = data.get(rowIndex);
            switch (columnIndex) {
                case 0:
                    return s.getSectionId();
                case 1:
                    return s.getCourseCode();
                case 2:
                    return s.getDayTime();
                case 3:
                    return s.getRoom();
                case 4:
                    return "Enrolled";
            }
            return null;
        }
    }

    private void showChangePasswordDialog() {
        JDialog dialog = new JDialog(this, "Change Password", true);
        dialog.setSize(550, 350);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(Color.WHITE);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(25, 30, 15, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(12, 12, 12, 12);

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Old Password:"), gbc);
        gbc.gridx = 1;
        JPasswordField oldPasswordField = new JPasswordField(20);
        formPanel.add(oldPasswordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("New Password:"), gbc);
        gbc.gridx = 1;
        JPasswordField newPasswordField = new JPasswordField(20);
        formPanel.add(newPasswordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        formPanel.add(new JLabel("Confirm Password:"), gbc);
        gbc.gridx = 1;
        JPasswordField confirmPasswordField = new JPasswordField(20);
        formPanel.add(confirmPasswordField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(new EmptyBorder(15, 0, 0, 0));

        JButton changeBtn = createStyledButton("Change Password", Theme.PRIMARY);
        changeBtn.addActionListener(e -> {
            String oldPassword = new String(oldPasswordField.getPassword());
            String newPassword = new String(newPasswordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());

            if (oldPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "All fields are required", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(dialog, "New passwords do not match", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (newPassword.length() < 4) {
                JOptionPane.showMessageDialog(dialog, "New password must be at least 4 characters", "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            String result = edu.univ.erp.auth.SessionManager.changePassword(oldPassword, newPassword);
            if (result.startsWith("Success")) {
                JOptionPane.showMessageDialog(dialog,
                        "Password changed successfully!\nPlease use your new password on next login.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
            } else {
                String errorMsg = result.replace("Error: ", "");
                JOptionPane.showMessageDialog(dialog,
                        "Failed to change password\n\nReason: " + errorMsg,
                        "Password Change Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        JButton cancelBtn = createStyledButton("Cancel", Theme.TEXT_LIGHT);
        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(cancelBtn);
        buttonPanel.add(changeBtn);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}