package lk.ijse.grehasvillamanagement.service;

import java.sql.SQLException;
import java.util.List;

import lk.ijse.grehasvillamanagement.dao.RestaurantOrderDAO;
import lk.ijse.grehasvillamanagement.model.RestaurantOrder;
import lk.ijse.grehasvillamanagement.model.OrderItem;
import lk.ijse.grehasvillamanagement.model.RoomGuest;

public class RestaurantOrderService {

    private final RestaurantOrderDAO orderDAO = new RestaurantOrderDAO();

    public List<RoomGuest> getCurrentGuests() throws SQLException {
        return orderDAO.getCurrentGuests();
    }

    public boolean saveOrder(RestaurantOrder order,
                             List<OrderItem> items) throws SQLException {
        return orderDAO.saveOrder(order, items);
    }
}