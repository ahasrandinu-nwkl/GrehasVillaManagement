package lk.ijse.grehasvillamanagement.service;

import lk.ijse.grehasvillamanagement.dao.HousekeepingDAO;
import lk.ijse.grehasvillamanagement.model.HousekeepingTask;

import java.sql.SQLException;
import java.util.List;

public class HousekeepingService {

    private final HousekeepingDAO housekeepingDAO =
            new HousekeepingDAO();

    // SAVE TASK
    public boolean saveTask(HousekeepingTask task)
            throws SQLException {

        if (task == null
                || task.getTaskType() == null
                || task.getTaskType().trim().isEmpty()
                || task.getScheduledDate() == null) {

            return false;
        }

        return housekeepingDAO.saveTask(task);
    }

    // UPDATE TASK
    public boolean updateTask(HousekeepingTask task)
            throws SQLException {

        if (task == null
                || task.getTaskId() <= 0
                || task.getTaskType() == null
                || task.getTaskType().trim().isEmpty()
                || task.getScheduledDate() == null) {

            return false;
        }

        return housekeepingDAO.updateTask(task);
    }

    // DELETE TASK
    public boolean deleteTask(int taskId)
            throws SQLException {

        if (taskId <= 0) {
            return false;
        }

        return housekeepingDAO.deleteTask(taskId);
    }

    // GET ALL TASKS
    public List<HousekeepingTask> getAllTasks()
            throws SQLException {

        return housekeepingDAO.getAllTasks();
    }

    // SEARCH TASK
    public HousekeepingTask searchTask(int taskId)
            throws SQLException {

        if (taskId <= 0) {
            return null;
        }

        return housekeepingDAO.searchTask(taskId);
    }
}