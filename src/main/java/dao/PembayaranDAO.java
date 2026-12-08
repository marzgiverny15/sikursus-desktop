
package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class PembayaranDAO {

    // MODEL PILIHAN PENDAFTARAN UNTUK COMBOBOX
    public static class PendaftaranOption {

        private final int idPendaftaran;
        private final String label;

        public PendaftaranOption(int idPendaftaran, String label) {
            this.idPendaftaran = idPendaftaran;
            this.label = label;
        }

        public int getIdPendaftaran() {
            return idPendaftaran;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    // MENGAMBIL SELURUH DATA PEMBAYARAN
    public List<Object[]> getAllPembayaran() throws SQLException {

        List<Object[]> data = new ArrayList<>();

        String sql =
            "SELECT " +
            "pb.id_pembayaran, " +
            "ps.nim, " +
            "ps.nama AS nama_peserta, " +
            "k.nama_kursus, " +
            "COALESCE(kl.nama_kelas, 'Belum ditentukan') AS nama_kelas, " +
            "pb.tanggal_bayar, " +
            "pb.nominal, " +
            "pb.metode, " +
            "pb.status " +
            "FROM pembayaran pb " +
            "JOIN pendaftaran pd ON pb.id_pendaftaran = pd.id_pendaftaran " +
            "JOIN peserta ps ON pd.id_peserta = ps.id_peserta " +
            "JOIN kursus k ON pd.id_kursus = k.id_kursus " +
            "LEFT JOIN kelas kl ON pd.id_kelas = kl.id_kelas " +
            "ORDER BY pb.tanggal_bayar DESC, pb.id_pembayaran DESC";

        try (
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                data.add(new Object[]{
                    rs.getInt("id_pembayaran"),
                    rs.getString("nim"),
                    rs.getString("nama_peserta"),
                    rs.getString("nama_kursus"),
                    rs.getString("nama_kelas"),
                    rs.getDate("tanggal_bayar"),
                    rs.getBigDecimal("nominal"),
                    rs.getString("metode"),
                    rs.getString("status")
                });
            }
        }

        return data;
    }

    // MENGAMBIL DAFTAR PENDAFTARAN UNTUK COMBOBOX
    public List<PendaftaranOption> getAllPendaftaranOptions()
            throws SQLException {

        List<PendaftaranOption> data = new ArrayList<>();

        String sql =
            "SELECT pd.id_pendaftaran, ps.nama, k.nama_kursus " +
            "FROM pendaftaran pd " +
            "JOIN peserta ps ON pd.id_peserta = ps.id_peserta " +
            "JOIN kursus k ON pd.id_kursus = k.id_kursus " +
            "ORDER BY pd.id_pendaftaran DESC";

        try (
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {

                int id = rs.getInt("id_pendaftaran");

                String label =
                    rs.getString("nama") + " - " +
                    rs.getString("nama_kursus") +
                    " (ID: " + id + ")";

                data.add(new PendaftaranOption(id, label));
            }
        }

        return data;
    }

    // SIMPAN PEMBAYARAN
    public boolean insertPembayaran(
            int idPendaftaran,
            Date tanggalBayar,
            BigDecimal nominal,
            String metode,
            String status) throws SQLException {

        String sql =
            "INSERT INTO pembayaran " +
            "(tanggal_bayar, nominal, metode, status, id_pendaftaran) " +
            "VALUES (?, ?, ?, ?, ?)";

        try (
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setDate(1, tanggalBayar);
            ps.setBigDecimal(2, nominal);
            ps.setString(3, metode);
            ps.setString(4, status);
            ps.setInt(5, idPendaftaran);

            return ps.executeUpdate() > 0;
        }
    }

    // UBAH PEMBAYARAN
    public boolean updatePembayaran(
            int idPembayaran,
            int idPendaftaran,
            Date tanggalBayar,
            BigDecimal nominal,
            String metode,
            String status) throws SQLException {

        String sql =
            "UPDATE pembayaran SET " +
            "id_pendaftaran = ?, " +
            "tanggal_bayar = ?, " +
            "nominal = ?, " +
            "metode = ?, " +
            "status = ? " +
            "WHERE id_pembayaran = ?";

        try (
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setInt(1, idPendaftaran);
            ps.setDate(2, tanggalBayar);
            ps.setBigDecimal(3, nominal);
            ps.setString(4, metode);
            ps.setString(5, status);
            ps.setInt(6, idPembayaran);

            return ps.executeUpdate() > 0;
        }
    }

    // HAPUS PEMBAYARAN
    public boolean deletePembayaran(int idPembayaran)
            throws SQLException {

        String sql =
            "DELETE FROM pembayaran WHERE id_pembayaran = ?";

        try (
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setInt(1, idPembayaran);

            return ps.executeUpdate() > 0;
        }
    }
}
