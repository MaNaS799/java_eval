package com.example.examreview.jdbc;

import com.example.examreview.entity.Exam;
import com.example.examreview.entity.ExamStatus;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ============================================================================
 * [DAO Design Pattern - Data Access Object for Exam Entity]
 * ============================================================================
 * Implements the Data Access Layer (DAL) pattern using native JDBC:
 * - Plain JDBC only (no Spring Data JPA, no JdbcTemplate).
 * - Uses java.sql.PreparedStatement for parameterized SQL statements (prevents SQL injection).
 * - Uses java.sql.ResultSet for row data retrieval and object mapping.
 * - Uses try-with-resources blocks for deterministic resource closure (Connection, PreparedStatement, ResultSet).
 * - Maps to the existing 'exams' table schema defined in Hibernate.
 * ============================================================================
 */
@Repository
public class ExamDao {

    // SQL Queries targeting existing Hibernate 'exams' table and columns
    private static final String SQL_INSERT =
            "INSERT INTO exams (name, subject, start_date, end_date, status, reevaluation_start, reevaluation_end, created_at, updated_at) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE exams SET name = ?, subject = ?, start_date = ?, end_date = ?, status = ?, " +
            "reevaluation_start = ?, reevaluation_end = ?, updated_at = ? WHERE id = ?";

    private static final String SQL_DELETE =
            "DELETE FROM exams WHERE id = ?";

    private static final String SQL_FIND_BY_ID =
            "SELECT id, name, subject, start_date, end_date, status, reevaluation_start, reevaluation_end, created_at, updated_at " +
            "FROM exams WHERE id = ?";

    private static final String SQL_FIND_ALL =
            "SELECT id, name, subject, start_date, end_date, status, reevaluation_start, reevaluation_end, created_at, updated_at " +
            "FROM exams ORDER BY id ASC";

    /**
     * [DAO Method: INSERT]
     * Uses PreparedStatement with RETURN_GENERATED_KEYS to insert a new Exam record.
     */
    public Exam insert(Exam exam) throws SQLException {
        // [try-with-resources] Automatically closes Connection and PreparedStatement
        try (Connection conn = JdbcConnectionUtil.getConnection()) {
            return insertWithConnection(conn, exam);
        }
    }

