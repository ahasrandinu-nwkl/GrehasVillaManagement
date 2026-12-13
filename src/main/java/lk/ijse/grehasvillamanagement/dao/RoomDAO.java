package lk.ijse.grehasvillamanagement.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import lk.ijse.grehasvillamanagement.db.DBConnection;
import lk.ijse.grehasvillamanagement.model.Room;

public class RoomDAO {

    // Save a room
    public boolean saveRoom(Room room) throws SQLException {

        String sql = "INSERT INTO rooms (room_number, category_id, status) "
                   + "VALUES (?, ?, ?)";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setString(1, room.getRoomNumber());
            pstm.setInt(2, room.getCategoryId());
            pstm.setString(3, room.getStatus());

            return pstm.executeUpdate() > 0;
        }
    }

    // Get all rooms
public List<Room> getAllRooms() throws SQLException {

    String sql = "SELECT r.room_id, r.room_number, r.category_id, " +
                 "c.category_name, c.base_rate, r.status " +
                 "FROM rooms r " +
                 "INNER JOIN room_categories c " +
                 "ON r.category_id = c.category_id";

    List<Room> roomList = new ArrayList<>();

    Connection connection = DBConnection.getInstance().getConnection();

    try (PreparedStatement pstm = connection.prepareStatement(sql);
         ResultSet resultSet = pstm.executeQuery()) {

        while (resultSet.next()) {

            Room room = new Room();

            room.setRoomId(resultSet.getInt("room_id"));
            room.setRoomNumber(resultSet.getString("room_number"));
            room.setCategoryId(resultSet.getInt("category_id"));
            room.setCategoryName(resultSet.getString("category_name"));
            room.setBaseRate(resultSet.getDouble("base_rate"));
            room.setStatus(resultSet.getString("status"));

            roomList.add(room);
        }
    }

    return roomList;
}

    // Update a room
    public boolean updateRoom(Room room) throws SQLException {

        String sql = "UPDATE rooms SET room_number = ?, "
                   + "category_id = ?, status = ? WHERE room_id = ?";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setString(1, room.getRoomNumber());
            pstm.setInt(2, room.getCategoryId());
            pstm.setString(3, room.getStatus());
            pstm.setInt(4, room.getRoomId());

            return pstm.executeUpdate() > 0;
        }
    }

    // Delete a room
    public boolean deleteRoom(int roomId) throws SQLException {

        String sql = "DELETE FROM rooms WHERE room_id = ?";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setInt(1, roomId);

            return pstm.executeUpdate() > 0;
        }
    }

    // Search rooms by room number
    public List<Room> searchRooms(String searchText) throws SQLException {

        String sql = "SELECT * FROM rooms WHERE room_number LIKE ?";

        List<Room> roomList = new ArrayList<>();

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setString(1, "%" + searchText + "%");

            try (ResultSet resultSet = pstm.executeQuery()) {

                while (resultSet.next()) {

                    Room room = new Room();

                    room.setRoomId(resultSet.getInt("room_id"));
                    room.setRoomNumber(resultSet.getString("room_number"));
                    room.setCategoryId(resultSet.getInt("category_id"));
                    room.setStatus(resultSet.getString("status"));

                    roomList.add(room);
                }
            }
        }

        return roomList;
    }

    // Get total room count
    public int getTotalRoomCount() throws SQLException {

        String sql = "SELECT COUNT(*) FROM rooms";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql);
             ResultSet resultSet = pstm.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }

        return 0;
    }

    // Get available room count
    public int getAvailableRoomCount() throws SQLException {

        String sql = "SELECT COUNT(*) FROM rooms WHERE status = 'AVAILABLE'";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql);
             ResultSet resultSet = pstm.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }

        return 0;
    }

    // Get occupied room count
    public int getOccupiedRoomCount() throws SQLException {

        String sql = "SELECT COUNT(*) FROM rooms WHERE status = 'OCCUPIED'";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql);
             ResultSet resultSet = pstm.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }

        return 0;
    }
}