package lk.ijse.grehasvillamanagement.service;

import lk.ijse.grehasvillamanagement.dao.ReportDAO;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.sql.SQLException;

import java.text.DecimalFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;

public class ReportService {

    // ==========================================
    // REPORT DAO
    // ==========================================

    private final ReportDAO reportDAO = new ReportDAO();

    private static final String REPORT_PATH =
            "/reports/GrehasVillaInvoice.jrxml";

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static final DecimalFormat MONEY_FORMAT =
            new DecimalFormat("#,##0.00");


    // ==========================================
    // 1. GENERATE INVOICE PDF
    // ==========================================

    public String generateInvoicePdf(
            Map<String, Object> invoiceParameters,
            String outputPath) throws JRException {

        if (invoiceParameters == null || invoiceParameters.isEmpty()) {
            throw new JRException(
                    "Invoice parameters are missing!"
            );
        }

        if (outputPath == null || outputPath.trim().isEmpty()) {
            throw new JRException(
                    "PDF output path cannot be empty!"
            );
        }

        try (InputStream inputStream =
                     getClass().getResourceAsStream(REPORT_PATH)) {

            if (inputStream == null) {
                throw new JRException(
                        "Report file not found: " + REPORT_PATH
                );
            }

            // Compile JRXML
            JasperReport jasperReport =
                    JasperCompileManager.compileReport(inputStream);

            // Prepare parameters
            Map<String, Object> parameters =
                    prepareInvoiceParameters(invoiceParameters);

            // Fill report
            JasperPrint jasperPrint =
                    JasperFillManager.fillReport(
                            jasperReport,
                            parameters,
                            new JREmptyDataSource(1)
                    );

            // Create output file
            File outputFile = new File(outputPath);

            File parentFolder =
                    outputFile.getAbsoluteFile().getParentFile();

            if (parentFolder != null && !parentFolder.exists()) {

                boolean created = parentFolder.mkdirs();

                if (!created && !parentFolder.exists()) {
                    throw new JRException(
                            "Unable to create PDF output folder: "
                                    + parentFolder.getAbsolutePath()
                    );
                }
            }

            // Export PDF
            JasperExportManager.exportReportToPdfFile(
                    jasperPrint,
                    outputFile.getAbsolutePath()
            );

            if (!outputFile.exists() || outputFile.length() == 0) {
                throw new JRException(
                        "Invoice PDF generation failed!"
                );
            }

            return outputFile.getAbsolutePath();

        } catch (IOException e) {

            throw new JRException(
                    "Error loading invoice report!",
                    e
            );
        }
    }


    // ==========================================
    // 2. PREPARE INVOICE PARAMETERS
    // ==========================================

    private Map<String, Object> prepareInvoiceParameters(
            Map<String, Object> invoiceParameters)
            throws JRException {

        String[] requiredParameters = {
            "P_BILL_ID",
            "P_BILL_DATE",
            "P_GUEST_NAME",
            "P_RESERVATION_ID",
            "P_ROOM_DETAILS",
            "P_CHECK_IN",
            "P_CHECK_OUT",
            "P_SUB_TOTAL",
            "P_TAX",
            "P_SERVICE_CHARGE",
            "P_DISCOUNT",
            "P_FINAL_AMOUNT",
            "P_PAYMENT_METHOD",
            "P_PAID_AMOUNT",
            "P_BALANCE",
            "P_STATUS"
        };

        Map<String, Object> parameters = new HashMap<>();

        for (String parameter : requiredParameters) {

            Object value = invoiceParameters.get(parameter);

            if (value == null) {
                throw new JRException(
                        "Missing invoice parameter: " + parameter
                );
            }

            parameters.put(
                    parameter,
                    value.toString()
            );
        }

        return parameters;
    }


    // ==========================================
    // 3. FORMAT MONEY
    // ==========================================

    public String formatMoney(BigDecimal amount) {

        if (amount == null) {
            amount = BigDecimal.ZERO;
        }

        return MONEY_FORMAT.format(
                amount.setScale(2, RoundingMode.HALF_UP)
        );
    }


    // ==========================================
    // 4. FORMAT DATE
    // ==========================================

    public String formatDate(LocalDate date) {

        if (date == null) {
            return "-";
        }

        return date.format(DATE_FORMAT);
    }


    // ==========================================
    // 5. FORMAT DATE TIME
    // ==========================================

