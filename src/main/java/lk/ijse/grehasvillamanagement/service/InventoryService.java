package lk.ijse.grehasvillamanagement.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import lk.ijse.grehasvillamanagement.dao.InventoryDAO;
import lk.ijse.grehasvillamanagement.model.InventoryStock;

public class InventoryService {

    private final InventoryDAO inventoryDAO = new InventoryDAO();

    // =====================================
    // SAVE INVENTORY ITEM
    // =====================================

    public boolean saveInventoryStock(InventoryStock stock)
            throws SQLException {

        validateStock(stock);

        return inventoryDAO.saveInventoryStock(stock);
    }

    // =====================================
    // GET ALL INVENTORY ITEMS
    // =====================================

    public List<InventoryStock> getAllInventoryStock()
            throws SQLException {

        return inventoryDAO.getAllInventoryStock();
    }

    // =====================================
    // UPDATE INVENTORY ITEM
    // =====================================

    public boolean updateInventoryStock(InventoryStock stock)
            throws SQLException {

        if (stock.getStockId() <= 0) {
            throw new IllegalArgumentException("Invalid stock ID.");
        }

        validateStock(stock);

        return inventoryDAO.updateInventoryStock(stock);
    }

    // =====================================
    // DELETE INVENTORY ITEM
    // =====================================

    public boolean deleteInventoryStock(int stockId)
            throws SQLException {

        if (stockId <= 0) {
            throw new IllegalArgumentException("Invalid stock ID.");
        }

        return inventoryDAO.deleteInventoryStock(stockId);
    }

    // =====================================
    // GET LOW STOCK COUNT
    // =====================================

    public int getLowStockCount() throws SQLException {

        return inventoryDAO.getLowStockCount();
    }

    // =====================================
    // STOCK IN
    // =====================================

    public boolean stockIn(int stockId, BigDecimal amount)
            throws SQLException {

        validateAdjustment(stockId, amount);

        return inventoryDAO.adjustStock(stockId, amount, true);
    }

    // =====================================
    // STOCK OUT
    // =====================================

    public boolean stockOut(int stockId, BigDecimal amount)
            throws SQLException {

        validateAdjustment(stockId, amount);

        return inventoryDAO.adjustStock(stockId, amount, false);
    }

    // =====================================
    // VALIDATE INVENTORY ITEM
    // =====================================

    private void validateStock(InventoryStock stock) {

        if (stock == null) {
            throw new IllegalArgumentException("Inventory data is required.");
        }

        if (stock.getItemName() == null ||
                stock.getItemName().trim().isEmpty()) {

            throw new IllegalArgumentException("Item name is required.");
        }

        if (stock.getItemName().trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Item name cannot exceed 100 characters.");
        }

        if (stock.getStockCategory() == null ||
                stock.getStockCategory().trim().isEmpty()) {

            throw new IllegalArgumentException("Category is required.");
        }

        if (stock.getStockCategory().trim().length() > 50) {
            throw new IllegalArgumentException(
                    "Category cannot exceed 50 characters.");
        }

        if (stock.getUnit() == null ||
                stock.getUnit().trim().isEmpty()) {

            throw new IllegalArgumentException("Unit is required.");
        }

        if (stock.getUnit().trim().length() > 20) {
            throw new IllegalArgumentException(
                    "Unit cannot exceed 20 characters.");
        }

        if (stock.getQuantity() == null ||
                stock.getQuantity().compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Quantity cannot be negative.");
        }

        if (stock.getReorderLevel() == null ||
                stock.getReorderLevel().compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Reorder level cannot be negative.");
        }
    }

    // =====================================
    // VALIDATE STOCK ADJUSTMENT
    // =====================================

    private void validateAdjustment(int stockId, BigDecimal amount) {

        if (stockId <= 0) {
            throw new IllegalArgumentException("Please select an item.");
        }

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Adjustment quantity must be greater than zero.");
        }
    }
}