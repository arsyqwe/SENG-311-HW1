import java.util.List;

/**
 * Storage abstraction used by StudentService.
 * Mock 1 in the integration tests.
 */
public interface StudentRepository {

    void save(Student student);

    /** @return the student with this PRN, or null if there is none */
    Student findByPrn(String prn);

    /** @return the first student with this name (case-insensitive), or null */
    Student findByName(String name);

    /** @return the student at this position, or null if out of range */
    Student findByPosition(int position);

    List<Student> findAll();

    /** @return true if a student with this PRN existed and was replaced */
    boolean replace(String prn, Student updated);

    /** @return true if a student with this PRN existed and was removed */
    boolean remove(String prn);

    int count();
}
