
package view;

import config.Database;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class FormDataPendaftaran extends JFrame {

    private final Color ORANGE = new Color(244, 81, 30);
    private final Color DARK = new Color(35, 45, 65);
    private final Color BG = new Color(245, 247, 251);

    private JTable tabel;
    private DefaultTableModel model;
    private JLabel lblJumlah;

    public FormDataPendaftaran() {
        setTitle("SIKURSUS - Data Pendaftaran");
        setSize(1050, 650);
        setMinimumSize(new Dimension(850, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initComponents();
        tampilData();
    }

    private void initComponents() {

        JPanel root = new JPanel(new BorderLayout(0, 20));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(25, 30, 25, 30));

        // HEADER
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("Data Pendaftaran Kursus");
        judul.setFont(new Font("Arial", Font.BOLD, 27));
        judul.setForeground(DARK);

        JLabel deskripsi = new JLabel(
            "Pilih data pendaftaran untuk mencetak laporan."
        );
        deskripsi.setFont(new Font("Arial", Font.PLAIN, 13));
        deskripsi.setForeground(new Color(120, 130, 145));

        header.add(judul);
        header.add(Box.createVerticalStrut(7));
        header.add(deskripsi);

        root.add(header, BorderLayout.NORTH);

        // CENTER
        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setOpaque(false);

        // SUMMARY
        JPanel summary = new JPanel(new BorderLayout());
        summary.setBackground(Color.WHITE);
        summary.setBorder(new EmptyBorder(15, 20, 15, 20));

        JPanel summaryText = new JPanel();
        summaryText.setOpaque(false);
        summaryText.setLayout(new BoxLayout(summaryText, BoxLayout.Y_AXIS));

        JLabel labelJumlah = new JLabel("TOTAL PENDAFTARAN");
        labelJumlah.setFont(new Font("Arial", Font.BOLD, 11));
        labelJumlah.setForeground(new Color(130, 140, 155));

        lblJumlah = new JLabel("0 Pendaftaran");
        lblJumlah.setFont(new Font("Arial", Font.BOLD, 24));
        lblJumlah.setForeground(ORANGE);

        summaryText.add(labelJumlah);
        summaryText.add(Box.createVerticalStrut(7));
        summaryText.add(lblJumlah);

        summary.add(summaryText, BorderLayout.WEST);
        center.add(summary, BorderLayout.NORTH);

        // TABLE PANEL
        JPanel tablePanel = new JPanel(new BorderLayout(0, 15));
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel labelTabel = new JLabel("Daftar Pendaftaran");
        labelTabel.setFont(new Font("Arial", Font.BOLD, 17));
        labelTabel.setForeground(DARK);

        tablePanel.add(labelTabel, BorderLayout.NORTH);

        // TABLE MODEL
        model = new DefaultTableModel(
            new Object[]{
                "ID Pendaftaran",
                "NIM",
                "Nama Peserta",
                "Nama Kursus",
                "Tanggal Daftar"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabel = new JTable(model);
        tabel.setRowHeight(38);
        tabel.setFont(new Font("Arial", Font.PLAIN, 13));
        tabel.setForeground(DARK);
        tabel.setSelectionBackground(new Color(255, 235, 225));
        tabel.setSelectionForeground(DARK);
        tabel.setShowVerticalLines(false);
        tabel.setGridColor(new Color(235, 238, 243));
        tabel.setIntercellSpacing(new Dimension(0, 1));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader th = tabel.getTableHeader();
        th.setFont(new Font("Arial", Font.BOLD, 12));
        th.setBackground(new Color(245, 247, 250));
        th.setForeground(DARK);
        th.setPreferredSize(new Dimension(0, 42));
        th.setReorderingAllowed(false);

        tabel.getColumnModel().getColumn(0).setPreferredWidth(100);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(120);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(200);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(220);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(180);

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createLineBorder(
            new Color(230, 233, 238)
        ));

        tablePanel.add(scroll, BorderLayout.CENTER);

        // BUTTONS
        JPanel actions = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );
        actions.setOpaque(false);

        JButton btnRefresh = tombol(
            "Muat Ulang",
            new Color(235, 238, 243),
            DARK
        );

        JButton btnCetak = tombol(
            "Cetak Laporan Terpilih",
            ORANGE,
            Color.WHITE
        );

        actions.add(btnRefresh);
        actions.add(btnCetak);

        tablePanel.add(actions, BorderLayout.SOUTH);

        center.add(tablePanel, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        add(root);

        // EVENTS
        btnRefresh.addActionListener(e -> tampilData());
        btnCetak.addActionListener(e -> cetakLaporan());
    }

    private JButton tombol(String text, Color bg, Color fg) {

        JButton b = new JButton(text);
        b.setFont(new Font("Arial", Font.BOLD, 12));
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 16, 10, 16));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return b;
    }

    // MENAMPILKAN DATA PENDAFTARAN
    private void tampilData() {

        model.setRowCount(0);

        String sql =
            "SELECT p.id_pendaftaran, " +
            "ps.nim, " +
            "ps.nama AS nama_peserta, " +
            "krs.nama_kursus, " +
            "p.tanggal_daftar " +
            "FROM pendaftaran p " +
            "JOIN peserta ps ON p.id_peserta = ps.id_peserta " +
            "JOIN kelas kls ON p.id_kelas = kls.id_kelas " +
            "JOIN kursus krs ON kls.id_kursus = krs.id_kursus " +
            "ORDER BY p.tanggal_daftar DESC";

        try (
            Connection conn = Database.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                model.addRow(new Object[]{
                    rs.getInt("id_pendaftaran"),
                    rs.getString("nim"),
                    rs.getString("nama_peserta"),
                    rs.getString("nama_kursus"),
                    rs.getTimestamp("tanggal_daftar")
                });
            }

            lblJumlah.setText(
                model.getRowCount() + " Pendaftaran"
            );

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Gagal mengambil data pendaftaran:\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // CETAK LAPORAN BERDASARKAN BARIS YANG DIPILIH
    private void cetakLaporan() {

        int row = tabel.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Pilih data terlebih dahulu.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int modelRow = tabel.convertRowIndexToModel(row);

        int idPendaftaran = Integer.parseInt(
            model.getValueAt(modelRow, 0).toString()
        );

        ReportService.tampilkanLaporanPendaftaran(
            idPendaftaran
        );
    }
}
