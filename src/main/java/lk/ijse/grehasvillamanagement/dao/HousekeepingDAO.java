package lk.ijse.grehasvillamanagement.dao;

import lk.ijse.grehasvillamanagement.db.DBConnection;
import lk.ijse.grehasvillamanagement.model.HousekeepingTask;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class HousekeepingDAO {

    // SAVE TASK
    public boolean saveTask(HousekeepingTask task) throws SQLException {

        String sql = "INSERT INTO housekeeping_tasks "
                + "(room_id, task_type, description, status, "
                + "scheduled_date, completed_date) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection =
                     DBConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            if (task.getRoomId() == null) {
                statement.setNull(1, java.sql.Types.INTEGER);
            } else {
                statement.setInt(1, task.getRoomId());
            }

            statement.setString(2, task.getTaskType());
            statement.setString(3, task.getDescription());
            statement.setString(4, task.getStatus());
            statement.setDate(5, Date.valueOf(task.getScheduledDate()));

            if (task.getCompletedDate() == null) {
                statement.setNull(6, java.sql.Types.DATE);
            } else {
                statement.setDate(6,
                        Date.valueOf(task.getCompletedDate()));
            }

            return statement.executeUpdate() > 0;
        }
    }

    // UPDATE TASK
    public boolean updateTask(HousekeepingTask task) throws SQLException {

        String sql = "UPDATE housekeeping_tasks SET "
                + "room_id = ?, task_type = ?, description = ?, "
                + "status = ?, scheduled_date = ?, completed_date = ? "
                + "WHERE task_id = ?";

        try (Connection connection =
                     DBConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            if (task.getRoomId() == null) {
                statement.setNull(1, java.sql.Types.INTEGER);
            } else {
                statement.setInt(1, task.getRoomId());
            }

            statement.setString(2, task.getTaskType());
            statement.setString(3, task.getDescription());
            statement.setString(4, task.getStatus());
            statement.setDate(5, Date.valueOf(task.getScheduledDate()));

            if (task.getCompletedDate() == null) {
                statement.setNull(6, java.sql.Types.DATE);
            } else {
                statement.setDate(6,
                        Date.valueOf(task.getCompletedDate()));
            }

            statement.setInt(7, task.getTaskId());

            return statement.executeUpdate() > 0;
        }
    }

    // DELETE TASK
    public boolean deleteTask(int taskId) throws SQLException {

        String sql = "DELETE FROM housekeeping_tasks WHERE task_id = ?";

        try (Connection connection =
                     DBConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, taskId);

            return statement.executeUpdate() > 0;
        }
    }

    // GET ALL TASKS
    public List<HousekeepingTask> getAllTasks() throws SQLException {

        String sql = "SELECT * FROM housekeeping_tasks "
                + "ORDER BY task_id DESC";

        List<HousekeepingTask> taskList = new ArrayList<>();

        try (Connection connection =
                     DBConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                HousekeepingTask task = new HousekeepingTask();

                task.setTaskId(resultSet.getInt("task_id"));

                int roomId = resultSet.getInt("room_id");

                if (resultSet.wasNull()) {
                    task.setRoomId(null);
                } else {
                    task.setRoomId(roomId);
                }

                task.setTaskType(resultSet.getString("task_type"));
                task.setDescription(resultSet.getString("description"));
                task.setStatus(resultSet.getString("status"));

                Date scheduledDate =
                        resultSet.getDate("scheduled_date");

                if (scheduledDate != null) {
                    task.setScheduledDate(scheduledDate.toLocalDate());
                }

                Date completedDate =
                        resultSet.getDate("completed_date");

                if (completedDate != null) {
                    task.setCompletedDate(completedDate.toLocalDate());
                }

                taskList.add(task);
            }
        }

        return taskList;
    }

    // SEARCH TASK BY ID
    public HousekeepingTask searchTask(int taskId) throws SQLException {

        String sql = "SELECT * FROM housekeeping_tasks "
                + "WHERE task_id = ?";

        try (Connection connection =
                     DBConnection.getInstance().getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, taskId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    HousekeepingTask task = new HousekeepingTask();

                    task.setTaskId(resultSet.getInt("task_id"));

                    int roomId = resultSet.getInt("room_id");

                    if (resultSet.wasNull()) {
                        task.setRoomId(null);
                    } else {
                        task.setRoomId(roomId);
                    }

                    task.setTaskType(resultSet.getString("task_type"));
                    task.setDescription(
                            resultSet.getString("description"));
                    task.setStatus(resultSet.getString("status"));

                    Date scheduledDate =
                            resultSet.getDate("scheduled_date");

                    if (scheduledDate != null) {
                        task.setScheduledDate(
                                scheduledDate.toLocalDate());
                    }

                    Date completedDate =
                            resultSet.getDate("completed_date");

                    if (completedDate != null) {
                        task.setCompletedDate(
                                completedDate.toLocalDate());
                    }

                    return task;
                }
            }
        }

        return null;
    }
}