    public String formatDateTime(LocalDateTime dateTime) {

        if (dateTime == null) {
            return "-";
        }

        return dateTime.format(DATE_TIME_FORMAT);
    }


    // ==========================================
    // 6. CALCULATE BALANCE
    // ==========================================

    public BigDecimal calculateBalance(
            BigDecimal finalAmount,
            BigDecimal paidAmount) {

        if (finalAmount == null) {
            finalAmount = BigDecimal.ZERO;
        }

        if (paidAmount == null) {
            paidAmount = BigDecimal.ZERO;
        }

        return finalAmount.subtract(paidAmount);
    }


    // ==========================================
    // 7. GENERATE SAMPLE INVOICE
    // ==========================================

    public String generateSampleInvoice() throws JRException {

        Map<String, Object> sampleParameters =
                new HashMap<>();

        sampleParameters.put("P_BILL_ID", "INV-001");
        sampleParameters.put("P_BILL_DATE", "2026-11-21");
        sampleParameters.put("P_GUEST_NAME", "Test Guest");
        sampleParameters.put("P_RESERVATION_ID", "RES-001");
        sampleParameters.put("P_ROOM_DETAILS", "Deluxe Villa Room");

        sampleParameters.put("P_CHECK_IN", "2026-11-19");
        sampleParameters.put("P_CHECK_OUT", "2026-11-21");

        sampleParameters.put("P_SUB_TOTAL", "25000.00");
        sampleParameters.put("P_TAX", "2500.00");
        sampleParameters.put("P_SERVICE_CHARGE", "1500.00");
        sampleParameters.put("P_DISCOUNT", "1000.00");
        sampleParameters.put("P_FINAL_AMOUNT", "28000.00");

        sampleParameters.put("P_PAYMENT_METHOD", "Cash");
        sampleParameters.put("P_PAID_AMOUNT", "28000.00");
        sampleParameters.put("P_BALANCE", "0.00");
        sampleParameters.put("P_STATUS", "PAID");

        return generateInvoicePdf(
                sampleParameters,
                "target/GrehasVillaInvoice_Test.pdf"
        );
    }


    // ==========================================
    // 8. REPORT SUMMARY DATA
    // ==========================================

    // Get Total Revenue
    public BigDecimal getTotalRevenue() throws SQLException {

        return reportDAO.getTotalRevenue();
    }

    // Get Total Reservations
    public int getTotalReservations() throws SQLException {

        return reportDAO.getTotalReservations();
    }

    // Get Total Payments
    public BigDecimal getTotalPayments() throws SQLException {

        return reportDAO.getTotalPayments();
    }


    // ==========================================
    // 9. DAILY REVENUE REPORT
    // ==========================================

    // Get Daily Revenue
    public BigDecimal getDailyRevenue(LocalDate date)
            throws SQLException {

        return reportDAO.getDailyRevenue(date);
    }

    // Get Daily Payments
    public BigDecimal getDailyPayments(LocalDate date)
            throws SQLException {

        return reportDAO.getDailyPayments(date);
    }

    // Get Daily Bills
    public List<Map<String, Object>> getDailyBills(LocalDate date)
            throws SQLException {

        return reportDAO.getDailyBills(date);
    }


    // ==========================================
    // 10. RESERVATION REPORT
    // ==========================================

    public List<Map<String, Object>> getReservationReport()
            throws SQLException {

        return reportDAO.getReservationReport();
    }


    // ==========================================
    // 11. ROOM OCCUPANCY REPORT
    // ==========================================

    // Get Room Occupancy Summary
    public Map<String, Object> getRoomOccupancySummary()
            throws SQLException {

        return reportDAO.getRoomOccupancySummary();
    }

    // Get Room Occupancy Details
    public List<Map<String, Object>> getRoomOccupancyDetails()
            throws SQLException {

        return reportDAO.getRoomOccupancyDetails();
    }


    // ==========================================
    // 12. PAYMENT REPORT
    // ==========================================

    public List<Map<String, Object>> getPaymentReport()
            throws SQLException {

        return reportDAO.getPaymentReport();
    }


    // ==========================================
    // 13. INVENTORY REPORT
    // ==========================================

    public List<Map<String, Object>> getInventoryReport()
            throws SQLException {

        return reportDAO.getInventoryReport();
    }

}