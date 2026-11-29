import java.util.List;

/**
 * Class under integration test. It depends on three collaborators that are
 * replaced by mocks in the tests: StudentRepository, StudentValidator and
 * StatisticsCalculator.
 */
public class StudentService {

    private final StudentRepository repository;
    private final StudentValidator validator;
    private final StatisticsCalculator statistics;

    public StudentService(StudentRepository repository,
                          StudentValidator validator,
                          StatisticsCalculator statistics) {
        this.repository = repository;
        this.validator = validator;
        this.statistics = statistics;
    }

    // ---------- add ----------

    public void addStudent(Student student)
            throws StudentExceptions.InvalidStudentDataException,
                   StudentExceptions.DuplicatePRNException {
        if (student == null) {
            throw new StudentExceptions.InvalidStudentDataException("Student cannot be null");
        }
        if (!validator.isValidPrn(student.getPrn())) {
            throw new StudentExceptions.InvalidStudentDataException("Invalid PRN: " + student.getPrn());
        }
        if (!validator.isValidName(student.getName())) {
            throw new StudentExceptions.InvalidStudentDataException("Invalid name");
        }
        if (!validator.isValidDob(student.getDob())) {
            throw new StudentExceptions.InvalidStudentDataException("Invalid date of birth: " + student.getDob());
        }
        if (!validator.isValidMarks(student.getMarks())) {
            throw new StudentExceptions.InvalidStudentDataException("Invalid marks value: " + student.getMarks());
        }
        if (repository.findByPrn(student.getPrn()) != null) {
            throw new StudentExceptions.DuplicatePRNException(student.getPrn());
        }
        repository.save(student);
    }

    // ---------- search ----------

    public Student searchByPrn(String prn)
            throws StudentExceptions.InvalidSearchCriteriaException,
                   StudentExceptions.StudentNotFoundException {
        if (!validator.isValidPrn(prn)) {
            throw new StudentExceptions.InvalidSearchCriteriaException("Invalid PRN: " + prn);
        }
        Student found = repository.findByPrn(prn);
        if (found == null) {
            throw new StudentExceptions.StudentNotFoundException("PRN: " + prn);
        }
        return found;
    }

    public Student searchByName(String name)
            throws StudentExceptions.InvalidSearchCriteriaException,
                   StudentExceptions.StudentNotFoundException {
        if (!validator.isValidName(name)) {
            throw new StudentExceptions.InvalidSearchCriteriaException("Name cannot be empty");
        }
        Student found = repository.findByName(name);
        if (found == null) {
            throw new StudentExceptions.StudentNotFoundException("Name: " + name);
        }
        return found;
    }

    public Student searchByPosition(int position)
            throws StudentExceptions.InvalidSearchCriteriaException,
                   StudentExceptions.StudentNotFoundException {
        if (position < 0) {
            throw new StudentExceptions.InvalidSearchCriteriaException("Position cannot be negative");
        }
        Student found = repository.findByPosition(position);
        if (found == null) {
            throw new StudentExceptions.StudentNotFoundException("Position: " + position);
        }
        return found;
    }

    // ---------- update / delete ----------

    public void updateStudent(String prn, Student updated)
            throws StudentExceptions.StudentUpdateException,
                   StudentExceptions.InvalidUpdateDataException {
        if (!validator.isValidPrn(prn)) {
            throw new StudentExceptions.InvalidUpdateDataException("Invalid PRN: " + prn);
        }
        if (!validator.isValidStudent(updated)) {
            throw new StudentExceptions.InvalidUpdateDataException("Updated student data is not valid");
        }
        if (!repository.replace(prn, updated)) {
            throw new StudentExceptions.StudentUpdateException("Student with PRN " + prn + " not found");
        }
    }

    public void deleteStudent(String prn)
            throws StudentExceptions.StudentDeletionException,
                   StudentExceptions.InvalidPRNException {
        if (!validator.isValidPrn(prn)) {
            throw new StudentExceptions.InvalidPRNException(prn);
        }
        if (!repository.remove(prn)) {
            throw new StudentExceptions.StudentDeletionException("Student with PRN " + prn + " not found");
        }
    }

    // ---------- statistics ----------

    public int getStudentCount() {
        return repository.count();
    }

    public double getAverageMarks() throws StudentExceptions.EmptyStudentListException {
        List<Student> all = repository.findAll();
        if (all.isEmpty()) {
            throw new StudentExceptions.EmptyStudentListException();
        }
        return statistics.average(all);
    }

    public Student getTopStudent() throws StudentExceptions.EmptyStudentListException {
        List<Student> all = repository.findAll();
        if (all.isEmpty()) {
            throw new StudentExceptions.EmptyStudentListException();
        }
        return statistics.top(all);
    }

    public Student getLowestStudent() throws StudentExceptions.EmptyStudentListException {
        List<Student> all = repository.findAll();
        if (all.isEmpty()) {
            throw new StudentExceptions.EmptyStudentListException();
        }
        return statistics.lowest(all);
    }

    public List<Student> getStudentsAbove(double threshold)
            throws StudentExceptions.InvalidMarksException {
        if (!validator.isValidMarks(threshold)) {
            throw new StudentExceptions.InvalidMarksException(threshold);
        }
        return statistics.above(repository.findAll(), threshold);
    }

    public double getPassRate(double passMark)
            throws StudentExceptions.InvalidMarksException {
        if (!validator.isValidMarks(passMark)) {
            throw new StudentExceptions.InvalidMarksException(passMark);
        }
        return statistics.passRate(repository.findAll(), passMark);
    }
}
