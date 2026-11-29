
package view;

import config.Database;
import java.sql.Connection;
import java.sql.Date;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;

public class ReportService {

    // LAPORAN DATA PESERTA
    public static void tampilkanLaporanPeserta() {

        String file = "/report/Laporan_Data_Peserta.jasper";

        try (Connection conn = Database.getConnection()) {

            Map<String, Object> parameters = new HashMap<>();

            JasperPrint print = JasperFillManager.fillReport(
                ReportService.class.getResourceAsStream(file),
                parameters,
                conn
            );

            JasperViewer viewer = new JasperViewer(print, false);
            viewer.setTitle("Laporan Data Peserta SIKURSUS");
            viewer.setVisible(true);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                null,
                "Gagal menampilkan laporan: " + e.getMessage(),
                "Kesalahan Laporan",
                JOptionPane.ERROR_MESSAGE
            );
            e.printStackTrace();
        }
    }

    // MEMBUKA FORM DATA PENDAFTARAN
    public static void tampilkanLaporanPendaftaran() {

        FormDataPendaftaran form = new FormDataPendaftaran();
        form.setVisible(true);
    }

    // LAPORAN BERDASARKAN ID PENDAFTARAN
    public static void tampilkanLaporanPendaftaran(int idPendaftaran) {

        String file = "/report/Laporan_Data_Pendaftaran.jasper";

        if (idPendaftaran <= 0) {
            JOptionPane.showMessageDialog(
                null,
                "ID pendaftaran tidak valid."
            );
            return;
        }

        try (Connection conn = Database.getConnection()) {

            Map<String, Object> parameters = new HashMap<>();
            parameters.put("P_ID_PENDAFTARAN", idPendaftaran);

            JasperPrint print = JasperFillManager.fillReport(
                ReportService.class.getResourceAsStream(file),
                parameters,
                conn
            );

            JasperViewer viewer = new JasperViewer(print, false);
            viewer.setTitle(
                "Laporan Pendaftaran SIKURSUS - ID " + idPendaftaran
            );
            viewer.setVisible(true);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                null,
                "Gagal menampilkan laporan pendaftaran: "
                + e.getMessage(),
                "Kesalahan Laporan",
                JOptionPane.ERROR_MESSAGE
            );
            e.printStackTrace();
        }
    }

    // LAPORAN PEMBAYARAN BERDASARKAN RENTANG TANGGAL
    public static void tampilkanLaporanPembayaran() {

        String file = "/report/laporan_pembayaran.jasper";

        String tanggalAwal = JOptionPane.showInputDialog(
            null,
            "Masukkan tanggal awal (yyyy-MM-dd):",
            "Filter Laporan Pembayaran",
            JOptionPane.QUESTION_MESSAGE
        );

        if (tanggalAwal == null) {
            return;
        }

        String tanggalAkhir = JOptionPane.showInputDialog(
            null,
            "Masukkan tanggal akhir (yyyy-MM-dd):",
            "Filter Laporan Pembayaran",
            JOptionPane.QUESTION_MESSAGE
        );

        if (tanggalAkhir == null) {
            return;
        }

        try {

            Date awal = Date.valueOf(tanggalAwal.trim());
            Date akhir = Date.valueOf(tanggalAkhir.trim());

            if (awal.after(akhir)) {
                JOptionPane.showMessageDialog(
                    null,
                    "Tanggal awal tidak boleh melebihi tanggal akhir.",
                    "Validasi Tanggal",
                    JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            try (Connection conn = Database.getConnection()) {

                Map<String, Object> parameters = new HashMap<>();
                parameters.put("P_TANGGAL_AWAL", awal);
                parameters.put("P_TANGGAL_AKHIR", akhir);

                JasperPrint print = JasperFillManager.fillReport(
                    ReportService.class.getResourceAsStream(file),
                    parameters,
                    conn
                );

                JasperViewer viewer = new JasperViewer(print, false);
                viewer.setTitle("Laporan Pembayaran SIKURSUS");
                viewer.setVisible(true);
            }

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                null,
                "Format tanggal salah. Gunakan yyyy-MM-dd.\n"
                + "Contoh: 2026-11-29",
                "Format Tanggal Tidak Valid",
                JOptionPane.WARNING_MESSAGE
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                null,
                "Gagal menampilkan laporan pembayaran: "
                + e.getMessage(),
                "Kesalahan Laporan",
                JOptionPane.ERROR_MESSAGE
            );
            e.printStackTrace();
        }
    }
}
