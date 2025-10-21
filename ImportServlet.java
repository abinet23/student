package com.student.servlet;

import com.student.dao.StudentDAO;
import com.student.model.Student;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/import")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024, // 1MB
    maxFileSize = 1024 * 1024 * 10, // 10MB
    maxRequestSize = 1024 * 1024 * 15 // 15MB
)
public class ImportServlet extends HttpServlet {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	private StudentDAO studentDAO;
    
    @Override
    public void init() {
        studentDAO = new StudentDAO();
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("text/plain;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        try {
            Part filePart = request.getPart("file");
            
            if (filePart == null || filePart.getSize() == 0) {
                out.print("error:No file uploaded or file is empty");
                return;
            }
            
            String fileName = filePart.getSubmittedFileName();
            System.out.println("[Import] Processing file: " + fileName);
            
            // Validate file type
            if (!isValidFileType(fileName)) {
                out.print("error:Only CSV files are supported in this version");
                return;
            }
            
            List<Student> students = parseCSV(filePart.getInputStream());
            
            int successCount = 0;
            int errorCount = 0;
            List<String> errorMessages = new ArrayList<>();
            
            for (Student student : students) {
                try {
                    // Validate required fields
                    if (isValidStudent(student)) {
                        // Validate age (must be 18+)
                        if (student.getAge() < 18) {
                            errorCount++;
                            errorMessages.add("Age under 18: " + student.getFirstname() + " " + student.getLastname());
                            continue;
                        }
                        
                        // Check for duplicate student
                        if (studentDAO.isDuplicateStudent(student.getFirstname(), student.getLastname(), null)) {
                            errorCount++;
                            errorMessages.add("Duplicate: " + student.getFirstname() + " " + student.getLastname());
                            continue;
                        }
                        
                        if (studentDAO.addStudent(student)) {
                            successCount++;
                        } else {
                            errorCount++;
                            errorMessages.add("Failed to save: " + student.getFirstname() + " " + student.getLastname());
                        }
                    } else {
                        errorCount++;
                        errorMessages.add("Invalid data: " + student.getFirstname() + " " + student.getLastname());
                    }
                } catch (Exception e) {
                    errorCount++;
                    errorMessages.add("Error: " + e.getMessage());
                    System.err.println("[Import] Error adding student: " + e.getMessage());
                }
            }
            
            String result = "success:Imported " + successCount + " students. " + 
                           errorCount + " errors.";
            
            if (!errorMessages.isEmpty()) {
                result += " Details: " + String.join("; ", errorMessages);
            }
            
            out.print(result);
            
        } catch (Exception e) {
            System.err.println("[Import] General error: " + e.getMessage());
            e.printStackTrace();
            out.print("error:Import failed: " + e.getMessage());
        }
    }
    
    private List<Student> parseCSV(java.io.InputStream inputStream) throws IOException {
        List<Student> students = new ArrayList<>();
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        
        String line;
        int lineNumber = 0;
        
        while ((line = reader.readLine()) != null) {
            lineNumber++;
            
            // Skip empty lines and header
            if (line.trim().isEmpty() || lineNumber == 1) {
                continue;
            }
            
            try {
                // Handle quoted fields and commas within fields
                String[] data = parseCSVLine(line);
                
                if (data.length >= 6) {
                    String firstname = safeTrim(data[0]);
                    String lastname = safeTrim(data[1]);
                    String dobString = safeTrim(data[2]);
                    String email = safeTrim(data[3]);
                    String phone = safeTrim(data[4]);
                    String gender = safeTrim(data[5]);
                    
                    // Validate required fields
                    if (firstname.isEmpty() || lastname.isEmpty() || dobString.isEmpty()) {
                        System.err.println("[Import] Skipping line " + lineNumber + ": Missing required fields");
                        continue;
                    }
                    
                    LocalDate dateOfBirth = LocalDate.parse(dobString);
                    
                    // Validate age (must be 18+)
                    int age = Student.calculateAge(dateOfBirth);
                    if (age < 18) {
                        System.err.println("[Import] Skipping line " + lineNumber + ": Student must be at least 18 years old");
                        continue;
                    }
                    
                    Student student = new Student(firstname, lastname, dateOfBirth, 
                                                 email, phone, gender);
                    students.add(student);
                    
                } else {
                    System.err.println("[Import] Skipping line " + lineNumber + ": Insufficient columns");
                }
            } catch (Exception e) {
                System.err.println("[Import] Error parsing line " + lineNumber + ": " + e.getMessage());
                // Continue with next line instead of failing entire import
            }
        }
        
        reader.close();
        System.out.println("[Import] Successfully parsed " + students.size() + " students from CSV");
        return students;
    }
    
    private String[] parseCSVLine(String line) {
        List<String> result = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder field = new StringBuilder();
        
        for (char c : line.toCharArray()) {
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                result.add(field.toString());
                field.setLength(0); // Clear the buffer
            } else {
                field.append(c);
            }
        }
        result.add(field.toString()); // Add the last field
        
        return result.toArray(new String[0]);
    }
    
    private String safeTrim(String str) {
        if (str == null) return "";
        // Remove quotes if present
        str = str.trim();
        if (str.startsWith("\"") && str.endsWith("\"")) {
            str = str.substring(1, str.length() - 1);
        }
        return str.trim();
    }
    
    private boolean isValidFileType(String fileName) {
        if (fileName == null) return false;
        String lowerCaseName = fileName.toLowerCase();
        return lowerCaseName.endsWith(".csv");
    }
    
    private boolean isValidStudent(Student student) {
        return student != null && 
               student.getFirstname() != null && !student.getFirstname().trim().isEmpty() &&
               student.getLastname() != null && !student.getLastname().trim().isEmpty() &&
               student.getDateOfBirth() != null;
    }
}