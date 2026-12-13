package lk.ijse.grehasvillamanagement.controller;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import lk.ijse.grehasvillamanagement.model.InventoryStock;
import lk.ijse.grehasvillamanagement.service.InventoryService;

public class InventoryController implements Initializable {

    @FXML
    private TableView<InventoryStock> tblInventory;

    @FXML
    private TableColumn<InventoryStock, Integer> colStockId;

    @FXML
    private TableColumn<InventoryStock, String> colItemName;

    @FXML
    private TableColumn<InventoryStock, String> colCategory;

    @FXML
    private TableColumn<InventoryStock, BigDecimal> colQuantity;

    @FXML
    private TableColumn<InventoryStock, String> colUnit;

    @FXML
    private TableColumn<InventoryStock, BigDecimal> colReorderLevel;

    @FXML
    private TextField txtItemName;

    @FXML
    private TextField txtCategory;

    @FXML
    private TextField txtQuantity;

    @FXML
    private TextField txtUnit;

    @FXML
    private TextField txtReorderLevel;

    @FXML
    private TextField txtSearch;

    @FXML
    private TextField txtAdjustment;

    @FXML
    private Label lblLowStockCount;

    private final InventoryService inventoryService =
            new InventoryService();

    private final ObservableList<InventoryStock> inventoryList =
            FXCollections.observableArrayList();

    private FilteredList<InventoryStock> filteredList;

    // =====================================
    // INITIALIZE
    // =====================================

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        setCellValueFactories();
        setSearchFunction();
        setTableSelectionListener();

