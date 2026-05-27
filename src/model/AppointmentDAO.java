package model;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {
    public List<AppointmentRecord> findAll(String keyword) throws Exception {
        String like = "%" + keyword + "%";
        String sql = "SELECT a.*, p.patient_name, d.doctor_name FROM appointment a "
                + "JOIN patient p ON p.patient_id = a.patient_id "
                + "JOIN doctor d ON d.doctor_id = a.doctor_id "
                + "WHERE p.patient_name LIKE ? OR d.doctor_name LIKE ? OR a.status LIKE ? "
                + "ORDER BY a.appointment_date DESC, a.appointment_time DESC";
        List<AppointmentRecord> appointments = new ArrayList<AppointmentRecord>();
        try (ResultSet rs = MySql.query(sql, like, like, like)) {
            while (rs.next()) {
                appointments.add(new AppointmentRecord(rs.getInt("appointment_id"), rs.getInt("patient_id"),
                        rs.getInt("doctor_id"), rs.getDate("appointment_date"), rs.getString("appointment_time"),
                        rs.getString("status"), rs.getString("notes"), rs.getString("patient_name"),
                        rs.getString("doctor_name")));
            }
        }
        return appointments;
    }

    public void save(AppointmentRecord appointment) throws Exception {
        if (appointment.getId() == 0) {
            MySql.update("INSERT INTO appointment (patient_id, doctor_id, appointment_date, appointment_time, status, notes) VALUES (?, ?, ?, ?, ?, ?)",
                    appointment.getPatientId(), appointment.getDoctorId(), appointment.getAppointmentDate(),
                    appointment.getAppointmentTime(), appointment.getStatus(), appointment.getNotes());
        } else {
            MySql.update("UPDATE appointment SET patient_id = ?, doctor_id = ?, appointment_date = ?, appointment_time = ?, status = ?, notes = ? WHERE appointment_id = ?",
                    appointment.getPatientId(), appointment.getDoctorId(), appointment.getAppointmentDate(),
                    appointment.getAppointmentTime(), appointment.getStatus(), appointment.getNotes(),
                    appointment.getId());
        }
    }

    public void delete(int id) throws Exception {
        MySql.update("DELETE FROM appointment WHERE appointment_id = ?", id);
    }
}
