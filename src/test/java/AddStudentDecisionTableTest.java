import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AddStudentDecisionTableTest {

    private StudentOperations operations;

    @BeforeEach
    void setUp() {
        operations = new StudentOperations();
    }

    // R1: C1=false -> InvalidStudentDataException
    @Test
    void r1_invalidPrn_throwsInvalidStudentData() {
        Student s = new Student("123", "Ismail", "01.01.2006", 80.0);

        StudentExceptions.InvalidStudentDataException ex = assertThrows(
                StudentExceptions.InvalidStudentDataException.class,
                () -> operations.addStudent(s));

        assertTrue(ex.getMessage().startsWith("Invalid student data:"));
    }

    // R2: C1=true, C2=false -> InvalidStudentDataException (marks)
    @Test
    void r2_validPrnInvalidMarks_throwsInvalidStudentData() {
        Student s = new Student("12345678901", "Ismail", "01.01.2006", 102);

        StudentExceptions.InvalidStudentDataException ex = assertThrows(
                StudentExceptions.InvalidStudentDataException.class,
                () -> operations.addStudent(s));

        assertEquals("Invalid student data: Invalid marks value: " + s.getMarks(),
                ex.getMessage());
    }

    // R3: C1=true, C2=true, C3=true -> DuplicatePRNException
    @Test
    void r3_validDataDuplicatePrn_throwsDuplicatePRN() throws Exception {
        Student first = new Student("12345678901", "Ismail", "01.01.2006", 80.0);
        Student second = new Student("12345678901", "Eren", "01.01.2008", 70.0);
        operations.addStudent(first);

        StudentExceptions.DuplicatePRNException ex = assertThrows(
                StudentExceptions.DuplicatePRNException.class,
                () -> operations.addStudent(second));

        assertEquals("Student with PRN 12345678901 already exists.", ex.getMessage());
        assertSame(first, operations.searchByPrn("12345678901"));
    }

    // R4: C1=true, C2=true, C3=false -> student added
    @Test
    void r4_allValidNewPrn_studentAdded() throws Exception {
        Student s = new Student("12345678901", "Ismail", "01.01.2006", 80.0);

        assertDoesNotThrow(() -> operations.addStudent(s));
        assertSame(s, operations.searchByPrn("12345678901"));
    }
}