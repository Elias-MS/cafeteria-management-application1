package com.cafeteria.controller;

import com.campus.db.DBConnection;
import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import java.util.*;

@WebServlet("/api/student-info")
public class StudentDataServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String id = request.getParameter("id");
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try (Connection regConn = DBConnection.getRegistrarConn();
             PreparedStatement psReg = regConn.prepareStatement("SELECT * FROM students WHERE id_card = ?")) {
            psReg.setString(1, id);
            ResultSet rsReg = psReg.executeQuery();

            if (rsReg.next()) {
                Map<String, Object> data = new HashMap<>();
                data.put("id", rsReg.getString("id_card"));
                data.put("name", rsReg.getString("first_name") + " " + rsReg.getString("last_name"));
                data.put("photo", rsReg.getString("photo_path"));
                data.put("dept", rsReg.getString("department"));
                data.put("faculty", rsReg.getString("faculty"));
                data.put("year", rsReg.getInt("academic_year"));
                data.put("age", rsReg.getInt("age"));
                data.put("gender", rsReg.getString("gender"));
                data.put("status", rsReg.getString("status"));
                data.put("admissionDate", rsReg.getDate("admission_date").toString());
                data.put("birthDate", rsReg.getDate("birth_date").toString());
                
                // Get student type from cafeteria DB
                String studentType = "Cafe";
                try (Connection cafeConn = DBConnection.getCafeConn();
                     PreparedStatement psCafe = cafeConn.prepareStatement("SELECT student_type FROM cached_students WHERE id_card = ?")) {
                    psCafe.setString(1, id);
                    ResultSet rsCafe = psCafe.executeQuery();
                    if (rsCafe.next()) {
                        studentType = rsCafe.getString("student_type");
                    }
                } catch (SQLException e) {
                    // Fallback to Cafe if not found
                }
                data.put("type", studentType);

                response.getWriter().write(new Gson().toJson(data));
            } else {
                response.getWriter().write("{\"error\":\"Not found\"}");
            }
        } catch (SQLException e) {
            response.getWriter().write("{\"error\":\"Database error: " + e.getMessage() + "\"}");
        }
    }
}