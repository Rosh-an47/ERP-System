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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import edu.univ.erp.auth.SessionManager;
import edu.univ.erp.service.InstructorService;
import edu.univ.erp.domain.Section;
import edu.univ.erp.domain.Enrollment;
import edu.univ.erp.domain.GradeComponent;
import edu.univ.erp.dao.UserDao;

public class InstructorDashboard extends JFrame {
    private JPanel contentPanel;
    private String selectedSectionId = null;
    private JLabel selectedSectionLabel;

    public InstructorDashboard() {
        initializeUI();
        showWelcomeContent();
    }

    private void initializeUI() {
        setTitle("Instructor Dashboard - University ERP");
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

        JLabel titleLabel = new JLabel("Instructor Dashboard");
        titleLabel.setFont(Theme.FONT_TITLE);
        titleLabel.setForeground(Theme.PRIMARY);

        String userInfo = "Welcome, Instructor";
        if (SessionManager.getCurrentInstructor() != null) {
            userInfo = "   Welcome, " + SessionManager.getCurrentInstructor().getFullName();
        }

        JLabel userLabel = new JLabel(userInfo);
        userLabel.setFont(Theme.FONT_REGULAR);
        userLabel.setForeground(Theme.TEXT_MEDIUM);

        selectedSectionLabel = new JLabel("No section selected");
        selectedSectionLabel.setFont(Theme.FONT_LABEL);
        selectedSectionLabel.setForeground(Theme.TEXT_LIGHT);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(Color.WHITE);
        rightPanel.add(userLabel, BorderLayout.NORTH);
        rightPanel.add(selectedSectionLabel, BorderLayout.SOUTH);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(rightPanel, BorderLayout.EAST);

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
                "My Sections", "View Enrollments", "Manage Components",
                "Enter Scores", "Class Statistics",
                "Import/Export Grades", "Change Password", "Logout"
        };

        NavigationListener listener = new NavigationListener();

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

    private class NavigationListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String action = e.getActionCommand();
            boolean isMaintenance = edu.univ.erp.access.AccessControl.isMaintenanceMode();

            if (isMaintenance && !action.equals("My Sections") &&
                    !action.equals("View Enrollments") && !action.equals("Class Statistics") &&
                    !action.equals("Logout")) {
                JOptionPane.showMessageDialog(InstructorDashboard.this,
                        "Action unavailable in maintenance mode.", "Maintenance", JOptionPane.WARNING_MESSAGE);
                return;
            }

