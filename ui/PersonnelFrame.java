package ui;

import dao.PersonnelDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import models.Personnel;

public class PersonnelFrame extends JFrame {
    private final PersonnelDAO dao = new PersonnelDAO();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[] {"ID", "Employee #", "Name", "Department", "Position", "Status"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private final Map<String, JTextField> fields = new LinkedHashMap<>();

    public PersonnelFrame() {
        super("Human Resource Information System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 720);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridLayout(0, 4, 8, 6));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        addField(form, "Employee #");
        fields.get("Employee #").setEnabled(false);
        addField(form, "First Name");
        addField(form, "Middle Name");
        addField(form, "Last Name");
        addField(form, "Suffix");
        addField(form, "Prefix");
        addField(form, "Sex");
        addField(form, "Birth Date (YYYY-MM-DD)");
        addField(form, "Civil Status");
        addField(form, "Email");
        addField(form, "Primary Number");
        addField(form, "Secondary Number");
        addField(form, "Address 1");
        addField(form, "Address 2");
        addField(form, "City/Municipality");
        addField(form, "Position");
        addField(form, "Department");
        addField(form, "Hire Date (YYYY-MM-DD)");
        addField(form, "Employment Status");
        addField(form, "SSS");
        addField(form, "TIN");
        addField(form, "PhilHealth");
        addField(form, "Pag-IBIG");
        addField(form, "Government ID");
        addField(form, "Emergency Name");
        addField(form, "Emergency Relationship");
        addField(form, "Emergency Number");
        addField(form, "Last Active Date");
        addField(form, "Notes");

        JPanel south = new JPanel(new BorderLayout());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Add");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Remove");
        JButton clear = new JButton("Clear");
        JButton refresh = new JButton("Refresh");
        buttons.add(add); buttons.add(update); buttons.add(delete); buttons.add(clear); buttons.add(refresh);
        south.add(buttons, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane tablePane = new JScrollPane(table);
        tablePane.setBorder(BorderFactory.createTitledBorder("Personnel Records"));

        add(form, BorderLayout.NORTH);
        south.add(tablePane, BorderLayout.CENTER);
        add(south, BorderLayout.CENTER);

        add.addActionListener(e -> addPersonnel());
        update.addActionListener(e -> updatePersonnel());
        delete.addActionListener(e -> deletePersonnel());
        clear.addActionListener(e -> clearForm());
        refresh.addActionListener(e -> refreshTable());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedPersonnel();
        });

        refreshTable();
        setNextEmployeeNumber();
    }

    private void addField(JPanel panel, String label) {
        JPanel item = new JPanel(new BorderLayout(3, 3));
        item.add(new JLabel(label), BorderLayout.NORTH);
        JTextField field = new JTextField();
        fields.put(label, field);
        item.add(field, BorderLayout.CENTER);
        panel.add(item);
    }

    private String get(String label) { return fields.get(label).getText().trim(); }

    private void clearForm() {
        fields.values().forEach(field -> field.setText(""));
        table.clearSelection();
        setNextEmployeeNumber();
    }

