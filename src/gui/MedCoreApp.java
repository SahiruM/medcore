package gui;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import model.AppointmentDAO;
import model.AppointmentRecord;
import model.DoctorDAO;
import model.DoctorRecord;
import model.MedicineDAO;
import model.MedicineRecord;
import model.PatientDAO;
import model.PatientRecord;
import model.PrescriptionDAO;
import model.PrescriptionRecord;
import model.UserDAO;

public class MedCoreApp extends JFrame {
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    public MedCoreApp() {
        setTitle("MedCore");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 720));
        root.add(new LoginPanel(), "login");
        root.add(new DashboardPanel(), "dashboard");
        add(root);
        setLocationRelativeTo(null);
    }

    private void showDashboard() {
        cards.show(root, "dashboard");
    }

    private void showLogin() {
        cards.show(root, "login");
    }

    private class LoginPanel extends JPanel {
        private final JTextField username = new JTextField("user", 18);
        private final JPasswordField password = new JPasswordField("user123", 18);

        LoginPanel() {
            setLayout(new GridBagLayout());
            setBackground(new Color(245, 248, 250));
            JPanel card = new JPanel(new GridBagLayout());
            card.setBackground(Color.WHITE);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 228, 235)),
                    BorderFactory.createEmptyBorder(32, 40, 32, 40)));

            JLabel title = new JLabel("MedCore");
            title.setFont(new Font("Segoe UI", Font.BOLD, 32));
            JLabel subtitle = new JLabel("Clinic management dashboard");
            subtitle.setForeground(new Color(88, 103, 118));
            JButton login = primaryButton("Sign in");
            login.addActionListener(e -> authenticate());

            GridBagConstraints gbc = formConstraints();
            gbc.gridwidth = 2;
            card.add(title, gbc);
            gbc.gridy++;
            card.add(subtitle, gbc);
            gbc.gridwidth = 1;
            addRow(card, gbc, "Username", username);
            addRow(card, gbc, "Password", password);
            gbc.gridy++;
            gbc.gridx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            card.add(login, gbc);
            add(card);
        }

        private void authenticate() {
            try {
                if (new UserDAO().authenticate(username.getText().trim(), new String(password.getPassword()))) {
                    showDashboard();
                } else {
                    warn("Invalid username or password.");
                }
            } catch (Exception ex) {
                error(ex);
            }
        }
    }

    private class DashboardPanel extends JPanel {
        DashboardPanel() {
            setLayout(new BorderLayout());
            JPanel header = new JPanel(new BorderLayout());
            header.setBackground(new Color(31, 45, 61));
            header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
            JLabel title = new JLabel("MedCore Management");
            title.setFont(new Font("Segoe UI", Font.BOLD, 22));
            title.setForeground(Color.WHITE);
            JButton logout = ghostButton("Logout");
            logout.addActionListener(e -> showLogin());
            header.add(title, BorderLayout.WEST);
            header.add(logout, BorderLayout.EAST);

            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Patients", new PatientsPanel());
            tabs.addTab("Doctors", new DoctorsPanel());
            tabs.addTab("Medicines", new MedicinesPanel());
            tabs.addTab("Appointments", new AppointmentsPanel());
            tabs.addTab("Prescriptions", new PrescriptionsPanel());
            tabs.addTab("Stock Alerts", new StockAlertsPanel());
            add(header, BorderLayout.NORTH);
            add(tabs, BorderLayout.CENTER);
        }
    }

    private abstract class BasePanel extends JPanel {
        final JTextField search = new JTextField(22);
        final DefaultTableModel tableModel;
        final JTable table;

        BasePanel(String[] columns) {
            setLayout(new BorderLayout(12, 12));
            setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
            JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            JButton refresh = secondaryButton("Refresh");
            refresh.addActionListener(e -> refresh());
            search.addActionListener(e -> refresh());
            top.add(new JLabel("Search"));
            top.add(search);
            top.add(refresh);

            tableModel = new DefaultTableModel(columns, 0) {
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            table = new JTable(tableModel);
            table.setRowHeight(28);
            table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
            add(top, BorderLayout.NORTH);
            add(new JScrollPane(table), BorderLayout.CENTER);
        }

        abstract void refresh();

        int selectedId() {
            int row = table.getSelectedRow();
            if (row == -1) {
                warn("Select a row first.");
                return 0;
            }
            return Integer.parseInt(table.getValueAt(row, 0).toString());
        }
    }

    private class PatientsPanel extends BasePanel {
        private final PatientDAO dao = new PatientDAO();
        private final JTextField name = new JTextField(15);
        private final JTextField address = new JTextField(15);
        private final JTextField birthday = new JTextField(today(), 10);
        private final JTextField mobile = new JTextField(12);
        private final JTextField description = new JTextField(18);
        private final JTextField registered = new JTextField(today(), 10);

        PatientsPanel() {
            super(new String[]{"ID", "Name", "Address", "Birthday", "Mobile", "Description", "Registered"});
            add(formPanel(new String[]{"Name", "Address", "Birthday", "Mobile", "Description", "Registered"},
                    new Component[]{name, address, birthday, mobile, description, registered},
                    e -> save(), e -> delete(), e -> clearFields()), BorderLayout.SOUTH);
            table.getSelectionModel().addListSelectionListener(e -> loadSelectedPatient());
            refresh();
        }

        void refresh() {
            try {
                tableModel.setRowCount(0);
                for (PatientRecord p : dao.findAll(search.getText().trim())) {
                    tableModel.addRow(new Object[]{p.getId(), p.getName(), p.getAddress(), p.getBirthday(), p.getMobile(), p.getDescription(), p.getRegisteredDate()});
                }
            } catch (Exception ex) {
                error(ex);
            }
        }

        private void save() {
            try {
                requireText(name, "Patient name");
                requireMobile(mobile);
                dao.save(new PatientRecord(selectedOrZero(), name.getText().trim(), address.getText().trim(),
                        sqlDate(birthday.getText()), mobile.getText().trim(), description.getText().trim(),
                        sqlDate(registered.getText())));
                clearFields();
                refresh();
            } catch (Exception ex) {
                error(ex);
            }
        }

        private void delete() {
            int id = selectedId();
            if (id > 0 && confirmDelete()) {
                try {
                    dao.delete(id);
                    clearFields();
                    refresh();
                } catch (Exception ex) {
                    error(ex);
                }
            }
        }

        private int selectedOrZero() {
            int row = table.getSelectedRow();
            return row == -1 ? 0 : Integer.parseInt(table.getValueAt(row, 0).toString());
        }

        private void loadSelectedPatient() {
            int row = table.getSelectedRow();
            if (row == -1) {
                return;
            }
            name.setText(table.getValueAt(row, 1).toString());
            address.setText(table.getValueAt(row, 2).toString());
            birthday.setText(table.getValueAt(row, 3).toString());
            mobile.setText(table.getValueAt(row, 4).toString());
            description.setText(table.getValueAt(row, 5).toString());
            registered.setText(table.getValueAt(row, 6).toString());
        }

        private void clearFields() {
            clear(name, address, mobile, description);
            birthday.setText(today());
            registered.setText(today());
            table.clearSelection();
        }
    }

    private class DoctorsPanel extends BasePanel {
        private final DoctorDAO dao = new DoctorDAO();
        private final JTextField name = new JTextField(15);
        private final JTextField category = new JTextField(15);
        private final JTextField mobile = new JTextField(12);
        private final JTextField registered = new JTextField(today(), 10);

        DoctorsPanel() {
            super(new String[]{"ID", "Name", "Speciality", "Mobile", "Registered"});
            add(formPanel(new String[]{"Name", "Speciality", "Mobile", "Registered"},
                    new Component[]{name, category, mobile, registered}, e -> save(), e -> delete(), e -> clearFields()), BorderLayout.SOUTH);
            table.getSelectionModel().addListSelectionListener(e -> loadSelectedDoctor());
            refresh();
        }

        void refresh() {
            try {
                tableModel.setRowCount(0);
                for (DoctorRecord d : dao.findAll(search.getText().trim())) {
                    tableModel.addRow(new Object[]{d.getId(), d.getName(), d.getCategory(), d.getMobile(), d.getRegisteredDate()});
                }
            } catch (Exception ex) {
                error(ex);
            }
        }

        private void save() {
            try {
                requireText(name, "Doctor name");
                requireMobile(mobile);
                dao.save(new DoctorRecord(selectedOrZero(), name.getText().trim(), category.getText().trim(),
                        mobile.getText().trim(), sqlDate(registered.getText())));
                clearFields();
                refresh();
            } catch (Exception ex) {
                error(ex);
            }
        }

        private void delete() {
            int id = selectedId();
            if (id > 0 && confirmDelete()) {
                try {
                    dao.delete(id);
                    clearFields();
                    refresh();
                } catch (Exception ex) {
                    error(ex);
                }
            }
        }

        private int selectedOrZero() {
            int row = table.getSelectedRow();
            return row == -1 ? 0 : Integer.parseInt(table.getValueAt(row, 0).toString());
        }

        private void loadSelectedDoctor() {
            int row = table.getSelectedRow();
            if (row == -1) {
                return;
            }
            name.setText(table.getValueAt(row, 1).toString());
            category.setText(table.getValueAt(row, 2).toString());
            mobile.setText(table.getValueAt(row, 3).toString());
            registered.setText(table.getValueAt(row, 4).toString());
        }

        private void clearFields() {
            clear(name, category, mobile);
            registered.setText(today());
            table.clearSelection();
        }
    }

    private class MedicinesPanel extends BasePanel {
        private final MedicineDAO dao = new MedicineDAO();
        private final JTextField name = new JTextField(15);
        private final JTextField quantity = new JTextField(8);
        private final JTextField price = new JTextField(8);
        private final JTextField expiry = new JTextField(today(), 10);
        private final JTextField manufacture = new JTextField(today(), 10);

        MedicinesPanel() {
            super(new String[]{"ID", "Name", "Qty", "Price", "Expiry", "Manufactured"});
            add(formPanel(new String[]{"Name", "Qty", "Price", "Expiry", "Manufactured"},
                    new Component[]{name, quantity, price, expiry, manufacture}, e -> save(), e -> delete(), e -> clearFields()), BorderLayout.SOUTH);
            table.getSelectionModel().addListSelectionListener(e -> loadSelectedMedicine());
            refresh();
        }

        void refresh() {
            try {
                tableModel.setRowCount(0);
                for (MedicineRecord m : dao.findAll(search.getText().trim())) {
                    tableModel.addRow(new Object[]{m.getId(), m.getName(), m.getQuantity(), m.getPrice(), m.getExpiryDate(), m.getManufactureDate()});
                }
            } catch (Exception ex) {
                error(ex);
            }
        }

        private void save() {
            try {
                requireText(name, "Medicine name");
                int qty = positiveInt(quantity.getText(), "Quantity");
                double unitPrice = positiveDouble(price.getText(), "Price");
                dao.save(new MedicineRecord(selectedOrZero(), name.getText().trim(), qty, unitPrice,
                        expiry.getText().trim(), manufacture.getText().trim()));
                clearFields();
                refresh();
            } catch (Exception ex) {
                error(ex);
            }
        }

        private void delete() {
            int id = selectedId();
            if (id > 0 && confirmDelete()) {
                try {
                    dao.delete(id);
                    clearFields();
                    refresh();
                } catch (Exception ex) {
                    error(ex);
                }
            }
        }

        private int selectedOrZero() {
            int row = table.getSelectedRow();
            return row == -1 ? 0 : Integer.parseInt(table.getValueAt(row, 0).toString());
        }

        private void loadSelectedMedicine() {
            int row = table.getSelectedRow();
            if (row == -1) {
                return;
            }
            name.setText(table.getValueAt(row, 1).toString());
            quantity.setText(table.getValueAt(row, 2).toString());
            price.setText(table.getValueAt(row, 3).toString());
            expiry.setText(table.getValueAt(row, 4).toString());
            manufacture.setText(table.getValueAt(row, 5).toString());
        }

        private void clearFields() {
            clear(name, quantity, price);
            expiry.setText(today());
            manufacture.setText(today());
            table.clearSelection();
        }
    }

    private class AppointmentsPanel extends BasePanel {
        private final AppointmentDAO dao = new AppointmentDAO();
        private final JComboBox<Item> patient = new JComboBox<Item>();
        private final JComboBox<Item> doctor = new JComboBox<Item>();
        private final JTextField date = new JTextField(today(), 10);
        private final JTextField time = new JTextField("09:00", 8);
        private final JComboBox<String> status = new JComboBox<String>(new String[]{"Scheduled", "Completed", "Cancelled"});
        private final JTextField notes = new JTextField(18);

        AppointmentsPanel() {
            super(new String[]{"ID", "Patient", "Doctor", "Date", "Time", "Status", "Notes", "Patient ID", "Doctor ID"});
            add(formPanel(new String[]{"Patient", "Doctor", "Date", "Time", "Status", "Notes"},
                    new Component[]{patient, doctor, date, time, status, notes}, e -> save(), e -> delete(), e -> clearFields()), BorderLayout.SOUTH);
            table.getColumnModel().getColumn(7).setMinWidth(0);
            table.getColumnModel().getColumn(7).setMaxWidth(0);
            table.getColumnModel().getColumn(8).setMinWidth(0);
            table.getColumnModel().getColumn(8).setMaxWidth(0);
            table.getSelectionModel().addListSelectionListener(e -> loadSelectedAppointment());
            refresh();
        }

        void refresh() {
            try {
                loadCombos(patient, doctor);
                tableModel.setRowCount(0);
                for (AppointmentRecord a : dao.findAll(search.getText().trim())) {
                    tableModel.addRow(new Object[]{a.getId(), a.getPatientName(), a.getDoctorName(), a.getAppointmentDate(),
                        a.getAppointmentTime(), a.getStatus(), a.getNotes(), a.getPatientId(), a.getDoctorId()});
                }
            } catch (Exception ex) {
                error(ex);
            }
        }

        private void save() {
            try {
                requireSelection(patient, "patient");
                requireSelection(doctor, "doctor");
                dao.save(new AppointmentRecord(selectedOrZero(), selectedItem(patient).id, selectedItem(doctor).id,
                        sqlDate(date.getText()), time.getText().trim(), status.getSelectedItem().toString(),
                        notes.getText().trim(), "", ""));
                clearFields();
                refresh();
            } catch (Exception ex) {
                error(ex);
            }
        }

        private void delete() {
            int id = selectedId();
            if (id > 0 && confirmDelete()) {
                try {
                    dao.delete(id);
                    clearFields();
                    refresh();
                } catch (Exception ex) {
                    error(ex);
                }
            }
        }

        private int selectedOrZero() {
            int row = table.getSelectedRow();
            return row == -1 ? 0 : Integer.parseInt(table.getValueAt(row, 0).toString());
        }

        private void clearFields() {
            date.setText(today());
            time.setText("09:00");
            notes.setText("");
            table.clearSelection();
        }

        private void loadSelectedAppointment() {
            int row = table.getSelectedRow();
            if (row == -1) {
                return;
            }
            selectById(patient, Integer.parseInt(table.getValueAt(row, 7).toString()));
            selectById(doctor, Integer.parseInt(table.getValueAt(row, 8).toString()));
            date.setText(table.getValueAt(row, 3).toString());
            time.setText(table.getValueAt(row, 4).toString());
            status.setSelectedItem(table.getValueAt(row, 5).toString());
            notes.setText(table.getValueAt(row, 6) == null ? "" : table.getValueAt(row, 6).toString());
        }
    }

    private class PrescriptionsPanel extends BasePanel {
        private final PrescriptionDAO dao = new PrescriptionDAO();
        private final JComboBox<Item> patient = new JComboBox<Item>();
        private final JComboBox<Item> doctor = new JComboBox<Item>();
        private final JComboBox<Item> medicine = new JComboBox<Item>();
        private final JTextField dosage = new JTextField(12);
        private final JTextField instructions = new JTextField(20);
        private final JTextField date = new JTextField(today(), 10);

        PrescriptionsPanel() {
            super(new String[]{"ID", "Patient", "Doctor", "Medicine", "Dosage", "Instructions", "Date", "Patient ID", "Doctor ID", "Medicine ID"});
            add(formPanel(new String[]{"Patient", "Doctor", "Medicine", "Dosage", "Instructions", "Date"},
                    new Component[]{patient, doctor, medicine, dosage, instructions, date}, e -> save(), e -> delete(), e -> clearFields()), BorderLayout.SOUTH);
            for (int i = 7; i <= 9; i++) {
                table.getColumnModel().getColumn(i).setMinWidth(0);
                table.getColumnModel().getColumn(i).setMaxWidth(0);
            }
            table.getSelectionModel().addListSelectionListener(e -> loadSelectedPrescription());
            refresh();
        }

        void refresh() {
            try {
                loadCombos(patient, doctor);
                loadMedicines(medicine);
                tableModel.setRowCount(0);
                for (PrescriptionRecord p : dao.findAll(search.getText().trim())) {
                    tableModel.addRow(new Object[]{p.getId(), p.getPatientName(), p.getDoctorName(), p.getMedicineName(),
                        p.getDosage(), p.getInstructions(), p.getPrescribedDate(), p.getPatientId(), p.getDoctorId(), p.getMedicineId()});
                }
            } catch (Exception ex) {
                error(ex);
            }
        }

        private void save() {
            try {
                requireSelection(patient, "patient");
                requireSelection(doctor, "doctor");
                requireSelection(medicine, "medicine");
                requireText(dosage, "Dosage");
                dao.save(new PrescriptionRecord(selectedOrZero(), selectedItem(patient).id, selectedItem(doctor).id,
                        selectedItem(medicine).id, dosage.getText().trim(), instructions.getText().trim(),
                        sqlDate(date.getText()), "", "", ""));
                clearFields();
                refresh();
            } catch (Exception ex) {
                error(ex);
            }
        }

        private void delete() {
            int id = selectedId();
            if (id > 0 && confirmDelete()) {
                try {
                    dao.delete(id);
                    clearFields();
                    refresh();
                } catch (Exception ex) {
                    error(ex);
                }
            }
        }

        private int selectedOrZero() {
            int row = table.getSelectedRow();
            return row == -1 ? 0 : Integer.parseInt(table.getValueAt(row, 0).toString());
        }

        private void clearFields() {
            clear(dosage, instructions);
            date.setText(today());
            table.clearSelection();
        }

        private void loadSelectedPrescription() {
            int row = table.getSelectedRow();
            if (row == -1) {
                return;
            }
            selectById(patient, Integer.parseInt(table.getValueAt(row, 7).toString()));
            selectById(doctor, Integer.parseInt(table.getValueAt(row, 8).toString()));
            selectById(medicine, Integer.parseInt(table.getValueAt(row, 9).toString()));
            dosage.setText(table.getValueAt(row, 4).toString());
            instructions.setText(table.getValueAt(row, 5) == null ? "" : table.getValueAt(row, 5).toString());
            date.setText(table.getValueAt(row, 6).toString());
        }
    }

    private class StockAlertsPanel extends BasePanel {
        StockAlertsPanel() {
            super(new String[]{"ID", "Medicine", "Qty", "Price", "Expiry", "Manufactured"});
            refresh();
        }

        void refresh() {
            try {
                tableModel.setRowCount(0);
                for (MedicineRecord m : new MedicineDAO().findAll(search.getText().trim())) {
                    if (m.getQuantity() <= 10) {
                        tableModel.addRow(new Object[]{m.getId(), m.getName(), m.getQuantity(), m.getPrice(), m.getExpiryDate(), m.getManufactureDate()});
                    }
                }
            } catch (Exception ex) {
                error(ex);
            }
        }
    }

    private JPanel formPanel(String[] labels, Component[] fields, java.awt.event.ActionListener save,
            java.awt.event.ActionListener delete, java.awt.event.ActionListener clear) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(225, 230, 235)),
                BorderFactory.createEmptyBorder(14, 0, 0, 0)));
        GridBagConstraints gbc = formConstraints();
        for (int i = 0; i < labels.length; i++) {
            addRow(panel, gbc, labels[i], fields[i]);
        }
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton saveButton = primaryButton("Save");
        JButton deleteButton = dangerButton("Delete");
        JButton clearButton = secondaryButton("Clear");
        saveButton.addActionListener(save);
        deleteButton.addActionListener(delete);
        clearButton.addActionListener(clear);
        buttons.add(clearButton);
        buttons.add(deleteButton);
        buttons.add(saveButton);
        gbc.gridx = 1;
        gbc.gridy++;
        panel.add(buttons, gbc);
        return panel;
    }

    private void loadCombos(JComboBox<Item> patientBox, JComboBox<Item> doctorBox) throws Exception {
        patientBox.removeAllItems();
        doctorBox.removeAllItems();
        for (PatientRecord p : new PatientDAO().findAll("")) {
            patientBox.addItem(new Item(p.getId(), p.getName()));
        }
        for (DoctorRecord d : new DoctorDAO().findAll("")) {
            doctorBox.addItem(new Item(d.getId(), d.getName()));
        }
    }

    private void loadMedicines(JComboBox<Item> medicineBox) throws Exception {
        medicineBox.removeAllItems();
        for (MedicineRecord m : new MedicineDAO().findAll("")) {
            medicineBox.addItem(new Item(m.getId(), m.getName()));
        }
    }

    private GridBagConstraints formConstraints() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        return gbc;
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, String label, Component field) {
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(field, gbc);
    }

    private JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(new Color(28, 115, 232));
        button.setForeground(Color.WHITE);
        return button;
    }

    private JButton secondaryButton(String text) {
        return new JButton(text);
    }

    private JButton dangerButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(new Color(210, 70, 70));
        button.setForeground(Color.WHITE);
        return button;
    }

    private JButton ghostButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(new Color(55, 72, 92));
        button.setForeground(Color.WHITE);
        return button;
    }

    private Date sqlDate(String text) {
        return Date.valueOf(text.trim());
    }

    private String today() {
        return new Date(System.currentTimeMillis()).toString();
    }

    private void requireText(JTextField field, String label) {
        if (field.getText().trim().isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }
    }

    private void requireMobile(JTextField field) {
        String mobile = field.getText().trim();
        if (!mobile.matches("[0-9+ -]{7,15}")) {
            throw new IllegalArgumentException("Enter a valid mobile number.");
        }
    }

    private void requireSelection(JComboBox<Item> box, String label) {
        if (box.getSelectedItem() == null) {
            throw new IllegalArgumentException("Select a " + label + " first.");
        }
    }

    private int positiveInt(String text, String label) {
        int value = Integer.parseInt(text.trim());
        if (value < 0) {
            throw new IllegalArgumentException(label + " cannot be negative.");
        }
        return value;
    }

    private double positiveDouble(String text, String label) {
        double value = Double.parseDouble(text.trim());
        if (value < 0) {
            throw new IllegalArgumentException(label + " cannot be negative.");
        }
        return value;
    }

    private Item selectedItem(JComboBox<Item> box) {
        return (Item) box.getSelectedItem();
    }

    private void selectById(JComboBox<Item> box, int id) {
        for (int i = 0; i < box.getItemCount(); i++) {
            if (box.getItemAt(i).id == id) {
                box.setSelectedIndex(i);
                return;
            }
        }
    }

    private void clear(JTextField... fields) {
        for (JTextField field : fields) {
            field.setText("");
        }
    }

    private boolean confirmDelete() {
        return JOptionPane.showConfirmDialog(this, "Delete selected record?", "Confirm delete",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "MedCore", JOptionPane.WARNING_MESSAGE);
    }

    private void error(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "MedCore error", JOptionPane.ERROR_MESSAGE);
    }

    private static class Item {
        final int id;
        final String name;

        Item(int id, String name) {
            this.id = id;
            this.name = name;
        }

        public String toString() {
            return name + " #" + id;
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new MedCoreApp().setVisible(true));
    }
}
