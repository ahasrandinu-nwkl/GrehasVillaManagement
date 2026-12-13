package lk.ijse.grehasvillamanagement.model;

public class Excursion {

    private int excursionId;
    private String excursionName;
    private String serviceType;
    private String description;
    private double cost;

    public Excursion() {
    }

    public Excursion(int excursionId, String excursionName,
                     String serviceType, String description,
                     double cost) {

        this.excursionId = excursionId;
        this.excursionName = excursionName;
        this.serviceType = serviceType;
        this.description = description;
        this.cost = cost;
    }

    public Excursion(String excursionName, String serviceType,
                     String description, double cost) {

        this.excursionName = excursionName;
        this.serviceType = serviceType;
        this.description = description;
        this.cost = cost;
    }

    public int getExcursionId() {
        return excursionId;
    }

    public void setExcursionId(int excursionId) {
        this.excursionId = excursionId;
    }

    public String getExcursionName() {
        return excursionName;
    }

    public void setExcursionName(String excursionName) {
        this.excursionName = excursionName;
    }

    public String getServiceType() {
        return serviceType;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getCost() {
        return cost;
    }

    public void setCost(double cost) {
        this.cost = cost;
    }
}