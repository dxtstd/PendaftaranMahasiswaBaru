package com.kampus.pmb.dao;

import com.kampus.pmb.config.DatabaseConnection;
import com.kampus.pmb.model.ProgramStudi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProgramStudiDAO {

    public List<ProgramStudi> findAll() throws SQLException {
        String sql = "SELECT kode, nama_prodi FROM program_studi ORDER BY nama_prodi";
        List<ProgramStudi> programStudi = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                programStudi.add(new ProgramStudi(
                        result.getString("kode"), result.getString("nama_prodi")));
            }
        }
        return programStudi;
    }
}
