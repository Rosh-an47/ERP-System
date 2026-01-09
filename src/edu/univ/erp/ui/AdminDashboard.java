package edu.univ.erp.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Date;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;

import edu.univ.erp.auth.SessionManager;
import edu.univ.erp.service.AdminService;
import edu.univ.erp.domain.*;
import edu.univ.erp.dao.UserDao;

public class AdminDashboard extends JFrame {
    private JPanel contentPanel;

    public AdminDashboard() {
        initializeUI();
        showWelcomeContent();
    }

    private void initializeUI() {
        setTitle("Admin Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLayout(new BorderLayout());

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(Theme.BACKGROUND);
        mainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.setOpaque(false);

        if (AdminService.isMaintenanceMode()) {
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
        headerPanel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_LIGHT), new EmptyBorder(15, 20, 15, 20)));

        JLabel titleLabel = new JLabel("Admin Dashboard");
        titleLabel.setFont(Theme.FONT_TITLE);
        titleLabel.setForeground(Theme.PRIMARY);

        String name = SessionManager.getCurrentUser().getUsername();
        JLabel userLabel = new JLabel("Welcome, " + name);
        userLabel.setFont(Theme.FONT_REGULAR);
        userLabel.setForeground(Theme.TEXT_MEDIUM);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(userLabel, BorderLayout.EAST);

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

        String[] buttons = { "Manage Users", "Manage Courses", "Manage Sections", "System Reports", "Maintenance", "Backup/Restore", "Logout" };

