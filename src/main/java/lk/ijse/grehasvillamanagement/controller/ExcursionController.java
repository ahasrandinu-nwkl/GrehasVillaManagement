package lk.ijse.grehasvillamanagement.controller;

import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import lk.ijse.grehasvillamanagement.model.Excursion;
import lk.ijse.grehasvillamanagement.service.ExcursionService;

public class ExcursionController implements Initializable {

    @FXML
    private TextField txtExcursionName;

    @FXML
    private TextField txtServiceType;

    @FXML
    private TextField txtCost;

    @FXML
    private TextArea txtDescription;

    @FXML
    private TextField txtSearch;

    @FXML
    private Label lblTotalExcursions;

    @FXML
    private TableView<Excursion> tblExcursions;

    @FXML
    private TableColumn<Excursion, Integer> colExcursionId;

    @FXML
    private TableColumn<Excursion, String> colExcursionName;

    @FXML
    private TableColumn<Excursion, String> colServiceType;

    @FXML
    private TableColumn<Excursion, String> colDescription;

    @FXML
    private TableColumn<Excursion, Double> colCost;

    private final ExcursionService excursionService =
            new ExcursionService();

    private final ObservableList<Excursion> excursionList =
            FXCollections.observableArrayList();

    private int selectedExcursionId = -1;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        setupTable();

        tblExcursions.setItems(excursionList);

        tblExcursions.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {

                    if (newValue != null) {
                        selectExcursion(newValue);
                    }
                });

        txtSearch.textProperty().addListener(
                (observable, oldValue, newValue) -> searchExcursions()
        );

        loadExcursions();
    }

    // =====================================
    // SETUP TABLE
    // =====================================

    private void setupTable() {

        colExcursionId.setCellValueFactory(
                new PropertyValueFactory<>("excursionId"));

        colExcursionName.setCellValueFactory(
                new PropertyValueFactory<>("excursionName"));

        colServiceType.setCellValueFactory(
                new PropertyValueFactory<>("serviceType"));

        colDescription.setCellValueFactory(
                new PropertyValueFactory<>("description"));

        colCost.setCellValueFactory(
                new PropertyValueFactory<>("cost"));
    }

    // =====================================
    // LOAD ALL EXCURSIONS
    // =====================================

    @FXML
    public void loadExcursions() {

        try {

            List<Excursion> excursions =
                    excursionService.getAllExcursions();

            excursionList.setAll(excursions);

            updateTotalCount();

        } catch (SQLException e) {

            showAlert(Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to load excursions.\n" + e.getMessage());
        }
    }

    // =====================================
    // SAVE / UPDATE EXCURSION
    // =====================================

    @FXML
    public void saveExcursion() {

        try {

            String name = txtExcursionName.getText().trim();
            String type = txtServiceType.getText().trim();
            String description = txtDescription.getText().trim();
            String costText = txtCost.getText().trim();

            if (name.isEmpty() || type.isEmpty() || costText.isEmpty()) {

                showAlert(Alert.AlertType.WARNING,
                        "Validation Error",
                        "Please fill in Excursion Name, Service Type and Cost.");

                return;
            }

            double cost;

            try {

                cost = Double.parseDouble(costText);

            } catch (NumberFormatException e) {

                showAlert(Alert.AlertType.WARNING,
                        "Invalid Cost",
                        "Please enter a valid numeric cost.");

                return;
            }

            Excursion excursion = new Excursion(
                    name,
                    type,
                    description,
                    cost
            );

            boolean success;

            if (selectedExcursionId == -1) {

                success = excursionService.saveExcursion(excursion);

                if (success) {

                    showAlert(Alert.AlertType.INFORMATION,
                            "Success",
                            "Excursion saved successfully.");
                }

            } else {

                excursion.setExcursionId(selectedExcursionId);

                success = excursionService.updateExcursion(excursion);

                if (success) {

                    showAlert(Alert.AlertType.INFORMATION,
                            "Success",
                            "Excursion updated successfully.");
                }
            }

            if (success) {

                loadExcursions();
                clearFields();

            } else {

                showAlert(Alert.AlertType.WARNING,
                        "Not Updated",
                        "No excursion record was changed.");
            }

        } catch (IllegalArgumentException e) {

            showAlert(Alert.AlertType.WARNING,
                    "Validation Error",
                    e.getMessage());

        } catch (SQLException e) {

            showAlert(Alert.AlertType.ERROR,
                    "Database Error",
                    e.getMessage());
        }
    }

    // =====================================
    // SELECT EXCURSION
    // =====================================

    private void selectExcursion(Excursion excursion) {

        selectedExcursionId = excursion.getExcursionId();

        txtExcursionName.setText(excursion.getExcursionName());
        txtServiceType.setText(excursion.getServiceType());
        txtDescription.setText(excursion.getDescription());
        txtCost.setText(String.valueOf(excursion.getCost()));
    }

    // =====================================
    // DELETE EXCURSION
    // =====================================

    @FXML
    public void deleteExcursion() {

        if (selectedExcursionId == -1) {

            showAlert(Alert.AlertType.WARNING,
                    "Selection Required",
                    "Please select an excursion from the table.");

            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Confirm Delete");
        confirmation.setHeaderText("Delete Excursion");
        confirmation.setContentText(
                "Are you sure you want to delete this excursion?"
        );

        confirmation.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {

                try {

                    boolean success =
                            excursionService.deleteExcursion(
                                    selectedExcursionId);

                    if (success) {

                        showAlert(Alert.AlertType.INFORMATION,
                                "Success",
                                "Excursion deleted successfully.");

                        loadExcursions();
                        clearFields();

                    } else {

                        showAlert(Alert.AlertType.WARNING,
                                "Delete Failed",
                                "Excursion was not deleted.");
                    }

                } catch (SQLException e) {

                    showAlert(Alert.AlertType.ERROR,
                            "Database Error",
                            "Unable to delete excursion.\n" + e.getMessage());
                }
            }
        });
    }

    // =====================================
    // SEARCH EXCURSIONS
    // =====================================

    private void searchExcursions() {

        try {

            String searchText = txtSearch.getText();

            List<Excursion> results =
                    excursionService.searchExcursions(searchText);

            excursionList.setAll(results);

            updateTotalCount();

        } catch (SQLException e) {

            showAlert(Alert.AlertType.ERROR,
                    "Search Error",
                    e.getMessage());
        }
    }

    // =====================================
    // CLEAR FIELDS
    // =====================================

    @FXML
    public void clearFields() {

        txtExcursionName.clear();
        txtServiceType.clear();
        txtDescription.clear();
        txtCost.clear();

        selectedExcursionId = -1;

        tblExcursions.getSelectionModel().clearSelection();
    }

    // =====================================
    // UPDATE TOTAL COUNT
    // =====================================

    private void updateTotalCount() {

        lblTotalExcursions.setText(
                String.valueOf(excursionList.size())
        );
    }

    // =====================================
    // ALERT MESSAGE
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