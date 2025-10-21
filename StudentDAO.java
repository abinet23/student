package com.student.dao;

import com.student.model.Student;
import com.student.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StudentDAO {
    
    // Create student
    public boolean addStudent(Student student) {
        String sql = "INSERT INTO students (firstname, lastname, date_of_birth, email, phone, gender, age, attachment_path, photo_path) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        System.out.println("[v0] DAO - Starting addStudent");
        System.out.println("[v0] DAO - SQL: " + sql);
        System.out.println("[v0] DAO - Values to insert:");
        System.out.println("[v0] DAO -   firstname: " + student.getFirstname());
        System.out.println("[v0] DAO -   lastname: " + student.getLastname());
        System.out.println("[v0] DAO -   date_of_birth: " + student.getDateOfBirth());
        System.out.println("[v0] DAO -   email: " + student.getEmail());
        System.out.println("[v0] DAO -   phone: " + student.getPhone());
        System.out.println("[v0] DAO -   gender: " + student.getGender());
        System.out.println("[v0] DAO -   age: " + student.getAge());
        System.out.println("[v0] DAO -   attachment_path: " + student.getAttachmentPath());
        System.out.println("[v0] DAO -   photo_path: " + student.getPhotoPath());
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            System.out.println("[v0] DAO - Database connection established");
            
            stmt.setString(1, student.getFirstname());
            stmt.setString(2, student.getLastname());
            stmt.setDate(3, Date.valueOf(student.getDateOfBirth()));
            stmt.setString(4, student.getEmail());
            stmt.setString(5, student.getPhone());
            stmt.setString(6, student.getGender());
            stmt.setInt(7, student.getAge());
            stmt.setString(8, student.getAttachmentPath());
            stmt.setString(9, student.getPhotoPath());
            
            System.out.println("[v0] DAO - Executing SQL insert...");
            int rowsAffected = stmt.executeUpdate();
            System.out.println("[v0] DAO - Rows affected: " + rowsAffected);
            
            if (rowsAffected > 0) {
                System.out.println("[v0] DAO - Student inserted successfully");
                return true;
            } else {
                System.out.println("[v0] DAO - No rows were inserted");
                return false;
            }
        } catch (SQLException e) {
            System.err.println("[v0] DAO - SQLException occurred!");
            System.err.println("[v0] DAO - Error Code: " + e.getErrorCode());
            System.err.println("[v0] DAO - SQL State: " + e.getSQLState());
            System.err.println("[v0] DAO - Message: " + e.getMessage());
            e.printStackTrace();
            return false;
        } catch (Exception e) {
            System.err.println("[v0] DAO - Unexpected exception occurred!");
            System.err.println("[v0] DAO - Exception type: " + e.getClass().getName());
            System.err.println("[v0] DAO - Message: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // Get all students
    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY id DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                students.add(extractStudentFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return students;
    }
    
    // Get student by ID
    public Student getStudentById(int id) {
        String sql = "SELECT * FROM students WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractStudentFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    // Search students
    public List<Student> searchStudents(String keyword) {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students WHERE firstname LIKE ? OR lastname LIKE ? OR email LIKE ? OR phone LIKE ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + keyword + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            stmt.setString(4, searchPattern);
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                students.add(extractStudentFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return students;
    }
    
    // Update student
    public boolean updateStudent(Student student) {
        String sql = "UPDATE students SET firstname=?, lastname=?, date_of_birth=?, email=?, phone=?, gender=?, age=?, attachment_path=?, photo_path=? WHERE id=?";
        
        System.out.println("[v0] DAO - Starting updateStudent");
        System.out.println("[v0] DAO - Student ID: " + student.getId());
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, student.getFirstname());
            stmt.setString(2, student.getLastname());
            stmt.setDate(3, Date.valueOf(student.getDateOfBirth()));
            stmt.setString(4, student.getEmail());
            stmt.setString(5, student.getPhone());
            stmt.setString(6, student.getGender());
            stmt.setInt(7, student.getAge());
            stmt.setString(8, student.getAttachmentPath());
            stmt.setString(9, student.getPhotoPath());
            stmt.setInt(10, student.getId());
            
            System.out.println("[v0] DAO - Executing SQL update...");
            int rowsAffected = stmt.executeUpdate();
            System.out.println("[v0] DAO - Rows affected: " + rowsAffected);
            
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("[v0] DAO - SQLException in updateStudent!");
            System.err.println("[v0] DAO - Error Code: " + e.getErrorCode());
            System.err.println("[v0] DAO - SQL State: " + e.getSQLState());
            System.err.println("[v0] DAO - Message: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // Delete student
    public boolean deleteStudent(int id) {
        String sql = "DELETE FROM students WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    // Check for duplicate student (same first and last name)
    public boolean isDuplicateStudent(String firstname, String lastname, Integer excludeId) {
        String sql = "SELECT COUNT(*) FROM students WHERE LOWER(firstname) = LOWER(?) AND LOWER(lastname) = LOWER(?)";
        
        if (excludeId != null) {
            sql += " AND id != ?";
        }
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, firstname);
            stmt.setString(2, lastname);
            
            if (excludeId != null) {
                stmt.setInt(3, excludeId);
            }
            
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("[v0] DAO - Error checking duplicate student: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    public Map<String, Integer> getStatistics() {
        Map<String, Integer> stats = new HashMap<>();
        String sql = "SELECT " +
                     "COUNT(*) as total, " +
                     "SUM(CASE WHEN gender = 'Male' THEN 1 ELSE 0 END) as male_count, " +
                     "SUM(CASE WHEN gender = 'Female' THEN 1 ELSE 0 END) as female_count, " +
                     "SUM(CASE WHEN age >= 20 THEN 1 ELSE 0 END) as age_20_plus, " +
                     "SUM(CASE WHEN age >= 25 THEN 1 ELSE 0 END) as age_25_plus, " +
                     "SUM(CASE WHEN age >= 30 THEN 1 ELSE 0 END) as age_30_plus " +
                     "FROM students";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                stats.put("total", rs.getInt("total"));
                stats.put("maleCount", rs.getInt("male_count"));
                stats.put("femaleCount", rs.getInt("female_count"));
                stats.put("age20Plus", rs.getInt("age_20_plus"));
                stats.put("age25Plus", rs.getInt("age_25_plus"));
                stats.put("age30Plus", rs.getInt("age_30_plus"));
            }
        } catch (SQLException e) {
            System.err.println("[v0] DAO - Error getting statistics: " + e.getMessage());
            e.printStackTrace();
        }
        
        return stats;
    }
    
    // Test database connection
    public boolean testConnection() {
        String sql = "SELECT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next();
        } catch (SQLException e) {
            System.err.println("[v0] DAO - Database connection test failed!");
            System.err.println("[v0] DAO - Error Code: " + e.getErrorCode());
            System.err.println("[v0] DAO - SQL State: " + e.getSQLState());
            System.err.println("[v0] DAO - Message: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // Helper method to extract student from ResultSet
    private Student extractStudentFromResultSet(ResultSet rs) throws SQLException {
        Student student = new Student();
        student.setId(rs.getInt("id"));
        student.setFirstname(rs.getString("firstname"));
        student.setLastname(rs.getString("lastname"));
        student.setDateOfBirth(rs.getDate("date_of_birth").toLocalDate());
        student.setEmail(rs.getString("email"));
        student.setPhone(rs.getString("phone"));
        student.setGender(rs.getString("gender"));
        student.setAge(rs.getInt("age"));
        student.setAttachmentPath(rs.getString("attachment_path"));
        student.setPhotoPath(rs.getString("photo_path"));
        return student;
    }
}