        ActionListener listener = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleNavigation(e.getActionCommand());
            }
        };

        for (String text : buttons) {
            JButton btn = new JButton(text);
            btn.setFont(Theme.FONT_BUTTON);
            btn.setBackground(Color.WHITE);
            btn.setForeground(Theme.TEXT_DARK);
            btn.setFocusPainted(false);
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
            btn.setAlignmentX(Component.LEFT_ALIGNMENT);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.addActionListener(listener);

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

    private void handleNavigation(String action) {
        switch (action) {
            case "Logout":
                SessionManager.endSession();
                dispose();
                new LoginWindow().setVisible(true);
                break;
            case "Manage Users":
                manageUsers();
                break;
            case "Manage Courses":
                manageCourses();
                break;
            case "Manage Sections":
                manageSections();
                break;
            case "System Reports":
                showSystemReports();
                break;
            case "Maintenance":
                toggleMaintenance();
                break;
            case "Backup/Restore":
                backupRestore();
                break;
        }
    }

    private void showWelcomeContent() {
        contentPanel.removeAll();
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Theme.PRIMARY_LIGHT);
        panel.setBorder(new EmptyBorder(40, 40, 40, 40));

        JLabel title = new JLabel("Welcome Administrator", JLabel.CENTER);
        title.setFont(Theme.FONT_WELCOME);
        title.setForeground(Theme.PRIMARY);

        JPanel listPanel = new JPanel(new GridLayout(5, 1, 10, 10));
        listPanel.setBackground(Color.WHITE);
        listPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        String[] items = {
                "User Management - Add and edit users",
                "Course Management - Create courses",
                "Section Management - Schedule classes",
                "System Controls - Maintenance mode"
        };

        for (String item : items) {
            JLabel l = new JLabel("• " + item);
            l.setFont(Theme.FONT_REGULAR);
            listPanel.add(l);
        }

        panel.add(title, BorderLayout.NORTH);
        panel.add(listPanel, BorderLayout.CENTER);

        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void manageUsers() {
        contentPanel.removeAll();
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Color.WHITE);
        main.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("User Management");
        title.setFont(Theme.FONT_SECTION);
        title.setBorder(new EmptyBorder(10, 10, 10, 10));
        main.add(title, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.FONT_BUTTON);

        tabs.addTab("Students", createUserTab("STUDENT"));
        tabs.addTab("Instructors", createUserTab("INSTRUCTOR"));
        tabs.addTab("Admins", createUserTab("ADMIN"));

        main.add(tabs, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.setBackground(Color.WHITE);
        JButton addBtn = createStyledButton("Add User", Theme.PRIMARY);
        addBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showAddUserDialog();
            }
        });
        btnPanel.add(addBtn);
        main.add(btnPanel, BorderLayout.SOUTH);

        contentPanel.add(main, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel createUserTab(String role) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        List<User> allUsers = AdminService.getAllUsers();
        List<User> roleUsers = new ArrayList<>();
        for (User u : allUsers) {
            if (u.getRole().equals(role))
                roleUsers.add(u);
        }

        UserTableModel model = new UserTableModel(roleUsers);
        JTable table = new JTable(model);
        styleTable(table);

        TableRowSorter<UserTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        JPanel searchPanel = createSearchPanel(sorter);
        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setBackground(Color.WHITE);

        JButton editBtn = createStyledButton("Edit", Theme.PRIMARY);
        editBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    int modelRow = table.convertRowIndexToModel(row);
                    String userId = (String) model.getValueAt(modelRow, 0);
                    User selectedUser = null;
                    for (User u : roleUsers) {
                        if (u.getUserId().equals(userId)) {
                            selectedUser = u;
                            break;
                        }
                    }
                    if (selectedUser != null) {
                        showEditUserDialog(selectedUser);
                    }
                }
            }
        });

        JButton unlockBtn = createStyledButton("Unlock", Theme.SUCCESS);
        unlockBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    int modelRow = table.convertRowIndexToModel(row);
                    String userId = (String) model.getValueAt(modelRow, 0);
                    String status = (String) model.getValueAt(modelRow, 3);

                    if (!"LOCKED".equalsIgnoreCase(status)) {
                        JOptionPane.showMessageDialog(AdminDashboard.this, "User is not locked.", "Info",
                                JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }

                    int confirm = JOptionPane.showConfirmDialog(AdminDashboard.this, "Unlock user " + userId + "?");
                    if (confirm == JOptionPane.YES_OPTION) {
                        String res = AdminService.unlockUser(userId);
                        JOptionPane.showMessageDialog(AdminDashboard.this, res);
                        manageUsers();
                    }
                }
            }
        });

        JButton deleteBtn = createStyledButton("Delete", Theme.ERROR);
        deleteBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    int modelRow = table.convertRowIndexToModel(row);
                    String userId = (String) model.getValueAt(modelRow, 0);
                    int confirm = JOptionPane.showConfirmDialog(AdminDashboard.this, "Delete user " + userId + "?");
                    if (confirm == JOptionPane.YES_OPTION) {
                        AdminService.deleteUser(userId);
                        manageUsers();
                    }
                }
            }
        });

        actions.add(editBtn);
        actions.add(unlockBtn);
        actions.add(deleteBtn);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    private void manageCourses() {
        contentPanel.removeAll();
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Color.WHITE);
        main.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Course Management");
        title.setFont(Theme.FONT_SECTION);
        title.setBorder(new EmptyBorder(10, 10, 10, 10));
        main.add(title, BorderLayout.NORTH);

        List<Course> courses = AdminService.getAllCourses();
        CourseTableModel model = new CourseTableModel(courses);
        JTable table = new JTable(model);
        styleTable(table);

        main.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.setBackground(Color.WHITE);

        JButton createBtn = createStyledButton("Create Course", Theme.PRIMARY);
        createBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showCreateCourseDialog();
            }
        });

        JButton editBtn = createStyledButton("Edit", Theme.PRIMARY);
        editBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    int modelRow = table.convertRowIndexToModel(row);
                    String code = (String) model.getValueAt(modelRow, 0);
                    String title = (String) model.getValueAt(modelRow, 1);
                    int credits = (Integer) model.getValueAt(modelRow, 2);
                    showEditCourseDialog(code, title, credits);
                }
            }
        });

        JButton deleteBtn = createStyledButton("Delete", Theme.ERROR);
        deleteBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    int modelRow = table.convertRowIndexToModel(row);
                    String code = (String) model.getValueAt(modelRow, 0);
                    int confirm = JOptionPane.showConfirmDialog(AdminDashboard.this, "Delete course " + code + "?");
                    if (confirm == JOptionPane.YES_OPTION) {
                        String res = AdminService.deleteCourse(code);
                        JOptionPane.showMessageDialog(AdminDashboard.this, res);
                        manageCourses();
                    }
                }
            }
        });

        bottom.add(createBtn);
        bottom.add(editBtn);
        bottom.add(deleteBtn);
        main.add(bottom, BorderLayout.SOUTH);

        contentPanel.add(main, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void manageSections() {
        contentPanel.removeAll();
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Color.WHITE);
        main.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Section Management");
        title.setFont(Theme.FONT_SECTION);
        title.setBorder(new EmptyBorder(10, 10, 10, 10));
        main.add(title, BorderLayout.NORTH);

        List<Section> sections = AdminService.getAllSections();
        SectionTableModel model = new SectionTableModel(sections);
        JTable table = new JTable(model);
        styleTable(table);

        main.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.setBackground(Color.WHITE);

        JButton createBtn = createStyledButton("Create Section", Theme.PRIMARY);
        createBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showCreateSectionDialog();
            }
        });

        JButton editBtn = createStyledButton("Edit", Theme.PRIMARY);
        editBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    int modelRow = table.convertRowIndexToModel(row);
                    String sectionId = (String) model.getValueAt(modelRow, 0);
                    String instructorId = (String) model.getValueAt(modelRow, 2);
                    showEditSectionDialog(sectionId, instructorId);
                }
            }
        });

        JButton deleteBtn = createStyledButton("Delete", Theme.ERROR);
        deleteBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    int modelRow = table.convertRowIndexToModel(row);
                    String sectionId = (String) model.getValueAt(modelRow, 0);
                    int confirm = JOptionPane.showConfirmDialog(AdminDashboard.this,
                            "Delete section " + sectionId + "?");
                    if (confirm == JOptionPane.YES_OPTION) {
                        String res = AdminService.deleteSection(sectionId);
                        JOptionPane.showMessageDialog(AdminDashboard.this, res);
                        manageSections();
                    }
                }
            }
        });

        bottom.add(createBtn);
        bottom.add(editBtn);
        bottom.add(deleteBtn);
        main.add(bottom, BorderLayout.SOUTH);

        contentPanel.add(main, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showAddUserDialog() {
        JDialog dialog = new JDialog(this, "Add User", true);
        dialog.setSize(450, 520);
        dialog.setLocationRelativeTo(this);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        JTextField userField = new JTextField(25);
        JTextField nameField = new JTextField(25);
        JPasswordField passField = new JPasswordField(25);
        String[] roles = { "STUDENT", "INSTRUCTOR", "ADMIN" };
        JComboBox<String> roleBox = new JComboBox<>(roles);

        String[] studentBranches = { "CSE", "CSAI", "CSD", "CSAM", "CSB", "CSSS", "CSEcon", "ECE", "EVE" };
        JLabel branchLabel = new JLabel("Branch:");
        JComboBox<String> branchBox = new JComboBox<>(studentBranches);

        JLabel yearLabel = new JLabel("Year:");
        JTextField yearField = new JTextField("2025", 25);

        String[] instructorDepartments = { "CB", "ECE", "CSE", "HCD", "Maths", "SSH", "AI" };
        JLabel deptLabel = new JLabel("Department:");
        JComboBox<String> deptBox = new JComboBox<>(instructorDepartments);

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        form.add(userField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        form.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        form.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        form.add(passField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        form.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        form.add(roleBox, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        form.add(branchLabel, gbc);
        gbc.gridx = 1;
        form.add(branchBox, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        form.add(yearLabel, gbc);
        gbc.gridx = 1;
        form.add(yearField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 6;
        form.add(deptLabel, gbc);
        gbc.gridx = 1;
        form.add(deptBox, gbc);

        Runnable updateRoleFields = () -> {
            String r = (String) roleBox.getSelectedItem();
            boolean isStudent = "STUDENT".equals(r);
            boolean isInstructor = "INSTRUCTOR".equals(r);

            branchLabel.setVisible(isStudent);
            branchBox.setVisible(isStudent);
            yearLabel.setVisible(isStudent);
            yearField.setVisible(isStudent);

            deptLabel.setVisible(isInstructor);
            deptBox.setVisible(isInstructor);

            form.revalidate();
            form.repaint();
        };
        roleBox.addActionListener(e -> updateRoleFields.run());
        updateRoleFields.run();

        JButton saveBtn = createStyledButton("Create User", Theme.PRIMARY);
        saveBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String u = userField.getText();
                String n = nameField.getText();
                String p = new String(passField.getPassword());
                String r = (String) roleBox.getSelectedItem();
                String extra = "";

                if ("STUDENT".equals(r)) {
                    String branch = (String) branchBox.getSelectedItem();
                    String year = yearField.getText();
                    extra = branch + "|" + year;
                } else if ("INSTRUCTOR".equals(r)) {
                    extra = (String) deptBox.getSelectedItem();
                }

                String res = AdminService.createUser(u, r, p, n, extra);
                JOptionPane.showMessageDialog(dialog, res);
                if (res.startsWith("User created")) {
                    dialog.dispose();
                    manageUsers();
                }
            }
        });

        gbc.gridx = 1;
        gbc.gridy = 7;
        form.add(saveBtn, gbc);

        dialog.add(form);
        dialog.setVisible(true);
    }

    private void showCreateCourseDialog() {
        JDialog dialog = new JDialog(this, "Create Course", true);
        dialog.setSize(450, 350);
        dialog.setLocationRelativeTo(this);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(20, 20, 20, 20));

        JTextField codeField = new JTextField(25);
        JTextField titleField = new JTextField(25);
        JTextField creditField = new JTextField(25);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("Code:"), gbc);
        gbc.gridx = 1;
        form.add(codeField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1;
        form.add(titleField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        form.add(new JLabel("Credits:"), gbc);
        gbc.gridx = 1;
        form.add(creditField, gbc);

        JButton save = createStyledButton("Create", Theme.PRIMARY);
        save.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    int cr = Integer.parseInt(creditField.getText());
                    String res = AdminService.createCourse(codeField.getText(), titleField.getText(), cr, "");
                    JOptionPane.showMessageDialog(dialog, res);
                    if (res.startsWith("Course created")) {
                        dialog.dispose();
                        manageCourses();
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialog, "Invalid credits");
                }
            }
        });

        gbc.gridx = 1;
        gbc.gridy = 3;
        form.add(save, gbc);

        dialog.add(form);
        dialog.setVisible(true);
    }

    private void showCreateSectionDialog() {
        JDialog dialog = new JDialog(this, "Create Section", true);
        dialog.setSize(500, 600);
        dialog.setLocationRelativeTo(this);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        List<Course> courses = AdminService.getAllCourses();
        String[] courseCodes = courses.stream().map(Course::getCode).toArray(String[]::new);
        JComboBox<String> courseBox = new JComboBox<>(courseCodes);
        
        String[] sectionLetters = {"A", "B", "C", "D", "E", "F"};
        JComboBox<String> sectionBox = new JComboBox<>(sectionLetters);

        List<Instructor> instructors = AdminService.getAllInstructors();
        String[] instructorItems = instructors.stream()
            .map(i -> i.getFullName() + " (" + i.getUserId() + ")")
            .toArray(String[]::new);
        JComboBox<String> instructorBox = new JComboBox<>(instructorItems);

        JTextField roomField = new JTextField(25);
        JTextField timeField = new JTextField(25);
        JTextField capField = new JTextField("175", 25);
        JTextField regDate = new JTextField("2025-12-01", 25);
        JTextField dropDate = new JTextField("2025-12-15", 25);

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("Course:"), gbc);
        gbc.gridx = 1;
        form.add(courseBox, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(new JLabel("Section:"), gbc);
        gbc.gridx = 1;
        form.add(sectionBox, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        form.add(new JLabel("Instructor:"), gbc);
        gbc.gridx = 1;
        form.add(instructorBox, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        form.add(new JLabel("Room:"), gbc);
        gbc.gridx = 1;
        form.add(roomField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        form.add(new JLabel("Time:"), gbc);
        gbc.gridx = 1;
        form.add(timeField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;
        form.add(new JLabel("Capacity:"), gbc);
        gbc.gridx = 1;
        form.add(capField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 6;
        form.add(new JLabel("Reg Deadline:"), gbc);
        gbc.gridx = 1;
        form.add(regDate, gbc);

        gbc.gridx = 0;
        gbc.gridy = 7;
        form.add(new JLabel("Drop Deadline:"), gbc);
        gbc.gridx = 1;
        form.add(dropDate, gbc);

        JButton save = createStyledButton("Create", Theme.PRIMARY);
        save.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    String courseCode = (String) courseBox.getSelectedItem();
                    String sectionLetter = (String) sectionBox.getSelectedItem();
                    String secId = courseCode + sectionLetter;
                    
                    String selectedInstructor = (String) instructorBox.getSelectedItem();
                    if (selectedInstructor == null) {
                        JOptionPane.showMessageDialog(dialog, "Please select an instructor");
                        return;
                    }
                    
                    String instructorId = selectedInstructor.substring(
                        selectedInstructor.lastIndexOf("(") + 1, 
                        selectedInstructor.lastIndexOf(")"));

                    int cap = Integer.parseInt(capField.getText());
                    Date d1 = Date.valueOf(regDate.getText());
                    Date d2 = Date.valueOf(dropDate.getText());

                    String res = AdminService.createSection(secId, courseCode,
                            instructorId, timeField.getText(), roomField.getText(),
                            cap, "Monsoon", 2025, d1, d2);

                    JOptionPane.showMessageDialog(dialog, res);
                    if (res.startsWith("Section created")) {
                        dialog.dispose();
                        manageSections();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
                }
            }
        });

        gbc.gridx = 1;
        gbc.gridy = 8;
        form.add(save, gbc);
        dialog.add(form);
        dialog.setVisible(true);
    }

    private void showSystemReports() {
        String report = AdminService.getSystemReport();
        JTextArea area = new JTextArea(report);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setBorder(new EmptyBorder(20, 20, 20, 20));

        contentPanel.removeAll();
        contentPanel.add(new JScrollPane(area), BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void toggleMaintenance() {
        boolean success = AdminService.toggleMaintenanceMode();
        if (success) {
            JOptionPane.showMessageDialog(this, "Maintenance mode toggled.");
            dispose();
            new AdminDashboard().setVisible(true);
        }
    }

    private void backupRestore() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JButton backup = createStyledButton("Backup Database", Theme.PRIMARY);
        JButton restore = createStyledButton("Restore Database", Theme.TEXT_LIGHT);

        backup.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JFileChooser fc = new JFileChooser();
                if (fc.showSaveDialog(AdminDashboard.this) == JFileChooser.APPROVE_OPTION) {
                    String res = AdminService.backupDatabase(fc.getSelectedFile().getAbsolutePath());
                    JOptionPane.showMessageDialog(AdminDashboard.this, res);
                }
            }
        });

        restore.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JFileChooser fc = new JFileChooser();
                if (fc.showOpenDialog(AdminDashboard.this) == JFileChooser.APPROVE_OPTION) {
                    String res = AdminService.restoreDatabase(fc.getSelectedFile().getAbsolutePath());
                    JOptionPane.showMessageDialog(AdminDashboard.this, res);
                }
            }
        });

        gbc.gridy = 0;
        panel.add(backup, gbc);
        gbc.gridy = 1;
        panel.add(restore, gbc);

        contentPanel.removeAll();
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

    class UserTableModel extends AbstractTableModel {
        private String[] columns = { "ID", "Username", "Role", "Status" };
        private List<User> data;

        public UserTableModel(List<User> data) {
            this.data = data;
        }

        public int getRowCount() {
            return data.size();
        }

        public int getColumnCount() {
            return columns.length;
        }

        public String getColumnName(int c) {
            return columns[c];
        }

        public Object getValueAt(int r, int c) {
            User u = data.get(r);
            switch (c) {
                case 0:
                    return u.getUserId();
                case 1:
                    return u.getUsername();
                case 2:
                    return u.getRole();
                case 3:
                    return u.getStatus();
            }
            return null;
        }
    }

    class CourseTableModel extends AbstractTableModel {
        private String[] columns = { "Code", "Title", "Credits" };
        private List<Course> data;

        public CourseTableModel(List<Course> data) {
            this.data = data;
        }

        public int getRowCount() {
            return data.size();
        }

        public int getColumnCount() {
            return columns.length;
        }

        public String getColumnName(int c) {
            return columns[c];
        }

        public Object getValueAt(int r, int c) {
            Course co = data.get(r);
            switch (c) {
                case 0:
                    return co.getCode();
                case 1:
                    return co.getTitle();
                case 2:
                    return co.getCredits();
            }
            return null;
        }
    }

    class SectionTableModel extends AbstractTableModel {
        private String[] columns = { "ID", "Course", "Inst ID", "Room", "Time" };
        private List<Section> data;

        public SectionTableModel(List<Section> data) {
            this.data = data;
        }

        public int getRowCount() {
            return data.size();
        }

        public int getColumnCount() {
            return columns.length;
        }

        public String getColumnName(int c) {
            return columns[c];
        }

        public Object getValueAt(int r, int c) {
            Section s = data.get(r);
            switch (c) {
                case 0:
                    return s.getSectionId();
                case 1:
                    return s.getCourseCode();
                case 2:
                    return s.getInstructorId();
                case 3:
                    return s.getRoom();
                case 4:
                    return s.getDayTime();
            }
            return null;
        }
    }

    private void showEditUserDialog(User user) {
        JDialog dialog = new JDialog(this, "Edit User", true);
        dialog.setSize(450, 400);
        dialog.setLocationRelativeTo(this);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        JTextField userField = new JTextField(user.getUsername(), 25);
        JTextField nameField = new JTextField(25);
        JPasswordField passField = new JPasswordField(25);
        
        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        form.add(userField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        form.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        form.add(new JLabel("New Password:"), gbc);
        gbc.gridx = 1;
        form.add(passField, gbc);
        

        JButton saveBtn = createStyledButton("Update", Theme.PRIMARY);
        saveBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String u = userField.getText();
                String n = nameField.getText();
                String p = new String(passField.getPassword());
                String res = AdminService.updateUser(user.getUserId(), u, n, "", user.getRole(), p);
                JOptionPane.showMessageDialog(dialog, res);
                if (res.startsWith("Success")) {
                    dialog.dispose();
                    manageUsers();
                }
            }
        });

        gbc.gridx = 1;
        gbc.gridy = 4;
        form.add(saveBtn, gbc);

        dialog.add(form);
        dialog.setVisible(true);
    }

    private void showEditCourseDialog(String code, String title, int credits) {
        JDialog dialog = new JDialog(this, "Edit Course", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);

        JTextField codeField = new JTextField(code, 20);
        codeField.setEditable(false);
        JTextField titleField = new JTextField(title, 20);
        JTextField creditField = new JTextField(String.valueOf(credits), 20);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("Code:"), gbc);
        gbc.gridx = 1;
        form.add(codeField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1;
        form.add(titleField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        form.add(new JLabel("Credits:"), gbc);
        gbc.gridx = 1;
        form.add(creditField, gbc);

        JButton save = createStyledButton("Update", Theme.PRIMARY);
        save.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    int cr = Integer.parseInt(creditField.getText());
                    String res = AdminService.updateCourse(code, titleField.getText(), cr, "");
                    JOptionPane.showMessageDialog(dialog, res);
                    if (res.startsWith("Success")) {
                        dialog.dispose();
                        manageCourses();
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(dialog, "Invalid credits");
                }
            }
        });

        gbc.gridx = 1;
        gbc.gridy = 3;
        form.add(save, gbc);

        dialog.add(form);
        dialog.setVisible(true);
    }

    private void showEditSectionDialog(String sectionId, String currentInstructorId) {
        JDialog dialog = new JDialog(this, "Edit Section", true);
        dialog.setSize(450, 400);
        dialog.setLocationRelativeTo(this);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        JTextField secField = new JTextField(sectionId, 20);
        secField.setEditable(false);
        JTextField instField = new JTextField(currentInstructorId, 20);
        JTextField capField = new JTextField("175"); 
        JTextField semField = new JTextField("Monsoon");
        JTextField yearField = new JTextField("2025");

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("Section ID:"), gbc);
        gbc.gridx = 1;
        form.add(secField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(new JLabel("Instructor ID:"), gbc);
        gbc.gridx = 1;
        form.add(instField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        form.add(new JLabel("Capacity:"), gbc);
        gbc.gridx = 1;
        form.add(capField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        form.add(new JLabel("Semester:"), gbc);
        gbc.gridx = 1;
        form.add(semField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;
        form.add(new JLabel("Year:"), gbc);
        gbc.gridx = 1;
        form.add(yearField, gbc);

        JButton save = createStyledButton("Update", Theme.PRIMARY);
        save.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                try {
                    int cap = Integer.parseInt(capField.getText());
                    int yr = Integer.parseInt(yearField.getText());

                    String res = AdminService.updateSection(sectionId, instField.getText(), cap, semField.getText(),
                            yr);
                    JOptionPane.showMessageDialog(dialog, res);
                    if (res.startsWith("Success")) {
                        dialog.dispose();
                        manageSections();
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
                }
            }
        });

        gbc.gridx = 1;
        gbc.gridy = 5;
        form.add(save, gbc);
        dialog.add(form);
        dialog.setVisible(true);
    }
}