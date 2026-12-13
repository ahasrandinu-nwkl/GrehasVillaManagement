package lk.ijse.grehasvillamanagement.controller;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import javafx.scene.control.cell.PropertyValueFactory;

import lk.ijse.grehasvillamanagement.model.HousekeepingTask;
import lk.ijse.grehasvillamanagement.service.HousekeepingService;

public class HousekeepingController implements Initializable {

    @FXML
    private TextField txtSearch;

    @FXML
    private TextField txtRoomId;

    @FXML
    private TextField txtDescription;

    @FXML
    private ComboBox<String> cmbTaskType;

    @FXML
    private ComboBox<String> cmbStatus;

    @FXML
    private DatePicker dpScheduledDate;

    @FXML
    private DatePicker dpCompletedDate;

    @FXML
    private TableView<HousekeepingTask> tblHousekeeping;

    @FXML
    private TableColumn<HousekeepingTask, Integer> colTaskId;

    @FXML
    private TableColumn<HousekeepingTask, Integer> colRoomId;

    @FXML
    private TableColumn<HousekeepingTask, String> colTaskType;

    @FXML
    private TableColumn<HousekeepingTask, String> colDescription;

    @FXML
    private TableColumn<HousekeepingTask, String> colStatus;

    @FXML
    private TableColumn<HousekeepingTask, LocalDate> colScheduledDate;

    @FXML
    private TableColumn<HousekeepingTask, LocalDate> colCompletedDate;

    private final HousekeepingService housekeepingService =
            new HousekeepingService();

    private final ObservableList<HousekeepingTask> taskList =
            FXCollections.observableArrayList();

    // =====================================
    // INITIALIZE
    // =====================================

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        cmbTaskType.setItems(FXCollections.observableArrayList(
                "Cleaning",
                "Laundry",
                "Maintenance"
        ));

        cmbStatus.setItems(FXCollections.observableArrayList(
                "PENDING",
                "IN_PROGRESS",
                "COMPLETED"
        ));

        cmbStatus.setValue("PENDING");

        // Table Column Mapping
        colTaskId.setCellValueFactory(
                new PropertyValueFactory<>("taskId"));

        colRoomId.setCellValueFactory(
                new PropertyValueFactory<>("roomId"));

        colTaskType.setCellValueFactory(
                new PropertyValueFactory<>("taskType"));

        colDescription.setCellValueFactory(
                new PropertyValueFactory<>("description"));

        colStatus.setCellValueFactory(
                new PropertyValueFactory<>("status"));

        colScheduledDate.setCellValueFactory(
                new PropertyValueFactory<>("scheduledDate"));

        colCompletedDate.setCellValueFactory(
                new PropertyValueFactory<>("completedDate"));

        tblHousekeeping.setItems(taskList);

