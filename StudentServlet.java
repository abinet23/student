package com.student.servlet;

import com.student.dao.StudentDAO;
import com.student.model.Student;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/students")
@MultipartConfig
public class StudentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private StudentDAO studentDAO;
    
    @Override
    public void init() {
        studentDAO = new StudentDAO();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        
        if (action == null) {
            action = "list";
        }
        
        switch (action) {
            case "list":
                listStudents(request, response);
                break;
            case "search":
                searchStudents(request, response);
                break;
            case "get":
                getStudent(request, response);
                break;
            case "delete":
                deleteStudent(request, response);
                break;
            case "statistics":
                getStatistics(request, response);
                break;
            case "checkDuplicate":
                checkDuplicateStudent(request, response);
                break;
            default:
                listStudents(request, response);
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String action = request.getParameter("action");
        
        if ("add".equals(action)) {
            addStudent(request, response);
        } else if ("update".equals(action)) {
            updateStudent(request, response);
        }
    }
    
    private void listStudents(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        List<Student> students = studentDAO.getAllStudents();
        
        StringBuilder html = new StringBuilder();
        for (Student student : students) {
            html.append("<tr>")
                .append("<td>").append(student.getId()).append("</td>")
                .append("<td>").append(student.getFirstname()).append("</td>")
                .append("<td>").append(student.getLastname()).append("</td>")
                .append("<td>").append(student.getDateOfBirth()).append("</td>")
                .append("<td>").append(student.getEmail()).append("</td>")
                .append("<td>").append(student.getPhone()).append("</td>")
                .append("<td>").append(student.getGender()).append("</td>")
                .append("<td>").append(student.getAge()).append("</td>")
                .append("<td>");
            
            if (student.getPhotoPath() != null && !student.getPhotoPath().isEmpty()) {
                html.append("<img src='").append(student.getPhotoPath())
                    .append("' alt='Photo' style='width:50px;height:50px;object-fit:cover;'>");
            } else {
                html.append("No photo");
            }
            
            html.append("</td>")
                .append("<td>");
            
            if (student.getAttachmentPath() != null && !student.getAttachmentPath().isEmpty()) {
                html.append("<a href='").append(student.getAttachmentPath())
                    .append("' target='_blank'>View</a>");
            } else {
                html.append("No file");
            }
            
            html.append("</td>")
                .append("<td class='action-buttons-td'>")
                .append("<button onclick='editStudent(").append(student.getId())
                .append(")' class='btn-edit'>Edit</button>")
                .append("<button onclick='deleteStudent(").append(student.getId())
                .append(")' class='btn-delete'>Delete</button>")
                .append("</td>")
                .append("</tr>");
        }
        
        out.print(html.toString());
    }
    
    private void searchStudents(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        String keyword = request.getParameter("keyword");
        List<Student> students = studentDAO.searchStudents(keyword);
        
        StringBuilder html = new StringBuilder();
        for (Student student : students) {
            html.append("<tr>")
                .append("<td>").append(student.getId()).append("</td>")
                .append("<td>").append(student.getFirstname()).append("</td>")
                .append("<td>").append(student.getLastname()).append("</td>")
                .append("<td>").append(student.getDateOfBirth()).append("</td>")
                .append("<td>").append(student.getEmail()).append("</td>")
                .append("<td>").append(student.getPhone()).append("</td>")
                .append("<td>").append(student.getGender()).append("</td>")
                .append("<td>").append(student.getAge()).append("</td>")
                .append("<td>");
            
            if (student.getPhotoPath() != null && !student.getPhotoPath().isEmpty()) {
                html.append("<img src='").append(student.getPhotoPath())
                    .append("' alt='Photo' style='width:50px;height:50px;object-fit:cover;'>");
            } else {
                html.append("No photo");
            }
            
            html.append("</td>")
                .append("<td>");
            
            if (student.getAttachmentPath() != null && !student.getAttachmentPath().isEmpty()) {
                html.append("<a href='").append(student.getAttachmentPath())
                    .append("' target='_blank'>View</a>");
            } else {
                html.append("No file");
            }
            
            html.append("</td>")
                .append("<td class='action-buttons-td'>")
                .append("<button onclick='editStudent(").append(student.getId())
                .append(")' class='btn-edit'>Edit</button>")
                .append("<button onclick='deleteStudent(").append(student.getId())
                .append(")' class='btn-delete'>Delete</button>")
                .append("</td>")
                .append("</tr>");
        }
        
        out.print(html.toString());
    }
    
    private void getStudent(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        response.setContentType("application/xml;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        int id = Integer.parseInt(request.getParameter("id"));
        Student student = studentDAO.getStudentById(id);
        
        if (student != null) {
            out.print("<student>");
            out.print("<id>" + student.getId() + "</id>");
            out.print("<firstname>" + student.getFirstname() + "</firstname>");
            out.print("<lastname>" + student.getLastname() + "</lastname>");
            out.print("<dateOfBirth>" + student.getDateOfBirth() + "</dateOfBirth>");
            out.print("<email>" + student.getEmail() + "</email>");
            out.print("<phone>" + student.getPhone() + "</phone>");
            out.print("<gender>" + student.getGender() + "</gender>");
            out.print("<age>" + student.getAge() + "</age>");
            out.print("<attachmentPath>" + (student.getAttachmentPath() != null ? student.getAttachmentPath() : "") + "</attachmentPath>");
            out.print("<photoPath>" + (student.getPhotoPath() != null ? student.getPhotoPath() : "") + "</photoPath>");
            out.print("</student>");
        }
    }
    
    private void checkDuplicateStudent(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        response.setContentType("text/plain;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        try {
            String firstname = request.getParameter("firstname");
            String lastname = request.getParameter("lastname");
            String excludeIdStr = request.getParameter("excludeId");
            
            Integer excludeId = null;
            if (excludeIdStr != null && !excludeIdStr.trim().isEmpty()) {
                excludeId = Integer.parseInt(excludeIdStr);
            }
            
            if (firstname == null || lastname == null || firstname.trim().isEmpty() || lastname.trim().isEmpty()) {
                out.print("invalid");
                return;
            }
            
            boolean isDuplicate = studentDAO.isDuplicateStudent(firstname.trim(), lastname.trim(), excludeId);
            out.print(isDuplicate ? "exists" : "not exists");
            
        } catch (Exception e) {
            out.print("error");
        }
    }
    
    private void addStudent(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        response.setContentType("text/plain;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        try {
            String firstname = request.getParameter("firstname");
            String lastname = request.getParameter("lastname");
            String dobString = request.getParameter("dateOfBirth");
            String email = request.getParameter("email");
            String phone = request.getParameter("phone");
            String gender = request.getParameter("gender");
            String attachmentPath = request.getParameter("attachmentPath");
            String photoPath = request.getParameter("photoPath");
            
            // Validate required fields
            if (firstname == null || firstname.trim().isEmpty()) {
                out.print("error:First name is required");
                return;
            }
            if (lastname == null || lastname.trim().isEmpty()) {
                out.print("error:Last name is required");
                return;
            }
            if (dobString == null || dobString.trim().isEmpty()) {
                out.print("error:Date of birth is required");
                return;
            }
            if (email == null || email.trim().isEmpty()) {
                out.print("error:Email is required");
                return;
            }
            
            LocalDate dateOfBirth = LocalDate.parse(dobString);
            
            // Validate age (must be 18+)
            int age = Student.calculateAge(dateOfBirth);
            if (age < 18) {
                out.print("error:Student must be at least 18 years old");
                return;
            }
            
            // Check for duplicate student
            if (studentDAO.isDuplicateStudent(firstname, lastname, null)) {
                out.print("error:A student with the same first and last name already exists");
                return;
            }
            
            Student student = new Student(firstname, lastname, dateOfBirth, email, phone, gender);
            
            if (attachmentPath != null && !attachmentPath.trim().isEmpty()) {
                student.setAttachmentPath(attachmentPath);
            }
            
            if (photoPath != null && !photoPath.trim().isEmpty()) {
                student.setPhotoPath(photoPath);
            }
            
            boolean success = studentDAO.addStudent(student);
            
            if (success) {
                out.print("success");
            } else {
                out.print("error:Failed to save student to database");
            }
        } catch (Exception e) {
            out.print("error:" + e.getMessage());
        }
    }
    
    private void updateStudent(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        response.setContentType("text/plain;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            String firstname = request.getParameter("firstname");
            String lastname = request.getParameter("lastname");
            String dobString = request.getParameter("dateOfBirth");
            String email = request.getParameter("email");
            String phone = request.getParameter("phone");
            String gender = request.getParameter("gender");
            String attachmentPath = request.getParameter("attachmentPath");
            String photoPath = request.getParameter("photoPath");
            
            // Validate required fields
            if (firstname == null || firstname.trim().isEmpty()) {
                out.print("error:First name is required");
                return;
            }
            if (lastname == null || lastname.trim().isEmpty()) {
                out.print("error:Last name is required");
                return;
            }
            if (dobString == null || dobString.trim().isEmpty()) {
                out.print("error:Date of birth is required");
                return;
            }
            
            LocalDate dateOfBirth = LocalDate.parse(dobString);
            
            // Validate age (must be 18+)
            int age = Student.calculateAge(dateOfBirth);
            if (age < 18) {
                out.print("error:Student must be at least 18 years old");
                return;
            }
            
            // Check for duplicate student (excluding current student)
            if (studentDAO.isDuplicateStudent(firstname, lastname, id)) {
                out.print("error:Another student with the same first and last name already exists");
                return;
            }
            
            Student student = new Student(firstname, lastname, dateOfBirth, email, phone, gender);
            student.setId(id);
            
            if (attachmentPath != null && !attachmentPath.trim().isEmpty()) {
                student.setAttachmentPath(attachmentPath);
            }
            
            if (photoPath != null && !photoPath.trim().isEmpty()) {
                student.setPhotoPath(photoPath);
            }
            
            boolean success = studentDAO.updateStudent(student);
            
            if (success) {
                out.print("success");
            } else {
                out.print("error:Failed to update student in database");
            }
        } catch (Exception e) {
            out.print("error:" + e.getMessage());
        }
    }
    
    private void deleteStudent(HttpServletRequest request, HttpServletResponse response) 
            throws IOException {
        response.setContentType("text/plain;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        int id = Integer.parseInt(request.getParameter("id"));
        boolean success = studentDAO.deleteStudent(id);
        out.print(success ? "success" : "error");
    }
    
    private void getStatistics(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        try {
            List<Student> students = studentDAO.getAllStudents();
            
            int totalStudents = students.size();
            int maleCount = (int) students.stream().filter(s -> "Male".equals(s.getGender())).count();
            int femaleCount = (int) students.stream().filter(s -> "Female".equals(s.getGender())).count();
            int otherCount = (int) students.stream().filter(s -> "Other".equals(s.getGender())).count();
            
            int ageBelow20 = (int) students.stream().filter(s -> s.getAge() < 20).count();
            int age20to25 = (int) students.stream().filter(s -> s.getAge() >= 20 && s.getAge() <= 25).count();
            int age25to30 = (int) students.stream().filter(s -> s.getAge() > 25 && s.getAge() <= 30).count();
            int ageAbove30 = (int) students.stream().filter(s -> s.getAge() > 30).count();
            
            double avgAge = students.stream().mapToInt(Student::getAge).average().orElse(0.0);
            
            StringBuilder html = new StringBuilder();
            html.append("<div class='stats-grid'>")
                .append("<div class='stat-card'>")
                .append("<h3>Total Students</h3>")
                .append("<div class='stat-value'>").append(totalStudents).append("</div>")
                .append("</div>")
                .append("<div class='stat-card'>")
                .append("<h3>Gender Distribution</h3>")
                .append("<div class='gender-stats'>")
                .append("<div class='gender-item'><span class='gender-label'>Male:</span><span class='gender-value'>").append(maleCount).append("</span></div>")
                .append("<div class='gender-item'><span class='gender-label'>Female:</span><span class='gender-value'>").append(femaleCount).append("</span></div>")
                .append("<div class='gender-item'><span class='gender-label'>Other:</span><span class='gender-value'>").append(otherCount).append("</span></div>")
                .append("</div>")
                .append("</div>")
                .append("<div class='stat-card'>")
                .append("<h3>Age Distribution</h3>")
                .append("<div class='age-stats'>")
                .append("<div class='age-item'><span class='age-label'>Below 20:</span><span class='age-value'>").append(ageBelow20).append("</span></div>")
                .append("<div class='age-item'><span class='age-label'>20-25:</span><span class='age-value'>").append(age20to25).append("</span></div>")
                .append("<div class='age-item'><span class='age-label'>25-30:</span><span class='age-value'>").append(age25to30).append("</span></div>")
                .append("<div class='age-item'><span class='age-label'>Above 30:</span><span class='age-value'>").append(ageAbove30).append("</span></div>")
                .append("</div>")
                .append("</div>")
                .append("<div class='stat-card'>")
                .append("<h3>Average Age</h3>")
                .append("<div class='stat-value'>").append(String.format("%.1f", avgAge)).append("</div>")
                .append("</div>")
                .append("</div>");
            
            out.print(html.toString());
            
        } catch (Exception e) {
            out.print("<div class='error'>Error calculating statistics</div>");
        }
    }
}