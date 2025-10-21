package com.student.servlet;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/upload")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024 * 1, // 1 MB
    maxFileSize = 1024 * 1024 * 2,       // 2 MB
    maxRequestSize = 1024 * 1024 * 4     // 4 MB
)
public class FileUploadServlet extends HttpServlet {
    
    private static final String UPLOAD_DIR = "uploads";
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("text/plain;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        System.out.println("[v0] File upload request received");
        
        String fileType = request.getParameter("fileType");
        System.out.println("[v0] File type: " + fileType);
        
        // Get the upload path
        String applicationPath = request.getServletContext().getRealPath("");
        String uploadPath = applicationPath + File.separator + UPLOAD_DIR;
        
        System.out.println("[v0] Upload path: " + uploadPath);
        
        // Create upload directory if it doesn't exist
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            System.out.println("[v0] Creating upload directory");
            uploadDir.mkdirs();
        }
        
        try {
            Part filePart = request.getPart("file");
            String fileName = getFileName(filePart);
            
            System.out.println("[v0] File name: " + fileName);
            System.out.println("[v0] File size: " + filePart.getSize());
            
            if (fileName == null || fileName.isEmpty()) {
                System.out.println("[v0] Error: No file selected");
                out.print("error:No file selected");
                return;
            }
            
            // Validate file type and size
            if ("photo".equals(fileType)) {
                if (!fileName.toLowerCase().endsWith(".jpg") && 
                    !fileName.toLowerCase().endsWith(".jpeg")) {
                    System.out.println("[v0] Error: Invalid photo file type");
                    out.print("error:Only JPG images are allowed");
                    return;
                }
            } else if ("attachment".equals(fileType)) {
                if (!fileName.toLowerCase().endsWith(".pdf")) {
                    System.out.println("[v0] Error: Invalid attachment file type");
                    out.print("error:Only PDF files are allowed");
                    return;
                }
            }
            
            // Check file size (2MB max)
            if (filePart.getSize() > 2 * 1024 * 1024) {
                System.out.println("[v0] Error: File too large");
                out.print("error:File size must be less than 2MB");
                return;
            }
            
            // Generate unique filename
            String uniqueFileName = System.currentTimeMillis() + "_" + fileName;
            String filePath = uploadPath + File.separator + uniqueFileName;
            
            System.out.println("[v0] Saving file to: " + filePath);
            
            // Save file
            filePart.write(filePath);
            
            // Return relative path
            String relativePath = UPLOAD_DIR + "/" + uniqueFileName;
            System.out.println("[v0] File saved successfully. Relative path: " + relativePath);
            out.print("success:" + relativePath);
            
        } catch (Exception e) {
            System.out.println("[v0] Exception during file upload: " + e.getMessage());
            e.printStackTrace();
            out.print("error:" + e.getMessage());
        }
    }
    
    private String getFileName(Part part) {
        String contentDisposition = part.getHeader("content-disposition");
        String[] tokens = contentDisposition.split(";");
        for (String token : tokens) {
            if (token.trim().startsWith("filename")) {
                return token.substring(token.indexOf("=") + 2, token.length() - 1);
            }
        }
        return null;
    }
}