        loadInventory();
    }

    // =====================================
    // SET TABLE COLUMNS
    // =====================================

    private void setCellValueFactories() {

        colStockId.setCellValueFactory(
                new PropertyValueFactory<>("stockId"));

        colItemName.setCellValueFactory(
                new PropertyValueFactory<>("itemName"));

        colCategory.setCellValueFactory(
                new PropertyValueFactory<>("stockCategory"));

        colQuantity.setCellValueFactory(
                new PropertyValueFactory<>("quantity"));

        colUnit.setCellValueFactory(
                new PropertyValueFactory<>("unit"));

        colReorderLevel.setCellValueFactory(
                new PropertyValueFactory<>("reorderLevel"));
    }

    // =====================================
    // LOAD INVENTORY
    // =====================================

    @FXML
    private void loadInventory() {

        try {

            inventoryList.setAll(
                    inventoryService.getAllInventoryStock()
            );

            filteredList = new FilteredList<>(
                    inventoryList,
                    stock -> true
            );

            tblInventory.setItems(filteredList);

            updateLowStockCount();

        } catch (SQLException e) {

            showError("Failed to load inventory: " + e.getMessage());
        }
    }

    // =====================================
    // SEARCH INVENTORY
    // =====================================

    private void setSearchFunction() {

        txtSearch.textProperty().addListener(
                (observable, oldValue, newValue) -> {

                    if (filteredList == null) {
                        return;
                    }

                    filteredList.setPredicate(stock -> {

                        if (newValue == null ||
                                newValue.trim().isEmpty()) {

                            return true;
                        }

                        String searchValue =
                                newValue.toLowerCase().trim();

                        return stock.getItemName()
                                .toLowerCase()
                                .contains(searchValue)
                                ||
                                stock.getStockCategory()
                                .toLowerCase()
                                .contains(searchValue);
                    });
                }
        );
    }

    // =====================================
    // TABLE ROW SELECTION
    // =====================================

    private void setTableSelectionListener() {

        tblInventory.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, selectedStock) -> {

                    if (selectedStock != null) {

                        txtItemName.setText(
                                selectedStock.getItemName());

                        txtCategory.setText(
                                selectedStock.getStockCategory());

                        txtQuantity.setText(
                                selectedStock.getQuantity().toPlainString());

                        txtUnit.setText(
                                selectedStock.getUnit());

                        txtReorderLevel.setText(
                                selectedStock.getReorderLevel().toPlainString());
                    }
                });
    }

    // =====================================
    // SAVE / UPDATE INVENTORY
    // =====================================

    @FXML
    private void saveInventoryStock() {

        try {

            InventoryStock selectedStock =
                    tblInventory.getSelectionModel().getSelectedItem();

            InventoryStock stock = createStockFromFields();

            boolean result;

            if (selectedStock == null) {

                result = inventoryService.saveInventoryStock(stock);

                if (result) {
                    showInformation("Inventory item added successfully.");
                }

            } else {

                stock.setStockId(selectedStock.getStockId());

                result = inventoryService.updateInventoryStock(stock);

                if (result) {
                    showInformation("Inventory item updated successfully.");
                }
            }

            if (result) {
                clearFields();
                loadInventory();
            }

        } catch (NumberFormatException e) {

            showError("Please enter valid numeric values for quantity and reorder level.");

        } catch (IllegalArgumentException e) {

            showError(e.getMessage());

        } catch (SQLException e) {

            showError("Database error: " + e.getMessage());
        }
    }

    // =====================================
    // CREATE MODEL FROM INPUT FIELDS
    // =====================================

    private InventoryStock createStockFromFields() {

        String itemName = txtItemName.getText().trim();
        String category = txtCategory.getText().trim();
        String unit = txtUnit.getText().trim();

        BigDecimal quantity =
                new BigDecimal(txtQuantity.getText().trim());

        BigDecimal reorderLevel =
                new BigDecimal(txtReorderLevel.getText().trim());

        return new InventoryStock(
                itemName,
                category,
                quantity,
                unit,
                reorderLevel
        );
    }

    // =====================================
    // DELETE INVENTORY ITEM
    // =====================================

    @FXML
    private void deleteInventoryStock() {

        InventoryStock selectedStock =
                tblInventory.getSelectionModel().getSelectedItem();

        if (selectedStock == null) {

            showWarning("Please select an inventory item to delete.");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);

        confirmAlert.setTitle("Delete Inventory");
        confirmAlert.setHeaderText("Delete Inventory Item");
        confirmAlert.setContentText(
                "Are you sure you want to delete "
                        + selectedStock.getItemName() + "?"
        );

        if (confirmAlert.showAndWait().orElse(ButtonType.CANCEL)
                == ButtonType.OK) {

            try {

                boolean deleted = inventoryService.deleteInventoryStock(
                        selectedStock.getStockId()
                );

                if (deleted) {

                    showInformation("Inventory item deleted successfully.");

                    clearFields();
                    loadInventory();

                } else {

                    showWarning("Inventory item was not deleted.");
                }

            } catch (SQLException e) {

                showError("Database error: " + e.getMessage());
            }
        }
    }

    // =====================================
    // STOCK IN
    // =====================================

    @FXML
    private void stockIn() {

        adjustStock(true);
    }

    // =====================================
    // STOCK OUT
    // =====================================

    @FXML
    private void stockOut() {

        adjustStock(false);
    }

    // =====================================
    // ADJUST STOCK
    // =====================================

    private void adjustStock(boolean stockIn) {

        InventoryStock selectedStock =
                tblInventory.getSelectionModel().getSelectedItem();

        if (selectedStock == null) {

            showWarning("Please select an inventory item.");
            return;
        }

        try {

            BigDecimal amount =
                    new BigDecimal(txtAdjustment.getText().trim());

            boolean result;

            if (stockIn) {

                result = inventoryService.stockIn(
                        selectedStock.getStockId(),
                        amount
                );

            } else {

                result = inventoryService.stockOut(
                        selectedStock.getStockId(),
                        amount
                );
            }

            if (result) {

                showInformation(
                        stockIn
                                ? "Stock added successfully."
                                : "Stock removed successfully."
                );

                txtAdjustment.clear();

                loadInventory();

            } else {

                showWarning(
                        stockIn
                                ? "Unable to add stock."
                                : "Insufficient stock quantity."
                );
            }

        } catch (NumberFormatException e) {

            showError("Please enter a valid adjustment quantity.");

        } catch (IllegalArgumentException e) {

            showError(e.getMessage());

        } catch (SQLException e) {

            showError("Database error: " + e.getMessage());
        }
    }

    // =====================================
    // UPDATE LOW STOCK COUNT
    // =====================================

    private void updateLowStockCount() {

        try {

            int count = inventoryService.getLowStockCount();

            lblLowStockCount.setText(String.valueOf(count));

        } catch (SQLException e) {

            lblLowStockCount.setText("0");

            showError("Unable to load low stock count.");
        }
    }

    // =====================================
    // CLEAR FIELDS
    // =====================================

    @FXML
    private void clearFields() {

        txtItemName.clear();
        txtCategory.clear();
        txtQuantity.clear();
        txtUnit.clear();
        txtReorderLevel.clear();
        txtAdjustment.clear();

        tblInventory.getSelectionModel().clearSelection();
    }

    // =====================================
    // ALERT METHODS
    // =====================================

    private void showInformation(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Inventory");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    private void showWarning(String message) {

        Alert alert = new Alert(Alert.AlertType.WARNING);

        alert.setTitle("Inventory Warning");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Inventory Error");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}