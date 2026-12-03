
package gui;

import database.DatabaseConnection;
import models.Student;
import repository.StudentRepository;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Mainframe extends JFrame {

    private final StudentRepository repository;

    private JTable studentTable;
    private DefaultTableModel tableModel;

    private JTextField searchField;
    private JLabel totalStudentsLabel;
    private JLabel averageLabel;

    private List<Student> allStudents = new ArrayList<>();
    private List<Student> visibleStudents = new ArrayList<>();

    private final Color NAVY = new Color(25, 35, 65);
    private final Color BACKGROUND = new Color(245, 247, 251);
    private final Color BLUE = new Color(55, 105, 220);

    public Mainframe() {

        repository = new StudentRepository();

        setTitle("Student Management System");
        setSize(1150, 720);
        setMinimumSize(new Dimension(950, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);
        add(createMainContent(), BorderLayout.CENTER);

        loadStudents();
    }

    private JPanel createSidebar() {

        JPanel sidebar = new JPanel();
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(30, 20, 20, 20));

        JLabel logo = new JLabel("STUDENT");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Arial", Font.BOLD, 25));

        JLabel subtitle = new JLabel("MANAGEMENT SYSTEM");
        subtitle.setForeground(new Color(180, 190, 215));
        subtitle.setFont(new Font("Arial", Font.PLAIN, 10));

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(subtitle);
        sidebar.add(Box.createVerticalStrut(55));

        sidebar.add(createSidebarLabel("Dashboard"));
        sidebar.add(Box.createVerticalStrut(20));
        sidebar.add(createSidebarLabel("Students"));
        sidebar.add(Box.createVerticalStrut(20));
        sidebar.add(createSidebarLabel("Student Records"));

        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("Student System v1.0");
        footer.setForeground(new Color(160, 170, 195));
        footer.setFont(new Font("Arial", Font.PLAIN, 11));

        sidebar.add(footer);

        return sidebar;
    }

    private JLabel createSidebarLabel(String text) {

        JLabel label = new JLabel("   " + text);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.PLAIN, 15));
        label.setMaximumSize(new Dimension(200, 40));

        return label;
    }

    private JPanel createMainContent() {

        JPanel content = new JPanel(new BorderLayout(0, 25));
        content.setBackground(BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(30, 35, 30, 35));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 29));
        title.setForeground(NAVY);

        JLabel description = new JLabel("Manage students and academic records");
        description.setFont(new Font("Arial", Font.PLAIN, 13));
        description.setForeground(Color.GRAY);

        heading.add(title);
        heading.add(Box.createVerticalStrut(6));
        heading.add(description);

        topPanel.add(heading, BorderLayout.WEST);

        JPanel cards = createCards();

        JPanel center = new JPanel(new BorderLayout(0, 20));
        center.setOpaque(false);
        center.add(cards, BorderLayout.NORTH);
        center.add(createStudentPanel(), BorderLayout.CENTER);

        content.add(topPanel, BorderLayout.NORTH);
        content.add(center, BorderLayout.CENTER);

        return content;
    }

    private JPanel createCards() {

        JPanel cards = new JPanel(new GridLayout(1, 2, 20, 0));
        cards.setOpaque(false);

        totalStudentsLabel = new JLabel("0");
        averageLabel = new JLabel("0.00");

        cards.add(createCard("TOTAL STUDENTS", totalStudentsLabel));
        cards.add(createCard("AVERAGE GRADE", averageLabel));

        return cards;
    }

    private JPanel createCard(String title, JLabel value) {

        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 233, 240)),
                BorderFactory.createEmptyBorder(20, 22, 20, 22)
        ));

        JLabel heading = new JLabel(title);
        heading.setForeground(Color.GRAY);
        heading.setFont(new Font("Arial", Font.BOLD, 12));

        value.setForeground(NAVY);
        value.setFont(new Font("Arial", Font.BOLD, 30));

        card.add(heading);
        card.add(Box.createVerticalStrut(12));
        card.add(value);

        return card;
    }

    private JPanel createStudentPanel() {

        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 233, 240)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel heading = new JLabel("Student Directory");
        heading.setFont(new Font("Arial", Font.BOLD, 19));
        heading.setForeground(NAVY);

        searchField = new JTextField(18);
        searchField.setFont(new Font("Arial", Font.PLAIN, 13));
        searchField.setPreferredSize(new Dimension(200, 35));

        searchField.addActionListener(e -> filterStudents());

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);

        header.add(heading, BorderLayout.WEST);
        header.add(searchPanel, BorderLayout.EAST);

        String[] columns = {
                "Name", "Surname", "Email", "Year", "Average"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentTable = new JTable(tableModel);
        studentTable.setRowHeight(35);
        studentTable.setFont(new Font("Arial", Font.PLAIN, 13));
        studentTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12)
        );
        studentTable.getTableHeader().setBackground(
                new Color(240, 243, 249)
        );

        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(
                new Color(235, 237, 242)
        ));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);

        JButton addButton = createButton("Add Student", BLUE);
        JButton editButton = createButton("Edit", new Color(90, 100, 120));
        JButton deleteButton = createButton("Delete", new Color(200, 65, 75));
        JButton refreshButton = createButton("Refresh", NAVY);

        addButton.addActionListener(e -> addStudent());
        editButton.addActionListener(e -> editStudent());
        deleteButton.addActionListener(e -> deleteStudent());
        refreshButton.addActionListener(e -> loadStudents());

        buttons.add(refreshButton);
        buttons.add(deleteButton);
        buttons.add(editButton);
        buttons.add(addButton);

        panel.add(header, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setPreferredSize(new Dimension(115, 36));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void loadStudents() {

        try {
            allStudents = repository.getAllStudents();
            filterStudents();

        } catch (Exception e) {
            showError("Unable to load students: " + e.getMessage());
        }
    }

    private void filterStudents() {

        String query = searchField.getText().trim().toLowerCase();

        visibleStudents.clear();
        tableModel.setRowCount(0);

        for (Student student : allStudents) {

            String fullName = student.getName().toLowerCase();
            String surname = student.getSurname().toLowerCase();
            String email = student.getEmail().toLowerCase();

            if (fullName.contains(query)
                    || surname.contains(query)
                    || email.contains(query)) {

                visibleStudents.add(student);

                tableModel.addRow(new Object[]{
                        student.getName(),
                        student.getSurname(),
                        student.getEmail(),
                        student.getYear(),
                        String.format("%.2f", student.calculateAverageGrade())
                });
            }
        }

        totalStudentsLabel.setText(String.valueOf(allStudents.size()));

        double average = allStudents.stream()
                .mapToDouble(Student::calculateAverageGrade)
                .filter(value -> value > 0)
                .average()
                .orElse(0);

        averageLabel.setText(String.format("%.2f", average));
    }

    private void addStudent() {

        Student student = showStudentForm(null);

        if (student == null) {
            return;
        }

        try {

            if (repository.findByEmail(student.getEmail()) != null) {
                showError("A student with this email already exists.");
                return;
            }

            repository.addStudent(student);
            loadStudents();

            JOptionPane.showMessageDialog(
                    this,
                    "Student successfully added."
            );

        } catch (Exception e) {
            showError("Unable to add student: " + e.getMessage());
        }
    }

    private void editStudent() {

        int row = studentTable.getSelectedRow();

        if (row < 0) {
            showError("Please select a student first.");
            return;
        }

        Student selected = visibleStudents.get(row);
        Student updated = showStudentForm(selected);

        if (updated == null) {
            return;
        }

        try {

            Student existing = repository.findByEmail(updated.getEmail());

            if (existing != null
                    && !existing.getId().equals(selected.getId())) {
                showError("This email is already used by another student.");
                return;
            }

            repository.updateStudent(updated);
            loadStudents();

            JOptionPane.showMessageDialog(
                    this,
                    "Student successfully updated."
            );

        } catch (Exception e) {
            showError("Unable to update student: " + e.getMessage());
        }
    }

    private void deleteStudent() {

        int row = studentTable.getSelectedRow();

        if (row < 0) {
            showError("Please select a student first.");
            return;
        }

        Student selected = visibleStudents.get(row);

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete "
                        + selected.getName() + " " + selected.getSurname() + "?",
                "Confirm deletion",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation == JOptionPane.YES_OPTION) {

            try {
                repository.deleteStudent(selected.getId());
                loadStudents();

                JOptionPane.showMessageDialog(
                        this,
                        "Student successfully deleted."
                );

            } catch (Exception e) {
                showError("Unable to delete student: " + e.getMessage());
            }
        }
    }

    private Student showStudentForm(Student existing) {

        JTextField nameField = new JTextField(
                existing == null ? "" : existing.getName()
        );

        JTextField surnameField = new JTextField(
                existing == null ? "" : existing.getSurname()
        );

        JTextField emailField = new JTextField(
                existing == null ? "" : existing.getEmail()
        );

        JTextField yearField = new JTextField(
                existing == null ? "" : String.valueOf(existing.getYear())
        );

        JTextField gradesField = new JTextField(
                existing == null ? "" : formatGrades(existing.getGrades())
        );

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));

        form.add(new JLabel("Name:"));
        form.add(nameField);

        form.add(new JLabel("Surname:"));
        form.add(surnameField);

        form.add(new JLabel("Email:"));
        form.add(emailField);

        form.add(new JLabel("Study year:"));
        form.add(yearField);

        form.add(new JLabel("Grades:"));
        form.add(gradesField);

        form.add(new JLabel(""));
        form.add(new JLabel("Example: Java=9, Database=8"));

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                existing == null ? "Add Student" : "Edit Student",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return null;
        }

        try {

            String name = nameField.getText().trim();
            String surname = surnameField.getText().trim();
            String email = emailField.getText().trim();
            int year = Integer.parseInt(yearField.getText().trim());

            if (name.isEmpty() || surname.isEmpty() || email.isEmpty()) {
                throw new IllegalArgumentException("All fields are required.");
            }

            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                throw new IllegalArgumentException("Invalid email address.");
            }

            if (year < 1 || year > 4) {
                throw new IllegalArgumentException("Study year must be between 1 and 4.");
            }

            Map<String, Integer> grades = parseGrades(
                    gradesField.getText()
            );

            if (existing == null) {
                return new Student(name, surname, email, year, grades);
            }

            return new Student(
                    existing.getId(),
                    name,
                    surname,
                    email,
                    year,
                    grades
            );

        } catch (Exception e) {

            showError("Invalid data: " + e.getMessage());
            return null;
        }
    }

    private Map<String, Integer> parseGrades(String input) {

        Map<String, Integer> grades = new HashMap<>();

        if (input.trim().isEmpty()) {
            return grades;
        }

        String[] entries = input.split(",");

        for (String entry : entries) {

            String[] parts = entry.trim().split("=");

            if (parts.length != 2 || parts[0].trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Use format Subject=Grade, for example Java=9"
                );
            }

            String subject = parts[0].trim();
            int grade = Integer.parseInt(parts[1].trim());

            if (grade < 5 || grade > 10) {
                throw new IllegalArgumentException(
                        "Grades must be between 5 and 10."
                );
            }

            grades.put(subject, grade);
        }

        return grades;
    }

    private String formatGrades(Map<String, Integer> grades) {

        StringBuilder result = new StringBuilder();

        for (Map.Entry<String, Integer> entry : grades.entrySet()) {

            if (result.length() > 0) {
                result.append(", ");
            }

            result.append(entry.getKey())
                    .append("=")
                    .append(entry.getValue());
        }

        return result.toString();
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
