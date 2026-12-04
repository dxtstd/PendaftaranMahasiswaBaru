package com.kampus.pmb.dao;

import com.kampus.pmb.config.DatabaseConnection;
import com.kampus.pmb.model.Petugas;
import com.kampus.pmb.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PetugasDAO {

    public Petugas login(String username, String password) throws SQLException {
        String sql = "SELECT id, nama, username FROM petugas "
                + "WHERE username = ? AND password_hash = ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, PasswordUtil.sha256(password));
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return new Petugas(result.getInt("id"),
                            result.getString("nama"), result.getString("username"));
                }
                return null;
            }
        }
    }
}
