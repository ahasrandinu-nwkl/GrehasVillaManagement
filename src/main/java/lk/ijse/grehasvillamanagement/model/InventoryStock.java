package lk.ijse.grehasvillamanagement.model;

import java.math.BigDecimal;

public class InventoryStock {

    private int stockId;
    private String itemName;
    private String stockCategory;
    private BigDecimal quantity;
    private String unit;
    private BigDecimal reorderLevel;

    public InventoryStock() {
    }

    public InventoryStock(int stockId,
                          String itemName,
                          String stockCategory,
                          BigDecimal quantity,
                          String unit,
                          BigDecimal reorderLevel) {

        this.stockId = stockId;
        this.itemName = itemName;
        this.stockCategory = stockCategory;
        this.quantity = quantity;
        this.unit = unit;
        this.reorderLevel = reorderLevel;
    }

    public InventoryStock(String itemName,
                          String stockCategory,
                          BigDecimal quantity,
                          String unit,
                          BigDecimal reorderLevel) {

        this.itemName = itemName;
        this.stockCategory = stockCategory;
        this.quantity = quantity;
        this.unit = unit;
        this.reorderLevel = reorderLevel;
    }

    public int getStockId() {
        return stockId;
    }

    public void setStockId(int stockId) {
        this.stockId = stockId;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getStockCategory() {
        return stockCategory;
    }

    public void setStockCategory(String stockCategory) {
        this.stockCategory = stockCategory;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(BigDecimal reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public boolean isLowStock() {
        return quantity.compareTo(reorderLevel) <= 0;
    }
}