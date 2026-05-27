package model;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class MedicineDAO {
    public List<MedicineRecord> findAll(String keyword) throws Exception {
        String like = "%" + keyword + "%";
        String sql = "SELECT * FROM medicine WHERE medicine_name LIKE ? ORDER BY medicine_id DESC";
        List<MedicineRecord> medicines = new ArrayList<MedicineRecord>();
        try (ResultSet rs = MySql.query(sql, like)) {
            while (rs.next()) {
                medicines.add(map(rs));
            }
        }
        return medicines;
    }

    public void save(MedicineRecord medicine) throws Exception {
        if (medicine.getId() == 0) {
            MySql.update("INSERT INTO medicine (medicine_name, medicine_qty, medicine_price, medicine_expdate, medicine_manudate) VALUES (?, ?, ?, ?, ?)",
                    medicine.getName(), medicine.getQuantity(), medicine.getPrice(), medicine.getExpiryDate(),
                    medicine.getManufactureDate());
        } else {
            MySql.update("UPDATE medicine SET medicine_name = ?, medicine_qty = ?, medicine_price = ?, medicine_expdate = ?, medicine_manudate = ? WHERE medicine_id = ?",
                    medicine.getName(), medicine.getQuantity(), medicine.getPrice(), medicine.getExpiryDate(),
                    medicine.getManufactureDate(), medicine.getId());
        }
    }

    public void delete(int id) throws Exception {
        MySql.update("DELETE FROM medicine WHERE medicine_id = ?", id);
    }

    private MedicineRecord map(ResultSet rs) throws Exception {
        return new MedicineRecord(rs.getInt("medicine_id"), rs.getString("medicine_name"),
                rs.getInt("medicine_qty"), rs.getDouble("medicine_price"), rs.getString("medicine_expdate"),
                rs.getString("medicine_manudate"));
    }
}
