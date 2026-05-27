package model;

public class MedicineRecord {
    private final int id;
    private final String name;
    private final int quantity;
    private final double price;
    private final String expiryDate;
    private final String manufactureDate;

    public MedicineRecord(int id, String name, int quantity, double price, String expiryDate, String manufactureDate) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
        this.expiryDate = expiryDate;
        this.manufactureDate = manufactureDate;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public String getManufactureDate() {
        return manufactureDate;
    }
}
