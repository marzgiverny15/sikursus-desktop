
package view;

import dao.PembayaranDAO;
import dao.PembayaranDAO.PendaftaranOption;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import java.awt.*;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public class FormPembayaran extends JFrame {

    private final Color ORANGE = new Color(244, 81, 30);
    private final Color DARK = new Color(35, 45, 65);
    private final Color BG = new Color(245, 247, 251);

    private JTable tabel;
    private DefaultTableModel model;
    private JLabel lblJumlah;

    private JComboBox<PendaftaranOption> cmbPendaftaran;
    private JTextField txtTanggal;
    private JTextField txtNominal;
    private JComboBox<String> cmbMetode;
    private JComboBox<String> cmbStatus;

    private JButton btnSimpan;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnReset;
    private JButton btnCetakSemua;
    private JButton btnCetakKuitansi;

    private final PembayaranDAO pembayaranDAO =
            new PembayaranDAO();

    public FormPembayaran() {

        setTitle("SIKURSUS - Data Pembayaran");
        setSize(1250, 850);
        setMinimumSize(new Dimension(1050, 700));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initComponents();
        tampilPendaftaran();
        tampilData();
    }

    private void initComponents() {

        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(22, 25, 22, 25));

        // HEADER
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("Data Pembayaran");
        judul.setFont(new Font("Arial", Font.BOLD, 27));
        judul.setForeground(DARK);

        JLabel deskripsi = new JLabel(
            "Kelola data pembayaran dan cetak kuitansi berdasarkan transaksi."
        );
        deskripsi.setFont(new Font("Arial", Font.PLAIN, 13));
        deskripsi.setForeground(new Color(120, 130, 145));

        header.add(judul);
        header.add(Box.createVerticalStrut(6));
        header.add(deskripsi);

        root.add(header, BorderLayout.NORTH);

        // CENTER
        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setOpaque(false);

        // SUMMARY
        JPanel summary = new JPanel(new BorderLayout());
        summary.setBackground(Color.WHITE);
        summary.setBorder(new EmptyBorder(12, 18, 12, 18));

        JPanel summaryText = new JPanel();
        summaryText.setOpaque(false);
        summaryText.setLayout(new BoxLayout(
            summaryText, BoxLayout.Y_AXIS
        ));

        JLabel labelJumlah = new JLabel("TOTAL PEMBAYARAN");
        labelJumlah.setFont(new Font("Arial", Font.BOLD, 11));
        labelJumlah.setForeground(new Color(130, 140, 155));

        lblJumlah = new JLabel("0 Pembayaran");
        lblJumlah.setFont(new Font("Arial", Font.BOLD, 23));
        lblJumlah.setForeground(ORANGE);

        summaryText.add(labelJumlah);
        summaryText.add(Box.createVerticalStrut(5));
        summaryText.add(lblJumlah);

        summary.add(summaryText, BorderLayout.WEST);
        center.add(summary, BorderLayout.NORTH);

        // PANEL UTAMA
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);

        // FORM INPUT
        JPanel formPanel = new JPanel(new BorderLayout(0, 12));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(15, 18, 15, 18));

        JLabel labelForm = new JLabel("Form Pembayaran");
        labelForm.setFont(new Font("Arial", Font.BOLD, 16));
        labelForm.setForeground(DARK);

        formPanel.add(labelForm, BorderLayout.NORTH);

        JPanel inputPanel = new JPanel(new GridLayout(2, 3, 15, 12));
        inputPanel.setOpaque(false);

        cmbPendaftaran = new JComboBox<>();
        txtTanggal = new JTextField();
        txtNominal = new JTextField();

        cmbMetode = new JComboBox<>(new String[]{
            "Transfer",
            "Tunai",
            "E-Wallet"
        });

        cmbStatus = new JComboBox<>(new String[]{
            "Lunas",
            "Belum Lunas"
        });

        inputPanel.add(fieldPanel(
            "Pendaftaran", cmbPendaftaran
        ));

        inputPanel.add(fieldPanel(
            "Tanggal Bayar (YYYY-MM-DD)", txtTanggal
        ));

        inputPanel.add(fieldPanel(
            "Nominal (Rp)", txtNominal
        ));

        inputPanel.add(fieldPanel(
            "Metode Pembayaran", cmbMetode
        ));

        inputPanel.add(fieldPanel(
            "Status Pembayaran", cmbStatus
        ));

        formPanel.add(inputPanel, BorderLayout.CENTER);

        // TOMBOL CRUD
        JPanel crudButtons = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 0)
        );
        crudButtons.setOpaque(false);

        btnSimpan = tombol("Simpan", ORANGE, Color.WHITE);
        btnUbah = tombol("Ubah", DARK, Color.WHITE);
        btnHapus = tombol("Hapus", new Color(200, 55, 55), Color.WHITE);
        btnReset = tombol("Reset", new Color(235, 238, 243), DARK);

        crudButtons.add(btnSimpan);
        crudButtons.add(btnUbah);
        crudButtons.add(btnHapus);
        crudButtons.add(btnReset);

        formPanel.add(crudButtons, BorderLayout.SOUTH);

        content.add(formPanel, BorderLayout.NORTH);

        // TABLE PANEL
        JPanel tablePanel = new JPanel(new BorderLayout(0, 12));
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(new EmptyBorder(15, 18, 15, 18));

        JLabel labelTabel = new JLabel("Daftar Pembayaran");
        labelTabel.setFont(new Font("Arial", Font.BOLD, 16));
        labelTabel.setForeground(DARK);

        tablePanel.add(labelTabel, BorderLayout.NORTH);

        // TABLE MODEL
        model = new DefaultTableModel(
            new Object[]{
                "ID Pembayaran",
                "NIM",
                "Nama Peserta",
                "Kursus",
                "Kelas",
                "Tanggal Bayar",
                "Nominal",
                "Metode",
                "Status"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabel = new JTable(model);
        tabel.setRowHeight(34);
        tabel.setFont(new Font("Arial", Font.PLAIN, 12));
        tabel.setForeground(DARK);
        tabel.setSelectionBackground(new Color(255, 235, 225));
        tabel.setSelectionForeground(DARK);
        tabel.setShowVerticalLines(false);
        tabel.setGridColor(new Color(235, 238, 243));
        tabel.setIntercellSpacing(new Dimension(0, 1));
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // SORT TABLE
        tabel.setAutoCreateRowSorter(true);

        JTableHeader th = tabel.getTableHeader();
        th.setFont(new Font("Arial", Font.BOLD, 12));
        th.setBackground(new Color(245, 247, 250));
        th.setForeground(DARK);
        th.setPreferredSize(new Dimension(0, 38));
        th.setReorderingAllowed(false);

        int[] lebarKolom = {
            100, 100, 170, 160, 130, 120, 120, 100, 90
        };

        for (int i = 0; i < lebarKolom.length; i++) {
            tabel.getColumnModel()
                 .getColumn(i)
                 .setPreferredWidth(lebarKolom[i]);
        }

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createLineBorder(
            new Color(230, 233, 238)
        ));

        tablePanel.add(scroll, BorderLayout.CENTER);

        // TOMBOL CETAK DAN REFRESH
        JPanel actions = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 8, 0)
        );
        actions.setOpaque(false);

        JButton btnRefresh = tombol(
            "Muat Ulang",
            new Color(235, 238, 243),
            DARK
        );

        btnCetakSemua = tombol(
            "Cetak Semua",
            DARK,
            Color.WHITE
        );

        btnCetakKuitansi = tombol(
            "Cetak Kuitansi",
            ORANGE,
            Color.WHITE
        );

        actions.add(btnRefresh);
        actions.add(btnCetakSemua);
        actions.add(btnCetakKuitansi);

        tablePanel.add(actions, BorderLayout.SOUTH);

        content.add(tablePanel, BorderLayout.CENTER);

        center.add(content, BorderLayout.CENTER);

        root.add(center, BorderLayout.CENTER);

        add(root);

        // EVENTS
        btnSimpan.addActionListener(e -> simpanPembayaran());
        btnUbah.addActionListener(e -> ubahPembayaran());
        btnHapus.addActionListener(e -> hapusPembayaran());
        btnReset.addActionListener(e -> resetForm());

        btnRefresh.addActionListener(e -> {
            tampilPendaftaran();
            tampilData();
            resetForm();
        });

        btnCetakSemua.addActionListener(e ->
            ReportService.tampilkanLaporanPembayaran()
        );

        btnCetakKuitansi.addActionListener(e ->
            cetakKuitansi()
        );

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });
    }

    // PANEL LABEL DAN INPUT
    private JPanel fieldPanel(String label, JComponent input) {

        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setOpaque(false);

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.BOLD, 11));
        lbl.setForeground(DARK);

        input.setFont(new Font("Arial", Font.PLAIN, 12));
        input.setPreferredSize(new Dimension(100, 32));

        panel.add(lbl, BorderLayout.NORTH);
        panel.add(input, BorderLayout.CENTER);

        return panel;
    }

    // DESAIN TOMBOL
    private JButton tombol(String text, Color bg, Color fg) {

        JButton b = new JButton(text);
        b.setFont(new Font("Arial", Font.BOLD, 12));
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(9, 14, 9, 14));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return b;
    }

    // MENGAMBIL DATA PENDAFTARAN
    private void tampilPendaftaran() {

        cmbPendaftaran.removeAllItems();

        try {

            List<PendaftaranOption> data =
                pembayaranDAO.getAllPendaftaranOptions();

            for (PendaftaranOption option : data) {
                cmbPendaftaran.addItem(option);
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Gagal mengambil data pendaftaran:\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // MENAMPILKAN DATA PEMBAYARAN
    private void tampilData() {

        model.setRowCount(0);

        try {

            List<Object[]> data =
                pembayaranDAO.getAllPembayaran();

            for (Object[] row : data) {
                model.addRow(row);
            }

            lblJumlah.setText(
                model.getRowCount() + " Pembayaran"
            );

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Gagal mengambil data pembayaran:\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // VALIDASI INPUT
    private boolean validasiInput() {

        if (cmbPendaftaran.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(
                this, "Pilih pendaftaran terlebih dahulu."
            );
            return false;
        }

        if (txtTanggal.getText().trim().isEmpty()
                || txtNominal.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                this, "Tanggal dan nominal wajib diisi."
            );
            return false;
        }

        try {
            Date.valueOf(txtTanggal.getText().trim());
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                this,
                "Format tanggal harus YYYY-MM-DD.\nContoh: 2026-12-08"
            );
            return false;
        }

        try {

            BigDecimal nominal =
                new BigDecimal(txtNominal.getText().trim());

            if (nominal.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(
                    this, "Nominal harus lebih dari 0."
                );
                return false;
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this, "Nominal harus berupa angka yang valid."
            );
            return false;
        }

        return true;
    }

    // SIMPAN PEMBAYARAN
    private void simpanPembayaran() {

        if (!validasiInput()) {
            return;
        }

        PendaftaranOption pilihan =
            (PendaftaranOption) cmbPendaftaran.getSelectedItem();

        try {

            boolean berhasil = pembayaranDAO.insertPembayaran(
                pilihan.getIdPendaftaran(),
                Date.valueOf(txtTanggal.getText().trim()),
                new BigDecimal(txtNominal.getText().trim()),
                cmbMetode.getSelectedItem().toString(),
                cmbStatus.getSelectedItem().toString()
            );

            if (berhasil) {

                JOptionPane.showMessageDialog(
                    this, "Pembayaran berhasil disimpan."
                );

                tampilData();
                resetForm();
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Gagal menyimpan pembayaran:\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // MENGAMBIL ID PEMBAYARAN TERPILIH
    private int getIdPembayaranTerpilih() {

        int row = tabel.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Pilih data pembayaran terlebih dahulu.",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return -1;
        }

        int modelRow = tabel.convertRowIndexToModel(row);

        return Integer.parseInt(
            model.getValueAt(modelRow, 0).toString()
        );
    }

    // UBAH PEMBAYARAN
    private void ubahPembayaran() {

        int id = getIdPembayaranTerpilih();

        if (id == -1 || !validasiInput()) {
            return;
        }

        PendaftaranOption pilihan =
            (PendaftaranOption) cmbPendaftaran.getSelectedItem();

        try {

            boolean berhasil = pembayaranDAO.updatePembayaran(
                id,
                pilihan.getIdPendaftaran(),
                Date.valueOf(txtTanggal.getText().trim()),
                new BigDecimal(txtNominal.getText().trim()),
                cmbMetode.getSelectedItem().toString(),
                cmbStatus.getSelectedItem().toString()
            );

            if (berhasil) {

                JOptionPane.showMessageDialog(
                    this, "Data pembayaran berhasil diubah."
                );

                tampilData();
                resetForm();
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Gagal mengubah pembayaran:\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // HAPUS PEMBAYARAN
    private void hapusPembayaran() {

        int id = getIdPembayaranTerpilih();

        if (id == -1) {
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin menghapus pembayaran ID " + id + "?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            boolean berhasil =
                pembayaranDAO.deletePembayaran(id);

            if (berhasil) {

                JOptionPane.showMessageDialog(
                    this, "Pembayaran berhasil dihapus."
                );

                tampilData();
                resetForm();
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Gagal menghapus pembayaran:\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // MENGISI FORM BERDASARKAN BARIS TERPILIH
    private void isiFormDariTabel() {

        int row = tabel.getSelectedRow();

        if (row == -1) {
            return;
        }

        int modelRow = tabel.convertRowIndexToModel(row);

        String nim =
            model.getValueAt(modelRow, 1).toString();

        String nama =
            model.getValueAt(modelRow, 2).toString();

        String kursus =
            model.getValueAt(modelRow, 3).toString();

        for (int i = 0; i < cmbPendaftaran.getItemCount(); i++) {

            PendaftaranOption option =
                cmbPendaftaran.getItemAt(i);

            if (option.toString().contains(nama + " - " + kursus)) {
                cmbPendaftaran.setSelectedIndex(i);
                break;
            }
        }

        Object tanggal = model.getValueAt(modelRow, 5);
        Object nominal = model.getValueAt(modelRow, 6);
        Object metode = model.getValueAt(modelRow, 7);
        Object status = model.getValueAt(modelRow, 8);

        txtTanggal.setText(tanggal == null ? "" : tanggal.toString());
        txtNominal.setText(nominal == null ? "" : nominal.toString());

        if (metode != null) {
            cmbMetode.setSelectedItem(metode.toString());
        }

        if (status != null) {
            cmbStatus.setSelectedItem(status.toString());
        }
    }

    // RESET FORM
    private void resetForm() {

        tabel.clearSelection();

        if (cmbPendaftaran.getItemCount() > 0) {
            cmbPendaftaran.setSelectedIndex(0);
        }

        txtTanggal.setText("");
        txtNominal.setText("");

        cmbMetode.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
    }

    // CETAK KUITANSI BERDASARKAN PEMBAYARAN TERPILIH
    private void cetakKuitansi() {

        int id = getIdPembayaranTerpilih();

        if (id == -1) {
            return;
        }

        ReportService.tampilkanKuitansiPembayaran(id);
    }
}
