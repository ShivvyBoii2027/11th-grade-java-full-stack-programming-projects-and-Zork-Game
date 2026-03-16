/*
 *  Shivank Gudupally
 * 2026-01-22
 * Period 6
 * Section9
 */
package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.UUID;
import org.mindrot.jbcrypt.BCrypt;

public class DBManager {

    private static Connection connection;
    private static String currentUser = null;
    private static String currentUserRole = null;

    private DBManager() {}

    private static final String DB_URL = "jdbc:mysql://localhost:3306/medical_lab";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Shivank123"; //NOSONAR

    /* ---------- CONNECTION MANAGEMENT ---------- */
    public static boolean connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            createTables();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void disconnect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
            connection = null;
            currentUser = null;
            currentUserRole = null;
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    private static Connection getConnection() throws SQLException {
        if (!isConnected()) {
            throw new SQLException("Database not connected. Please connect first.");
        }
        return connection;
    }

    /* ---------- TABLE CREATION ---------- */
    private static void createTables() throws SQLException {
        try (Statement st = connection.createStatement()) {
            // Users table
            st.execute("""
                CREATE TABLE IF NOT EXISTS users (
                    user_id INT AUTO_INCREMENT PRIMARY KEY,
                    username VARCHAR(50) UNIQUE NOT NULL,
                    password VARCHAR(255) NOT NULL,
                    email VARCHAR(100) NOT NULL UNIQUE,
                    phone VARCHAR(20),
                    role ENUM('ADMIN', 'DOCTOR', 'PATIENT', 'TECHNICIAN', 'RECEPTIONIST') NOT NULL,
                    is_active BOOLEAN DEFAULT TRUE,
                    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    last_login TIMESTAMP NULL,
                    INDEX idx_username (username),
                    INDEX idx_email (email),
                    INDEX idx_role (role)
                )
            """);

            // Patients table (without created_by)
            st.execute("""
                CREATE TABLE IF NOT EXISTS patients (
                    patient_id INT AUTO_INCREMENT PRIMARY KEY,
                    first_name VARCHAR(50) NOT NULL,
                    middle_name VARCHAR(50),
                    last_name VARCHAR(50) NOT NULL,
                    gender VARCHAR(20) NOT NULL,
                    age INT,
                    phone VARCHAR(20),
                    email VARCHAR(100),
                    address TEXT,
                    blood_group VARCHAR(5),
                    allergies TEXT,
                    emergency_contact VARCHAR(20),
                    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    INDEX idx_patient_name (first_name, last_name),
                    INDEX idx_patient_email (email)
                )
            """);

            // Doctors table (without created_by)
            st.execute("""
                CREATE TABLE IF NOT EXISTS doctors (
                    doctor_id INT AUTO_INCREMENT PRIMARY KEY,
                    first_name VARCHAR(50) NOT NULL,
                    middle_name VARCHAR(50),
                    last_name VARCHAR(50) NOT NULL,
                    specialization VARCHAR(100) NOT NULL,
                    license_number VARCHAR(50) UNIQUE,
                    qualification TEXT,
                    experience_years INT,
                    department VARCHAR(100),
                    consultation_fee DECIMAL(10,2),
                    email VARCHAR(100),
                    phone VARCHAR(20),
                    available_days VARCHAR(100),
                    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    INDEX idx_doctor_name (first_name, last_name),
                    INDEX idx_doctor_email (email)
                )
            """);

            // Specializations table
            st.execute("""
                CREATE TABLE IF NOT EXISTS specializations (
                    spec_id INT AUTO_INCREMENT PRIMARY KEY,
                    specialization_name VARCHAR(100) UNIQUE NOT NULL,
                    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """);

            // Test Types table
            st.execute("""
                CREATE TABLE IF NOT EXISTS test_types (
                    test_type_id INT AUTO_INCREMENT PRIMARY KEY,
                    test_code VARCHAR(20) UNIQUE NOT NULL,
                    test_name VARCHAR(100) NOT NULL,
                    acronym VARCHAR(10),
                    description TEXT,
                    sample_type VARCHAR(50),
                    normal_range TEXT,
                    preparation_instructions TEXT,
                    turnaround_time VARCHAR(50),
                    cost DECIMAL(10,2),
                    is_active BOOLEAN DEFAULT TRUE,
                    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    INDEX idx_test_code (test_code)
                )
            """);

            // Lab Tests table
            st.execute("""
                CREATE TABLE IF NOT EXISTS lab_tests (
                    test_id VARCHAR(20) PRIMARY KEY,
                    patient_id INT NOT NULL,
                    doctor_id INT,
                    test_type_id INT NOT NULL,
                    urgency_stars INT DEFAULT 3,
                    status ENUM('REQUESTED', 'COLLECTED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED') DEFAULT 'REQUESTED',
                    request_date DATETIME,
                    collection_date DATETIME,
                    completion_date DATETIME,
                    notes TEXT,
                    requested_by VARCHAR(50),
                    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (patient_id) REFERENCES patients(patient_id) ON DELETE CASCADE,
                    FOREIGN KEY (doctor_id) REFERENCES doctors(doctor_id) ON DELETE SET NULL,
                    FOREIGN KEY (test_type_id) REFERENCES test_types(test_type_id),
                    INDEX idx_test_patient (patient_id),
                    INDEX idx_test_status (status)
                )
            """);

            // Test Results table
            st.execute("""
                CREATE TABLE IF NOT EXISTS test_results (
                    result_id INT AUTO_INCREMENT PRIMARY KEY,
                    test_id VARCHAR(20) NOT NULL,
                    result_data TEXT,
                    result_summary VARCHAR(255),
                    performed_by VARCHAR(50),
                    verified_by VARCHAR(50),
                    result_date DATETIME,
                    verification_date DATETIME,
                    notes TEXT,
                    FOREIGN KEY (test_id) REFERENCES lab_tests(test_id) ON DELETE CASCADE,
                    INDEX idx_result_test (test_id)
                )
            """);

            // Password Resets table
            st.execute("""
                CREATE TABLE IF NOT EXISTS password_resets (
                    reset_id INT AUTO_INCREMENT PRIMARY KEY,
                    email VARCHAR(100) NOT NULL,
                    token VARCHAR(100) NOT NULL,
                    expires_at DATETIME NOT NULL,
                    used BOOLEAN DEFAULT FALSE,
                    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    INDEX idx_token (token),
                    INDEX idx_email (email)
                )
            """);

            // User Activity Log
            st.execute("""
                CREATE TABLE IF NOT EXISTS user_activity (
                    activity_id INT AUTO_INCREMENT PRIMARY KEY,
                    username VARCHAR(50),
                    action VARCHAR(255),
                    details TEXT,
                    ip_address VARCHAR(45),
                    activity_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    INDEX idx_username (username),
                    INDEX idx_date (activity_date)
                )
            """);

            // Insert default admin if no users exist
            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users");
            rs.next();
            if (rs.getInt(1) == 0) {
                try (PreparedStatement ps = connection.prepareStatement(
                        "INSERT INTO users (username, password, email, phone, role) VALUES (?, ?, ?, ?, ?)")) {
                    ps.setString(1, "admin");
                    ps.setString(2, BCrypt.hashpw("Admin123!", BCrypt.gensalt()));
                    ps.setString(3, "admin@medlab.com");
                    ps.setString(4, "555-0100");
                    ps.setString(5, "ADMIN");
                    ps.executeUpdate();
                }
            }

            // Insert default specializations if none exist
            rs = st.executeQuery("SELECT COUNT(*) FROM specializations");
            rs.next();
            if (rs.getInt(1) == 0) {
                String[] specializations = {
                    "Cardiology", "Neurology", "Orthopedics", "Pediatrics",
                    "Dermatology", "Oncology", "Radiology", "Surgery",
                    "General Practice", "Emergency Medicine", "Psychiatry",
                    "Anesthesiology", "Gynecology", "Urology", "Ophthalmology",
                    "Endocrinology", "Gastroenterology", "Hematology", "Nephrology",
                    "Pulmonology", "Rheumatology"
                };
                for (String spec : specializations) {
                    try (PreparedStatement ps = connection.prepareStatement(
                            "INSERT INTO specializations (specialization_name) VALUES (?)")) {
                        ps.setString(1, spec);
                        ps.executeUpdate();
                    }
                }
            }

            // Insert default test types if none exist
            rs = st.executeQuery("SELECT COUNT(*) FROM test_types");
            rs.next();
            if (rs.getInt(1) == 0) {
                Object[][] testTypes = {
                    {"CBC", "Complete Blood Count", "CBC", "Blood"},
                    {"BMP", "Basic Metabolic Panel", "BMP", "Blood"},
                    {"LIPID", "Lipid Panel", "LIPID", "Blood"},
                    {"TSH", "Thyroid Stimulating Hormone", "TSH", "Blood"},
                    {"UA", "Urinalysis", "UA", "Urine"},
                    {"XRAY", "X-Ray", "XRAY", "N/A"},
                    {"MRI", "MRI Scan", "MRI", "N/A"},
                    {"CT", "CT Scan", "CT", "N/A"}
                };
                for (Object[] test : testTypes) {
                    try (PreparedStatement ps = connection.prepareStatement(
                            "INSERT INTO test_types (test_code, test_name, acronym, sample_type) VALUES (?, ?, ?, ?)")) {
                        ps.setString(1, (String) test[0]);
                        ps.setString(2, (String) test[1]);
                        ps.setString(3, (String) test[2]);
                        ps.setString(4, (String) test[3]);
                        ps.executeUpdate();
                    }
                }
            }
        }
    }

