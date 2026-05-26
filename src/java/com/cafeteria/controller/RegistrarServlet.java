package com.cafeteria.controller;

import com.campus.service.SyncService;
import com.campus.db.DBConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.File;
import java.io.IOException;
import java.sql.*;

@WebServlet("/RegistrarServlet")
@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 1024 * 1024 * 5)
public class RegistrarServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        response.setContentType("text/plain");
        response.setCharacterEncoding("UTF-8");

        // 1. Retrieve all parameters
        String rawId = request.getParameter("id");
        String firstName = request.getParameter("firstName");
        String lastName = request.getParameter("lastName");
        String ageStr = request.getParameter("age");
        String gender = request.getParameter("gender");
        String department = request.getParameter("department");
        String faculty = request.getParameter("faculty");
        String yearStr = request.getParameter("year");
        String admissionDateStr = request.getParameter("admissionDate");
        String birthDateStr = request.getParameter("birthDate");

        // 2. Validate empty checks
        if (rawId == null || rawId.trim().isEmpty() ||
            firstName == null || firstName.trim().isEmpty() ||
            lastName == null || lastName.trim().isEmpty() ||
            ageStr == null || ageStr.trim().isEmpty() ||
            gender == null || gender.trim().isEmpty() ||
            department == null || department.trim().isEmpty() ||
            faculty == null || faculty.trim().isEmpty() ||
            yearStr == null || yearStr.trim().isEmpty() ||
            admissionDateStr == null || admissionDateStr.trim().isEmpty() ||
            birthDateStr == null || birthDateStr.trim().isEmpty()) {
            
            response.getWriter().write("Error: All fields are required.");
            return;
        }

        String id = rawId.contains(":") ? rawId.split(":")[1].trim() : rawId.trim();
        firstName = firstName.trim();
        lastName = lastName.trim();
        gender = gender.trim();
        department = department.trim();
        faculty = faculty.trim();

        // 3. Validate Student ID format
        if (!id.matches("^[a-zA-Z0-9\\/-]+$")) {
            response.getWriter().write("Error: Student ID Card should only contain letters, numbers, hyphens, and slashes.");
            return;
        }

        // 4. Validate names are alphabetical
        if (!firstName.matches("^[a-zA-Z\\s]+$") || !lastName.matches("^[a-zA-Z\\s]+$")) {
            response.getWriter().write("Error: First and Last names must contain letters only.");
            return;
        }

        // 5. Validate age boundary (16 to 60)
        int age;
        try {
            age = Integer.parseInt(ageStr.trim());
            if (age < 16 || age > 60) {
                response.getWriter().write("Error: Age must be between 16 and 60.");
                return;
            }
        } catch (NumberFormatException e) {
            response.getWriter().write("Error: Age must be a valid integer.");
            return;
        }

        // 6. Validate academic year (1 to 7)
        int year;
        try {
            year = Integer.parseInt(yearStr.trim());
            if (year < 1 || year > 7) {
                response.getWriter().write("Error: Academic Year must be between 1 and 7.");
                return;
            }
        } catch (NumberFormatException e) {
            response.getWriter().write("Error: Academic Year must be a valid integer.");
            return;
        }

        // 7. Validate dates format and logical consistency
        Date admissionDate;
        Date birthDate;
        try {
            admissionDate = Date.valueOf(admissionDateStr.trim());
            birthDate = Date.valueOf(birthDateStr.trim());
        } catch (IllegalArgumentException e) {
            response.getWriter().write("Error: Invalid Date formats. Please use YYYY-MM-DD.");
            return;
        }

        // Check if birthdate is at least 15 years before admission
        long ageDiffMs = admissionDate.getTime() - birthDate.getTime();
        double ageDiffYears = ageDiffMs / (365.25 * 24 * 60 * 60 * 1000);
        if (ageDiffYears < 15.0) {
            response.getWriter().write("Error: Inconsistent dates. The student must be at least 15 years old on their admission date.");
            return;
        }
        
        // 8. Handle Photo Upload
        Part filePart = request.getPart("photo");
        if (filePart == null || filePart.getSize() == 0) {
            response.getWriter().write("Error: Profile photo upload is required.");
            return;
        }
        
        String uploadPath = getServletContext().getRealPath("") + File.separator + "images";
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdir();
        }
        String fileName = id.replace("/", "_").replace("\\", "_") + ".jpg";
        filePart.write(uploadPath + File.separator + fileName);

        // 9. Insert into Registrar DB
        String sql = "INSERT INTO students (id_card, first_name, last_name, age, gender, department, faculty, academic_year, status, admission_date, birth_date, photo_path) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
        
        try (Connection conn = DBConnection.getRegistrarConn(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, id);
            ps.setString(2, firstName);
            ps.setString(3, lastName);
            ps.setInt(4, age);
            ps.setString(5, gender);
            ps.setString(6, department);
            ps.setString(7, faculty);
            ps.setInt(8, year);
            ps.setString(9, "Active");
            ps.setDate(10, admissionDate);
            ps.setDate(11, birthDate);
            ps.setString(12, "images/" + fileName);
            
            ps.executeUpdate();
            
            // Trigger Sync Bridge
            SyncService.performSync();
            
            response.getWriter().write("SUCCESS");
            
        } catch (SQLException e) { 
            response.getWriter().write("Database Insertion Error: " + e.getMessage()); 
        } catch (Exception e) {
            response.getWriter().write("System Error: " + e.getMessage());
        }
    }
}