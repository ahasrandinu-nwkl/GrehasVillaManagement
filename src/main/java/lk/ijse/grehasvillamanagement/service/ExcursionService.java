package lk.ijse.grehasvillamanagement.service;

import lk.ijse.grehasvillamanagement.dao.ExcursionDAO;
import lk.ijse.grehasvillamanagement.model.Excursion;

import java.sql.SQLException;
import java.util.List;

public class ExcursionService {

    private final ExcursionDAO excursionDAO = new ExcursionDAO();

    // SAVE EXCURSION
    public boolean saveExcursion(Excursion excursion) throws SQLException {

        if (excursion == null) {
            throw new IllegalArgumentException("Excursion cannot be null");
        }

        validateExcursion(excursion);

        return excursionDAO.saveExcursion(excursion);
    }

    // UPDATE EXCURSION
    public boolean updateExcursion(Excursion excursion) throws SQLException {

        if (excursion == null) {
            throw new IllegalArgumentException("Excursion cannot be null");
        }

        if (excursion.getExcursionId() <= 0) {
            throw new IllegalArgumentException("Invalid excursion ID");
        }

        validateExcursion(excursion);

        return excursionDAO.updateExcursion(excursion);
    }

    // DELETE EXCURSION
    public boolean deleteExcursion(int excursionId) throws SQLException {

        if (excursionId <= 0) {
            throw new IllegalArgumentException("Invalid excursion ID");
        }

        return excursionDAO.deleteExcursion(excursionId);
    }

    // SEARCH EXCURSIONS
    public List<Excursion> searchExcursions(String searchText)
            throws SQLException {

        return excursionDAO.searchExcursions(
                searchText == null ? "" : searchText.trim()
        );
    }

    // GET ALL EXCURSIONS
    public List<Excursion> getAllExcursions() throws SQLException {

        return excursionDAO.getAllExcursions();
    }

    // GET EXCURSION BY ID
    public Excursion getExcursionById(int excursionId)
            throws SQLException {

        if (excursionId <= 0) {
            throw new IllegalArgumentException("Invalid excursion ID");
        }

        return excursionDAO.getExcursionById(excursionId);
    }

    // VALIDATION
    private void validateExcursion(Excursion excursion) {

        if (excursion.getExcursionName() == null
                || excursion.getExcursionName().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Excursion name is required"
            );
        }

        if (excursion.getExcursionName().trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Excursion name cannot exceed 100 characters"
            );
        }

        if (excursion.getServiceType() == null
                || excursion.getServiceType().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Service type is required"
            );
        }

        if (excursion.getServiceType().trim().length() > 50) {
            throw new IllegalArgumentException(
                    "Service type cannot exceed 50 characters"
            );
        }

        if (excursion.getCost() <= 0
                || Double.isNaN(excursion.getCost())
                || Double.isInfinite(excursion.getCost())) {

            throw new IllegalArgumentException(
                    "Cost must be greater than zero"
            );
        }
    }
}