            switch (action) {
                case "Logout":
                    SessionManager.endSession();
                    dispose();
                    new LoginWindow().setVisible(true);
                    break;
                case "My Sections":
                    showMySections();
                    break;
                case "View Enrollments":
                    viewEnrollments();
                    break;
                case "Manage Components":
                    manageComponents();
                    break;
                case "Enter Scores":
                    enterScores();
                    break;
                case "Class Statistics":
                    showClassStats();
                    break;
                case "Import/Export Grades":
                    showImportExportGrades();
                    break;
                case "Change Password":
                    showChangePasswordDialog();
                    break;
            }
        }
    }

    private void showWelcomeContent() {
        contentPanel.removeAll();
        JPanel welcomePanel = new JPanel(new BorderLayout());
        welcomePanel.setBackground(Theme.PRIMARY_LIGHT);
        welcomePanel.setBorder(new EmptyBorder(40, 40, 40, 40));

        String name = SessionManager.getCurrentInstructor() != null
                ? SessionManager.getCurrentInstructor().getFullName()
                : "Instructor";

        JLabel title = new JLabel("Welcome, " + name + "!", JLabel.CENTER);
        title.setFont(Theme.FONT_WELCOME);
        title.setForeground(Theme.PRIMARY);

        JPanel featuresPanel = new JPanel(new GridLayout(5, 1, 10, 10));
        featuresPanel.setBackground(Color.WHITE);
        featuresPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        String[] feats = {
                "Select a section from 'My Sections' to begin",
                "Manage grade components and weightages",
                "Enter scores and calculate final grades",
                "View class statistics and enrollments"
        };

        for (String f : feats) {
            JLabel l = new JLabel("• " + f);
            l.setFont(Theme.FONT_REGULAR);
            featuresPanel.add(l);
        }

        welcomePanel.add(title, BorderLayout.NORTH);
        welcomePanel.add(featuresPanel, BorderLayout.CENTER);

        contentPanel.add(welcomePanel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showMySections() {
        List<Section> sections = InstructorService.getMySections();
        SectionTableModel model = new SectionTableModel(sections);
        JTable table = new JTable(model);
        styleTable(table);

        TableRowSorter<SectionTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        JPanel searchPanel = createSearchPanel(sorter);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int viewRow = table.getSelectedRow();
                int modelRow = table.convertRowIndexToModel(viewRow);
                selectedSectionId = (String) model.getValueAt(modelRow, 0);
                String course = (String) model.getValueAt(modelRow, 1);
                selectedSectionLabel.setText("Selected: " + selectedSectionId + " (" + course + ")");
            }
        });

        updateContent("My Teaching Sections", table, searchPanel, null);
    }

    private void viewEnrollments() {
        if (selectedSectionId == null) {
            JOptionPane.showMessageDialog(this, "Please select a section first.", "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<Enrollment> enrollments = InstructorService.getSectionEnrollments(selectedSectionId);
        EnrollmentTableModel model = new EnrollmentTableModel(enrollments);
        JTable table = new JTable(model);
        styleTable(table);

        TableRowSorter<EnrollmentTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        JPanel searchPanel = createSearchPanel(sorter);

        updateContent("Enrolled Students - " + selectedSectionId, table, searchPanel, null);
    }

    private void manageComponents() {
        if (selectedSectionId == null) {
            JOptionPane.showMessageDialog(this, "Please select a section first.", "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        List<GradeComponent> components = InstructorService.getComponents(selectedSectionId);
        ComponentTableModel model = new ComponentTableModel(components);
        JTable table = new JTable(model);
        styleTable(table);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(Color.WHITE);

        JButton addBtn = createStyledButton("Add", Theme.PRIMARY);
        JButton editBtn = createStyledButton("Edit", Theme.PRIMARY);
        JButton deleteBtn = createStyledButton("Delete", Theme.ERROR);

        addBtn.addActionListener(e -> showComponentDialog(null));

        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                String id = (String) table.getValueAt(row, 0);
                GradeComponent comp = null;
                for (GradeComponent c : components) {
                    if (c.getComponentId().equals(id)) {
                        comp = c;
                        break;
                    }
                }
                if (comp != null)
                    showComponentDialog(comp);
            }
        });

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                String id = (String) table.getValueAt(row, 0);
                int confirm = JOptionPane.showConfirmDialog(this, "Delete component?", "Confirm",
                        JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    InstructorService.deleteComponent(id);
                    manageComponents();
                }
            }
        });

        buttonPanel.add(addBtn);
        buttonPanel.add(editBtn);
        buttonPanel.add(deleteBtn);

        updateContent("Grade Components", table, null, buttonPanel);
    }

    private void showComponentDialog(GradeComponent existing) {
        JDialog dialog = new JDialog(this, existing == null ? "Add Component" : "Edit Component", true);
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameField = new JTextField(20);
        JTextField weightField = new JTextField(20);
        JTextField marksField = new JTextField(20);

        if (existing != null) {
            nameField.setText(existing.getName());
            weightField.setText(String.valueOf(existing.getWeight()));
            marksField.setText(existing.getFullMarks() != null ? String.valueOf(existing.getFullMarks()) : "");
        }

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        panel.add(nameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Weight (%):"), gbc);
        gbc.gridx = 1;
        panel.add(weightField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Full Marks:"), gbc);
        gbc.gridx = 1;
        panel.add(marksField, gbc);

        JButton saveBtn = createStyledButton("Save", Theme.PRIMARY);
        saveBtn.addActionListener(e -> {
            try {
                String name = nameField.getText();
                double weight = Double.parseDouble(weightField.getText());
                Double marks = marksField.getText().isEmpty() ? null : Double.parseDouble(marksField.getText());

                String res;
                if (existing == null) {
                    res = InstructorService.createComponent(selectedSectionId, name, weight, marks);
                } else {
                    res = InstructorService.editComponent(existing.getComponentId(), name, weight, marks);
                }
                JOptionPane.showMessageDialog(dialog, res);
                if (res.startsWith("Success")) {
                    dialog.dispose();
                    manageComponents();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid numbers");
            }
        });

        gbc.gridx = 1;
        gbc.gridy = 3;
        panel.add(saveBtn, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void enterScores() {
        if (selectedSectionId == null) {
            JOptionPane.showMessageDialog(this, "Please select a section first.");
            return;
        }

        List<GradeComponent> components = InstructorService.getComponents(selectedSectionId);
        List<Enrollment> enrollments = InstructorService.getSectionEnrollments(selectedSectionId);
        Map<String, Map<String, Double>> grades = InstructorService.getStudentGrades(selectedSectionId);

        if (components.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Create grade components first.");
            return;
        }

        ScoreTableModel model = new ScoreTableModel(enrollments, components, grades);
        JTable table = new JTable(model);
        styleTable(table);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(Color.WHITE);

        JButton editBtn = createStyledButton("Edit Scores", Theme.PRIMARY);
        JButton saveBtn = createStyledButton("Save Changes", Theme.SUCCESS);
        saveBtn.setEnabled(false);

        JButton assignBtn = createStyledButton("Assign Grades", Theme.WARNING);
        if (InstructorService.areGradesPublished(selectedSectionId)) {
            assignBtn.setText("Grades Assigned");
            assignBtn.setEnabled(false);
            assignBtn.setBackground(Color.GRAY);
        }

        assignBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you dure to assign the Grades?\n",
                    "Assign Grades", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                String result = InstructorService.publishGrades(selectedSectionId);
                JOptionPane.showMessageDialog(this, result);
                assignBtn.setText("Grades Assigned");
                assignBtn.setEnabled(false);
                assignBtn.setBackground(Color.GRAY);
            }
        });

        editBtn.addActionListener(e -> {
            model.setEditable(true);
            editBtn.setEnabled(false);
            saveBtn.setEnabled(true);
            table.setBackground(new Color(255, 255, 240));
        });

        saveBtn.addActionListener(e -> {
            if (table.isEditing()) {
                table.getCellEditor().stopCellEditing();
            }
            model.setEditable(false);
            int success = 0;
            StringBuilder errors = new StringBuilder();
            Map<String, Map<String, Double>> changes = model.getChanges();

            Map<String, GradeComponent> compMap = new HashMap<>();
            for (GradeComponent c : components) {
                compMap.put(c.getComponentId(), c);
            }

            for (String enrollId : changes.keySet()) {
                Map<String, Double> studentScores = changes.get(enrollId);
                for (String compId : studentScores.keySet()) {
                    Double score = studentScores.get(compId);
                    GradeComponent comp = compMap.get(compId);

                    if (comp != null) {
                        if (comp.getFullMarks() == null) {
                            errors.append("- Full marks is not set for '").append(comp.getName()).append("'\n");
                            continue;
                        }
                        if (score > comp.getFullMarks()) {
                            errors.append("- Marks can't be more than full marks for '").append(comp.getName()).append("'\n");
                            continue;
                        }
                    }

                    String res = InstructorService.enterGrade(enrollId, compId, score);
                    if (res.startsWith("Success"))
                        success++;
                    else
                        errors.append("- ").append(res).append("\n");
                }
            }

            String msg = "Saved " + success + " scores.";
            if (errors.length() > 0) {
                msg += "\n\nErrors:\n" + errors.toString();
                JOptionPane.showMessageDialog(this, msg, "Save Results", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, msg);
            }

            editBtn.setEnabled(true);
            saveBtn.setEnabled(false);
            table.setBackground(Color.WHITE);
            enterScores();
        });

        buttonPanel.add(editBtn);
        buttonPanel.add(saveBtn);
        buttonPanel.add(assignBtn);

        updateContent("Enter Scores", table, null, buttonPanel);
    }

    private void showClassStats() {
        if (selectedSectionId == null)
            return;

        String stats = InstructorService.getClassStats(selectedSectionId);
        JTextArea area = new JTextArea(stats);
        area.setEditable(false);
        area.setBorder(new EmptyBorder(20, 20, 20, 20));

        JScrollPane scroll = new JScrollPane(area);

        contentPanel.removeAll();
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Class Statistics");
        title.setFont(Theme.FONT_SECTION);
        title.setForeground(Theme.PRIMARY);
        title.setBorder(new EmptyBorder(10, 10, 10, 10));

        panel.add(title, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        contentPanel.add(panel, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private void showImportExportGrades() {
        if (selectedSectionId == null)
            return;

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JButton exportBtn = createStyledButton("Export CSV", Theme.PRIMARY);
        exportBtn.setPreferredSize(new Dimension(200, 50));

        JButton importBtn = createStyledButton("Import CSV", Theme.TEXT_LIGHT);
        importBtn.setPreferredSize(new Dimension(200, 50));

        exportBtn.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                String res = InstructorService.exportGradesCSV(selectedSectionId,
                        fc.getSelectedFile().getAbsolutePath());
                JOptionPane.showMessageDialog(this, res);
            }
        });

        importBtn.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                String res = InstructorService.importGradesCSV(selectedSectionId,
                        fc.getSelectedFile().getAbsolutePath());
                JOptionPane.showMessageDialog(this, res);
            }
        });

        gbc.gridy = 0;
        panel.add(exportBtn, gbc);
        gbc.gridy = 1;
        panel.add(importBtn, gbc);

        contentPanel.removeAll();
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Color.WHITE);
        main.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Import / Export");
        title.setFont(Theme.FONT_SECTION);
        title.setBorder(new EmptyBorder(10, 10, 10, 10));

        main.add(title, BorderLayout.NORTH);
        main.add(panel, BorderLayout.CENTER);

        contentPanel.add(main, BorderLayout.CENTER);
        contentPanel.revalidate();
        contentPanel.repaint();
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

    class SectionTableModel extends AbstractTableModel {
        private String[] columns = { "ID", "Course", "Time", "Room", "Enrolled" };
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

        public String getColumnName(int col) {
            return columns[col];
        }

        public Object getValueAt(int r, int c) {
            Section s = data.get(r);
            switch (c) {
                case 0:
                    return s.getSectionId();
                case 1:
                    return s.getCourseCode();
                case 2:
                    return s.getDayTime();
                case 3:
                    return s.getRoom();
                case 4:
                    return s.getCurrentEnrollment();
            }
            return null;
        }
    }

    class EnrollmentTableModel extends AbstractTableModel {
        private String[] columns = { "ID", "Student ID", "Name", "Roll No" };
        private List<Enrollment> data;

        public EnrollmentTableModel(List<Enrollment> data) {
            this.data = data;
        }

        public int getRowCount() {
            return data.size();
        }

        public int getColumnCount() {
            return columns.length;
        }

        public String getColumnName(int col) {
            return columns[col];
        }

        public Object getValueAt(int r, int c) {
            Enrollment e = data.get(r);
            edu.univ.erp.domain.Student s = UserDao.getStudentProfile(e.getStudentId());
            switch (c) {
                case 0:
                    return e.getEnrollmentId();
                case 1:
                    return e.getStudentId();
                case 2:
                    return s != null ? s.getFullName() : "N/A";
                case 3:
                    return s != null ? s.getRollNo() : "N/A";
            }
            return null;
        }
    }

    class ComponentTableModel extends AbstractTableModel {
        private String[] columns = { "ID", "Name", "Weight", "Full Marks" };
        private List<GradeComponent> data;

        public ComponentTableModel(List<GradeComponent> data) {
            this.data = data;
        }

        public int getRowCount() {
            return data.size();
        }

        public int getColumnCount() {
            return columns.length;
        }

        public String getColumnName(int col) {
            return columns[col];
        }

        public Object getValueAt(int r, int c) {
            GradeComponent g = data.get(r);
            switch (c) {
                case 0:
                    return g.getComponentId();
                case 1:
                    return g.getName();
                case 2:
                    return g.getWeight();
                case 3:
                    return g.getFullMarks();
            }
            return null;
        }
    }

    class ScoreTableModel extends AbstractTableModel {
        private List<Enrollment> enrollments;
        private List<GradeComponent> components;
        private Map<String, Map<String, Double>> grades;
        private Map<String, Map<String, Double>> changes;
        private boolean editable = false;

        public ScoreTableModel(List<Enrollment> enrollments, List<GradeComponent> components,
                Map<String, Map<String, Double>> grades) {
            this.enrollments = enrollments;
            this.components = components;
            this.grades = grades;
            this.changes = new HashMap<>();
        }

        public void setEditable(boolean e) {
            this.editable = e;
        }

        public Map<String, Map<String, Double>> getChanges() {
            return changes;
        }

        public int getRowCount() {
            return enrollments.size();
        }

        public int getColumnCount() {
            return 3 + components.size();
        }

        public String getColumnName(int col) {
            if (col == 0)
                return "ID";
            if (col == 1)
                return "Name";
            if (col == 2)
                return "Roll No";
            return components.get(col - 3).getName();
        }

        public boolean isCellEditable(int row, int col) {
            return editable && col >= 3;
        }

        public Object getValueAt(int r, int c) {
            Enrollment e = enrollments.get(r);
            if (c == 0)
                return e.getEnrollmentId();

            edu.univ.erp.domain.Student s = UserDao.getStudentProfile(e.getStudentId());
            if (c == 1)
                return s != null ? s.getFullName() : "";
            if (c == 2)
                return s != null ? s.getRollNo() : "";

            String compId = components.get(c - 3).getComponentId();

            if (changes.containsKey(e.getEnrollmentId()) &&
                    changes.get(e.getEnrollmentId()).containsKey(compId)) {
                return changes.get(e.getEnrollmentId()).get(compId);
            }

            if (grades.containsKey(e.getEnrollmentId())) {
                return grades.get(e.getEnrollmentId()).get(compId);
            }
            return null;
        }

        public void setValueAt(Object val, int r, int c) {
            if (val == null || val.toString().isEmpty())
                return;
            try {
                Double score = Double.parseDouble(val.toString());
                Enrollment e = enrollments.get(r);
                String compId = components.get(c - 3).getComponentId();

                changes.putIfAbsent(e.getEnrollmentId(), new HashMap<>());
                changes.get(e.getEnrollmentId()).put(compId, score);
            } catch (NumberFormatException ex) {

            }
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