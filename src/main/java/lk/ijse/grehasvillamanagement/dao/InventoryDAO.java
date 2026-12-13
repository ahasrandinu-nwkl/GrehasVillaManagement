package lk.ijse.grehasvillamanagement.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import lk.ijse.grehasvillamanagement.db.DBConnection;
import lk.ijse.grehasvillamanagement.model.InventoryStock;

public class InventoryDAO {

    // =====================================
    // SAVE INVENTORY ITEM
    // =====================================

    public boolean saveInventoryStock(InventoryStock stock)
            throws SQLException {

        String sql = "INSERT INTO inventory_stock "
                + "(item_name, stock_category, quantity, unit, reorder_level) "
                + "VALUES (?, ?, ?, ?, ?)";

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm =
                     connection.prepareStatement(sql)) {

            pstm.setString(1, stock.getItemName());
            pstm.setString(2, stock.getStockCategory());
            pstm.setBigDecimal(3, stock.getQuantity());
            pstm.setString(4, stock.getUnit());
            pstm.setBigDecimal(5, stock.getReorderLevel());

            return pstm.executeUpdate() > 0;
        }
    }

    // =====================================
    // GET ALL INVENTORY ITEMS
    // =====================================

    public List<InventoryStock> getAllInventoryStock()
            throws SQLException {

        String sql = "SELECT * FROM inventory_stock ORDER BY stock_id DESC";

        List<InventoryStock> stockList = new ArrayList<>();

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm =
                     connection.prepareStatement(sql);
             ResultSet resultSet = pstm.executeQuery()) {

            while (resultSet.next()) {

                InventoryStock stock = new InventoryStock(
                        resultSet.getInt("stock_id"),
                        resultSet.getString("item_name"),
                        resultSet.getString("stock_category"),
                        resultSet.getBigDecimal("quantity"),
                        resultSet.getString("unit"),
                        resultSet.getBigDecimal("reorder_level")
                );

                stockList.add(stock);
            }
        }

        return stockList;
    }

    // =====================================
    // UPDATE INVENTORY ITEM
    // =====================================

    public boolean updateInventoryStock(InventoryStock stock)
            throws SQLException {

        String sql = "UPDATE inventory_stock SET "
                + "item_name = ?, "
                + "stock_category = ?, "
                + "quantity = ?, "
                + "unit = ?, "
                + "reorder_level = ? "
                + "WHERE stock_id = ?";

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm =
                     connection.prepareStatement(sql)) {

            pstm.setString(1, stock.getItemName());
            pstm.setString(2, stock.getStockCategory());
            pstm.setBigDecimal(3, stock.getQuantity());
            pstm.setString(4, stock.getUnit());
            pstm.setBigDecimal(5, stock.getReorderLevel());
            pstm.setInt(6, stock.getStockId());

            return pstm.executeUpdate() > 0;
        }
    }

    // =====================================
    // DELETE INVENTORY ITEM
    // =====================================

    public boolean deleteInventoryStock(int stockId)
            throws SQLException {

        String sql = "DELETE FROM inventory_stock WHERE stock_id = ?";

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm =
                     connection.prepareStatement(sql)) {

            pstm.setInt(1, stockId);

            return pstm.executeUpdate() > 0;
        }
    }

    // =====================================
    // GET LOW STOCK COUNT
    // =====================================

    public int getLowStockCount() throws SQLException {

        String sql = "SELECT COUNT(*) FROM inventory_stock "
                + "WHERE quantity <= reorder_level";

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm =
                     connection.prepareStatement(sql);
             ResultSet resultSet = pstm.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }

        return 0;
    }

    // =====================================
    // STOCK IN / STOCK OUT
    // =====================================

    public boolean adjustStock(int stockId,
                               BigDecimal amount,
                               boolean stockIn)
            throws SQLException {

        String operator = stockIn ? "+" : "-";

        String sql = "UPDATE inventory_stock "
                + "SET quantity = quantity " + operator + " ? "
                + "WHERE stock_id = ?";

        if (!stockIn) {
            sql += " AND quantity >= ?";
        }

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm =
                     connection.prepareStatement(sql)) {

            pstm.setBigDecimal(1, amount);
            pstm.setInt(2, stockId);

            if (!stockIn) {
                pstm.setBigDecimal(3, amount);
            }

            return pstm.executeUpdate() > 0;
        }
    }
}