    /* ---------- USER AUTHENTICATION ---------- */
    public static void setCurrentUser(String username) {
        currentUser = username;
        try {
            ResultSet rs = getUserByUsername(username);
            if (rs.next()) {
                currentUserRole = rs.getString("role");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static String getCurrentUser() { return currentUser; }
    public static String getCurrentUserRole() { return currentUserRole; }
    public static boolean isAdmin() { return "ADMIN".equals(currentUserRole); }

    public static ResultSet loginUser(String username, String password) throws SQLException {
        String sql = "SELECT user_id, username, email, phone, role, is_active FROM users WHERE username = ? AND is_active = TRUE";
        
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String passSql = "SELECT password FROM users WHERE username = ?";
                try (PreparedStatement passPs = getConnection().prepareStatement(passSql)) {
                    passPs.setString(1, username);
                    ResultSet passRs = passPs.executeQuery();
                    if (passRs.next() && BCrypt.checkpw(password, passRs.getString("password"))) {
                        String updateSql = "UPDATE users SET last_login = NOW() WHERE username = ?";
                        try (PreparedStatement updatePs = getConnection().prepareStatement(updateSql)) {
                            updatePs.setString(1, username);
                            updatePs.executeUpdate();
                        }
                        
                        setCurrentUser(username);
                        logActivity(username, "LOGIN", "User logged in");
                        
                        return getUserByUsername(username);
                    }
                }
            }
            return null;
        }
    }

    public static ResultSet getUserByUsername(String username) throws SQLException {
        String sql = "SELECT user_id, username, email, phone, role, is_active, created_date, last_login FROM users WHERE username = ?";
        PreparedStatement ps = getConnection().prepareStatement(sql);
        ps.setString(1, username);
        return ps.executeQuery();
    }

    public static ResultSet getUserByEmail(String email) throws SQLException {
        String sql = "SELECT user_id, username, email, phone, role, is_active FROM users WHERE email = ?";
        PreparedStatement ps = getConnection().prepareStatement(sql);
        ps.setString(1, email);
        return ps.executeQuery();
    }

    public static boolean usernameExists(String username) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    public static boolean emailExists(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    /* ---------- USER MANAGEMENT (ADMIN ONLY) ---------- */
    public static void addUser(String username, String password, String email, String phone, String role) throws SQLException {
        if (!isAdmin()) {
            throw new SQLException("Only administrators can add users");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new SQLException("Email is required");
        }
        if (usernameExists(username)) {
            throw new SQLException("Username already exists");
        }
        if (emailExists(email)) {
            throw new SQLException("Email already registered");
        }

        String sql = "INSERT INTO users (username, password, email, phone, role) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, BCrypt.hashpw(password, BCrypt.gensalt()));
            ps.setString(3, email);
            ps.setString(4, phone);
            ps.setString(5, role.toUpperCase());
            ps.executeUpdate();
            logActivity(currentUser, "ADD_USER", "Added user: " + username + " (" + email + ") with role: " + role);
        }
    }

    public static void updateUser(String username, String email, String phone, String role, boolean isActive) throws SQLException {
        if (!isAdmin()) {
            throw new SQLException("Only administrators can update users");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new SQLException("Email is required");
        }

        String sql = "UPDATE users SET email = ?, phone = ?, role = ?, is_active = ? WHERE username = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, phone);
            ps.setString(3, role.toUpperCase());
            ps.setBoolean(4, isActive);
            ps.setString(5, username);
            ps.executeUpdate();
            logActivity(currentUser, "UPDATE_USER", "Updated user: " + username + " (" + email + ")");
        }
    }

