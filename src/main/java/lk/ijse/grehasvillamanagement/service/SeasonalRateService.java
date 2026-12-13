package lk.ijse.grehasvillamanagement.service;

import java.sql.SQLException;
import java.time.LocalDate;

import lk.ijse.grehasvillamanagement.dao.SeasonalRateDAO;

public class SeasonalRateService {

    private final SeasonalRateDAO seasonalRateDAO =
            new SeasonalRateDAO();

    public double getAdjustmentPercent(
            int categoryId, LocalDate checkInDate) throws SQLException {

        return seasonalRateDAO.getAdjustmentPercent(
                categoryId, checkInDate);
    }
}