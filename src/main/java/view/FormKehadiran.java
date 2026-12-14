
package view;

import dao.KehadiranDAO;
import model.Kehadiran;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public class FormKehadiran extends JFrame {

    private final KehadiranDAO dao = new KehadiranDAO();

    private final Color NAVY = new Color(25, 35, 55);
    private final Color ORANGE = new Color(244, 81, 30);
    private final Color BACKGROUND = new Color(245, 247, 251);

    private JComboBox<String> cmbPendaftaran;
    private JComboBox<String> cmbStatus;

    private JTextField txtPertemuan;
    private JTextField txtTanggal;
    private JTextArea txtKeterangan;

    private JTable tabel;
    private DefaultTableModel model;

    private int idTerpilih = -1;

    public FormKehadiran() {

        setTitle("SIKURSUS - Modul Kehadiran");
        setSize(1050, 680);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());

        add(buatHeader(), BorderLayout.NORTH);
        add(buatKonten(), BorderLayout.CENTER);

        loadPendaftaran();
        loadData();

    }

    // HEADER
    private JPanel buatHeader() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(NAVY);
        panel.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel judul = new JLabel("MODUL KEHADIRAN");

        judul.setFont(new Font("Arial", Font.BOLD, 22));
        judul.setForeground(Color.WHITE);

        JLabel subjudul = new JLabel(
                "Manajemen Kehadiran Peserta Kursus"
        );

        subjudul.setFont(new Font("Arial", Font.PLAIN, 12));
        subjudul.setForeground(new Color(200, 210, 225));

        JPanel teks = new JPanel();
        teks.setLayout(new BoxLayout(teks, BoxLayout.Y_AXIS));
        teks.setOpaque(false);

        teks.add(judul);
        teks.add(Box.createVerticalStrut(5));
        teks.add(subjudul);

        panel.add(teks, BorderLayout.WEST);

        return panel;
    }

    // KONTEN
    private JPanel buatKonten() {

        JPanel panel = new JPanel();
        panel.setBackground(BACKGROUND);

        panel.setLayout(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(20, 25, 20, 25));

        panel.add(buatForm(), BorderLayout.NORTH);
        panel.add(buatTabel(), BorderLayout.CENTER);

        return panel;
    }

    // FORM INPUT
    private JPanel buatForm() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(225, 230, 238)
                        ),
                        new EmptyBorder(18, 20, 18, 20)
                )
        );

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(7, 7, 7, 7);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbPendaftaran = new JComboBox<>();

        txtPertemuan = new JTextField();
        txtTanggal = new JTextField();

        txtTanggal.setToolTipText("Format tanggal: yyyy-MM-dd");

        cmbStatus = new JComboBox<>(
                new String[]{
                    "Hadir",
                    "Izin",
                    "Sakit",
                    "Alpa"
                }
        );

        txtKeterangan = new JTextArea(3, 20);
        txtKeterangan.setLineWrap(true);
        txtKeterangan.setWrapStyleWord(true);

        JScrollPane scrollKeterangan =
                new JScrollPane(txtKeterangan);

        tambahField(panel, gbc, 0, 0,
                "Peserta / Pendaftaran",
                cmbPendaftaran);

        tambahField(panel, gbc, 0, 2,
                "Pertemuan",
                txtPertemuan);

        tambahField(panel, gbc, 1, 0,
                "Tanggal (yyyy-MM-dd)",
                txtTanggal);

        tambahField(panel, gbc, 1, 2,
                "Status Kehadiran",
                cmbStatus);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;

        panel.add(new JLabel("Keterangan"), gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.gridwidth = 3;

        panel.add(scrollKeterangan, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 4;

        JPanel tombol = buatTombol();

        panel.add(tombol, gbc);

        return panel;
    }

    private void tambahField(
            JPanel panel,
            GridBagConstraints gbc,
            int baris,
            int kolom,
            String label,
            JComponent field) {

        gbc.gridy = baris;
        gbc.gridx = kolom;
        gbc.gridwidth = 1;

        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));

        panel.add(lbl, gbc);

        gbc.gridx = kolom + 1;

        field.setPreferredSize(new Dimension(180, 32));

        panel.add(field, gbc);
    }

    // TOMBOL
    private JPanel buatTombol() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 5)
        );

        panel.setOpaque(false);

        JButton btnSimpan = tombol("Simpan", ORANGE);
        JButton btnUbah = tombol("Ubah", new Color(52, 120, 210));
        JButton btnHapus = tombol("Hapus", new Color(200, 55, 55));
        JButton btnReset = tombol("Reset", NAVY);

        btnSimpan.addActionListener(e -> simpan());
        btnUbah.addActionListener(e -> ubah());
        btnHapus.addActionListener(e -> hapus());
        btnReset.addActionListener(e -> resetForm());

        panel.add(btnSimpan);
        panel.add(btnUbah);
        panel.add(btnHapus);
        panel.add(btnReset);

        return panel;
    }

    private JButton tombol(String teks, Color warna) {

        JButton button = new JButton(teks);

        button.setBackground(warna);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));

        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 18, 10, 18));
        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    // TABEL
    private JPanel buatTabel() {

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(BACKGROUND);

        JLabel judul = new JLabel("DATA KEHADIRAN PESERTA");

        judul.setFont(new Font("Arial", Font.BOLD, 16));
        judul.setForeground(NAVY);

        model = new DefaultTableModel(
                new String[]{
                    "ID",
                    "ID Pendaftaran",
                    "Pertemuan",
                    "Tanggal",
                    "Status",
                    "Keterangan"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabel = new JTable(model);

        tabel.setRowHeight(27);
        tabel.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        tabel.getTableHeader().setBackground(NAVY);
        tabel.getTableHeader().setForeground(Color.WHITE);
        tabel.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12)
        );

        tabel.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                pilihData();
            }
        });

        JScrollPane scroll = new JScrollPane(tabel);

        panel.add(judul, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    // LOAD PENDAFTARAN
    private void loadPendaftaran() {

        try {

            cmbPendaftaran.removeAllItems();

            List<String> daftar =
                    dao.findAllPendaftaran();

            for (String item : daftar) {
                cmbPendaftaran.addItem(item);
            }

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    // LOAD DATA
    private void loadData() {

        try {

            model.setRowCount(0);

            List<Kehadiran> daftar = dao.findAll();

            for (Kehadiran k : daftar) {

                model.addRow(new Object[]{
                    k.getIdKehadiran(),
                    k.getIdPendaftaran(),
                    k.getPertemuan(),
                    k.getTanggal(),
                    k.getStatus(),
                    k.getKeterangan()
                });
            }

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    // SIMPAN
    private void simpan() {

        if (!validasi()) {
            return;
        }

        try {

            Kehadiran k = ambilInput();

            if (dao.insert(k)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Data kehadiran berhasil disimpan."
                );

                resetForm();
                loadData();
            }

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    // UBAH
    private void ubah() {

        if (idTerpilih == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Pilih data kehadiran terlebih dahulu."
            );

            return;
        }

        if (!validasi()) {
            return;
        }

        try {

            Kehadiran k = ambilInput();
            k.setIdKehadiran(idTerpilih);

            if (dao.update(k)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Data kehadiran berhasil diubah."
                );

                resetForm();
                loadData();
            }

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    // HAPUS
    private void hapus() {

        if (idTerpilih == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Pilih data yang ingin dihapus."
            );

            return;
        }

        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus data kehadiran ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            if (dao.delete(idTerpilih)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Data berhasil dihapus."
                );

                resetForm();
                loadData();
            }

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    // AMBIL INPUT
    private Kehadiran ambilInput() {

        String pilihan =
                (String) cmbPendaftaran.getSelectedItem();

        int idPendaftaran =
                dao.getIdPendaftaran(pilihan);

        int pertemuan =
                Integer.parseInt(txtPertemuan.getText().trim());

        Date tanggal = Date.valueOf(
                txtTanggal.getText().trim()
        );

        String status =
                (String) cmbStatus.getSelectedItem();

        String keterangan =
                txtKeterangan.getText().trim();

        return new Kehadiran(
                idTerpilih,
                idPendaftaran,
                pertemuan,
                tanggal,
                status,
                keterangan
        );
    }

    // VALIDASI
    private boolean validasi() {

        if (cmbPendaftaran.getSelectedItem() == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Pilih peserta terlebih dahulu."
            );

            return false;
        }

        try {

            int id = dao.getIdPendaftaran(
                    (String) cmbPendaftaran.getSelectedItem()
            );

            if (id <= 0) {
                throw new IllegalArgumentException();
            }

            int pertemuan = Integer.parseInt(
                    txtPertemuan.getText().trim()
            );

            if (pertemuan <= 0) {
                throw new IllegalArgumentException();
            }

            Date.valueOf(txtTanggal.getText().trim());

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Periksa kembali ID pendaftaran, "
                    + "pertemuan dan tanggal.\n"
                    + "Tanggal harus menggunakan format yyyy-MM-dd."
            );

            return false;
        }

        return true;
    }

    // PILIH DATA DARI TABEL
    private void pilihData() {

        int baris = tabel.getSelectedRow();

        if (baris == -1) {
            return;
        }

        idTerpilih = Integer.parseInt(
                model.getValueAt(baris, 0).toString()
        );

        int idPendaftaran = Integer.parseInt(
                model.getValueAt(baris, 1).toString()
        );

        txtPertemuan.setText(
                model.getValueAt(baris, 2).toString()
        );

        txtTanggal.setText(
                model.getValueAt(baris, 3).toString()
        );

        cmbStatus.setSelectedItem(
                model.getValueAt(baris, 4).toString()
        );

        txtKeterangan.setText(
                model.getValueAt(baris, 5) == null
                ? ""
                : model.getValueAt(baris, 5).toString()
        );

        for (int i = 0; i < cmbPendaftaran.getItemCount(); i++) {

            String item = cmbPendaftaran.getItemAt(i);

            if (dao.getIdPendaftaran(item) == idPendaftaran) {

                cmbPendaftaran.setSelectedIndex(i);
                break;
            }
        }
    }

    // RESET
    private void resetForm() {

        idTerpilih = -1;

        tabel.clearSelection();

        if (cmbPendaftaran.getItemCount() > 0) {
            cmbPendaftaran.setSelectedIndex(0);
        }

        txtPertemuan.setText("");
        txtTanggal.setText("");
        txtKeterangan.setText("");

        cmbStatus.setSelectedIndex(0);
    }

    // ERROR
    private void tampilkanError(SQLException e) {

        JOptionPane.showMessageDialog(
                this,
                "Terjadi kesalahan database:\n" + e.getMessage(),
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
        );

        e.printStackTrace();
    }
}
