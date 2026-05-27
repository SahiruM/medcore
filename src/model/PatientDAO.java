package model;

import java.sql.Date;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PatientDAO {
    public List<PatientRecord> findAll(String keyword) throws Exception {
        String like = "%" + keyword + "%";
        String sql = "SELECT * FROM patient WHERE patient_name LIKE ? OR patient_mobile LIKE ? OR patient_address LIKE ? ORDER BY patient_id DESC";
        List<PatientRecord> patients = new ArrayList<PatientRecord>();
        try (ResultSet rs = MySql.query(sql, like, like, like)) {
            while (rs.next()) {
                patients.add(map(rs));
            }
        }
        return patients;
    }

    public void save(PatientRecord patient) throws Exception {
        if (patient.getId() == 0) {
            MySql.update("INSERT INTO patient (patient_name, patient_discription, patient_address, patient_mobile, patient_bday, patient_regdate) VALUES (?, ?, ?, ?, ?, ?)",
                    patient.getName(), patient.getDescription(), patient.getAddress(), patient.getMobile(),
                    patient.getBirthday(), patient.getRegisteredDate());
        } else {
            MySql.update("UPDATE patient SET patient_name = ?, patient_discription = ?, patient_address = ?, patient_mobile = ?, patient_bday = ?, patient_regdate = ? WHERE patient_id = ?",
                    patient.getName(), patient.getDescription(), patient.getAddress(), patient.getMobile(),
                    patient.getBirthday(), patient.getRegisteredDate(), patient.getId());
        }
    }

    public void delete(int id) throws Exception {
        MySql.update("DELETE FROM patient WHERE patient_id = ?", id);
    }

    private PatientRecord map(ResultSet rs) throws Exception {
        return new PatientRecord(rs.getInt("patient_id"), rs.getString("patient_name"),
                rs.getString("patient_address"), rs.getDate("patient_bday"), rs.getString("patient_mobile"),
                rs.getString("patient_discription"), rs.getDate("patient_regdate"));
    }
}
