import java.io.Serializable;

/**
 * Represents an individual student record.
 */
public class Student implements Serializable {

    private static final long serialVersionUID = 1L;

    private String rollNumber;
    private String name;
    private String grade;
    private int age;
    private String email;
    private String phone;

    public Student(String rollNumber, String name, String grade, int age, String email, String phone) {
        this.rollNumber = rollNumber;
        this.name = name;
        this.grade = grade;
        this.age = age;
        this.email = email;
        this.phone = phone;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    /**
     * Serializes this student to a single CSV line.
     * Commas inside fields are escaped to keep the format simple and robust.
     */
    public String toCsvLine() {
        return escape(rollNumber) + "," + escape(name) + "," + escape(grade) + ","
                + age + "," + escape(email) + "," + escape(phone);
    }

    /**
     * Parses a CSV line (as produced by toCsvLine) back into a Student.
     */
    public static Student fromCsvLine(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length < 6) {
            return null;
        }
        String rollNumber = unescape(parts[0]);
        String name = unescape(parts[1]);
        String grade = unescape(parts[2]);
        int age;
        try {
            age = Integer.parseInt(parts[3].trim());
        } catch (NumberFormatException e) {
            age = 0;
        }
        String email = unescape(parts[4]);
        String phone = unescape(parts[5]);
        return new Student(rollNumber, name, grade, age, email, phone);
    }

    private static String escape(String value) {
        if (value == null) return "";
        return value.replace(",", ";").trim();
    }

    private static String unescape(String value) {
        return value == null ? "" : value.trim();
    }

    @Override
    public String toString() {
        return "Roll No: " + rollNumber + " | Name: " + name + " | Grade: " + grade
                + " | Age: " + age + " | Email: " + email + " | Phone: " + phone;
    }
}