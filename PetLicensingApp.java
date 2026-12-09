package petlicensing;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class PetLicensingApp extends JFrame {
    private DefaultTableModel ownerModel, dogModel, vaccModel, licModel;
    private JTextArea espLogArea;

    public PetLicensingApp() {
        setTitle("Pet Dog Licensing System - Swing + JDBC + Hashtable + ESP32");
        setSize(920, 580);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("1. Owner", createOwnerPanel());
        tabs.addTab("2. Dog", createDogPanel());
        tabs.addTab("3. Vaccination", createVaccinationPanel());
        tabs.addTab("4. License", createLicensePanel());
        tabs.addTab("5. ESP32 & Hashtable", createEspPanel());
        add(tabs);

        refreshAll();
        new ESP32Server(5000, msg -> espLogArea.append(msg)).start();
    }

    private void refreshAll() {
        loadTable("SELECT * FROM owner", ownerModel);
        loadTable("SELECT * FROM dog", dogModel);
        loadTable("SELECT * FROM vaccination", vaccModel);
        loadTable("SELECT * FROM license", licModel);
        LicenseCache.loadFromDatabase();
    }

    private void loadTable(String sql, DefaultTableModel model) {
        model.setRowCount(0);
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            int cols = rs.getMetaData().getColumnCount();
            while (rs.next()) {
                Object[] row = new Object[cols];
                for (int i = 0; i < cols; i++) row[i] = rs.getObject(i + 1);
                model.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "DB Error: " + e.getMessage());
        }
    }

    private JPanel createOwnerPanel() {
        JPanel p = new JPanel(new BorderLayout());
        JPanel form = new JPanel(new GridLayout(2, 4, 5, 5));
        JTextField nameF = new JTextField(), phoneF = new JTextField(), addrF = new JTextField();
        JButton addBtn = new JButton("Add Owner");

        form.add(new JLabel("Name:")); form.add(nameF);
        form.add(new JLabel("Phone:")); form.add(phoneF);
        form.add(new JLabel("Address:")); form.add(addrF);
        form.add(new JLabel("")); form.add(addBtn);

        ownerModel = new DefaultTableModel(new String[]{"Owner ID", "Name", "Phone", "Address"}, 0);
        addBtn.addActionListener(e -> {
            executeUpdate("INSERT INTO owner(name, phone, address) VALUES(?,?,?)",
                    nameF.getText(), phoneF.getText(), addrF.getText());
            nameF.setText(""); phoneF.setText(""); addrF.setText("");
        });

        p.add(form, BorderLayout.NORTH);
        p.add(new JScrollPane(new JTable(ownerModel)), BorderLayout.CENTER);
        return p;
    }

    private JPanel createDogPanel() {
        JPanel p = new JPanel(new BorderLayout());
        JPanel form = new JPanel(new GridLayout(2, 5, 5, 5));
        JTextField ownerIdF = new JTextField(), nameF = new JTextField(),
                   breedF = new JTextField(), ageF = new JTextField();
        JButton addBtn = new JButton("Add Dog");

        form.add(new JLabel("Owner ID:")); form.add(ownerIdF);
        form.add(new JLabel("Dog Name:")); form.add(nameF);
        form.add(new JLabel("Breed:")); form.add(breedF);
        form.add(new JLabel("Age:")); form.add(ageF);
        form.add(addBtn);

        dogModel = new DefaultTableModel(new String[]{"Dog ID", "Owner ID", "Dog Name", "Breed", "Age"}, 0);
        addBtn.addActionListener(e -> {
            try {
                executeUpdate("INSERT INTO dog(owner_id, dog_name, breed, age) VALUES(?,?,?,?)",
                        Integer.parseInt(ownerIdF.getText().trim()), nameF.getText(),
                        breedF.getText(), Integer.parseInt(ageF.getText().trim()));
                ownerIdF.setText(""); nameF.setText(""); breedF.setText(""); ageF.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Owner ID and Age must be numbers!");
            }
        });

        p.add(form, BorderLayout.NORTH);
        p.add(new JScrollPane(new JTable(dogModel)), BorderLayout.CENTER);
        return p;
    }

    private JPanel createVaccinationPanel() {
        JPanel p = new JPanel(new BorderLayout());
        JPanel form = new JPanel(new GridLayout(2, 5, 5, 5));
        JTextField dogIdF = new JTextField(), vaccF = new JTextField("Rabies"),
                   dateF = new JTextField("2026-12-08");
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"Completed", "Expired"});
        JButton addBtn = new JButton("Add Vaccine");

        form.add(new JLabel("Dog ID:")); form.add(dogIdF);
        form.add(new JLabel("Vaccine:")); form.add(vaccF);
        form.add(new JLabel("Date (YYYY-MM-DD):")); form.add(dateF);
        form.add(new JLabel("Status:")); form.add(statusBox);
        form.add(addBtn);

        vaccModel = new DefaultTableModel(new String[]{"Vacc ID", "Dog ID", "Vaccine", "Date", "Status"}, 0);
        addBtn.addActionListener(e -> {
            try {
                executeUpdate("INSERT INTO vaccination(dog_id, vaccine_name, vacc_date, status) VALUES(?,?,?,?)",
                        Integer.parseInt(dogIdF.getText().trim()), vaccF.getText(),
                        dateF.getText(), statusBox.getSelectedItem().toString());
                dogIdF.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Dog ID must be a number!");
            }
        });

        p.add(form, BorderLayout.NORTH);
        p.add(new JScrollPane(new JTable(vaccModel)), BorderLayout.CENTER);
        return p;
    }

    private JPanel createLicensePanel() {
        JPanel p = new JPanel(new BorderLayout());
        JPanel form = new JPanel(new GridLayout(2, 6, 5, 5));
        JTextField licNoF = new JTextField("LIC103"), dogIdF = new JTextField(),
                   issueF = new JTextField("2026-12-08"), expF = new JTextField("2027-12-08");
        JComboBox<String> statusBox = new JComboBox<>(new String[]{"Active", "Expired"});
        JButton addBtn = new JButton("Issue License");

        form.add(new JLabel("License No:")); form.add(licNoF);
        form.add(new JLabel("Dog ID:")); form.add(dogIdF);
        form.add(new JLabel("Issue Date:")); form.add(issueF);
        form.add(new JLabel("Expiry Date:")); form.add(expF);
        form.add(new JLabel("Status:")); form.add(statusBox);
        form.add(addBtn);

        licModel = new DefaultTableModel(new String[]{"License No", "Dog ID", "Issue Date", "Expiry Date", "Status"}, 0);
        addBtn.addActionListener(e -> {
            try {
                executeUpdate("INSERT INTO license(license_no, dog_id, issue_date, expiry_date, status) VALUES(?,?,?,?,?)",
                        licNoF.getText().trim().toUpperCase(), Integer.parseInt(dogIdF.getText().trim()),
                        issueF.getText(), expF.getText(), statusBox.getSelectedItem().toString());
                licNoF.setText(""); dogIdF.setText("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Dog ID must be a number!");
            }
        });

        p.add(form, BorderLayout.NORTH);
        p.add(new JScrollPane(new JTable(licModel)), BorderLayout.CENTER);
        return p;
    }

    private JPanel createEspPanel() {
        JPanel p = new JPanel(new BorderLayout());
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField searchF = new JTextField(12);
        JButton searchBtn = new JButton("Hashtable Lookup O(1)");
        JButton dumpBtn = new JButton("Show All Hashtable Data");
        JButton clearBtn = new JButton("Clear Log");

        espLogArea = new JTextArea();
        espLogArea.setEditable(false);
        espLogArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        searchBtn.addActionListener(e ->
            espLogArea.append("[MANUAL HASHTABLE SEARCH] " + LicenseCache.lookup(searchF.getText()) + "\n\n"));
        dumpBtn.addActionListener(e -> espLogArea.append(LicenseCache.dumpHashtable() + "\n"));
        clearBtn.addActionListener(e -> espLogArea.setText(""));

        top.add(new JLabel("License No:"));
        top.add(searchF);
        top.add(searchBtn);
        top.add(dumpBtn);
        top.add(clearBtn);

        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(espLogArea), BorderLayout.CENTER);
        return p;
    }

    private void executeUpdate(String sql, Object... params) {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            ps.executeUpdate();
            refreshAll();
            JOptionPane.showMessageDialog(this, "Saved & Hashtable Updated!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PetLicensingApp().setVisible(true));
    }
}