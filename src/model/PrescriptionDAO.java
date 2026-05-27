package model;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PrescriptionDAO {
    public List<PrescriptionRecord> findAll(String keyword) throws Exception {
        String like = "%" + keyword + "%";
        String sql = "SELECT pr.*, p.patient_name, d.doctor_name, m.medicine_name FROM prescription pr "
                + "JOIN patient p ON p.patient_id = pr.patient_id "
                + "JOIN doctor d ON d.doctor_id = pr.doctor_id "
                + "JOIN medicine m ON m.medicine_id = pr.medicine_id "
                + "WHERE p.patient_name LIKE ? OR d.doctor_name LIKE ? OR m.medicine_name LIKE ? "
                + "ORDER BY pr.prescribed_date DESC, pr.prescription_id DESC";
        List<PrescriptionRecord> prescriptions = new ArrayList<PrescriptionRecord>();
        try (ResultSet rs = MySql.query(sql, like, like, like)) {
            while (rs.next()) {
                prescriptions.add(new PrescriptionRecord(rs.getInt("prescription_id"), rs.getInt("patient_id"),
                        rs.getInt("doctor_id"), rs.getInt("medicine_id"), rs.getString("dosage"),
                        rs.getString("instructions"), rs.getDate("prescribed_date"), rs.getString("patient_name"),
                        rs.getString("doctor_name"), rs.getString("medicine_name")));
            }
        }
        return prescriptions;
    }

    public void save(PrescriptionRecord prescription) throws Exception {
        if (prescription.getId() == 0) {
            MySql.update("INSERT INTO prescription (patient_id, doctor_id, medicine_id, dosage, instructions, prescribed_date) VALUES (?, ?, ?, ?, ?, ?)",
                    prescription.getPatientId(), prescription.getDoctorId(), prescription.getMedicineId(),
                    prescription.getDosage(), prescription.getInstructions(), prescription.getPrescribedDate());
        } else {
            MySql.update("UPDATE prescription SET patient_id = ?, doctor_id = ?, medicine_id = ?, dosage = ?, instructions = ?, prescribed_date = ? WHERE prescription_id = ?",
                    prescription.getPatientId(), prescription.getDoctorId(), prescription.getMedicineId(),
                    prescription.getDosage(), prescription.getInstructions(), prescription.getPrescribedDate(),
                    prescription.getId());
        }
    }

    public void delete(int id) throws Exception {
        MySql.update("DELETE FROM prescription WHERE prescription_id = ?", id);
    }
}
