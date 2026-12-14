
package dao;

import config.Database;
import model.Kehadiran;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KehadiranDAO {

    // SIMPAN KEHADIRAN
    public boolean insert(Kehadiran k) throws SQLException {

        String sql = "INSERT INTO kehadiran "
                + "(id_pendaftaran, pertemuan, tanggal, status, keterangan) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, k.getIdPendaftaran());
            ps.setInt(2, k.getPertemuan());
            ps.setDate(3, k.getTanggal());
            ps.setString(4, k.getStatus());
            ps.setString(5, k.getKeterangan());

            return ps.executeUpdate() == 1;
        }
    }

    // TAMPILKAN SEMUA KEHADIRAN
    public List<Kehadiran> findAll() throws SQLException {

        List<Kehadiran> daftar = new ArrayList<>();

        String sql = "SELECT * FROM kehadiran "
                + "ORDER BY tanggal DESC, id_kehadiran DESC";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftar.add(mapRow(rs));
            }
        }

        return daftar;
    }

    // UPDATE KEHADIRAN
    public boolean update(Kehadiran k) throws SQLException {

        String sql = "UPDATE kehadiran SET "
                + "id_pendaftaran=?, pertemuan=?, tanggal=?, "
                + "status=?, keterangan=? "
                + "WHERE id_kehadiran=?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, k.getIdPendaftaran());
            ps.setInt(2, k.getPertemuan());
            ps.setDate(3, k.getTanggal());
            ps.setString(4, k.getStatus());
            ps.setString(5, k.getKeterangan());
            ps.setInt(6, k.getIdKehadiran());

            return ps.executeUpdate() == 1;
        }
    }

    // HAPUS KEHADIRAN
    public boolean delete(int id) throws SQLException {

        String sql = "DELETE FROM kehadiran "
                + "WHERE id_kehadiran=?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() == 1;
        }
    }

    // DATA PENDAFTARAN UNTUK COMBOBOX
    public List<String> findAllPendaftaran() throws SQLException {

        List<String> daftar = new ArrayList<>();

        String sql = "SELECT p.id_pendaftaran, "
                + "ps.nim, ps.nama, k.nama_kursus "
                + "FROM pendaftaran p "
                + "JOIN peserta ps ON p.id_peserta = ps.id_peserta "
                + "JOIN kursus k ON p.id_kursus = k.id_kursus "
                + "ORDER BY p.id_pendaftaran DESC";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String item = rs.getInt("id_pendaftaran")
                        + " | "
                        + rs.getString("nim")
                        + " - "
                        + rs.getString("nama")
                        + " | "
                        + rs.getString("nama_kursus");

                daftar.add(item);
            }
        }

        return daftar;
    }

    // MENGAMBIL ID PENDAFTARAN DARI COMBOBOX
    public int getIdPendaftaran(String pilihan) {

        if (pilihan == null || pilihan.trim().isEmpty()) {
            return -1;
        }

        try {
            String id = pilihan.split("\\|")[0].trim();
            return Integer.parseInt(id);

        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // MAPPING RESULTSET
    private Kehadiran mapRow(ResultSet rs)
            throws SQLException {

        Kehadiran k = new Kehadiran();

        k.setIdKehadiran(rs.getInt("id_kehadiran"));
        k.setIdPendaftaran(rs.getInt("id_pendaftaran"));
        k.setPertemuan(rs.getInt("pertemuan"));
        k.setTanggal(rs.getDate("tanggal"));
        k.setStatus(rs.getString("status"));
        k.setKeterangan(rs.getString("keterangan"));

        return k;
    }
}
