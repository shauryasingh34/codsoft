import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;

/**
 * Advanced Swing GUI for the Student Management System.
 * Provides add / edit / delete / search / display-all functionality
 * backed by StudentManagementSystem, which persists data to a CSV file.
 */
public class StudentManagementGUI extends JFrame {

    private final StudentManagementSystem sms = new StudentManagementSystem("students.csv");

    // Theme
    private final Color BG = new Color(244, 246, 250);
    private final Color SIDEBAR = new Color(34, 40, 49);
    private final Color SIDEBAR_ACCENT = new Color(0, 173, 181);
    private final Color CARD = Color.WHITE;
    private final Color PRIMARY = new Color(0, 173, 181);
    private final Color PRIMARY_DARK = new Color(0, 140, 148);
    private final Color DANGER = new Color(229, 57, 53);
    private final Color SUCCESS = new Color(67, 160, 71);
    private final Color TEXT_DARK = new Color(34, 40, 49);
    private final Color TEXT_MUTED = new Color(120, 130, 140);

    // Table
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;
    private JLabel countLabel;
    private JLabel statusLabel;

    private static final String[] GRADES = {"A+", "A", "B", "C", "D", "F"};
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9+\\-\\s()]{7,15}$");

    public StudentManagementGUI() {
        setTitle("Student Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setMinimumSize(new Dimension(880, 560));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        add(buildSidebar(), BorderLayout.WEST);
        add(buildMainPanel(), BorderLayout.CENTER);

        refreshTable(sms.getAllStudents());
    }

    // ============================================================
    // SIDEBAR
    // ============================================================
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR);
        sidebar.setPreferredSize(new Dimension(220, 100));
        sidebar.setBorder(new EmptyBorder(25, 18, 25, 18));

        JLabel logo = new JLabel("\uD83C\uDF93 SMS Portal");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Student Management");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(new Color(170, 180, 190));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setBorder(new EmptyBorder(2, 0, 30, 0));

        JButton addBtn = sidebarButton("\u2795  Add Student");
        addBtn.addActionListener(e -> openStudentDialog(null));

        JButton editBtn = sidebarButton("\u270F\uFE0F  Edit Selected");
        editBtn.addActionListener(e -> editSelected());

        JButton deleteBtn = sidebarButton("\uD83D\uDDD1\uFE0F  Delete Selected");
        deleteBtn.addActionListener(e -> deleteSelected());

        JButton refreshBtn = sidebarButton("\uD83D\uDD04  Show All");
        refreshBtn.addActionListener(e -> {
            searchField.setText("");
            refreshTable(sms.getAllStudents());
            setStatus("Showing all students.", false);
        });

        JButton exitBtn = sidebarButton("\u23FB  Exit");
        exitBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to exit?", "Confirm Exit",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });

        sidebar.add(logo);
        sidebar.add(sub);
        sidebar.add(addBtn);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(editBtn);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(deleteBtn);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(refreshBtn);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(exitBtn);

        return sidebar;
    }

    private JButton sidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(SIDEBAR);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(12, 10, 12, 10));
        btn.setFocusPainted(false);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(500, 45));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(50, 58, 70));
                btn.setForeground(SIDEBAR_ACCENT);
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(SIDEBAR);
                btn.setForeground(Color.WHITE);
            }
        });
        return btn;
    }

    // ============================================================
    // MAIN PANEL (search bar + table + status)
    // ============================================================
    private JPanel buildMainPanel() {
        JPanel main = new JPanel(new BorderLayout(0, 15));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(25, 25, 20, 25));

        // --- Header: title + search ---
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("All Students");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(TEXT_DARK);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);

        searchField = new JTextField(18);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setBorder(new CompoundBorder(
                new LineBorder(new Color(200, 200, 200), 1, true),
                new EmptyBorder(8, 12, 8, 12)));
        searchField.addActionListener(e -> performSearch());

        JButton searchBtn = smallButton("Search", PRIMARY);
        searchBtn.addActionListener(e -> performSearch());

        JButton clearBtn = smallButton("Clear", TEXT_MUTED);
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            refreshTable(sms.getAllStudents());
            setStatus("Showing all students.", false);
        });

        searchPanel.add(new JLabel("\uD83D\uDD0D"));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(clearBtn);

        header.add(title, BorderLayout.WEST);
        header.add(searchPanel, BorderLayout.EAST);

        // --- Table ---
        tableModel = new DefaultTableModel(
                new Object[]{"Roll No", "Name", "Grade", "Age", "Email", "Phone"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(30);
        table.setSelectionBackground(new Color(178, 235, 242));
        table.setSelectionForeground(TEXT_DARK);
        table.setGridColor(new Color(230, 230, 230));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(PRIMARY_DARK);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setReorderingAllowed(false);

        // double-click to edit
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editSelected();
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new LineBorder(new Color(225, 225, 225), 1));

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(CARD);
        tableCard.setBorder(new CompoundBorder(
                new LineBorder(new Color(225, 225, 225), 1, true),
                new EmptyBorder(10, 10, 10, 10)));
        tableCard.add(scrollPane, BorderLayout.CENTER);

        // --- Footer status ---
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(8, 2, 0, 2));

        countLabel = new JLabel();
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        countLabel.setForeground(TEXT_MUTED);

        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));

        footer.add(countLabel, BorderLayout.WEST);
        footer.add(statusLabel, BorderLayout.EAST);

        main.add(header, BorderLayout.NORTH);
        main.add(tableCard, BorderLayout.CENTER);
        main.add(footer, BorderLayout.SOUTH);

        return main;
    }

    private JButton smallButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(color);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ============================================================
    // TABLE / SEARCH HELPERS
    // ============================================================
    private void refreshTable(List<Student> students) {
        tableModel.setRowCount(0);
        for (Student s : students) {
            tableModel.addRow(new Object[]{
                    s.getRollNumber(), s.getName(), s.getGrade(),
                    s.getAge(), s.getEmail(), s.getPhone()
            });
        }
        countLabel.setText(students.size() + " student(s) listed  \u2022  "
                + sms.getStudentCount() + " total in system");
    }

    private void performSearch() {
        String key = searchField.getText().trim();
        if (key.isEmpty()) {
            refreshTable(sms.getAllStudents());
            setStatus("Showing all students.", false);
            return;
        }
        List<Student> results = sms.search(key);
        refreshTable(results);
        if (results.isEmpty()) {
            setStatus("No students matched \"" + key + "\".", true);
        } else {
            setStatus(results.size() + " result(s) found for \"" + key + "\".", false);
        }
    }

    private String getSelectedRollNumber() {
        int row = table.getSelectedRow();
        if (row == -1) {
            return null;
        }
        return tableModel.getValueAt(row, 0).toString();
    }

    private void editSelected() {
        String rollNo = getSelectedRollNumber();
        if (rollNo == null) {
            setStatus("Please select a student in the table first.", true);
            return;
        }
        Student existing = sms.findByRollNumber(rollNo);
        if (existing != null) {
            openStudentDialog(existing);
        }
    }

    private void deleteSelected() {
        String rollNo = getSelectedRollNumber();
        if (rollNo == null) {
            setStatus("Please select a student in the table first.", true);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete student with roll number " + rollNo + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean removed = sms.removeStudent(rollNo);
            refreshTable(sms.getAllStudents());
            setStatus(removed ? "Student removed successfully." : "Failed to remove student.", !removed);
        }
    }

    private void setStatus(String message, boolean isError) {
        statusLabel.setForeground(isError ? DANGER : SUCCESS);
        statusLabel.setText(message);
    }

    // ============================================================
    // ADD / EDIT DIALOG
    // ============================================================
    private void openStudentDialog(Student studentToEdit) {
        boolean isEdit = studentToEdit != null;

        JDialog dialog = new JDialog(this, isEdit ? "Edit Student" : "Add New Student", true);
        dialog.setSize(420, 480);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(CARD);
        dialog.setLayout(new BorderLayout());

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(CARD);
        form.setBorder(new EmptyBorder(20, 25, 10, 25));

        JLabel header = new JLabel(isEdit ? "Edit Student Details" : "New Student Details");
        header.setFont(new Font("Segoe UI", Font.BOLD, 18));
        header.setForeground(TEXT_DARK);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.setBorder(new EmptyBorder(0, 0, 15, 0));
        form.add(header);

        JTextField rollField = formField(form, "Roll Number *");
        JTextField nameField = formField(form, "Full Name *");

        JLabel gradeLbl = new JLabel("Grade *");
        gradeLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gradeLbl.setForeground(TEXT_MUTED);
        gradeLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        gradeLbl.setBorder(new EmptyBorder(8, 0, 2, 0));
        form.add(gradeLbl);

        JComboBox<String> gradeBox = new JComboBox<>(GRADES);
        gradeBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gradeBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        gradeBox.setMaximumSize(new Dimension(5000, 36));
        form.add(gradeBox);

        JTextField ageField = formField(form, "Age *");
        JTextField emailField = formField(form, "Email *");
        JTextField phoneField = formField(form, "Phone *");

        if (isEdit) {
            rollField.setText(studentToEdit.getRollNumber());
            rollField.setEditable(false);
            rollField.setBackground(new Color(240, 240, 240));
            nameField.setText(studentToEdit.getName());
            gradeBox.setSelectedItem(studentToEdit.getGrade());
            ageField.setText(String.valueOf(studentToEdit.getAge()));
            emailField.setText(studentToEdit.getEmail());
            phoneField.setText(studentToEdit.getPhone());
        }

        JLabel errorLabel = new JLabel(" ");
        errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        errorLabel.setForeground(DANGER);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        errorLabel.setBorder(new EmptyBorder(10, 0, 0, 0));
        form.add(errorLabel);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setBackground(CARD);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cancelBtn.setFocusPainted(false);
        cancelBtn.addActionListener(e -> dialog.dispose());

        JButton saveBtn = new JButton(isEdit ? "Save Changes" : "Add Student");
        saveBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setBackground(PRIMARY);
        saveBtn.setFocusPainted(false);
        saveBtn.setBorder(new EmptyBorder(8, 16, 8, 16));
        saveBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        saveBtn.addActionListener(e -> {
            String roll = rollField.getText().trim();
            String name = nameField.getText().trim();
            String grade = (String) gradeBox.getSelectedItem();
            String ageStr = ageField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();

            String validationError = validateInput(roll, name, ageStr, email, phone);
            if (validationError != null) {
                errorLabel.setText(validationError);
                return;
            }

            int age = Integer.parseInt(ageStr);
            Student student = new Student(roll, name, grade, age, email, phone);

            if (isEdit) {
                boolean updated = sms.updateStudent(roll, student);
                if (updated) {
                    refreshTable(sms.getAllStudents());
                    setStatus("Student \"" + name + "\" updated successfully.", false);
                    dialog.dispose();
                } else {
                    errorLabel.setText("Could not update student. Please try again.");
                }
            } else {
                boolean added = sms.addStudent(student);
                if (added) {
                    refreshTable(sms.getAllStudents());
                    setStatus("Student \"" + name + "\" added successfully.", false);
                    dialog.dispose();
                } else {
                    errorLabel.setText("A student with roll number \"" + roll + "\" already exists.");
                }
            }
        });

        btnPanel.add(cancelBtn);
        btnPanel.add(saveBtn);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private JTextField formField(JPanel form, String labelText) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(TEXT_MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(new EmptyBorder(8, 0, 2, 0));

        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(5000, 36));
        field.setBorder(new CompoundBorder(
                new LineBorder(new Color(200, 200, 200), 1, true),
                new EmptyBorder(6, 10, 6, 10)));

        form.add(label);
        form.add(field);
        return field;
    }

    // ============================================================
    // VALIDATION
    // ============================================================
    private String validateInput(String roll, String name, String ageStr, String email, String phone) {
        if (roll.isEmpty()) return "Roll number cannot be empty.";
        if (name.isEmpty()) return "Name cannot be empty.";
        if (!name.matches("[a-zA-Z .'-]+")) return "Name should contain only letters and spaces.";
        if (ageStr.isEmpty()) return "Age cannot be empty.";

        int age;
        try {
            age = Integer.parseInt(ageStr);
        } catch (NumberFormatException e) {
            return "Age must be a whole number.";
        }
        if (age <= 0 || age > 120) return "Age must be between 1 and 120.";

        if (email.isEmpty()) return "Email cannot be empty.";
        if (!EMAIL_PATTERN.matcher(email).matches()) return "Please enter a valid email address.";

        if (phone.isEmpty()) return "Phone number cannot be empty.";
        if (!PHONE_PATTERN.matcher(phone).matches()) return "Please enter a valid phone number.";

        return null; // no errors
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            StudentManagementGUI app = new StudentManagementGUI();
            app.setVisible(true);
        });
    }
}