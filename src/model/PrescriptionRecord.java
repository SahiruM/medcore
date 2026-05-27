package model;

import java.sql.Date;

public class PrescriptionRecord {
    private final int id;
    private final int patientId;
    private final int doctorId;
    private final int medicineId;
    private final String dosage;
    private final String instructions;
    private final Date prescribedDate;
    private final String patientName;
    private final String doctorName;
    private final String medicineName;

    public PrescriptionRecord(int id, int patientId, int doctorId, int medicineId, String dosage,
            String instructions, Date prescribedDate, String patientName, String doctorName, String medicineName) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.medicineId = medicineId;
        this.dosage = dosage;
        this.instructions = instructions;
        this.prescribedDate = prescribedDate;
        this.patientName = patientName;
        this.doctorName = doctorName;
        this.medicineName = medicineName;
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

    public int getMedicineId() {
        return medicineId;
    }

    public String getDosage() {
        return dosage;
    }

    public String getInstructions() {
        return instructions;
    }

    public Date getPrescribedDate() {
        return prescribedDate;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public String getMedicineName() {
        return medicineName;
    }
}
