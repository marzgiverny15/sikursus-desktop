
package id.ac.uinbukittinggi.sikursus.auth;

import config.Database;
import util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDAO {

    // LOGIN
    public User login(String username, String password) {

        String sql = "SELECT * FROM users WHERE username = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String storedPassword = rs.getString("password");

                    if (!PasswordUtil.verifyPassword(
                            password, storedPassword)) {
                        return null;
                    }

                    String status = rs.getString("status_akun");

                    if (!"AKTIF".equals(status)) {
                        return null;
                    }

                    int id = rs.getInt("id");

                    // Migrasi password lama ke hash
                    if (!storedPassword.startsWith("PBKDF2$")) {

                        String newHash =
                                PasswordUtil.hashPassword(password);

                        String updateSQL =
                                "UPDATE users SET password = ? "
                                + "WHERE id = ? AND password = ?";

                        try (PreparedStatement update =
                                conn.prepareStatement(updateSQL)) {

                            update.setString(1, newHash);
                            update.setInt(2, id);
                            update.setString(3, storedPassword);
                            update.executeUpdate();
                        }

                        storedPassword = newHash;
                    }

                    return new User(
                            id,
                            rs.getString("username"),
                            storedPassword,
                            rs.getString("role"),
                            rs.getString("nama_lengkap"),
                            rs.getString("email"),
                            rs.getString("no_hp"),
                            rs.getString("foto_profil"),
                            status
                    );
                }
            }

        } catch (Exception e) {
            System.out.println("Login error: " + e.getMessage());
        }

        return null;
    }

    // AMBIL PROFIL BERDASARKAN ID
    public User getUserById(int id) {

        String sql = "SELECT * FROM users WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("role"),
                            rs.getString("nama_lengkap"),
                            rs.getString("email"),
                            rs.getString("no_hp"),
                            rs.getString("foto_profil"),
                            rs.getString("status_akun")
                    );
                }
            }

        } catch (Exception e) {
            System.out.println("Get profile error: " + e.getMessage());
        }

        return null;
    }

    // CEK USERNAME SUDAH DIGUNAKAN ATAU BELUM
    public boolean isUsernameUsed(String username, int userId) {

        String sql =
                "SELECT id FROM users WHERE username = ? AND id <> ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setInt(2, userId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {
            System.out.println("Check username error: "
                    + e.getMessage());
            return true;
        }
    }

    // SIMPAN PERUBAHAN PROFIL
    public boolean updateProfile(
            int id,
            String username,
            String namaLengkap,
            String email,
            String noHp,
            String fotoProfil) {

        if (username == null || username.trim().isEmpty()) {
            return false;
        }

        if (isUsernameUsed(username.trim(), id)) {
            return false;
        }

        String sql = "UPDATE users SET "
                + "username = ?, "
                + "nama_lengkap = ?, "
                + "email = ?, "
                + "no_hp = ?, "
                + "foto_profil = ? "
                + "WHERE id = ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username.trim());
            ps.setString(2, namaLengkap);
            ps.setString(3, email);
            ps.setString(4, noHp);
            ps.setString(5, fotoProfil);
            ps.setInt(6, id);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            System.out.println("Update profile error: "
                    + e.getMessage());
            return false;
        }
    }

    // GANTI PASSWORD
    public boolean changePassword(
            int userId,
            String oldPassword,
            String newPassword,
            String confirmPassword) {

        if (oldPassword == null || oldPassword.trim().isEmpty()
                || newPassword == null || newPassword.trim().isEmpty()
                || confirmPassword == null
                || confirmPassword.trim().isEmpty()) {
            return false;
        }

        if (!newPassword.equals(confirmPassword)) {
            return false;
        }

        try (Connection conn = Database.getConnection()) {

            String selectSQL =
                    "SELECT password FROM users WHERE id = ?";

            String storedPassword;

            try (PreparedStatement ps =
                    conn.prepareStatement(selectSQL)) {

                ps.setInt(1, userId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        return false;
                    }

                    storedPassword = rs.getString("password");
                }
            }

            if (!PasswordUtil.verifyPassword(
                    oldPassword, storedPassword)) {
                return false;
            }

            if (PasswordUtil.verifyPassword(
                    newPassword, storedPassword)) {
                return false;
            }

            String newHash =
                    PasswordUtil.hashPassword(newPassword);

            String updateSQL =
                    "UPDATE users SET password = ? WHERE id = ?";

            try (PreparedStatement ps =
                    conn.prepareStatement(updateSQL)) {

                ps.setString(1, newHash);
                ps.setInt(2, userId);

                return ps.executeUpdate() > 0;
            }

        } catch (Exception e) {
            System.out.println("Change password error: "
                    + e.getMessage());
            return false;
        }
    }
}