    private void setNextEmployeeNumber() {
        try {
            fields.get("Employee #").setText(dao.getNextEmployeeNumber());
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    private Personnel buildPersonnel() {
        if (get("First Name").isEmpty() || get("Last Name").isEmpty()) {
            throw new IllegalArgumentException("First Name and Last Name are required.");
        }
        return new Personnel(
                get("First Name"), get("Last Name"), get("Middle Name"), get("Suffix"), get("Prefix"),
                get("Sex"), parseDate(get("Birth Date (YYYY-MM-DD)"), "Birth Date", true), get("Civil Status"),
                get("Email"), get("Primary Number"), get("Secondary Number"), get("Address 1"),
                get("Address 2"), get("City/Municipality"),
                get("Employee #"), get("Position"), get("Department"),
                parseDate(get("Hire Date (YYYY-MM-DD)"), "Hire Date", true), get("Employment Status"),
                get("SSS"), get("TIN"), get("PhilHealth"), get("Pag-IBIG"), get("Government ID"),
                get("Emergency Name"), get("Emergency Relationship"), get("Emergency Number"),
                true, parseDate(get("Last Active Date"), "Last Active Date", false), get("Notes"));
    }

    private LocalDate parseDate(String text, String label, boolean required) {
        if (text.isEmpty()) {
            if (required) throw new IllegalArgumentException(label + " is required.");
            return null;
        }
        try { return LocalDate.parse(text); }
        catch (Exception ex) { throw new IllegalArgumentException(label + " must use YYYY-MM-DD format."); }
    }

    private void addPersonnel() {
        try {
            Personnel personnel = buildPersonnel();
            if (dao.insert(personnel)) {
                JOptionPane.showMessageDialog(this, "Personnel record added.");
                clearForm(); refreshTable();
            }
        } catch (Exception ex) { showError(ex); }
    }

    private void updatePersonnel() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a record to update."); return; }
        try {
            Personnel personnel = buildPersonnel();
            personnel.setId((Integer) tableModel.getValueAt(row, 0));
            if (dao.update(personnel)) {
                JOptionPane.showMessageDialog(this, "Personnel record updated.");
                refreshTable();
            }
        } catch (Exception ex) { showError(ex); }
    }

    private void deletePersonnel() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a record to delete."); return; }
        int id = (Integer) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this personnel record?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            if (dao.delete(id)) {
                JOptionPane.showMessageDialog(this, "Personnel record deleted.");
                clearForm(); refreshTable();
            }
        } catch (SQLException ex) { showError(ex); }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        try {
            for (Personnel p : dao.getAll()) {
                tableModel.addRow(new Object[] {p.getId(), p.getEmployeeNumber(), p.getFullName(),
                        p.getDepartment(), p.getPosition(), p.getIsActive() ? "Active" : "Inactive"});
            }
        } catch (SQLException ex) { showError(ex); }
    }

    private void loadSelectedPersonnel() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        try {
            Personnel p = dao.getByEmployeeNumber((String) tableModel.getValueAt(row, 1));
            if (p == null) return;
            fields.get("Employee #").setText(p.getEmployeeNumber());
            fields.get("First Name").setText(p.getFirstName());
            fields.get("Middle Name").setText(p.getMiddleName());
            fields.get("Last Name").setText(p.getLastName());
            fields.get("Suffix").setText(p.getSuffix());
            fields.get("Prefix").setText(p.getPrefix());
            fields.get("Sex").setText(p.getSex());
            fields.get("Birth Date (YYYY-MM-DD)").setText(p.getBirthDate().toString());
            fields.get("Civil Status").setText(p.getCivilStatus());
            fields.get("Email").setText(p.getEmail());
            fields.get("Primary Number").setText(p.getPrimaryContactNumber());
            fields.get("Secondary Number").setText(p.getSecondaryContactNumber());
            fields.get("Address 1").setText(p.getAddress1());
            fields.get("Address 2").setText(p.getAddress2());
            fields.get("City/Municipality").setText(p.getCityMunicipality());
            fields.get("Position").setText(p.getPosition());
            fields.get("Department").setText(p.getDepartment());
            fields.get("Hire Date (YYYY-MM-DD)").setText(p.getHireDate().toString());
            fields.get("Employment Status").setText(p.getEmploymentStatus());
            fields.get("SSS").setText(p.getSssNumber());
            fields.get("TIN").setText(p.getTinNumber());
            fields.get("PhilHealth").setText(p.getPhilHealthNumber());
            fields.get("Pag-IBIG").setText(p.getPagibigNumber());
            fields.get("Government ID").setText(p.getGovernmentIdNumber());
            fields.get("Emergency Name").setText(p.getEmergencyContactName());
            fields.get("Emergency Relationship").setText(p.getEmergencyContactRelationship());
            fields.get("Emergency Number").setText(p.getEmergencyContactNumber());
            fields.get("Last Active Date").setText(p.getLastActiveDate() == null ? "" : p.getLastActiveDate().toString());
            fields.get("Notes").setText(p.getNotes());
        } catch (SQLException ex) { showError(ex); }
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "HRIS Error", JOptionPane.ERROR_MESSAGE);
    }
}
