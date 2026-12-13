package lk.ijse.grehasvillamanagement.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import lk.ijse.grehasvillamanagement.db.DBConnection;
import lk.ijse.grehasvillamanagement.model.OrderItem;
import lk.ijse.grehasvillamanagement.model.RestaurantOrder;
import lk.ijse.grehasvillamanagement.model.RoomGuest;

public class RestaurantOrderDAO {

    public List<RoomGuest> getCurrentGuests() throws SQLException {

        List<RoomGuest> guestList = new ArrayList<>();

        String sql = "SELECT r.reservation_id, r.customer_id, r.room_id, " +
                     "rm.room_number, c.full_name " +
                     "FROM reservations r " +
                     "INNER JOIN rooms rm ON r.room_id = rm.room_id " +
                     "INNER JOIN customers c ON r.customer_id = c.customer_id " +
                     "WHERE r.check_in_date <= CURDATE() " +
                     "AND r.check_out_date > CURDATE() " +
                     "AND r.status != 'CANCELLED'";

        Connection connection = DBConnection.getInstance().getConnection();
        PreparedStatement statement = connection.prepareStatement(sql);
        ResultSet resultSet = statement.executeQuery();

        while (resultSet.next()) {

            RoomGuest guest = new RoomGuest(
                    resultSet.getInt("reservation_id"),
                    resultSet.getInt("customer_id"),
                    resultSet.getInt("room_id"),
                    resultSet.getString("room_number"),
                    resultSet.getString("full_name")
            );

            guestList.add(guest);
        }

        return guestList;
    }
    
    public boolean saveOrder(RestaurantOrder order,
                         List<OrderItem> items) throws SQLException {

    Connection connection = DBConnection.getInstance().getConnection();

    try {
        connection.setAutoCommit(false);

        String sql = "INSERT INTO restaurant_orders "
                   + "(customer_id, reservation_id, status) "
                   + "VALUES (?, ?, ?)";

        PreparedStatement statement = connection.prepareStatement(
                sql, PreparedStatement.RETURN_GENERATED_KEYS);

        statement.setInt(1, order.getCustomerId());
        statement.setInt(2, order.getReservationId());
        statement.setString(3, order.getStatus());

        statement.executeUpdate();

        ResultSet result = statement.getGeneratedKeys();
        result.next();

        int orderId = result.getInt(1);

        String itemSql = "INSERT INTO order_items "
                       + "(order_id, item_id, quantity, unit_price) "
                       + "VALUES (?, ?, ?, ?)";

        PreparedStatement itemStatement =
                connection.prepareStatement(itemSql);

        for (OrderItem item : items) {
            itemStatement.setInt(1, orderId);
            itemStatement.setInt(2, item.getItemId());
            itemStatement.setInt(3, item.getQuantity());
            itemStatement.setDouble(4, item.getUnitPrice());

            itemStatement.executeUpdate();
        }

        connection.commit();
        connection.setAutoCommit(true);

        return true;

    } catch (SQLException e) {
        connection.rollback();
        connection.setAutoCommit(true);
        throw e;
    }
}
}
