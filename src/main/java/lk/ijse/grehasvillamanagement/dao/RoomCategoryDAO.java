package lk.ijse.grehasvillamanagement.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import lk.ijse.grehasvillamanagement.db.DBConnection;
import lk.ijse.grehasvillamanagement.model.RoomCategory;

public class RoomCategoryDAO {

    // Get all room categories
    public List<RoomCategory> getAllCategories() throws SQLException {

        String sql = "SELECT * FROM room_categories";

        List<RoomCategory> categoryList = new ArrayList<>();

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql);
             ResultSet resultSet = pstm.executeQuery()) {

            while (resultSet.next()) {

                RoomCategory category = new RoomCategory();

                category.setCategoryId(resultSet.getInt("category_id"));
                category.setCategoryName(resultSet.getString("category_name"));
                category.setDescription(resultSet.getString("description"));
                category.setBaseRate(resultSet.getDouble("base_rate"));

                categoryList.add(category);
            }
        }

        return categoryList;
    }
}