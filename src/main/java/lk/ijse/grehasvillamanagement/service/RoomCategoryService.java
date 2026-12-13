package lk.ijse.grehasvillamanagement.service;

import java.sql.SQLException;
import java.util.List;

import lk.ijse.grehasvillamanagement.dao.RoomCategoryDAO;
import lk.ijse.grehasvillamanagement.model.RoomCategory;

public class RoomCategoryService {

    private final RoomCategoryDAO roomCategoryDAO = new RoomCategoryDAO();

    // Get all room categories
    public List<RoomCategory> getAllCategories() throws SQLException {
        return roomCategoryDAO.getAllCategories();
    }
}