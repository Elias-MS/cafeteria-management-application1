package com.campus.service;

import com.campus.db.DBConnection;
import java.sql.*;

public class SyncService {
    public static void performSync() {
        String selectSql = "SELECT * FROM registrar_db.students";
        String upsertSql = "INSERT INTO cafeteria.cached_students (id_card, full_name, department, age, gender, status, photo_path) " +
                           "VALUES (?, CONCAT(?, ' ', ?), ?, ?, ?, ?, ?) " +
                           "ON DUPLICATE KEY UPDATE full_name=VALUES(full_name), department=VALUES(department), status=VALUES(status)";

        try (Connection regConn = DBConnection.getRegistrarConn();
             Connection cafeConn = DBConnection.getCafeConn();
             Statement stmt = regConn.createStatement();
             ResultSet rs = stmt.executeQuery(selectSql);
             PreparedStatement ps = cafeConn.prepareStatement(upsertSql)) {

            while (rs.next()) {
                ps.setString(1, rs.getString("id_card"));
                ps.setString(2, rs.getString("first_name"));
                ps.setString(3, rs.getString("last_name"));
                ps.setString(4, rs.getString("department"));
                ps.setInt(5, rs.getInt("age"));
                ps.setString(6, rs.getString("gender"));
                ps.setString(7, rs.getString("status"));
                ps.setString(8, rs.getString("photo_path"));
                ps.executeUpdate();
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }
}