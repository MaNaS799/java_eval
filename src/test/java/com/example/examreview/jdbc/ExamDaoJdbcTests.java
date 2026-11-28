package com.example.examreview.jdbc;

import com.example.examreview.entity.Exam;
import com.example.examreview.entity.ExamStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class ExamDaoJdbcTests {

    @Autowired
    private ExamDao examDao;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("Plain JDBC ExamDao CRUD operations work correctly")
    void testCrudOperations() throws SQLException {
        // 1. INSERT
        Exam exam = new Exam("JDBC Test Exam", "CS301", LocalDate.now(), LocalDate.now().plusDays(5));
        examDao.insert(exam);
        assertThat(exam.getId()).isNotNull();

        // 2. FIND BY ID
        Optional<Exam> found = examDao.findById(exam.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("JDBC Test Exam");
        assertThat(found.get().getSubject()).isEqualTo("CS301");
        assertThat(found.get().getStatus()).isEqualTo(ExamStatus.DRAFT);

        // 3. UPDATE
        Exam toUpdate = found.get();
        toUpdate.setName("JDBC Test Exam (Updated)");
        toUpdate.setStatus(ExamStatus.PUBLISHED);
        boolean updated = examDao.update(toUpdate);
        assertThat(updated).isTrue();

        Optional<Exam> updatedFound = examDao.findById(exam.getId());
        assertThat(updatedFound).isPresent();
        assertThat(updatedFound.get().getName()).isEqualTo("JDBC Test Exam (Updated)");
        assertThat(updatedFound.get().getStatus()).isEqualTo(ExamStatus.PUBLISHED);

        // 4. FIND ALL
        List<Exam> all = examDao.findAll();
        assertThat(all).isNotEmpty();
        assertThat(all.stream().anyMatch(e -> e.getId().equals(exam.getId()))).isTrue();

        // 5. DELETE
        boolean deleted = examDao.delete(exam.getId());
        assertThat(deleted).isTrue();

        Optional<Exam> afterDelete = examDao.findById(exam.getId());
        assertThat(afterDelete).isEmpty();
    }

    @Test
    @DisplayName("Transaction management commits when both operations succeed")
    void testTransactionCommit() throws SQLException {
        Exam examA = new Exam("Tx Exam A", "CS302", LocalDate.now(), LocalDate.now().plusDays(3));
        Exam examB = new Exam("Tx Exam B", "CS302", LocalDate.now(), LocalDate.now().plusDays(3));

        examDao.insertTwoExams(examA, examB);

        assertThat(examA.getId()).isNotNull();
        assertThat(examB.getId()).isNotNull();

        assertThat(examDao.findById(examA.getId())).isPresent();
        assertThat(examDao.findById(examB.getId())).isPresent();

        // Cleanup
        examDao.delete(examA.getId());
        examDao.delete(examB.getId());
    }

    @Test
    @DisplayName("Transaction management rolls back when second insert violates non-null constraint")
    void testTransactionRollback() {
        Exam examA = new Exam("Tx Valid Exam", "CS303", LocalDate.now(), LocalDate.now().plusDays(3));
        // examB has null name, which violates NOT NULL constraint on exams.name
        Exam examB = new Exam(null, "CS303", LocalDate.now(), LocalDate.now().plusDays(3));

        assertThatThrownBy(() -> examDao.insertTwoExams(examA, examB))
                .isInstanceOf(SQLException.class);

        // Verify that examA was NOT persisted due to rollback
        if (examA.getId() != null) {
            try {
                assertThat(examDao.findById(examA.getId())).isEmpty();
            } catch (SQLException e) {
                // Should not occur
            }
        }
    }

    @Test
    @DisplayName("GET /jdbc-demo endpoint is publicly accessible and returns 200 OK")
    void testJdbcDemoEndpoint() throws Exception {
        mockMvc.perform(get("/jdbc-demo"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("JAVA UNIT 4: JDBC & DATABASE CONNECTIVITY LIVE DEMONSTRATION")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("ALL UNIT 4 JDBC REQUIREMENTS VERIFIED & DEMONSTRATED!")));
    }
}
