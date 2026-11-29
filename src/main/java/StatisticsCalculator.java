import java.util.ArrayList;
import java.util.List;

/**
 * Marks statistics used by StudentService.
 * Mock 3 in the integration tests.
 */
public class StatisticsCalculator {

    public double average(List<Student> students) {
        if (students.isEmpty()) {
            return 0.0;
        }
        double sum = 0;
        for (Student student : students) {
            sum += student.getMarks();
        }
        return sum / students.size();
    }

    /** @return the student with the highest marks, or null for an empty list */
    public Student top(List<Student> students) {
        Student top = null;
        for (Student student : students) {
            if (top == null || student.getMarks() > top.getMarks()) {
                top = student;
            }
        }
        return top;
    }

    /** @return the student with the lowest marks, or null for an empty list */
    public Student lowest(List<Student> students) {
        Student lowest = null;
        for (Student student : students) {
            if (lowest == null || student.getMarks() < lowest.getMarks()) {
                lowest = student;
            }
        }
        return lowest;
    }

    /** @return the students whose marks are strictly above the threshold */
    public List<Student> above(List<Student> students, double threshold) {
        List<Student> result = new ArrayList<>();
        for (Student student : students) {
            if (student.getMarks() > threshold) {
                result.add(student);
            }
        }
        return result;
    }

    /** @return the percentage of students whose marks are at least passMark */
    public double passRate(List<Student> students, double passMark) {
        if (students.isEmpty()) {
            return 0.0;
        }
        int passed = 0;
        for (Student student : students) {
            if (student.getMarks() >= passMark) {
                passed++;
            }
        }
        return passed * 100.0 / students.size();
    }
}
