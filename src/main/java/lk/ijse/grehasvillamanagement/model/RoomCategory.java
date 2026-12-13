package lk.ijse.grehasvillamanagement.model;

public class RoomCategory {

    private int categoryId;
    private String categoryName;
    private String description;
    private double baseRate;

    // Default Constructor
    public RoomCategory() {
    }

    // All Arguments Constructor
    public RoomCategory(int categoryId, String categoryName,
                        String description, double baseRate) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.description = description;
        this.baseRate = baseRate;
    }

    // Getters and Setters
    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getBaseRate() {
        return baseRate;
    }

    public void setBaseRate(double baseRate) {
        this.baseRate = baseRate;
    }

    @Override
    public String toString() {
        return categoryName;
    }
}