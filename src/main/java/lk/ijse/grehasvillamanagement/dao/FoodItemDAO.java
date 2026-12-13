package lk.ijse.grehasvillamanagement.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import lk.ijse.grehasvillamanagement.db.DBConnection;
import lk.ijse.grehasvillamanagement.model.FoodItem;

public class FoodItemDAO {

    // Save Food Item
    public boolean saveFoodItem(FoodItem item) throws SQLException {

        String sql = "INSERT INTO food_items (item_name, category, price, is_available) VALUES (?, ?, ?, ?)";

        Connection connection = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = connection.prepareStatement(sql);

        pstm.setString(1, item.getItemName());
        pstm.setString(2, item.getCategory());
        pstm.setDouble(3, item.getPrice());
        pstm.setBoolean(4, item.isAvailable());

        return pstm.executeUpdate() > 0;
    }

    // Get All Food Items
    public List<FoodItem> getAllFoodItems() throws SQLException {

        String sql = "SELECT * FROM food_items";
        List<FoodItem> itemList = new ArrayList<>();

        Connection connection = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = connection.prepareStatement(sql);
        ResultSet resultSet = pstm.executeQuery();

        while (resultSet.next()) {

            FoodItem item = new FoodItem();

            item.setItemId(resultSet.getInt("item_id"));
            item.setItemName(resultSet.getString("item_name"));
            item.setCategory(resultSet.getString("category"));
            item.setPrice(resultSet.getDouble("price"));
            item.setAvailable(resultSet.getBoolean("is_available"));

            itemList.add(item);
        }

        return itemList;
    }

    // Update Food Item
    public boolean updateFoodItem(FoodItem item) throws SQLException {

        String sql = "UPDATE food_items SET item_name=?, category=?, price=?, is_available=? WHERE item_id=?";

        Connection connection = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = connection.prepareStatement(sql);

        pstm.setString(1, item.getItemName());
        pstm.setString(2, item.getCategory());
        pstm.setDouble(3, item.getPrice());
        pstm.setBoolean(4, item.isAvailable());
        pstm.setInt(5, item.getItemId());

        return pstm.executeUpdate() > 0;
    }

    // Delete Food Item
    public boolean deleteFoodItem(int itemId) throws SQLException {

        String sql = "DELETE FROM food_items WHERE item_id=?";

        Connection connection = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = connection.prepareStatement(sql);

        pstm.setInt(1, itemId);

        return pstm.executeUpdate() > 0;
    }

    // Search Food Items
    public List<FoodItem> searchFoodItems(String searchText) throws SQLException {

        String sql = "SELECT * FROM food_items WHERE item_name LIKE ? OR category LIKE ?";

        List<FoodItem> itemList = new ArrayList<>();

        Connection connection = DBConnection.getInstance().getConnection();
        PreparedStatement pstm = connection.prepareStatement(sql);

        pstm.setString(1, "%" + searchText + "%");
        pstm.setString(2, "%" + searchText + "%");

        ResultSet resultSet = pstm.executeQuery();

        while (resultSet.next()) {

            FoodItem item = new FoodItem();

            item.setItemId(resultSet.getInt("item_id"));
            item.setItemName(resultSet.getString("item_name"));
            item.setCategory(resultSet.getString("category"));
            item.setPrice(resultSet.getDouble("price"));
            item.setAvailable(resultSet.getBoolean("is_available"));

            itemList.add(item);
        }

        return itemList;
    }
}