        // Table Row Selection
        tblHousekeeping.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {

                    if (newValue != null) {
                        loadTaskToFields(newValue);
                    }
                });

        loadAllTasks();
    }

    // =====================================
    // SAVE TASK
    // =====================================

    @FXML
    void saveTask(ActionEvent event) {

        try {

            if (!validateFields()) {
                return;
            }

            HousekeepingTask task = createTaskFromFields();

            boolean isSaved =
                    housekeepingService.saveTask(task);

            if (isSaved) {

                showAlert(Alert.AlertType.INFORMATION,
                        "Success",
                        "Housekeeping task saved successfully!");

                loadAllTasks();
                clearFields(null);

            } else {

                showAlert(Alert.AlertType.ERROR,
                        "Failed",
                        "Unable to save housekeeping task.");
            }

        } catch (SQLException | IllegalArgumentException e) {

            showAlert(Alert.AlertType.ERROR,
                    "Database Error",
                    e.getMessage());
        }
    }

    // =====================================
    // UPDATE TASK
    // =====================================

    @FXML
    void updateTask(ActionEvent event) {

        HousekeepingTask selectedTask =
                tblHousekeeping.getSelectionModel().getSelectedItem();

        if (selectedTask == null) {

            showAlert(Alert.AlertType.WARNING,
                    "Select Task",
                    "Please select a task from the table.");

            return;
        }

        try {

            if (!validateFields()) {
                return;
            }

            HousekeepingTask task = createTaskFromFields();

            task.setTaskId(selectedTask.getTaskId());

            boolean isUpdated =
                    housekeepingService.updateTask(task);

            if (isUpdated) {

                showAlert(Alert.AlertType.INFORMATION,
                        "Success",
                        "Housekeeping task updated successfully!");

                loadAllTasks();
                clearFields(null);

            } else {

                showAlert(Alert.AlertType.ERROR,
                        "Failed",
                        "Unable to update housekeeping task.");
            }

        } catch (SQLException | IllegalArgumentException e) {

            showAlert(Alert.AlertType.ERROR,
                    "Database Error",
                    e.getMessage());
        }
    }

    // =====================================
    // DELETE TASK
    // =====================================

    @FXML
    void deleteTask(ActionEvent event) {

        HousekeepingTask selectedTask =
                tblHousekeeping.getSelectionModel().getSelectedItem();

        if (selectedTask == null) {

            showAlert(Alert.AlertType.WARNING,
                    "Select Task",
                    "Please select a task to delete.");

            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);

        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText("Delete Housekeeping Task");
        confirm.setContentText(
                "Are you sure you want to delete Task ID: "
                + selectedTask.getTaskId() + "?"
        );

        confirm.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {

                try {

                    boolean isDeleted =
                            housekeepingService.deleteTask(
                                    selectedTask.getTaskId());

                    if (isDeleted) {

                        showAlert(Alert.AlertType.INFORMATION,
                                "Success",
                                "Housekeeping task deleted successfully!");

                        loadAllTasks();
                        clearFields(null);

                    } else {

                        showAlert(Alert.AlertType.ERROR,
                                "Failed",
                                "Unable to delete task.");
                    }

                } catch (SQLException e) {

                    showAlert(Alert.AlertType.ERROR,
                            "Database Error",
                            e.getMessage());
                }
            }
        });
    }

    // =====================================
    // SEARCH TASK
    // =====================================

    @FXML
    void searchTask(ActionEvent event) {

        String searchValue = txtSearch.getText().trim();

        if (searchValue.isEmpty()) {

            showAlert(Alert.AlertType.WARNING,
                    "Validation",
                    "Please enter Task ID.");

            return;
        }

        try {

            int taskId = Integer.parseInt(searchValue);

            HousekeepingTask task =
                    housekeepingService.searchTask(taskId);

            if (task != null) {

                loadTaskToFields(task);

                tblHousekeeping.getSelectionModel()
                        .select(task);

                tblHousekeeping.scrollTo(task);

            } else {

                showAlert(Alert.AlertType.INFORMATION,
                        "Not Found",
                        "No housekeeping task found.");

                tblHousekeeping.getSelectionModel().clearSelection();
            }

        } catch (NumberFormatException e) {

            showAlert(Alert.AlertType.WARNING,
                    "Invalid ID",
                    "Task ID must be a number.");

        } catch (SQLException e) {

            showAlert(Alert.AlertType.ERROR,
                    "Database Error",
                    e.getMessage());
        }
    }

    // =====================================
    // LOAD ALL TASKS
    // =====================================

    private void loadAllTasks() {

        try {

            taskList.setAll(
                    housekeepingService.getAllTasks()
            );

        } catch (SQLException e) {

            showAlert(Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to load housekeeping tasks: "
                    + e.getMessage());
        }
    }

    // =====================================
    // CREATE TASK FROM FIELDS
    // =====================================

    private HousekeepingTask createTaskFromFields() {

        String roomText = txtRoomId.getText().trim();

        Integer roomId = null;

        if (!roomText.isEmpty()) {
            roomId = Integer.parseInt(roomText);
        }

        return new HousekeepingTask(
                roomId,
                cmbTaskType.getValue(),
                txtDescription.getText().trim(),
                cmbStatus.getValue(),
                dpScheduledDate.getValue(),
                dpCompletedDate.getValue()
        );
    }

    // =====================================
    // LOAD TASK TO FIELDS
    // =====================================

    private void loadTaskToFields(HousekeepingTask task) {

        txtSearch.setText(String.valueOf(task.getTaskId()));

        txtRoomId.setText(
                task.getRoomId() == null
                ? ""
                : String.valueOf(task.getRoomId())
        );

        cmbTaskType.setValue(task.getTaskType());

        txtDescription.setText(task.getDescription());

        cmbStatus.setValue(task.getStatus());

        dpScheduledDate.setValue(task.getScheduledDate());

        dpCompletedDate.setValue(task.getCompletedDate());
    }

    // =====================================
    // VALIDATION
    // =====================================

    private boolean validateFields() {

        String roomText = txtRoomId.getText().trim();

        if (!roomText.isEmpty()) {

            try {

                int roomId = Integer.parseInt(roomText);

                if (roomId <= 0) {
                    showAlert(Alert.AlertType.WARNING,
                            "Validation",
                            "Room ID must be greater than zero.");
                    return false;
                }

            } catch (NumberFormatException e) {

                showAlert(Alert.AlertType.WARNING,
                        "Validation",
                        "Room ID must be a valid number.");

                return false;
            }
        }

        if (cmbTaskType.getValue() == null) {

            showAlert(Alert.AlertType.WARNING,
                    "Validation",
                    "Please select Task Type.");

            return false;
        }

        if (dpScheduledDate.getValue() == null) {

            showAlert(Alert.AlertType.WARNING,
                    "Validation",
                    "Please select Scheduled Date.");

            return false;
        }

        if (cmbStatus.getValue() == null) {

            showAlert(Alert.AlertType.WARNING,
                    "Validation",
                    "Please select Task Status.");

            return false;
        }

        if (dpCompletedDate.getValue() != null
                && dpCompletedDate.getValue().isBefore(
                        dpScheduledDate.getValue())) {

            showAlert(Alert.AlertType.WARNING,
                    "Validation",
                    "Completed Date cannot be before Scheduled Date.");

            return false;
        }

        return true;
    }

    // =====================================
    // CLEAR FIELDS
    // =====================================

    @FXML
    void clearFields(ActionEvent event) {

        txtSearch.clear();
        txtRoomId.clear();
        txtDescription.clear();

        cmbTaskType.getSelectionModel().clearSelection();

        cmbStatus.setValue("PENDING");

        dpScheduledDate.setValue(null);
        dpCompletedDate.setValue(null);

        tblHousekeeping.getSelectionModel().clearSelection();
    }

    // =====================================
    // ALERT
    // =====================================

    private void showAlert(Alert.AlertType type,
                           String title,
                           String message) {

        Alert alert = new Alert(type);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}