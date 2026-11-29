import java.util.ArrayList;
import java.util.List;

/**
 * Real repository backed by an ArrayList.
 * Used in integration tests where no mock is wanted.
 */
public class InMemoryStudentRepository implements StudentRepository {

    private final List<Student> students = new ArrayList<>();

    @Override
    public void save(Student student) {
        students.add(student);
    }

    @Override
    public Student findByPrn(String prn) {
        for (Student student : students) {
            if (student.getPrn().equals(prn)) {
                return student;
            }
        }
        return null;
    }

    @Override
    public Student findByName(String name) {
        for (Student student : students) {
            if (student.getName().equalsIgnoreCase(name)) {
                return student;
            }
        }
        return null;
    }

    @Override
    public Student findByPosition(int position) {
        if (position < 0 || position >= students.size()) {
            return null;
        }
        return students.get(position);
    }

    @Override
    public List<Student> findAll() {
        return new ArrayList<>(students);
    }

    @Override
    public boolean replace(String prn, Student updated) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getPrn().equals(prn)) {
                students.set(i, updated);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean remove(String prn) {
        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getPrn().equals(prn)) {
                students.remove(i);
                return true;
            }
        }
        return false;
    }

    @Override
    public int count() {
        return students.size();
    }
}
