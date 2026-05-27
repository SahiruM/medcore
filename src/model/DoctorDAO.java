package model;

import java.sql.Date;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class DoctorDAO {
    public List<DoctorRecord> findAll(String keyword) throws Exception {
        String like = "%" + keyword + "%";
        String sql = "SELECT * FROM doctor WHERE doctor_name LIKE ? OR doctor_cat LIKE ? OR doctor_mobile LIKE ? ORDER BY doctor_id DESC";
        List<DoctorRecord> doctors = new ArrayList<DoctorRecord>();
        try (ResultSet rs = MySql.query(sql, like, like, like)) {
            while (rs.next()) {
                doctors.add(map(rs));
            }
        }
        return doctors;
    }

    public void save(DoctorRecord doctor) throws Exception {
        if (doctor.getId() == 0) {
            MySql.update("INSERT INTO doctor (doctor_name, doctor_cat, doctor_mobile, doctor_regdate) VALUES (?, ?, ?, ?)",
                    doctor.getName(), doctor.getCategory(), doctor.getMobile(), doctor.getRegisteredDate());
        } else {
            MySql.update("UPDATE doctor SET doctor_name = ?, doctor_cat = ?, doctor_mobile = ?, doctor_regdate = ? WHERE doctor_id = ?",
                    doctor.getName(), doctor.getCategory(), doctor.getMobile(), doctor.getRegisteredDate(), doctor.getId());
        }
    }

    public void delete(int id) throws Exception {
        MySql.update("DELETE FROM doctor WHERE doctor_id = ?", id);
    }

    private DoctorRecord map(ResultSet rs) throws Exception {
        Date regDate = rs.getDate("doctor_regdate");
        return new DoctorRecord(rs.getInt("doctor_id"), rs.getString("doctor_name"), rs.getString("doctor_cat"),
                rs.getString("doctor_mobile"), regDate);
    }
}
