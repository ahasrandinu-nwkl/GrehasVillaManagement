package lk.ijse.grehasvillamanagement.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.time.LocalDate;

import lk.ijse.grehasvillamanagement.db.DBConnection;

public class SeasonalRateDAO {

    // =====================================
    // GET SEASONAL ADJUSTMENT PERCENT
    // =====================================

    public double getAdjustmentPercent(
            int categoryId,
            LocalDate checkInDate) throws SQLException {

        String sql = "SELECT adjustment_percent "
                   + "FROM seasonal_rates "
                   + "WHERE category_id = ? "
                   + "AND start_date <= ? "
                   + "AND end_date >= ?";

        try (Connection connection =
                     DBConnection.getInstance().getConnection();

             PreparedStatement pstm =
                     connection.prepareStatement(sql)) {

            pstm.setInt(1, categoryId);
            pstm.setDate(2, Date.valueOf(checkInDate));
            pstm.setDate(3, Date.valueOf(checkInDate));

            try (ResultSet rs = pstm.executeQuery()) {

                if (rs.next()) {
                    double adjustment =
                            rs.getDouble("adjustment_percent");

                    if (rs.next()) {
                        throw new SQLException(
                            "Multiple seasonal rates found for this date."
                        );
                    }

                    return adjustment;
                }
            }
        }

        return 0.0;
    }
}