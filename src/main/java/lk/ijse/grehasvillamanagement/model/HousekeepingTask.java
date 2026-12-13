package lk.ijse.grehasvillamanagement.model;

import java.time.LocalDate;

public class HousekeepingTask {

    private int taskId;
    private Integer roomId;
    private String taskType;
    private String description;
    private String status;
    private LocalDate scheduledDate;
    private LocalDate completedDate;

    // Default Constructor
    public HousekeepingTask() {
    }

    // Full Constructor
    public HousekeepingTask(int taskId,
                            Integer roomId,
                            String taskType,
                            String description,
                            String status,
                            LocalDate scheduledDate,
                            LocalDate completedDate) {

        this.taskId = taskId;
        this.roomId = roomId;
        this.taskType = taskType;
        this.description = description;
        this.status = status;
        this.scheduledDate = scheduledDate;
        this.completedDate = completedDate;
    }

    // Constructor for Save
    public HousekeepingTask(Integer roomId,
                            String taskType,
                            String description,
                            String status,
                            LocalDate scheduledDate,
                            LocalDate completedDate) {

        this.roomId = roomId;
        this.taskType = taskType;
        this.description = description;
        this.status = status;
        this.scheduledDate = scheduledDate;
        this.completedDate = completedDate;
    }

    // Getters and Setters

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public Integer getRoomId() {
        return roomId;
    }

    public void setRoomId(Integer roomId) {
        this.roomId = roomId;
    }

    public String getTaskType() {
        return taskType;
    }

    public void setTaskType(String taskType) {
        this.taskType = taskType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDate getScheduledDate() {
        return scheduledDate;
    }

    public void setScheduledDate(LocalDate scheduledDate) {
        this.scheduledDate = scheduledDate;
    }

    public LocalDate getCompletedDate() {
        return completedDate;
    }

    public void setCompletedDate(LocalDate completedDate) {
        this.completedDate = completedDate;
    }

    @Override
    public String toString() {
        return "HousekeepingTask{" +
                "taskId=" + taskId +
                ", roomId=" + roomId +
                ", taskType='" + taskType + '\'' +
                ", description='" + description + '\'' +
                ", status='" + status + '\'' +
                ", scheduledDate=" + scheduledDate +
                ", completedDate=" + completedDate +
                '}';
    }
}