package petlicensing;

import java.sql.*;
import java.util.Hashtable;
import java.util.Map;

public class LicenseCache {
    public static Hashtable<String, String> infoTable = new Hashtable<>();
    public static Hashtable<String, Boolean> validTable = new Hashtable<>();

    public static void loadFromDatabase() {
        infoTable.clear();
        validTable.clear();
        String sql = "SELECT l.license_no, l.status AS lic_status, l.expiry_date, "
                + "d.dog_name, d.breed, o.name AS owner_name, o.phone, "
                + "COALESCE(v.vaccine_name, 'None') AS vacc_name, "
                + "COALESCE(v.status, 'Pending') AS vacc_status "
                + "FROM license l "
                + "JOIN dog d ON l.dog_id = d.dog_id "
                + "JOIN owner o ON d.owner_id = o.owner_id "
                + "LEFT JOIN vaccination v ON d.dog_id = v.dog_id "
                + "ORDER BY v.vacc_date ASC";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                String licNo = rs.getString("license_no").toUpperCase();
                String licStatus = rs.getString("lic_status");
                String vaccStatus = rs.getString("vacc_status");

                boolean isValid = licStatus.equalsIgnoreCase("Active")
                        && vaccStatus.equalsIgnoreCase("Completed");

                String details = "License: " + licNo
                        + " | Status: " + licStatus + " (Exp: " + rs.getString("expiry_date") + ")"
                        + " | Dog: " + rs.getString("dog_name") + " (" + rs.getString("breed") + ")"
                        + " | Owner: " + rs.getString("owner_name") + " (" + rs.getString("phone") + ")"
                        + " | Vaccine: " + rs.getString("vacc_name") + " [" + vaccStatus + "]";

                infoTable.put(licNo, details);
                validTable.put(licNo, isValid);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String lookup(String licenseNo) {
        String key = licenseNo.trim().toUpperCase();
        return infoTable.getOrDefault(key, "NOT FOUND in Hashtable: " + key);
    }

    public static boolean isValid(String licenseNo) {
        String key = licenseNo.trim().toUpperCase();
        return validTable.getOrDefault(key, false);
    }

    public static String dumpHashtable() {
        StringBuilder sb = new StringBuilder("=== HASHTABLE CONTENTS (Key => Value) ===\n");
        for (Map.Entry<String, String> entry : infoTable.entrySet()) {
            sb.append("[").append(entry.getKey()).append("] => ").append(entry.getValue()).append("\n");
        }
        return sb.toString();
    }
}