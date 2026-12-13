package lk.ijse.grehasvillamanagement.dao;

import lk.ijse.grehasvillamanagement.db.DBConnection;
import lk.ijse.grehasvillamanagement.model.Excursion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ExcursionDAO {

    // SAVE EXCURSION
    public boolean saveExcursion(Excursion excursion) throws SQLException {

        String sql = "INSERT INTO excursions "
                + "(excursion_name, service_type, description, cost) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection connection =
                     DBConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, excursion.getExcursionName());
            statement.setString(2, excursion.getServiceType());
            statement.setString(3, excursion.getDescription());
            statement.setDouble(4, excursion.getCost());

            return statement.executeUpdate() > 0;
        }
    }

    // UPDATE EXCURSION
    public boolean updateExcursion(Excursion excursion) throws SQLException {

        String sql = "UPDATE excursions SET "
                + "excursion_name = ?, "
                + "service_type = ?, "
                + "description = ?, "
                + "cost = ? "
                + "WHERE excursion_id = ?";

        try (Connection connection =
                     DBConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, excursion.getExcursionName());
            statement.setString(2, excursion.getServiceType());
            statement.setString(3, excursion.getDescription());
            statement.setDouble(4, excursion.getCost());
            statement.setInt(5, excursion.getExcursionId());

            return statement.executeUpdate() > 0;
        }
    }

    // DELETE EXCURSION
    public boolean deleteExcursion(int excursionId) throws SQLException {

        String sql = "DELETE FROM excursions WHERE excursion_id = ?";

        try (Connection connection =
                     DBConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, excursionId);

            return statement.executeUpdate() > 0;
        }
    }

    // SEARCH EXCURSIONS
    public List<Excursion> searchExcursions(String searchText)
            throws SQLException {

        List<Excursion> excursions = new ArrayList<>();

        String sql = "SELECT * FROM excursions "
                + "WHERE excursion_name LIKE ? "
                + "OR service_type LIKE ? "
                + "OR description LIKE ?";

        try (Connection connection =
                     DBConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            String searchValue = "%" + searchText + "%";

            statement.setString(1, searchValue);
            statement.setString(2, searchValue);
            statement.setString(3, searchValue);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    Excursion excursion = new Excursion(
                            resultSet.getInt("excursion_id"),
                            resultSet.getString("excursion_name"),
                            resultSet.getString("service_type"),
                            resultSet.getString("description"),
                            resultSet.getDouble("cost")
                    );

                    excursions.add(excursion);
                }
            }
        }

        return excursions;
    }

    // GET ALL EXCURSIONS
    public List<Excursion> getAllExcursions() throws SQLException {

        List<Excursion> excursions = new ArrayList<>();

        String sql = "SELECT * FROM excursions ORDER BY excursion_id";

        try (Connection connection =
                     DBConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                Excursion excursion = new Excursion(
                        resultSet.getInt("excursion_id"),
                        resultSet.getString("excursion_name"),
                        resultSet.getString("service_type"),
                        resultSet.getString("description"),
                        resultSet.getDouble("cost")
                );

                excursions.add(excursion);
            }
        }

        return excursions;
    }

    // GET EXCURSION BY ID
    public Excursion getExcursionById(int excursionId)
            throws SQLException {

        String sql = "SELECT * FROM excursions WHERE excursion_id = ?";

        try (Connection connection =
                     DBConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, excursionId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    return new Excursion(
                            resultSet.getInt("excursion_id"),
                            resultSet.getString("excursion_name"),
                            resultSet.getString("service_type"),
                            resultSet.getString("description"),
                            resultSet.getDouble("cost")
                    );
                }
            }
        }

        return null;
    }
}