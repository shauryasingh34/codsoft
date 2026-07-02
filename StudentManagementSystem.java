import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages the collection of students.
 * Provides add, remove, update, search, and display operations,
 * plus file-based persistence (CSV) so data survives between runs.
 */
public class StudentManagementSystem {

    private final List<Student> students;
    private final String dataFilePath;

    public StudentManagementSystem(String dataFilePath) {
        this.students = new ArrayList<>();
        this.dataFilePath = dataFilePath;
        loadFromFile();
    }

    /**
     * Adds a new student. Returns false if a student with the same
     * roll number already exists (roll numbers must be unique).
     */
    public boolean addStudent(Student student) {
        if (findByRollNumber(student.getRollNumber()) != null) {
            return false;
        }
        students.add(student);
        saveToFile();
        return true;
    }

    /**
     * Removes a student by roll number. Returns true if removed.
     */
    public boolean removeStudent(String rollNumber) {
        Student found = findByRollNumber(rollNumber);
        if (found != null) {
            students.remove(found);
            saveToFile();
            return true;
        }
        return false;
    }

    /**
     * Updates an existing student's details (matched by roll number).
     */
    public boolean updateStudent(String rollNumber, Student updated) {
        Student existing = findByRollNumber(rollNumber);
        if (existing == null) {
            return false;
        }
        existing.setName(updated.getName());
        existing.setGrade(updated.getGrade());
        existing.setAge(updated.getAge());
        existing.setEmail(updated.getEmail());
        existing.setPhone(updated.getPhone());
        saveToFile();
        return true;
    }

    public Student findByRollNumber(String rollNumber) {
        for (Student s : students) {
            if (s.getRollNumber().equalsIgnoreCase(rollNumber)) {
                return s;
            }
        }
        return null;
    }

    /**
     * Searches by name (partial, case-insensitive match) or roll number.
     */
    public List<Student> search(String keyword) {
        List<Student> results = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return results;
        }
        String key = keyword.trim().toLowerCase();
        for (Student s : students) {
            if (s.getName().toLowerCase().contains(key)
                    || s.getRollNumber().toLowerCase().contains(key)) {
                results.add(s);
            }
        }
        return results;
    }

    public List<Student> getAllStudents() {
        return new ArrayList<>(students);
    }

    public int getStudentCount() {
        return students.size();
    }

    // ---------------- FILE PERSISTENCE (CSV) ----------------

    public void saveToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(dataFilePath))) {
            writer.write("RollNumber,Name,Grade,Age,Email,Phone");
            writer.newLine();
            for (Student s : students) {
                writer.write(s.toCsvLine());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error saving student data: " + e.getMessage());
        }
    }

    public void loadFromFile() {
        File file = new File(dataFilePath);
        if (!file.exists()) {
            return;
        }
        students.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean firstLine = true;
            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue; // skip header
                }
                if (line.trim().isEmpty()) continue;
                Student s = Student.fromCsvLine(line);
                if (s != null) {
                    students.add(s);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading student data: " + e.getMessage());
        }
    }
}