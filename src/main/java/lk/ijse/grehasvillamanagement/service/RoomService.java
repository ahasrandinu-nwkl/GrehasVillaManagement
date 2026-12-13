package lk.ijse.grehasvillamanagement.service;

import java.sql.SQLException;
import java.util.List;

import lk.ijse.grehasvillamanagement.dao.RoomDAO;
import lk.ijse.grehasvillamanagement.model.Room;

public class RoomService {

    private final RoomDAO roomDAO = new RoomDAO();

    // Save Room
    public boolean saveRoom(Room room) throws SQLException {
        return roomDAO.saveRoom(room);
    }

    // Get all rooms
    public List<Room> getAllRooms() throws SQLException {
        return roomDAO.getAllRooms();
    }

    // Update Room
    public boolean updateRoom(Room room) throws SQLException {
        return roomDAO.updateRoom(room);
    }

    // Delete Room
    public boolean deleteRoom(int roomId) throws SQLException {
        return roomDAO.deleteRoom(roomId);
    }

    // Search Rooms
    public List<Room> searchRooms(String searchText) throws SQLException {
        return roomDAO.searchRooms(searchText);
    }

    // Get total room count
    public int getTotalRoomCount() throws SQLException {
        return roomDAO.getTotalRoomCount();
    }

    // Get available room count
    public int getAvailableRoomCount() throws SQLException {
        return roomDAO.getAvailableRoomCount();
    }

    // Get occupied room count
    public int getOccupiedRoomCount() throws SQLException {
        return roomDAO.getOccupiedRoomCount();
    }
}