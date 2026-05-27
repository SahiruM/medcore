package model;

import java.sql.Date;

public class PatientRecord {
    private final int id;
    private final String name;
    private final String address;
    private final Date birthday;
    private final String mobile;
    private final String description;
    private final Date registeredDate;

    public PatientRecord(int id, String name, String address, Date birthday, String mobile, String description, Date registeredDate) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.birthday = birthday;
        this.mobile = mobile;
        this.description = description;
        this.registeredDate = registeredDate;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public Date getBirthday() {
        return birthday;
    }

    public String getMobile() {
        return mobile;
    }

    public String getDescription() {
        return description;
    }

    public Date getRegisteredDate() {
        return registeredDate;
    }
}
