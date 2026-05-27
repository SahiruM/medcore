package model;

import java.sql.Date;

public class DoctorRecord {
    private final int id;
    private final String name;
    private final String category;
    private final String mobile;
    private final Date registeredDate;

    public DoctorRecord(int id, String name, String category, String mobile, Date registeredDate) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.mobile = mobile;
        this.registeredDate = registeredDate;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public String getMobile() {
        return mobile;
    }

    public Date getRegisteredDate() {
        return registeredDate;
    }
}
