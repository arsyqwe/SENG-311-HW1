import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class StudentServiceIntegrationTest {

    @Mock
    private StudentRepository repository;

    @Mock
    private StudentValidator validator;

    @Mock
    private StatisticsCalculator statistics;

    // Class Under Integration Test (4th class)
    private StudentService service;

    private Student s1;
    private Student s2;
    private Student s3;

    @BeforeEach
    void setUp() {
        service = new StudentService(repository, validator, statistics);
        s1 = new Student("11111111111", "Ismail", "27.02.2006", 80.0);
        s2 = new Student("22222222222", "Eren", "15-05-2008", 90.0);
        s3 = new Student("33333333333", "Ahmet", "10.10.2005", 45.0);
    }

    // =========================================================================
    // PAIR 1: StudentService <-> StudentValidator Integration (Tests 01 - 10)
    // =========================================================================

    @Test
    @DisplayName("TC-01 [Pair 1]: addStudent with null student throws InvalidStudentDataException without calling validator")
    void test01_addNullStudent_throwsException() {
        assertThrows(StudentExceptions.InvalidStudentDataException.class,
                () -> service.addStudent(null));

        verifyNoInteractions(validator, repository); // verify #1
    }

    @Test
    @DisplayName("TC-02 [Pair 1]: addStudent when validator rejects PRN")
    void test02_addStudent_invalidPrn_throwsException() {
        when(validator.isValidPrn("11111111111")).thenReturn(false);

        assertThrows(StudentExceptions.InvalidStudentDataException.class,
                () -> service.addStudent(s1));

        verify(validator).isValidPrn("11111111111"); // verify #2
        verify(repository, never()).save(any());     // verify #3
    }

    @Test
    @DisplayName("TC-03 [Pair 1]: addStudent when validator rejects Name")
    void test03_addStudent_invalidName_throwsException() {
        when(validator.isValidPrn("11111111111")).thenReturn(true);
        when(validator.isValidName("Ismail")).thenReturn(false);

        assertThrows(StudentExceptions.InvalidStudentDataException.class,
                () -> service.addStudent(s1));

        verify(validator).isValidName("Ismail");     // verify #4
        verify(repository, never()).save(any());     // verify #25
    }

    @Test
    @DisplayName("TC-04 [Pair 1]: addStudent when validator rejects DoB")
    void test04_addStudent_invalidDob_throwsException() {
        when(validator.isValidPrn("11111111111")).thenReturn(true);
        when(validator.isValidName("Ismail")).thenReturn(true);
        when(validator.isValidDob("27.02.2006")).thenReturn(false);

        assertThrows(StudentExceptions.InvalidStudentDataException.class,
                () -> service.addStudent(s1));

        verify(validator).isValidDob("27.02.2006");  // verify #5
    }

    @Test
    @DisplayName("TC-05 [Pair 1]: addStudent when validator rejects Marks")
    void test05_addStudent_invalidMarks_throwsException() {
        when(validator.isValidPrn("11111111111")).thenReturn(true);
        when(validator.isValidName("Ismail")).thenReturn(true);
        when(validator.isValidDob("27.02.2006")).thenReturn(true);
        when(validator.isValidMarks(80.0)).thenReturn(false);

        assertThrows(StudentExceptions.InvalidStudentDataException.class,
                () -> service.addStudent(s1));

        verify(validator).isValidMarks(80.0);        // verify #6
    }

    @Test
    @DisplayName("TC-06 [Pair 1]: searchByPrn when validator rejects PRN")
    void test06_searchByPrn_invalidPrn_throwsInvalidSearchCriteria() {
        when(validator.isValidPrn("123")).thenReturn(false);

        assertThrows(StudentExceptions.InvalidSearchCriteriaException.class,
                () -> service.searchByPrn("123"));

        verify(repository, never()).findByPrn(anyString()); // verify #7
    }

    @Test
    @DisplayName("TC-07 [Pair 1]: searchByName when validator rejects Name")
    void test07_searchByName_invalidName_throwsInvalidSearchCriteria() {
        when(validator.isValidName("  ")).thenReturn(false);

        assertThrows(StudentExceptions.InvalidSearchCriteriaException.class,
                () -> service.searchByName("  "));

        verify(repository, never()).findByName(anyString()); // verify #8
    }

    @Test
    @DisplayName("TC-08 [Pair 1]: updateStudent when target PRN is invalid")
    void test08_updateStudent_invalidTargetPrn_throwsInvalidUpdateData() {
        when(validator.isValidPrn("bad")).thenReturn(false);

        assertThrows(StudentExceptions.InvalidUpdateDataException.class,
                () -> service.updateStudent("bad", s1));

        verify(repository, never()).replace(anyString(), any()); // verify #9
    }

    @Test
    @DisplayName("TC-09 [Pair 1]: updateStudent when updated Student object fails isValidStudent")
    void test09_updateStudent_invalidStudentObject_throwsInvalidUpdateData() {
        when(validator.isValidPrn("11111111111")).thenReturn(true);
        when(validator.isValidStudent(s2)).thenReturn(false);

        assertThrows(StudentExceptions.InvalidUpdateDataException.class,
                () -> service.updateStudent("11111111111", s2));

        verify(validator).isValidStudent(s2); // verify #10
    }

    @Test
    @DisplayName("TC-10 [Pair 1]: deleteStudent when PRN fails validation")
    void test10_deleteStudent_invalidPrn_throwsInvalidPRNException() {
        when(validator.isValidPrn("000")).thenReturn(false);

        assertThrows(StudentExceptions.InvalidPRNException.class,
                () -> service.deleteStudent("000"));

        verify(repository, never()).remove(anyString()); // verify #11
    }

    // =========================================================================
    // PAIR 2: StudentService <-> StudentRepository Integration (Tests 11 - 24)
    // =========================================================================

    @Test
    @DisplayName("TC-11 [Pair 2]: addStudent succeeds when all fields valid and PRN not duplicate")
    void test11_addStudent_validAndUnique_savesToRepository() throws Exception {
        when(validator.isValidPrn("11111111111")).thenReturn(true);
        when(validator.isValidName("Ismail")).thenReturn(true);
        when(validator.isValidDob("27.02.2006")).thenReturn(true);
        when(validator.isValidMarks(80.0)).thenReturn(true);
        when(repository.findByPrn("11111111111")).thenReturn(null);

        service.addStudent(s1);

        verify(repository).save(s1); // verify #12
    }

    @Test
    @DisplayName("TC-12 [Pair 2]: addStudent throws DuplicatePRNException when repository already has PRN")
    void test12_addStudent_duplicatePrn_throwsDuplicateException() {
        when(validator.isValidPrn("11111111111")).thenReturn(true);
        when(validator.isValidName("Ismail")).thenReturn(true);
        when(validator.isValidDob("27.02.2006")).thenReturn(true);
        when(validator.isValidMarks(80.0)).thenReturn(true);
        when(repository.findByPrn("11111111111")).thenReturn(s1);

        assertThrows(StudentExceptions.DuplicatePRNException.class,
                () -> service.addStudent(s1));

        verify(repository, never()).save(any()); // verify #13
    }

    @Test
    @DisplayName("TC-13 [Pair 2]: searchByPrn returns matching student from repository")
    void test13_searchByPrn_existingStudent_returnsStudent() throws Exception {
        when(validator.isValidPrn("11111111111")).thenReturn(true);
        when(repository.findByPrn("11111111111")).thenReturn(s1);

        Student result = service.searchByPrn("11111111111");

        assertSame(s1, result);
        verify(repository).findByPrn("11111111111"); // verify #14
    }

    @Test
    @DisplayName("TC-14 [Pair 2]: searchByPrn throws StudentNotFoundException when repository returns null")
    void test14_searchByPrn_notFound_throwsException() {
        when(validator.isValidPrn("99999999999")).thenReturn(true);
        when(repository.findByPrn("99999999999")).thenReturn(null);

        assertThrows(StudentExceptions.StudentNotFoundException.class,
                () -> service.searchByPrn("99999999999"));
    }

    @Test
    @DisplayName("TC-15 [Pair 2]: searchByName returns student from repository")
    void test15_searchByName_existingName_returnsStudent() throws Exception {
        when(validator.isValidName("Eren")).thenReturn(true);
        when(repository.findByName("Eren")).thenReturn(s2);

        Student result = service.searchByName("Eren");

        assertEquals("22222222222", result.getPrn());
        verify(repository).findByName("Eren"); // verify #15
    }

    @Test
    @DisplayName("TC-16 [Pair 2]: searchByName throws StudentNotFoundException when repository returns null")
    void test16_searchByName_notFound_throwsException() {
        when(validator.isValidName("Unknown")).thenReturn(true);
        when(repository.findByName("Unknown")).thenReturn(null);

        assertThrows(StudentExceptions.StudentNotFoundException.class,
                () -> service.searchByName("Unknown"));
    }

    @Test
    @DisplayName("TC-17 [Pair 2]: searchByPosition returns student at given index")
    void test17_searchByPosition_validIndex_returnsStudent() throws Exception {
        when(repository.findByPosition(1)).thenReturn(s2);

        Student result = service.searchByPosition(1);

        assertSame(s2, result);
        verify(repository).findByPosition(1); // verify #16
    }

    @Test
    @DisplayName("TC-18 [Pair 2]: searchByPosition throws InvalidSearchCriteriaException on negative index")
    void test18_searchByPosition_negativeIndex_throwsException() {
        assertThrows(StudentExceptions.InvalidSearchCriteriaException.class,
                () -> service.searchByPosition(-1));

        verify(repository, never()).findByPosition(anyInt()); // verify #26
    }

    @Test
    @DisplayName("TC-19 [Pair 2]: searchByPosition throws StudentNotFoundException when index out of bounds")
    void test19_searchByPosition_outOfBounds_throwsException() {
        when(repository.findByPosition(10)).thenReturn(null);

        assertThrows(StudentExceptions.StudentNotFoundException.class,
                () -> service.searchByPosition(10));
    }

    @Test
    @DisplayName("TC-20 [Pair 2]: updateStudent replaces record when repository returns true")
    void test20_updateStudent_existingPrn_replacesSuccessfully() throws Exception {
        Student updated = new Student("11111111111", "Ismail C.", "27.02.2006", 95.0);
        when(validator.isValidPrn("11111111111")).thenReturn(true);
        when(validator.isValidStudent(updated)).thenReturn(true);
        when(repository.replace("11111111111", updated)).thenReturn(true);

        assertDoesNotThrow(() -> service.updateStudent("11111111111", updated));
        verify(repository).replace("11111111111", updated); // verify #17
    }

    @Test
    @DisplayName("TC-21 [Pair 2]: updateStudent throws StudentUpdateException when repository returns false")
    void test21_updateStudent_nonExistingPrn_throwsUpdateException() {
        when(validator.isValidPrn("44444444444")).thenReturn(true);
        when(validator.isValidStudent(s1)).thenReturn(true);
        when(repository.replace("44444444444", s1)).thenReturn(false);

        assertThrows(StudentExceptions.StudentUpdateException.class,
                () -> service.updateStudent("44444444444", s1));
    }

    @Test
    @DisplayName("TC-22 [Pair 2]: deleteStudent removes record when repository returns true")
    void test22_deleteStudent_existingPrn_deletesSuccessfully() throws Exception {
        when(validator.isValidPrn("11111111111")).thenReturn(true);
        when(repository.remove("11111111111")).thenReturn(true);

        assertDoesNotThrow(() -> service.deleteStudent("11111111111"));
        verify(repository).remove("11111111111"); // verify #18
    }

    @Test
    @DisplayName("TC-23 [Pair 2]: deleteStudent throws StudentDeletionException when repository returns false")
    void test23_deleteStudent_nonExistingPrn_throwsDeletionException() {
        when(validator.isValidPrn("44444444444")).thenReturn(true);
        when(repository.remove("44444444444")).thenReturn(false);

        assertThrows(StudentExceptions.StudentDeletionException.class,
                () -> service.deleteStudent("44444444444"));
    }

    @Test
    @DisplayName("TC-24 [Pair 2]: getStudentCount delegates to repository.count()")
    void test24_getStudentCount_returnsRepositoryCount() {
        when(repository.count()).thenReturn(3);

        assertEquals(3, service.getStudentCount());
        verify(repository).count(); // verify #19
    }

    // =========================================================================
    // PAIR 3: StudentService <-> StatisticsCalculator Integration (Tests 25 - 34)
    // =========================================================================

    @Test
    @DisplayName("TC-25 [Pair 3]: getAverageMarks passes repository list to statistics.average()")
    void test25_getAverageMarks_nonEmptyList_returnsCalculatedAverage() throws Exception {
        List<Student> list = List.of(s1, s2);
        when(repository.findAll()).thenReturn(list);
        when(statistics.average(list)).thenReturn(85.0);

        double avg = service.getAverageMarks();

        assertEquals(85.0, avg, 0.001);
        verify(statistics).average(list); // verify #20
    }

    @Test
    @DisplayName("TC-26 [Pair 3]: getAverageMarks throws EmptyStudentListException when list is empty")
    void test26_getAverageMarks_emptyList_throwsException() {
        when(repository.findAll()).thenReturn(Collections.emptyList());

        assertThrows(StudentExceptions.EmptyStudentListException.class,
                () -> service.getAverageMarks());

        verifyNoInteractions(statistics); // verify #21
    }

    @Test
    @DisplayName("TC-27 [Pair 3]: getTopStudent delegates to statistics.top()")
    void test27_getTopStudent_nonEmptyList_returnsTopStudent() throws Exception {
        List<Student> list = List.of(s1, s2, s3);
        when(repository.findAll()).thenReturn(list);
        when(statistics.top(list)).thenReturn(s2);

        Student top = service.getTopStudent();

        assertSame(s2, top);
        verify(statistics).top(list); // verify #22
    }

    @Test
    @DisplayName("TC-28 [Pair 3]: getTopStudent throws EmptyStudentListException on empty repository")
    void test28_getTopStudent_emptyList_throwsException() {
        when(repository.findAll()).thenReturn(Collections.emptyList());

        assertThrows(StudentExceptions.EmptyStudentListException.class,
                () -> service.getTopStudent());
    }

    @Test
    @DisplayName("TC-29 [Pair 3]: getLowestStudent delegates to statistics.lowest()")
    void test29_getLowestStudent_nonEmptyList_returnsLowestStudent() throws Exception {
        List<Student> list = List.of(s1, s2, s3);
        when(repository.findAll()).thenReturn(list);
        when(statistics.lowest(list)).thenReturn(s3);

        Student lowest = service.getLowestStudent();

        assertSame(s3, lowest);
        verify(statistics).lowest(list); // verify #23
    }

    @Test
    @DisplayName("TC-30 [Pair 3]: getLowestStudent throws EmptyStudentListException on empty repository")
    void test30_getLowestStudent_emptyList_throwsException() {
        when(repository.findAll()).thenReturn(Collections.emptyList());

        assertThrows(StudentExceptions.EmptyStudentListException.class,
                () -> service.getLowestStudent());
    }

    @Test
    @DisplayName("TC-31 [Pair 3]: getStudentsAbove validates threshold and calls statistics.above()")
    void test31_getStudentsAbove_validThreshold_returnsFilteredList() throws Exception {
        List<Student> all = List.of(s1, s2, s3);
        List<Student> filtered = List.of(s2);
        when(validator.isValidMarks(85.0)).thenReturn(true);
        when(repository.findAll()).thenReturn(all);
        when(statistics.above(all, 85.0)).thenReturn(filtered);

        List<Student> result = service.getStudentsAbove(85.0);

        assertEquals(1, result.size());
        assertSame(s2, result.get(0));
        verify(statistics).above(all, 85.0); // verify #24
    }

    @Test
    @DisplayName("TC-32 [Pair 3]: getStudentsAbove throws InvalidMarksException for negative threshold")
    void test32_getStudentsAbove_invalidThreshold_throwsException() {
        when(validator.isValidMarks(-5.0)).thenReturn(false);

        assertThrows(StudentExceptions.InvalidMarksException.class,
                () -> service.getStudentsAbove(-5.0));

        verifyNoInteractions(statistics); // verify #27
    }

    @Test
    @DisplayName("TC-33 [Pair 3]: getPassRate validates passMark and delegates to statistics.passRate()")
    void test33_getPassRate_validPassMark_returnsPercentage() throws Exception {
        List<Student> all = List.of(s1, s2, s3);
        when(validator.isValidMarks(50.0)).thenReturn(true);
        when(repository.findAll()).thenReturn(all);
        when(statistics.passRate(all, 50.0)).thenReturn(66.67);

        double rate = service.getPassRate(50.0);

        assertEquals(66.67, rate, 0.01);
        verify(statistics).passRate(all, 50.0); // verify #28
    }

    @Test
    @DisplayName("TC-34 [Pair 3]: getPassRate throws InvalidMarksException when passMark > 100")
    void test34_getPassRate_passMarkAbove100_throwsException() {
        when(validator.isValidMarks(110.0)).thenReturn(false);

        assertThrows(StudentExceptions.InvalidMarksException.class,
                () -> service.getPassRate(110.0));
    }

    // =========================================================================
    // CROSS-PAIR ORDER CHECK: StudentService <-> StudentValidator + StudentRepository (Test 35)
    // =========================================================================

    @Test
    @DisplayName("TC-35 [Pair 1+2]: Verify strict call order during addStudent (Validator -> Repository)")
    void test35_addStudent_executionOrder_validatorBeforeRepository() throws Exception {
        when(validator.isValidPrn("11111111111")).thenReturn(true);
        when(validator.isValidName("Ismail")).thenReturn(true);
        when(validator.isValidDob("27.02.2006")).thenReturn(true);
        when(validator.isValidMarks(80.0)).thenReturn(true);
        when(repository.findByPrn("11111111111")).thenReturn(null);

        service.addStudent(s1);

        InOrder inOrder = inOrder(validator, repository);
        inOrder.verify(validator).isValidPrn("11111111111"); // verify #29
        inOrder.verify(validator).isValidName("Ismail");     // verify #30
        inOrder.verify(validator).isValidDob("27.02.2006");  // verify #31
        inOrder.verify(validator).isValidMarks(80.0);        // verify #32
        inOrder.verify(repository).findByPrn("11111111111"); // verify #33
        inOrder.verify(repository).save(s1);                 // verify #34
    }

    // =========================================================================
    // PAIR 4: End-to-End Pair-Wise Integration with Real Components (Tests 36 - 40)
    // =========================================================================

    @Test
    @DisplayName("TC-36 [Real Pair]: StudentService + Real StudentValidator + Real InMemoryStudentRepository add & search")
    void test36_realIntegration_addAndSearchStudent() throws Exception {
        StudentService realService = new StudentService(
                new InMemoryStudentRepository(),
                new StudentValidator(),
                new StatisticsCalculator()
        );

        realService.addStudent(s1);
        Student found = realService.searchByPrn("11111111111");

        assertEquals("Ismail", found.getName());
        assertEquals(1, realService.getStudentCount());
    }

    @Test
    @DisplayName("TC-37 [Real Pair]: Real components reject duplicate PRN across Service-Repository boundary")
    void test37_realIntegration_duplicatePrnRejected() throws Exception {
        StudentService realService = new StudentService(
                new InMemoryStudentRepository(),
                new StudentValidator(),
                new StatisticsCalculator()
        );

        realService.addStudent(s1);
        Student duplicate = new Student("11111111111", "Clone", "01.01.2000", 70.0);

        assertThrows(StudentExceptions.DuplicatePRNException.class,
                () -> realService.addStudent(duplicate));
    }

    @Test
    @DisplayName("TC-38 [Real Pair]: Real components update and delete flow")
    void test38_realIntegration_updateAndDeleteFlow() throws Exception {
        StudentService realService = new StudentService(
                new InMemoryStudentRepository(),
                new StudentValidator(),
                new StatisticsCalculator()
        );

        realService.addStudent(s1);
        Student updated = new Student("11111111111", "Ismail Updated", "27.02.2006", 98.0);
        realService.updateStudent("11111111111", updated);

        assertEquals(98.0, realService.searchByName("ismail updated").getMarks(), 0.001);

        realService.deleteStudent("11111111111");
        assertEquals(0, realService.getStudentCount());
    }

    @Test
    @DisplayName("TC-39 [Real Pair]: Real Service + Repository + StatisticsCalculator average, top, lowest")
    void test39_realIntegration_statisticsCalculations() throws Exception {
        StudentService realService = new StudentService(
                new InMemoryStudentRepository(),
                new StudentValidator(),
                new StatisticsCalculator()
        );

        realService.addStudent(s1); // 80.0
        realService.addStudent(s2); // 90.0
        realService.addStudent(s3); // 45.0

        assertAll("real statistics",
                () -> assertEquals(71.666, realService.getAverageMarks(), 0.01),
                () -> assertSame(s2, realService.getTopStudent()),
                () -> assertSame(s3, realService.getLowestStudent())
        );
    }

    @Test
    @DisplayName("TC-40 [Real Pair]: Real Service + Validator + Repository + StatisticsCalculator above & passRate")
    void test40_realIntegration_aboveAndPassRate() throws Exception {
        StudentService realService = new StudentService(
                new InMemoryStudentRepository(),
                new StudentValidator(),
                new StatisticsCalculator()
        );

        realService.addStudent(s1); // 80.0
        realService.addStudent(s2); // 90.0
        realService.addStudent(s3); // 45.0

        List<Student> above85 = realService.getStudentsAbove(85.0);
        double passRate = realService.getPassRate(50.0);

        assertEquals(1, above85.size());
        assertSame(s2, above85.get(0));
        assertEquals(66.666, passRate, 0.01);
    }
}