package com.student.servlet;

import com.student.dao.StudentDAO;
import com.student.model.Student;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/export")
public class ExportServlet extends HttpServlet {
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
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String format = request.getParameter("format");
        List<Student> students = studentDAO.getAllStudents();
        
        if ("excel".equals(format)) {
            exportToExcel(response, students);
        } else if ("pdf".equals(format)) {
            exportToPDF(response, students);
        } else if ("word".equals(format)) {
            exportToWord(response, students);
        }
    }
    
    private void exportToExcel(HttpServletResponse response, List<Student> students) 
            throws IOException {
        response.setContentType("application/vnd.ms-excel");
        response.setHeader("Content-Disposition", "attachment; filename=students.xls");
        
        PrintWriter out = response.getWriter();
        
        // Write Excel-compatible HTML table
        out.println("<html>");
        out.println("<head><meta charset='UTF-8'></head>");
        out.println("<body>");
        out.println("<table border='1'>");
        out.println("<tr>");
        out.println("<th>ID</th><th>First Name</th><th>Last Name</th>");
        out.println("<th>Date of Birth</th><th>Email</th><th>Phone</th>");
        out.println("<th>Gender</th><th>Age</th>");
        out.println("</tr>");
        
        for (Student student : students) {
            out.println("<tr>");
            out.println("<td>" + student.getId() + "</td>");
            out.println("<td>" + student.getFirstname() + "</td>");
            out.println("<td>" + student.getLastname() + "</td>");
            out.println("<td>" + student.getDateOfBirth() + "</td>");
            out.println("<td>" + student.getEmail() + "</td>");
            out.println("<td>" + student.getPhone() + "</td>");
            out.println("<td>" + student.getGender() + "</td>");
            out.println("<td>" + student.getAge() + "</td>");
            out.println("</tr>");
        }
        
        out.println("</table>");
        out.println("</body>");
        out.println("</html>");
    }
    
    private void exportToPDF(HttpServletResponse response, List<Student> students) 
            throws IOException {
        response.setContentType("text/html");
        response.setHeader("Content-Disposition", "attachment; filename=students.html");
        
        PrintWriter out = response.getWriter();
        
        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>Student List</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; margin: 20px; }");
        out.println("table { width: 100%; border-collapse: collapse; }");
        out.println("th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }");
        out.println("th { background-color: #4CAF50; color: white; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<h1>Student Management System - Report</h1>");
        out.println("<table>");
        out.println("<tr>");
        out.println("<th>ID</th><th>First Name</th><th>Last Name</th>");
        out.println("<th>Date of Birth</th><th>Email</th><th>Phone</th>");
        out.println("<th>Gender</th><th>Age</th>");
        out.println("</tr>");
        
        for (Student student : students) {
            out.println("<tr>");
            out.println("<td>" + student.getId() + "</td>");
            out.println("<td>" + student.getFirstname() + "</td>");
            out.println("<td>" + student.getLastname() + "</td>");
            out.println("<td>" + student.getDateOfBirth() + "</td>");
            out.println("<td>" + student.getEmail() + "</td>");
            out.println("<td>" + student.getPhone() + "</td>");
            out.println("<td>" + student.getGender() + "</td>");
            out.println("<td>" + student.getAge() + "</td>");
            out.println("</tr>");
        }
        
        out.println("</table>");
        out.println("<script>window.print();</script>");
        out.println("</body>");
        out.println("</html>");
    }
    
    private void exportToWord(HttpServletResponse response, List<Student> students) 
            throws IOException {
        response.setContentType("application/msword");
        response.setHeader("Content-Disposition", "attachment; filename=students.doc");
        
        PrintWriter out = response.getWriter();
        
        out.println("<html>");
        out.println("<head><meta charset='UTF-8'></head>");
        out.println("<body>");
        out.println("<h1>Student Management System - Report</h1>");
        out.println("<table border='1' style='border-collapse: collapse; width: 100%;'>");
        out.println("<tr>");
        out.println("<th>ID</th><th>First Name</th><th>Last Name</th>");
        out.println("<th>Date of Birth</th><th>Email</th><th>Phone</th>");
        out.println("<th>Gender</th><th>Age</th>");
        out.println("</tr>");
        
        for (Student student : students) {
            out.println("<tr>");
            out.println("<td>" + student.getId() + "</td>");
            out.println("<td>" + student.getFirstname() + "</td>");
            out.println("<td>" + student.getLastname() + "</td>");
            out.println("<td>" + student.getDateOfBirth() + "</td>");
            out.println("<td>" + student.getEmail() + "</td>");
            out.println("<td>" + student.getPhone() + "</td>");
            out.println("<td>" + student.getGender() + "</td>");
            out.println("<td>" + student.getAge() + "</td>");
            out.println("</tr>");
        }
        
        out.println("</table>");
        out.println("</body>");
        out.println("</html>");
    }
}
