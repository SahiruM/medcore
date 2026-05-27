package model;

import java.sql.Date;

public class AppointmentRecord {
    private final int id;
    private final int patientId;
    private final int doctorId;
    private final Date appointmentDate;
    private final String appointmentTime;
    private final String status;
    private final String notes;
    private final String patientName;
    private final String doctorName;

    public AppointmentRecord(int id, int patientId, int doctorId, Date appointmentDate, String appointmentTime,
            String status, String notes, String patientName, String doctorName) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.status = status;
        this.notes = notes;
        this.patientName = patientName;
        this.doctorName = doctorName;
    }

    public int getId() {
        return id;
    }

    public int getPatientId() {
        return patientId;
    }

    public int getDoctorId() {
        return doctorId;
    }

    public Date getAppointmentDate() {
        return appointmentDate;
    }

    public String getAppointmentTime() {
        return appointmentTime;
    }

    public String getStatus() {
        return status;
    }

    public String getNotes() {
        return notes;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getDoctorName() {
        return doctorName;
    }
}
