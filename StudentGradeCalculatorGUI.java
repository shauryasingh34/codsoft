 import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;

public class StudentGradeCalculatorGUI extends JFrame {

    private JTextField nameField;
    private DefaultTableModel tableModel;
    private JTable subjectTable;
    private JLabel totalLabel, avgLabel, gradeLabel, statusLabel;
    private JProgressBar gradeBar;

    // Color theme
    private final Color BG = new Color(245, 247, 250);
    private final Color PRIMARY = new Color(63, 81, 181);
    private final Color PRIMARY_DARK = new Color(48, 63, 159);
    private final Color ACCENT = new Color(0, 150, 136);
    private final Color CARD_BG = Color.WHITE;
    private final Color TEXT_DARK = new Color(33, 33, 33);
    
    public StudentGradeCalculatorGUI() {
        setTitle("Student Grade Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(720, 640);
        setMinimumSize(new Dimension(620, 560));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildResultPanel(), BorderLayout.SOUTH);

        // seed with 3 subjects
        addSubjectRow("Subject 1");
        addSubjectRow("Subject 2");
        addSubjectRow("Subject 3");
    }

    // ---------------- HEADER ----------------
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY);
        header.setPreferredSize(new Dimension(100, 90));
        header.setBorder(new EmptyBorder(15, 25, 15, 25));

        JLabel title = new JLabel("\uD83C\uDF93 Student Grade Calculator");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);

        JPanel namePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        namePanel.setOpaque(false);
        JLabel nameLbl = new JLabel("Student Name:");
        nameLbl.setForeground(Color.WHITE);
        nameLbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        nameField = new JTextField(14);
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        namePanel.add(nameLbl);
        namePanel.add(nameField);

        header.add(title, BorderLayout.WEST);
        header.add(namePanel, BorderLayout.EAST);
        return header;
    }

    // ---------------- CENTER (table + controls) ----------------
    private JPanel buildCenterPanel() {
        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setBackground(BG);
        center.setBorder(new EmptyBorder(20, 25, 10, 25));

        tableModel = new DefaultTableModel(new Object[]{"Subject", "Marks (out of 100)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return true;
            }
            @Override
            public Class<?> getColumnClass(int col) {
                return String.class;
            }
        };

        subjectTable = new JTable(tableModel);
        subjectTable.setRowHeight(32);
        subjectTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subjectTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        subjectTable.getTableHeader().setBackground(PRIMARY_DARK);
        subjectTable.getTableHeader().setForeground(Color.WHITE);
        subjectTable.setSelectionBackground(new Color(197, 202, 233));
        subjectTable.setGridColor(new Color(224, 224, 224));

        JScrollPane scrollPane = new JScrollPane(subjectTable);
        scrollPane.setBorder(new LineBorder(new Color(220, 220, 220), 1));

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(CARD_BG);
        tableCard.setBorder(new CompoundBorder(
                new LineBorder(new Color(225, 225, 225), 1, true),
                new EmptyBorder(12, 12, 12, 12)));
        tableCard.add(scrollPane, BorderLayout.CENTER);

        // Buttons row
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnPanel.setBackground(BG);

        JButton addBtn = styledButton("+ Add Subject", ACCENT);
        addBtn.addActionListener(e -> addSubjectRow("Subject " + (tableModel.getRowCount() + 1)));

        JButton removeBtn = styledButton("- Remove Selected", new Color(229, 57, 53));
        removeBtn.addActionListener(e -> {
            int row = subjectTable.getSelectedRow();
            if (row != -1) {
                tableModel.removeRow(row);
            } else if (tableModel.getRowCount() > 0) {
                tableModel.removeRow(tableModel.getRowCount() - 1);
            }
        });

        JButton calcBtn = styledButton("Calculate Grade \u2192", PRIMARY);
        calcBtn.addActionListener(e -> calculateGrade());

        JButton resetBtn = styledButton("Reset", new Color(117, 117, 117));
        resetBtn.addActionListener(e -> resetAll());

        btnPanel.add(addBtn);
        btnPanel.add(removeBtn);
        btnPanel.add(calcBtn);
        btnPanel.add(resetBtn);

        center.add(tableCard, BorderLayout.CENTER);
        center.add(btnPanel, BorderLayout.SOUTH);

        return center;
    }

    private JButton styledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(10, 16, 10, 16));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            Color original = bg;
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(original.darker());
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(original);
            }
        });
        return btn;
    }

    // ---------------- RESULT PANEL ----------------
    private JPanel buildResultPanel() {
        JPanel resultPanel = new JPanel();
        resultPanel.setLayout(new BoxLayout(resultPanel, BoxLayout.Y_AXIS));
        resultPanel.setBackground(CARD_BG);
        resultPanel.setBorder(new CompoundBorder(
                new MatteBorder(2, 0, 0, 0, new Color(225, 225, 225)),
                new EmptyBorder(15, 25, 20, 25)));

        JPanel statsRow = new JPanel(new GridLayout(1, 3, 15, 0));
        statsRow.setOpaque(false);

        totalLabel = resultStatLabel("Total Marks: --");
        avgLabel = resultStatLabel("Average: --");
        gradeLabel = resultStatLabel("Grade: --");
        gradeLabel.setForeground(PRIMARY_DARK);
        gradeLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));

        statsRow.add(totalLabel);
        statsRow.add(avgLabel);
        statsRow.add(gradeLabel);

        gradeBar = new JProgressBar(0, 100);
        gradeBar.setStringPainted(true);
        gradeBar.setForeground(ACCENT);
        gradeBar.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gradeBar.setPreferredSize(new Dimension(100, 22));
        gradeBar.setBorder(new EmptyBorder(10, 0, 0, 0));

        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        statusLabel.setForeground(new Color(198, 40, 40));
        statusLabel.setBorder(new EmptyBorder(8, 0, 0, 0));

        resultPanel.add(statsRow);
        resultPanel.add(gradeBar);
        resultPanel.add(statusLabel);

        return resultPanel;
    }

    private JLabel resultStatLabel(String text) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lbl.setForeground(TEXT_DARK);
        return lbl;
    }

    // ---------------- LOGIC ----------------
    private void addSubjectRow(String defaultName) {
        tableModel.addRow(new Object[]{defaultName, ""});
    }

    private void resetAll() {
        tableModel.setRowCount(0);
        nameField.setText("");
        addSubjectRow("Subject 1");
        addSubjectRow("Subject 2");
        addSubjectRow("Subject 3");
        totalLabel.setText("Total Marks: --");
        avgLabel.setText("Average: --");
        gradeLabel.setText("Grade: --");
        gradeBar.setValue(0);
        gradeBar.setString("");
        statusLabel.setText(" ");
    }

    private void calculateGrade() {
        // make sure any active cell edit is committed
        if (subjectTable.isEditing()) {
            subjectTable.getCellEditor().stopCellEditing();
        }

        int rowCount = tableModel.getRowCount();
        if (rowCount == 0) {
            statusLabel.setText("Add at least one subject before calculating.");
            return;
        }

        int total = 0;
        int validSubjects = 0;

        for (int i = 0; i < rowCount; i++) {
            Object subjectObj = tableModel.getValueAt(i, 0);
            Object marksObj = tableModel.getValueAt(i, 1);

            String subjectName = (subjectObj == null) ? "" : subjectObj.toString().trim();
            String marksStr = (marksObj == null) ? "" : marksObj.toString().trim();

            if (subjectName.isEmpty()) {
                statusLabel.setText("Row " + (i + 1) + ": subject name cannot be empty.");
                return;
            }

            if (marksStr.isEmpty()) {
                statusLabel.setText("Row " + (i + 1) + " (" + subjectName + "): please enter marks.");
                return;
            }

            int marks;
            try {
                marks = Integer.parseInt(marksStr);
            } catch (NumberFormatException ex) {
                statusLabel.setText("Row " + (i + 1) + " (" + subjectName + "): marks must be a whole number.");
                return;
            }

            if (marks < 0 || marks > 100) {
                statusLabel.setText("Row " + (i + 1) + " (" + subjectName + "): marks must be between 0 and 100.");
                return;
            }

            total += marks;
            validSubjects++;
        }

        double average = (double) total / validSubjects;
        String grade = getGrade(average);
        Color gradeColor = getGradeColor(average);

        totalLabel.setText("Total Marks: " + total + " / " + (validSubjects * 100));
        avgLabel.setText(String.format("Average: %.2f%%", average));
        gradeLabel.setText("Grade: " + grade);
        gradeLabel.setForeground(gradeColor);

        gradeBar.setValue((int) Math.round(average));
        gradeBar.setForeground(gradeColor);
        gradeBar.setString(String.format("%.1f%%", average));

        String who = nameField.getText().trim().isEmpty() ? "Student" : nameField.getText().trim();
        statusLabel.setForeground(new Color(46, 125, 50));
        statusLabel.setText(who + "'s result calculated successfully \u2713");
    }

    private String getGrade(double percentage) {
        if (percentage >= 90) return "A+";
        if (percentage >= 80) return "A";
        if (percentage >= 70) return "B";
        if (percentage >= 60) return "C";
        if (percentage >= 50) return "D";
        if (percentage >= 40) return "E";
        return "F (Fail)";
    }

    private Color getGradeColor(double percentage) {
        if (percentage >= 80) return new Color(46, 125, 50);   // green
        if (percentage >= 60) return new Color(251, 140, 0);   // orange
        if (percentage >= 40) return new Color(230, 81, 0);    // deep orange
        return new Color(198, 40, 40);                          // red
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            StudentGradeCalculatorGUI app = new StudentGradeCalculatorGUI();
            app.setVisible(true);
        });
    }
}