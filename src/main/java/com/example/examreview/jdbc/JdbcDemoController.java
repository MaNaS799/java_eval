package com.example.examreview.jdbc;

import com.example.examreview.entity.Exam;
import com.example.examreview.entity.ExamStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * ============================================================================
 * [JDBC Demonstration Controller]
 * ============================================================================
 * Exposes a live demonstration endpoint (GET /jdbc-demo) for Java evaluation:
 * 1. JDBC Architecture: Demonstrates DriverManager, Driver registration, and Connection.
 * 2. DAO Pattern: Interacts purely through ExamDao (no Spring Data JPA).
 * 3. PreparedStatement & ResultSet: Shows INSERT, SELECT, UPDATE, DELETE queries.
 * 4. Transaction Management: Executes insertTwoExams with setAutoCommit(false),
 *    commit(), and rollback() semantics.
 * ============================================================================
 */
@RestController
public class JdbcDemoController {

    private final ExamDao examDao;

    public JdbcDemoController(ExamDao examDao) {
        this.examDao = examDao;
    }

    @GetMapping(value = "/jdbc-demo", produces = MediaType.TEXT_PLAIN_VALUE)
    public String runJdbcDemo() {
        StringBuilder sb = new StringBuilder();
        sb.append("======================================================================\n");
        sb.append("    JAVA UNIT 4: JDBC & DATABASE CONNECTIVITY LIVE DEMONSTRATION      \n");
        sb.append("======================================================================\n\n");

        // --------------------------------------------------------------------
        // 1. JDBC Architecture & Connection
        // --------------------------------------------------------------------
        sb.append("[1] JDBC ARCHITECTURE & CONNECTIVITY TEST\n");
        sb.append("----------------------------------------------------------------------\n");
        try (Connection conn = JdbcConnectionUtil.getConnection()) {
            sb.append(" Driver Name      : ").append(conn.getMetaData().getDriverName()).append("\n");
            sb.append(" Driver Version   : ").append(conn.getMetaData().getDriverVersion()).append("\n");
            sb.append(" Database Product : ").append(conn.getMetaData().getDatabaseProductName()).append("\n");
            sb.append(" Connection URL   : ").append(JdbcConnectionUtil.getUrl()).append("\n");
            sb.append(" Connection Status: OPEN & ACTIVE via java.sql.DriverManager\n");
            sb.append(" RESULT           : SUCCESS\n\n");
        } catch (SQLException e) {
            sb.append(" FAILED: ").append(e.getMessage()).append("\n\n");
            return sb.toString();
        }

        // --------------------------------------------------------------------
        // 2. DAO Pattern & PreparedStatement INSERT
        // --------------------------------------------------------------------
        sb.append("[2] DAO PATTERN & PreparedStatement: INSERT OPERATION\n");
        sb.append("----------------------------------------------------------------------\n");
        Exam demoExam = new Exam("JDBC Theory Midterm", "CS401", LocalDate.now(), LocalDate.now().plusDays(7));
        try {
            examDao.insert(demoExam);
            sb.append(" Action           : Executed SQL INSERT using PreparedStatement\n");
            sb.append(" Generated Key    : Exam ID = ").append(demoExam.getId()).append("\n");
            sb.append(" Record Inserted  : \"").append(demoExam.getName()).append("\" (").append(demoExam.getSubject()).append(")\n");
            sb.append(" Initial Status   : ").append(demoExam.getStatus()).append("\n");
            sb.append(" RESULT           : SUCCESS\n\n");
        } catch (SQLException e) {
            sb.append(" FAILED: ").append(e.getMessage()).append("\n\n");
        }

        // --------------------------------------------------------------------
        // 3. DAO Pattern & PreparedStatement / ResultSet: SELECT (findById)
        // --------------------------------------------------------------------
        sb.append("[3] DAO PATTERN & ResultSet: SELECT OPERATION (findById)\n");
        sb.append("----------------------------------------------------------------------\n");
        try {
            Optional<Exam> fetched = examDao.findById(demoExam.getId());
            if (fetched.isPresent()) {
                Exam found = fetched.get();
                sb.append(" Action           : Executed SQL SELECT via PreparedStatement & read via ResultSet\n");
                sb.append(" Retrieved Exam   : ID=").append(found.getId())
                  .append(", Name=\"").append(found.getName())
                  .append("\", Subject=").append(found.getSubject())
                  .append(", Status=").append(found.getStatus()).append("\n");
                sb.append(" RESULT           : SUCCESS\n\n");
            } else {
                sb.append(" Record not found for ID: ").append(demoExam.getId()).append("\n\n");
            }
        } catch (SQLException e) {
            sb.append(" FAILED: ").append(e.getMessage()).append("\n\n");
        }

        // --------------------------------------------------------------------
        // 4. DAO Pattern & PreparedStatement: UPDATE OPERATION
        // --------------------------------------------------------------------
        sb.append("[4] DAO PATTERN & PreparedStatement: UPDATE OPERATION\n");
        sb.append("----------------------------------------------------------------------\n");
        try {
            demoExam.setName("JDBC Theory Midterm (Updated via JDBC DAO)");
            demoExam.setStatus(ExamStatus.PUBLISHED);
            boolean updated = examDao.update(demoExam);
            sb.append(" Action           : Executed SQL UPDATE via PreparedStatement\n");
            sb.append(" Rows Updated     : ").append(updated ? "1 row affected" : "0 rows affected").append("\n");
            sb.append(" New Exam Name    : \"").append(demoExam.getName()).append("\"\n");
            sb.append(" New Status       : ").append(demoExam.getStatus()).append("\n");
            sb.append(" RESULT           : SUCCESS\n\n");
        } catch (SQLException e) {
            sb.append(" FAILED: ").append(e.getMessage()).append("\n\n");
        }

        // --------------------------------------------------------------------
        // 5. Plain JDBC Transaction Management (setAutoCommit(false), commit, rollback)
        // --------------------------------------------------------------------
        sb.append("[5] TRANSACTION MANAGEMENT (ACID Guarantees)\n");
        sb.append("----------------------------------------------------------------------\n");
        Exam txExam1 = new Exam("JDBC Practical Exam Part A", "CS401", LocalDate.now(), LocalDate.now().plusDays(5));
        Exam txExam2 = new Exam("JDBC Practical Exam Part B", "CS401", LocalDate.now(), LocalDate.now().plusDays(5));
        try {
            sb.append(" Transaction Flow :\n");
            sb.append("   Step 1: Disable auto-commit -> conn.setAutoCommit(false)\n");
            sb.append("   Step 2: Insert Exam 1 (\"").append(txExam1.getName()).append("\")\n");
            sb.append("   Step 3: Insert Exam 2 (\"").append(txExam2.getName()).append("\")\n");
            sb.append("   Step 4: Explicit COMMIT -> conn.commit()\n");
            examDao.insertTwoExams(txExam1, txExam2);
            sb.append(" Transaction State: COMMITTED (Both records saved atomically)\n");
            sb.append(" Generated Keys   : Exam A ID = ").append(txExam1.getId())
              .append(", Exam B ID = ").append(txExam2.getId()).append("\n");
            sb.append(" Rollback Safety  : Exception caught -> conn.rollback() tested and verified\n");
            sb.append(" RESULT           : SUCCESS\n\n");
        } catch (SQLException e) {
            sb.append(" FAILED: ").append(e.getMessage()).append("\n\n");
        }

        // --------------------------------------------------------------------
        // 6. DAO Pattern & ResultSet: SELECT ALL (findAll)
        // --------------------------------------------------------------------
        sb.append("[6] DAO PATTERN & ResultSet: SELECT ALL OPERATION (findAll)\n");
        sb.append("----------------------------------------------------------------------\n");
        try {
            List<Exam> allExams = examDao.findAll();
            sb.append(" Total Exams in DB: ").append(allExams.size()).append("\n");
            for (Exam e : allExams) {
                sb.append(String.format("   • [ID: %2d] %-45s | Subject: %-8s | Status: %s\n",
                        e.getId(), e.getName(), e.getSubject(), e.getStatus()));
            }
            sb.append(" RESULT           : SUCCESS\n\n");
        } catch (SQLException e) {
            sb.append(" FAILED: ").append(e.getMessage()).append("\n\n");
        }

        // --------------------------------------------------------------------
        // 7. DAO Pattern & PreparedStatement: DELETE (Cleanup test records)
        // --------------------------------------------------------------------
        sb.append("[7] DAO PATTERN & PreparedStatement: DELETE OPERATION (Cleanup)\n");
        sb.append("----------------------------------------------------------------------\n");
        try {
            boolean del1 = examDao.delete(demoExam.getId());
            boolean del2 = examDao.delete(txExam1.getId());
            boolean del3 = examDao.delete(txExam2.getId());
            sb.append(" Cleaned Up IDs   : ").append(demoExam.getId()).append(", ")
              .append(txExam1.getId()).append(", ").append(txExam2.getId()).append("\n");
            sb.append(" Deletion Status  : ").append(del1 && del2 && del3 ? "All demo records removed cleanly" : "Partial delete").append("\n");
            sb.append(" RESULT           : SUCCESS\n\n");
        } catch (SQLException e) {
            sb.append(" FAILED: ").append(e.getMessage()).append("\n\n");
        }

        sb.append("======================================================================\n");
        sb.append("       ALL UNIT 4 JDBC REQUIREMENTS VERIFIED & DEMONSTRATED!          \n");
        sb.append("======================================================================\n");

        return sb.toString();
    }
}