    public static void deleteUser(String username) throws SQLException {
        if (!isAdmin()) {
            throw new SQLException("Only administrators can delete users");
        }
        if (username.equals(currentUser)) {
            throw new SQLException("Cannot delete your own account");
        }

        String sql = "DELETE FROM users WHERE username = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            ps.executeUpdate();
            logActivity(currentUser, "DELETE_USER", "Deleted user: " + username);
        }
    }

    public static ResultSet getAllUsers() throws SQLException {
        if (!isAdmin()) {
            throw new SQLException("Only administrators can view all users");
        }
        String sql = "SELECT user_id, username, email, phone, role, is_active, created_date, last_login FROM users ORDER BY username";
        Statement st = getConnection().createStatement();
        return st.executeQuery(sql);
    }

    public static ResultSet getUsersByRole(String role) throws SQLException {
        String sql = "SELECT user_id, username, email, phone, role, is_active FROM users WHERE role = ? ORDER BY username";
        PreparedStatement ps = getConnection().prepareStatement(sql);
        ps.setString(1, role.toUpperCase());
        return ps.executeQuery();
    }

    /* ---------- PASSWORD RESET & USERNAME RECOVERY ---------- */
    public static String createPasswordResetToken(String email) throws SQLException {
        if (!emailExists(email)) {
            throw new SQLException("Email not found in our system");
        }

        String token = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        java.sql.Timestamp expiresAt = java.sql.Timestamp.valueOf(java.time.LocalDateTime.now().plusHours(1));

        String sql = "INSERT INTO password_resets (email, token, expires_at) VALUES (?, ?, ?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, token);
            ps.setTimestamp(3, expiresAt);
            ps.executeUpdate();
        }

        return token;
    }

    public static boolean verifyResetToken(String email, String token) throws SQLException {
        String sql = "SELECT reset_id FROM password_resets WHERE email = ? AND token = ? AND used = FALSE AND expires_at > NOW()";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, token);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        }
    }

    public static void resetPassword(String email, String token, String newPassword) throws SQLException {
        if (!verifyResetToken(email, token)) {
            throw new SQLException("Invalid or expired token");
        }

        String updateSql = "UPDATE users SET password = ? WHERE email = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(updateSql)) {
            ps.setString(1, BCrypt.hashpw(newPassword, BCrypt.gensalt()));
            ps.setString(2, email);
            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new SQLException("User not found with email: " + email);
            }
        }

        String tokenSql = "UPDATE password_resets SET used = TRUE WHERE email = ? AND token = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(tokenSql)) {
            ps.setString(1, email);
            ps.setString(2, token);
            ps.executeUpdate();
        }
    }

    public static String getUsernameByEmail(String email) throws SQLException {
        String sql = "SELECT username FROM users WHERE email = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("username");
            }
        }
        return null;
    }

    public static String getEmailByUsername(String username) throws SQLException {
        String sql = "SELECT email FROM users WHERE username = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("email");
            }
        }
        return null;
    }

    /* ---------- PATIENT MANAGEMENT ---------- */
    public static void addPatient(String firstName, String middleName, String lastName, 
                                 String gender, int age, String phone, String email, 
                                 String address, String bloodGroup, String allergies, 
                                 String emergencyContact) throws SQLException {
        String sql = """
            INSERT INTO patients (first_name, middle_name, last_name, gender, age, 
                                 phone, email, address, blood_group, allergies, emergency_contact)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, firstName.trim());
            ps.setString(2, middleName != null && !middleName.trim().isEmpty() ? middleName.trim() : null);
            ps.setString(3, lastName.trim());
            ps.setString(4, gender.trim());
            ps.setInt(5, age);
            ps.setString(6, phone != null && !phone.isEmpty() ? phone : null);
            ps.setString(7, email != null && !email.isEmpty() ? email : null);
            ps.setString(8, address != null && !address.isEmpty() ? address : null);
            ps.setString(9, bloodGroup != null && !bloodGroup.isEmpty() ? bloodGroup : null);
            ps.setString(10, allergies != null && !allergies.isEmpty() ? allergies : null);
            ps.setString(11, emergencyContact != null && !emergencyContact.isEmpty() ? emergencyContact : null);
            ps.executeUpdate();
            logActivity(currentUser, "ADD_PATIENT", "Added patient: " + firstName + " " + lastName);
        }
    }

    public static ResultSet getPatientById(int patientId) throws SQLException {
        String sql = "SELECT patient_id, first_name, middle_name, last_name, gender, age, phone, email, address, blood_group, allergies, emergency_contact, DATE_FORMAT(created_date, '%Y-%m-%d %H:%i') as formatted_date FROM patients WHERE patient_id = ?";
        PreparedStatement ps = getConnection().prepareStatement(sql);
        ps.setInt(1, patientId);
        return ps.executeQuery();
    }

    public static ResultSet getAllPatients() throws SQLException {
        String sql = """
            SELECT patient_id, first_name, middle_name, last_name, gender, age, 
                   phone, email, address, blood_group, allergies, emergency_contact,
                   DATE_FORMAT(created_date, '%Y-%m-%d %H:%i') as formatted_date
            FROM patients 
            ORDER BY last_name, first_name
            """;
        Statement st = getConnection().createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
        return st.executeQuery(sql);
    }

    public static ResultSet searchPatients(String searchTerm) throws SQLException {
        String sql = """
            SELECT patient_id, first_name, middle_name, last_name, gender, age, 
                   phone, email, address, blood_group, allergies, emergency_contact,
                   DATE_FORMAT(created_date, '%Y-%m-%d %H:%i') as formatted_date
            FROM patients 
            WHERE first_name LIKE ? OR last_name LIKE ? OR phone LIKE ? OR email LIKE ?
            ORDER BY last_name, first_name
            """;
        PreparedStatement ps = getConnection().prepareStatement(sql);
        String pattern = "%" + searchTerm + "%";
        ps.setString(1, pattern);
        ps.setString(2, pattern);
        ps.setString(3, pattern);
        ps.setString(4, pattern);
        return ps.executeQuery();
    }

    public static boolean patientExists(String firstName, String lastName) throws SQLException {
        String sql = "SELECT COUNT(*) FROM patients WHERE first_name = ? AND last_name = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, firstName.trim());
            ps.setString(2, lastName.trim());
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    public static void updatePatient(int patientId, String firstName, String middleName, String lastName,
                                    String gender, int age, String phone, String email, String address,
                                    String bloodGroup, String allergies, String emergencyContact) throws SQLException {
        String sql = """
            UPDATE patients SET first_name=?, middle_name=?, last_name=?, gender=?, age=?,
                              phone=?, email=?, address=?, blood_group=?, allergies=?, emergency_contact=?
            WHERE patient_id=?
            """;
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, firstName.trim());
            ps.setString(2, middleName != null && !middleName.trim().isEmpty() ? middleName.trim() : null);
            ps.setString(3, lastName.trim());
            ps.setString(4, gender.trim());
            ps.setInt(5, age);
            ps.setString(6, phone != null && !phone.isEmpty() ? phone : null);
            ps.setString(7, email != null && !email.isEmpty() ? email : null);
            ps.setString(8, address != null && !address.isEmpty() ? address : null);
            ps.setString(9, bloodGroup != null && !bloodGroup.isEmpty() ? bloodGroup : null);
            ps.setString(10, allergies != null && !allergies.isEmpty() ? allergies : null);
            ps.setString(11, emergencyContact != null && !emergencyContact.isEmpty() ? emergencyContact : null);
            ps.setInt(12, patientId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                logActivity(currentUser, "UPDATE_PATIENT", "Updated patient ID: " + patientId);
            }
        }
    }

    public static boolean deletePatient(int patientId) throws SQLException {
        String sql = "DELETE FROM patients WHERE patient_id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, patientId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                logActivity(currentUser, "DELETE_PATIENT", "Deleted patient ID: " + patientId);
            }
            return rows > 0;
        }
    }

    /* ---------- DOCTOR MANAGEMENT ---------- */
    public static void addDoctor(String firstName, String middleName, String lastName,
                                String specialization, String licenseNumber, String qualification,
                                int experience, String department, double fee, 
                                String email, String phone, String availableDays) throws SQLException {
        if (!isAdmin() && !"DOCTOR".equals(currentUserRole)) {
            throw new SQLException("Only administrators can add doctors");
        }

        String sql = """
            INSERT INTO doctors (first_name, middle_name, last_name, specialization, license_number,
                               qualification, experience_years, department, consultation_fee,
                               email, phone, available_days)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, firstName.trim());
            ps.setString(2, middleName != null && !middleName.trim().isEmpty() ? middleName.trim() : null);
            ps.setString(3, lastName.trim());
            ps.setString(4, specialization.trim());
            ps.setString(5, licenseNumber != null && !licenseNumber.isEmpty() ? licenseNumber : null);
            ps.setString(6, qualification != null && !qualification.isEmpty() ? qualification : null);
            ps.setInt(7, experience);
            ps.setString(8, department != null && !department.isEmpty() ? department : null);
            ps.setDouble(9, fee);
            ps.setString(10, email != null && !email.isEmpty() ? email : null);
            ps.setString(11, phone != null && !phone.isEmpty() ? phone : null);
            ps.setString(12, availableDays != null && !availableDays.isEmpty() ? availableDays : null);
            ps.executeUpdate();
            logActivity(currentUser, "ADD_DOCTOR", "Added doctor: " + firstName + " " + lastName);
        }
    }

    public static ResultSet getDoctorById(int doctorId) throws SQLException {
        String sql = "SELECT * FROM doctors WHERE doctor_id = ?";
        PreparedStatement ps = getConnection().prepareStatement(sql);
        ps.setInt(1, doctorId);
        return ps.executeQuery();
    }

    public static ResultSet getAllDoctors() throws SQLException {
        String sql = """
            SELECT doctor_id, first_name, middle_name, last_name, specialization, license_number,
                   qualification, experience_years, department, consultation_fee,
                   email, phone, available_days,
                   DATE_FORMAT(created_date, '%Y-%m-%d %H:%i') as formatted_date
            FROM doctors 
            ORDER BY last_name, first_name
            """;
        Statement st = getConnection().createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
        return st.executeQuery(sql);
    }

    public static ResultSet searchDoctors(String searchTerm) throws SQLException {
        String sql = """
            SELECT doctor_id, first_name, middle_name, last_name, specialization, license_number,
                   qualification, experience_years, department, consultation_fee,
                   email, phone, available_days,
                   DATE_FORMAT(created_date, '%Y-%m-%d %H:%i') as formatted_date
            FROM doctors 
            WHERE first_name LIKE ? OR last_name LIKE ? OR specialization LIKE ? OR email LIKE ?
            ORDER BY last_name, first_name
            """;
        PreparedStatement ps = getConnection().prepareStatement(sql);
        String pattern = "%" + searchTerm + "%";
        ps.setString(1, pattern);
        ps.setString(2, pattern);
        ps.setString(3, pattern);
        ps.setString(4, pattern);
        return ps.executeQuery();
    }

    public static boolean deleteDoctor(int doctorId) throws SQLException {
        String sql = "DELETE FROM doctors WHERE doctor_id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                logActivity(currentUser, "DELETE_DOCTOR", "Deleted doctor ID: " + doctorId);
            }
            return rows > 0;
        }
    }

    /* ---------- TEST MANAGEMENT ---------- */
    public static String generateTestId(String testCode) throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM lab_tests WHERE test_code = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, testCode);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int count = rs.getInt("count") + 1;
                return testCode + "-" + String.format("%04d", count);
            }
            return testCode + "-0001";
        }
    }

    public static void addTest(int patientId, Integer doctorId, int testTypeId,
                              String testCode, int urgencyStars, String notes) throws SQLException {
        String testId = generateTestId(testCode);
        String sql = """
            INSERT INTO lab_tests (test_id, patient_id, doctor_id, test_type_id, 
                                  test_code, urgency_stars, notes, request_date, requested_by)
            VALUES (?, ?, ?, ?, ?, ?, ?, NOW(), ?)
            """;
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, testId);
            ps.setInt(2, patientId);
            if (doctorId == null) {
                ps.setNull(3, java.sql.Types.INTEGER);
            } else {
                ps.setInt(3, doctorId);
            }
            ps.setInt(4, testTypeId);
            ps.setString(5, testCode);
            ps.setInt(6, urgencyStars);
            ps.setString(7, notes);
            ps.setString(8, currentUser);
            ps.executeUpdate();
            logActivity(currentUser, "ADD_TEST", "Added test: " + testId);
        }
    }

    public static ResultSet getAllTests() throws SQLException {
        String sql = """
            SELECT lt.test_id, tt.test_name, lt.urgency_stars, lt.status,
                   DATE_FORMAT(lt.request_date, '%Y-%m-%d %H:%i') as request_date,
                   p.patient_id, p.first_name as p_first_name, p.last_name as p_last_name,
                   d.doctor_id, d.first_name as d_first_name, d.last_name as d_last_name,
                   d.specialization
            FROM lab_tests lt
            JOIN patients p ON lt.patient_id = p.patient_id
            LEFT JOIN doctors d ON lt.doctor_id = d.doctor_id
            JOIN test_types tt ON lt.test_type_id = tt.test_type_id
            ORDER BY lt.request_date DESC
            """;
        Statement st = getConnection().createStatement();
        return st.executeQuery(sql);
    }

    public static ResultSet getTestById(String testId) throws SQLException {
        String sql = """
            SELECT lt.*, tt.test_name, tt.test_code,
                   p.patient_id, p.first_name as p_first_name, p.middle_name as p_middle_name, p.last_name as p_last_name,
                   p.email as p_email, p.phone as p_phone,
                   d.doctor_id, d.first_name as d_first_name, d.middle_name as d_middle_name, d.last_name as d_last_name,
                   d.specialization, d.email as d_email
            FROM lab_tests lt
            JOIN patients p ON lt.patient_id = p.patient_id
            LEFT JOIN doctors d ON lt.doctor_id = d.doctor_id
            JOIN test_types tt ON lt.test_type_id = tt.test_type_id
            WHERE lt.test_id = ?
            """;
        PreparedStatement ps = getConnection().prepareStatement(sql);
        ps.setString(1, testId);
        return ps.executeQuery();
    }

    public static ResultSet getPatientTests(int patientId) throws SQLException {
        String sql = """
            SELECT lt.test_id, tt.test_name, lt.urgency_stars, lt.status,
                   DATE_FORMAT(lt.request_date, '%Y-%m-%d %H:%i') as request_date,
                   COALESCE(d.first_name, '') as doctor_first_name, 
                   COALESCE(d.last_name, '') as doctor_last_name,
                   COALESCE(d.specialization, '') as specialization
            FROM lab_tests lt
            JOIN test_types tt ON lt.test_type_id = tt.test_type_id
            LEFT JOIN doctors d ON lt.doctor_id = d.doctor_id
            WHERE lt.patient_id = ?
            ORDER BY lt.request_date DESC
            """;
        PreparedStatement ps = getConnection().prepareStatement(sql);
        ps.setInt(1, patientId);
        return ps.executeQuery();
    }

    public static void updateTestStatus(String testId, String status) throws SQLException {
        String sql = "UPDATE lab_tests SET status = ? WHERE test_id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, testId);
            ps.executeUpdate();
            logActivity(currentUser, "UPDATE_TEST_STATUS", "Test " + testId + " status: " + status);
        }
    }

    public static void deleteTest(String testId) throws SQLException {
        String sql = "DELETE FROM lab_tests WHERE test_id = ?";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, testId);
            ps.executeUpdate();
            logActivity(currentUser, "DELETE_TEST", "Deleted test: " + testId);
        }
    }

    public static void addTestResult(String testId, String resultData, String resultSummary, 
                                    String performedBy) throws SQLException {
        String sql = """
            INSERT INTO test_results (test_id, result_data, result_summary, performed_by, result_date)
            VALUES (?, ?, ?, ?, NOW())
            """;
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, testId);
            ps.setString(2, resultData);
            ps.setString(3, resultSummary);
            ps.setString(4, performedBy);
            ps.executeUpdate();
            updateTestStatus(testId, "COMPLETED");
            logActivity(currentUser, "ADD_RESULT", "Added result for test: " + testId);
        }
    }

    public static ResultSet getTestResults(String testId) throws SQLException {
        String sql = "SELECT * FROM test_results WHERE test_id = ? ORDER BY result_date DESC";
        PreparedStatement ps = getConnection().prepareStatement(sql);
        ps.setString(1, testId);
        return ps.executeQuery();
    }

    /* ---------- TEST TYPES MANAGEMENT ---------- */
    public static void addTestType(String testCode, String testName, String acronym,
                                  String sampleType, String description, String normalRange,
                                  String preparation, String turnaround, double cost) throws SQLException {
        if (!isAdmin()) {
            throw new SQLException("Only administrators can add test types");
        }

        String sql = """
            INSERT INTO test_types (test_code, test_name, acronym, sample_type, description,
                                   normal_range, preparation_instructions, turnaround_time, cost)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, testCode.toUpperCase());
            ps.setString(2, testName);
            ps.setString(3, acronym.toUpperCase());
            ps.setString(4, sampleType);
            ps.setString(5, description);
            ps.setString(6, normalRange);
            ps.setString(7, preparation);
            ps.setString(8, turnaround);
            ps.setDouble(9, cost);
            ps.executeUpdate();
            logActivity(currentUser, "ADD_TEST_TYPE", "Added test type: " + testCode);
        }
    }

    public static ResultSet getAllTestTypes() throws SQLException {
        String sql = "SELECT test_type_id, test_code, test_name, acronym, sample_type, description, normal_range, preparation_instructions, turnaround_time, cost, is_active FROM test_types WHERE is_active = TRUE ORDER BY test_name";
        Statement st = getConnection().createStatement();
        return st.executeQuery(sql);
    }

    public static ResultSet getTestTypeByCode(String testCode) throws SQLException {
        String sql = "SELECT * FROM test_types WHERE test_code = ?";
        PreparedStatement ps = getConnection().prepareStatement(sql);
        ps.setString(1, testCode);
        return ps.executeQuery();
    }

    /* ---------- SPECIALIZATIONS MANAGEMENT ---------- */
    public static void addSpecialization(String specialization) throws SQLException {
        if (!isAdmin()) {
            throw new SQLException("Only administrators can add specializations");
        }

        String sql = "INSERT INTO specializations (specialization_name) VALUES (?)";
        try (PreparedStatement ps = getConnection().prepareStatement(sql)) {
            ps.setString(1, specialization.trim());
            ps.executeUpdate();
            logActivity(currentUser, "ADD_SPECIALIZATION", "Added specialization: " + specialization);
        }
    }

    public static ResultSet getAllSpecializations() throws SQLException {
        String sql = "SELECT specialization_name FROM specializations ORDER BY specialization_name";
        Statement st = getConnection().createStatement();
        return st.executeQuery(sql);
    }

    /* ---------- STATISTICS ---------- */
    public static int getTotalPatients() throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM patients";
        try (Statement st = getConnection().createStatement()) {
            ResultSet rs = st.executeQuery(sql);
            return rs.next() ? rs.getInt("count") : 0;
        }
    }

    public static int getTotalDoctors() throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM doctors";
        try (Statement st = getConnection().createStatement()) {
            ResultSet rs = st.executeQuery(sql);
            return rs.next() ? rs.getInt("count") : 0;
        }
    }

    public static int getTotalTests() throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM lab_tests";
        try (Statement st = getConnection().createStatement()) {
            ResultSet rs = st.executeQuery(sql);
            return rs.next() ? rs.getInt("count") : 0;
        }
    }

    public static int getPendingTests() throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM lab_tests WHERE status IN ('REQUESTED', 'COLLECTED', 'IN_PROGRESS')";
        try (Statement st = getConnection().createStatement()) {
            ResultSet rs = st.executeQuery(sql);
            return rs.next() ? rs.getInt("count") : 0;
        }
    }

    public static int getTodaysTests() throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM lab_tests WHERE DATE(request_date) = CURDATE()";
        try (Statement st = getConnection().createStatement()) {
            ResultSet rs = st.executeQuery(sql);
            return rs.next() ? rs.getInt("count") : 0;
        }
    }

    public static int getCompletedToday() throws SQLException {
        String sql = "SELECT COUNT(*) as count FROM lab_tests WHERE status = 'COMPLETED' AND DATE(completion_date) = CURDATE()";
        try (Statement st = getConnection().createStatement()) {
            ResultSet rs = st.executeQuery(sql);
            return rs.next() ? rs.getInt("count") : 0;
        }
    }

    /* ---------- ACTIVITY LOGGING ---------- */
    public static void logActivity(String username, String action, String details) {
        if (!isConnected()) return;
        
        String sql = "INSERT INTO user_activity (username, action, details, activity_date) VALUES (?, ?, ?, NOW())";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, action);
            ps.setString(3, details);
            ps.executeUpdate();
        } catch (SQLException e) {
            // Silently fail
        }
    }

    public static ResultSet getRecentActivity() throws SQLException {
        String sql = """
            SELECT action as activity, DATE_FORMAT(activity_date, '%Y-%m-%d %H:%i') as timestamp
            FROM user_activity 
            ORDER BY activity_date DESC 
            LIMIT 5
            """;
        Statement st = getConnection().createStatement();
        return st.executeQuery(sql);
    }
}