    /**
     * Helper to insert using an existing connection (used by standalone insert and transactions).
     */
    private Exam insertWithConnection(Connection conn, Exam exam) throws SQLException {
        if (exam.getCreatedAt() == null) {
            exam.setCreatedAt(LocalDateTime.now());
        }
        if (exam.getUpdatedAt() == null) {
            exam.setUpdatedAt(LocalDateTime.now());
        }
        if (exam.getStatus() == null) {
            exam.setStatus(ExamStatus.DRAFT);
        }

        // [PreparedStatement] Compile parameterized SQL query
        try (PreparedStatement pstmt = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, exam.getName());
            pstmt.setString(2, exam.getSubject());

            if (exam.getStartDate() != null) {
                pstmt.setDate(3, Date.valueOf(exam.getStartDate()));
            } else {
                pstmt.setNull(3, Types.DATE);
            }

            if (exam.getEndDate() != null) {
                pstmt.setDate(4, Date.valueOf(exam.getEndDate()));
            } else {
                pstmt.setNull(4, Types.DATE);
            }

            pstmt.setString(5, exam.getStatus().name());

            if (exam.getReevaluationStart() != null) {
                pstmt.setTimestamp(6, Timestamp.valueOf(exam.getReevaluationStart()));
            } else {
                pstmt.setNull(6, Types.TIMESTAMP);
            }

            if (exam.getReevaluationEnd() != null) {
                pstmt.setTimestamp(7, Timestamp.valueOf(exam.getReevaluationEnd()));
            } else {
                pstmt.setNull(7, Types.TIMESTAMP);
            }

            pstmt.setTimestamp(8, Timestamp.valueOf(exam.getCreatedAt()));

            if (exam.getUpdatedAt() != null) {
                pstmt.setTimestamp(9, Timestamp.valueOf(exam.getUpdatedAt()));
            } else {
                pstmt.setNull(9, Types.TIMESTAMP);
            }

            pstmt.executeUpdate();

            // [ResultSet] Retrieve auto-generated primary key
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    exam.setId(generatedKeys.getLong(1));
                }
            }
        }
        return exam;
    }

    /**
     * [DAO Method: UPDATE]
     * Uses PreparedStatement to update an existing Exam record.
     */
    public boolean update(Exam exam) throws SQLException {
        if (exam.getId() == null) {
            throw new IllegalArgumentException("Cannot update an exam with null ID.");
        }
        exam.setUpdatedAt(LocalDateTime.now());

        // [try-with-resources] Closes Connection and PreparedStatement
        try (Connection conn = JdbcConnectionUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL_UPDATE)) {

            pstmt.setString(1, exam.getName());
            pstmt.setString(2, exam.getSubject());

            if (exam.getStartDate() != null) {
                pstmt.setDate(3, Date.valueOf(exam.getStartDate()));
            } else {
                pstmt.setNull(3, Types.DATE);
            }

            if (exam.getEndDate() != null) {
                pstmt.setDate(4, Date.valueOf(exam.getEndDate()));
            } else {
                pstmt.setNull(4, Types.DATE);
            }

            pstmt.setString(5, exam.getStatus() != null ? exam.getStatus().name() : ExamStatus.DRAFT.name());

            if (exam.getReevaluationStart() != null) {
                pstmt.setTimestamp(6, Timestamp.valueOf(exam.getReevaluationStart()));
            } else {
                pstmt.setNull(6, Types.TIMESTAMP);
            }

            if (exam.getReevaluationEnd() != null) {
                pstmt.setTimestamp(7, Timestamp.valueOf(exam.getReevaluationEnd()));
            } else {
                pstmt.setNull(7, Types.TIMESTAMP);
            }

            pstmt.setTimestamp(8, Timestamp.valueOf(exam.getUpdatedAt()));
            pstmt.setLong(9, exam.getId());

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    /**
     * [DAO Method: DELETE]
     * Uses PreparedStatement to delete an Exam record by ID.
     */
    public boolean delete(Long id) throws SQLException {
        // [try-with-resources] Closes Connection and PreparedStatement
        try (Connection conn = JdbcConnectionUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL_DELETE)) {

            pstmt.setLong(1, id);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        }
    }

    /**
     * [DAO Method: SELECT by ID]
     * Uses PreparedStatement and ResultSet to read an Exam record by ID.
     */
    public Optional<Exam> findById(Long id) throws SQLException {
        // [try-with-resources] Closes Connection, PreparedStatement, and ResultSet
        try (Connection conn = JdbcConnectionUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL_FIND_BY_ID)) {

            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToExam(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * [DAO Method: SELECT ALL]
     * Uses PreparedStatement and ResultSet to iterate over and retrieve all Exam records.
     */
    public List<Exam> findAll() throws SQLException {
        List<Exam> exams = new ArrayList<>();
        // [try-with-resources] Closes Connection, PreparedStatement, and ResultSet
        try (Connection conn = JdbcConnectionUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                exams.add(mapRowToExam(rs));
            }
        }
        return exams;
    }

    /**
     * ============================================================================
     * [Transaction Management - ACID Guarantees via Plain JDBC]
     * ============================================================================
     * Demonstrates manual JDBC transaction handling:
     * 1. setAutoCommit(false) -> marks the start of an atomic transaction boundary.
     * 2. Executes both inserts on the same Connection.
     * 3. commit() -> commits all changes permanently if both succeed.
     * 4. rollback() -> reverts all changes if any SQLException occurs.
     * 5. finally -> restores setAutoCommit(true) and closes the connection.
     * ============================================================================
     */
    public void insertTwoExams(Exam a, Exam b) throws SQLException {
        Connection conn = null;
        try {
            conn = JdbcConnectionUtil.getConnection();

            // [Transaction Step 1] Begin transaction by disabling auto-commit
            conn.setAutoCommit(false);

            // [Transaction Step 2] Execute multiple operations within the transaction
            insertWithConnection(conn, a);
            insertWithConnection(conn, b);

            // [Transaction Step 3] Commit transaction if all operations succeed
            conn.commit();
        } catch (SQLException e) {
            // [Transaction Step 4] Rollback transaction on any error to prevent partial commits
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    // Suppress rollback exception to bubble up original cause
                }
            }
            throw e;
        } finally {
            // [Transaction Step 5] Restore default auto-commit state and close connection
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException closeEx) {
                    // Ignore close exception
                }
            }
        }
    }

    /**
     * [ResultSet Object Mapping]
     * Helper to read column values from java.sql.ResultSet and map them to an Exam object.
     */
    private Exam mapRowToExam(ResultSet rs) throws SQLException {
        Exam exam = new Exam();
        exam.setId(rs.getLong("id"));
        exam.setName(rs.getString("name"));
        exam.setSubject(rs.getString("subject"));

        Date startDate = rs.getDate("start_date");
        if (startDate != null) {
            exam.setStartDate(startDate.toLocalDate());
        }

        Date endDate = rs.getDate("end_date");
        if (endDate != null) {
            exam.setEndDate(endDate.toLocalDate());
        }

        String statusStr = rs.getString("status");
        if (statusStr != null) {
            exam.setStatus(ExamStatus.valueOf(statusStr));
        }

        Timestamp reevalStart = rs.getTimestamp("reevaluation_start");
        if (reevalStart != null) {
            exam.setReevaluationStart(reevalStart.toLocalDateTime());
        }

        Timestamp reevalEnd = rs.getTimestamp("reevaluation_end");
        if (reevalEnd != null) {
            exam.setReevaluationEnd(reevalEnd.toLocalDateTime());
        }

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            exam.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            exam.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        return exam;
    }
}
