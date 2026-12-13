package lk.ijse.grehasvillamanagement.model;

import java.time.LocalDate;

public class SeasonalRate {

    private int rateId;
    private int categoryId;

    private String seasonName;

    private LocalDate startDate;
    private LocalDate endDate;

    private double adjustmentPercent;

    public SeasonalRate() {
    }

    public SeasonalRate(int rateId, int categoryId,
                        String seasonName,
                        LocalDate startDate,
                        LocalDate endDate,
                        double adjustmentPercent) {

        this.rateId = rateId;
        this.categoryId = categoryId;
        this.seasonName = seasonName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.adjustmentPercent = adjustmentPercent;
    }

    public SeasonalRate(int categoryId,
                        String seasonName,
                        LocalDate startDate,
                        LocalDate endDate,
                        double adjustmentPercent) {

        this.categoryId = categoryId;
        this.seasonName = seasonName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.adjustmentPercent = adjustmentPercent;
    }

    public int getRateId() {
        return rateId;
    }

    public void setRateId(int rateId) {
        this.rateId = rateId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getSeasonName() {
        return seasonName;
    }

    public void setSeasonName(String seasonName) {
        this.seasonName = seasonName;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public double getAdjustmentPercent() {
        return adjustmentPercent;
    }

    public void setAdjustmentPercent(double adjustmentPercent) {
        this.adjustmentPercent = adjustmentPercent;
    }
}