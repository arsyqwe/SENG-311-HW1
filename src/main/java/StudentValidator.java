/**
 * Validation rules used by StudentService.
 * Mock 2 in the integration tests.
 */
public class StudentValidator {

    /** PRN must be exactly 11 digits. */
    public boolean isValidPrn(String prn) {
        return prn != null && prn.matches("\\d{11}");
    }

    /** Marks must be between 0 and 100 (inclusive). */
    public boolean isValidMarks(double marks) {
        return marks >= 0 && marks <= 100;
    }

    /** Name must not be null or blank. */
    public boolean isValidName(String name) {
        return name != null && !name.trim().isEmpty();
    }

    /** Date of birth must look like DD.MM.YYYY or DD-MM-YYYY. */
    public boolean isValidDob(String dob) {
        return dob != null && dob.matches("\\d{2}[.-]\\d{2}[.-]\\d{4}");
    }

    /** A student is valid when all of its fields are valid. */
    public boolean isValidStudent(Student student) {
        return student != null
                && isValidPrn(student.getPrn())
                && isValidName(student.getName())
                && isValidDob(student.getDob())
                && isValidMarks(student.getMarks());
    }
}
