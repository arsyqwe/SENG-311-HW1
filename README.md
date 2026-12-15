# Software Testing: Student Records (SENG 311)

Course project on test design for a small student-records module in Java (JUnit 5, Mockito, Maven).
The code under test is deliberately simple; the work is in **how the test cases were derived**.

## Test design techniques

| Technique | Where |
|---|---|
| **Decision tables** (conditions → rules → expected outcome) | `AddStudentDecisionTableTest`, `UpdateStudentDecisionTableTest` |
| **Basis path testing** (independent paths from the control-flow graph) | `UpdateStudentBasisPathTest` |
| Equivalence classes and boundary values | `AddStudentTest`, `SearchStudentTest`, `StudentModelTest`, ... |
| **Integration testing with mocks**: `StudentService` tested against mocked `StudentRepository`, `StudentValidator` and `StatisticsCalculator`, verifying both results and interactions | `StudentServiceIntegrationTest` (40 cases) |
| Test suites | `ModelAndAddDisplaySuite`, `SearchUpdateDeleteStatsSuite` |

## Result

109 tests, 108 pass. The one failure is a defect found by the decision table, not a broken test:

> **R6:** updating a student to a PRN that already belongs to *another* student should be rejected,
> but `StudentOperations.updateStudent` only checks that the old PRN exists, so two students can end up with the same PRN.

## Running

```bash
mvn test
```

Reports: [`docs/HW1_JUnit_Report.pdf`](docs/HW1_JUnit_Report.pdf), [`docs/HW3_Integration_Testing_Report.docx`](docs/HW3_Integration_Testing_Report.docx).

Team: Ismail Cetintaşli ([@arsyqwe](https://github.com/arsyqwe)), Umut Saraç.
