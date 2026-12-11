package com.hospital;

import javax.swing.*;
import java.awt.*;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.sql.*;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Database authentication and first-run administrator setup. */
final class AuthService {
    private static final int ITERATIONS = 210_000;
    private static final int KEY_LENGTH = 256;
    private AuthService() {}

    static String env(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? fallback : value;
    }

    static Connection connect() throws SQLException {
        String url = env("HOSPITAL_DB_URL",
                "jdbc:mysql://localhost:3306/hospital_management?useSSL=false&serverTimezone=UTC");
        String user = env("HOSPITAL_DB_USER", "root");
        String password = env("HOSPITAL_DB_PASSWORD", "");
        return DriverManager.getConnection(url, user, password);
    }

    static boolean hasUsers() throws SQLException {
        try (Connection c = connect();
             PreparedStatement p = c.prepareStatement("SELECT COUNT(*) FROM users");
             ResultSet r = p.executeQuery()) {
            r.next();
            return r.getInt(1) > 0;
        }
    }

    static void createAdmin(String username, char[] password) throws Exception {
        if (username == null || !username.matches("[A-Za-z0-9_.-]{3,60}"))
            throw new IllegalArgumentException("Username must be 3–60 characters (letters, numbers, ., _ or -).");
        if (password == null || password.length < 8)
            throw new IllegalArgumentException("Password must contain at least 8 characters.");

        try (Connection c = connect()) {
            c.setAutoCommit(false);
            try {
                // The unique username constraint prevents duplicate accounts.
                try (PreparedStatement count = c.prepareStatement("SELECT COUNT(*) FROM users");
                     ResultSet r = count.executeQuery()) {
                    r.next();
                    if (r.getInt(1) > 0)
                        throw new IllegalStateException("An account already exists. Please sign in.");
                }
                try (PreparedStatement insert = c.prepareStatement(
                        "INSERT INTO users(username,password_hash,role) VALUES(?,?,'ADMIN')")) {
                    insert.setString(1, username);
                    insert.setString(2, hash(password));
                    insert.executeUpdate();
                }
                c.commit();
            } catch (Exception ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        } finally {
            if (password != null) Arrays.fill(password, '\0');
        }
    }

    static String authenticate(String username, char[] password) throws Exception {
        if (username == null || password == null) return null;
        try (Connection c = connect();
             PreparedStatement p = c.prepareStatement(
                     "SELECT password_hash, role FROM users WHERE username = ?")) {
            p.setString(1, username.trim());
            try (ResultSet r = p.executeQuery()) {
                if (!r.next()) return null;
                return verify(password, r.getString("password_hash")) ? r.getString("role") : null;
            }
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private static String hash(char[] password) throws Exception {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        byte[] derived = derive(password, salt, ITERATIONS);
        return "PBKDF2$" + ITERATIONS + "$" + Base64.getEncoder().encodeToString(salt)
                + "$" + Base64.getEncoder().encodeToString(derived);
    }

    private static boolean verify(char[] password, String stored) throws Exception {
        if (stored == null || !stored.startsWith("PBKDF2$")) return false;
        String[] parts = stored.split("\\$");
        if (parts.length != 4) return false;
        int rounds = Integer.parseInt(parts[1]);
        byte[] salt = Base64.getDecoder().decode(parts[2]);
        byte[] expected = Base64.getDecoder().decode(parts[3]);
        return MessageDigest.isEqual(expected, derive(password, salt, rounds));
    }

    private static byte[] derive(char[] password, byte[] salt, int rounds) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(password, salt, rounds, KEY_LENGTH);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }
}

final class LoginFrame extends JFrame {
    private final JTextField username = new JTextField(20);
    private final JPasswordField password = new JPasswordField(20);
    private final JLabel message = new JLabel(" ");
    private final JButton signIn = new JButton("Sign in");
    private final Color navy = new Color(24, 45, 75);

    LoginFrame() {
        super("Hospital Management System | Sign in");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(470, 390);
        setResizable(false);
        setLocationRelativeTo(null);
        build();
        setVisible(true);
        checkFirstRun();
    }

    private void build() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(244, 247, 251));

        JPanel banner = new JPanel(new GridLayout(2, 1, 0, 6));
        banner.setBackground(navy);
        banner.setBorder(BorderFactory.createEmptyBorder(25, 30, 22, 30));
        JLabel title = new JLabel("HOSPITAL MANAGEMENT");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        JLabel subtitle = new JLabel("Patient care and administration portal");
        subtitle.setForeground(new Color(215, 226, 240));
        banner.add(title);
        banner.add(subtitle);
        root.add(banner, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(22, 35, 18, 35));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 4, 6, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0;
        g.weightx = 1;
        g.gridy = 0;
        form.add(new JLabel("Username"), g);
        g.gridy++;
        form.add(username, g);
        g.gridy++;
        form.add(new JLabel("Password"), g);
        g.gridy++;
        form.add(password, g);
        signIn.setBackground(navy);
        signIn.setForeground(Color.WHITE);
        signIn.setFocusPainted(false);
        g.gridy++;
        g.insets = new Insets(16, 4, 5, 4);
        form.add(signIn, g);
        g.gridy++;
        message.setForeground(new Color(170, 45, 45));
        form.add(message, g);
        root.add(form, BorderLayout.CENTER);

        JLabel footer = new JLabel("Authorized hospital personnel only", SwingConstants.CENTER);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        footer.setForeground(Color.GRAY);
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);

        signIn.addActionListener(e -> login());
        password.addActionListener(e -> login());
        getRootPane().setDefaultButton(signIn);
    }

    private void checkFirstRun() {
        try {
            if (!AuthService.hasUsers()) {
                JTextField newUser = new JTextField("admin");
                JPasswordField first = new JPasswordField();
                JPasswordField confirm = new JPasswordField();
                Object[] fields = {
                        "Create the first administrator username:", newUser,
                        "Create a password (minimum 8 characters):", first,
                        "Confirm password:", confirm
                };
                int choice = JOptionPane.showConfirmDialog(this, fields,
                        "Initial administrator setup", JOptionPane.OK_CANCEL_OPTION);
                if (choice != JOptionPane.OK_OPTION) {
                    message.setText("Create the administrator account to continue.");
                    return;
                }
                char[] a = first.getPassword();
                char[] b = confirm.getPassword();
                try {
                    if (!Arrays.equals(a, b)) {
                        message.setText("Passwords do not match.");
                        return;
                    }
                    AuthService.createAdmin(newUser.getText().trim(), a);
                    username.setText(newUser.getText().trim());
                    message.setText("Administrator created. Sign in below.");
                } finally {
                    Arrays.fill(a, '\0');
                    Arrays.fill(b, '\0');
                }
            }
        } catch (Exception ex) {
            message.setText("Database/setup error: " + safeMessage(ex));
            signIn.setEnabled(false);
        }
    }

    private void login() {
        signIn.setEnabled(false);
        char[] secret = password.getPassword();
        try {
            String role = AuthService.authenticate(username.getText(), secret);
            if (role == null) {
                message.setText("Invalid username or password.");
                password.setText("");
                signIn.setEnabled(true);
                return;
            }
            dispose();
            SwingUtilities.invokeLater(() ->
                    new HospitalManagementSystem(username.getText().trim(), role));
        } catch (Exception ex) {
            message.setText("Cannot sign in: " + safeMessage(ex));
            signIn.setEnabled(true);
        }
    }

    private String safeMessage(Exception ex) {
        String m = ex.getMessage();
        return m == null ? ex.getClass().getSimpleName() : m;
    }
}
