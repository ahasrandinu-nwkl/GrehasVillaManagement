package lk.ijse.grehasvillamanagement.service;

import java.sql.SQLException;
import java.util.List;

import lk.ijse.grehasvillamanagement.dao.FoodItemDAO;
import lk.ijse.grehasvillamanagement.model.FoodItem;

public class FoodItemService {

    private final FoodItemDAO foodItemDAO = new FoodItemDAO();

    public boolean saveFoodItem(FoodItem item) throws SQLException {
        return foodItemDAO.saveFoodItem(item);
    }

    public List<FoodItem> getAllFoodItems() throws SQLException {
        return foodItemDAO.getAllFoodItems();
    }

    public boolean updateFoodItem(FoodItem item) throws SQLException {
        return foodItemDAO.updateFoodItem(item);
    }

    public boolean deleteFoodItem(int itemId) throws SQLException {
        return foodItemDAO.deleteFoodItem(itemId);
    }

    public List<FoodItem> searchFoodItems(String searchText) throws SQLException {
        return foodItemDAO.searchFoodItems(searchText);
    }
}