
package view;

import id.ac.uinbukittinggi.sikursus.auth.User;
import id.ac.uinbukittinggi.sikursus.auth.UserDAO;
import id.ac.uinbukittinggi.sikursus.auth.UserSession;
import id.ac.uinbukittinggi.sikursus.auth.LoginFrame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class FormProfil extends JFrame {

    private final Color NAVY = new Color(25, 35, 55);
    private final Color ORANGE = new Color(244, 81, 30);
    private final Color BACKGROUND = new Color(245, 247, 251);
    private final Color TEXT = new Color(45, 55, 72);
    private final Color MUTED = new Color(120, 130, 148);

    private JTextField txtUsername;
    private JTextField txtNama;
    private JTextField txtEmail;
    private JTextField txtNoHp;
    private JTextField txtRole;
    private JTextField txtStatus;
    private JTextField txtFoto;

    private JPasswordField txtPasswordLama;
    private JPasswordField txtPasswordBaru;
    private JPasswordField txtKonfirmasi;

    private JCheckBox chkLihatPassword;

    private JLabel lblFoto;

    private final UserDAO userDAO = new UserDAO();

    private User user;
    private String fotoProfil = "";

    public FormProfil() {

        user = UserSession.getCurrentUser();

        if (user == null) {
            JOptionPane.showMessageDialog(
                null,
                "Sesi pengguna tidak ditemukan. Silakan login kembali."
            );

            SwingUtilities.invokeLater(() -> {
                new LoginFrame().setVisible(true);
            });

            dispose();
            return;
        }

        setTitle("SIKURSUS - Profil Saya");
        setSize(950, 720);
        setMinimumSize(new Dimension(850, 650));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        getContentPane().setBackground(BACKGROUND);

        add(buatHeader(), BorderLayout.NORTH);
        add(buatKonten(), BorderLayout.CENTER);

        isiDataProfil();
    }

    // HEADER
    private JPanel buatHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(22, 30, 22, 30));

        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("Profil Saya");
        judul.setFont(new Font("Arial", Font.BOLD, 23));
        judul.setForeground(TEXT);

        JLabel deskripsi = new JLabel(
            "Kelola informasi akun dan keamanan pengguna SIKURSUS."
        );
        deskripsi.setFont(new Font("Arial", Font.PLAIN, 12));
        deskripsi.setForeground(MUTED);

        kiri.add(judul);
        kiri.add(Box.createVerticalStrut(5));
        kiri.add(deskripsi);

        header.add(kiri, BorderLayout.WEST);

        return header;
    }

    // KONTEN
    private JScrollPane buatKonten() {

        JPanel utama = new JPanel();
        utama.setBackground(BACKGROUND);
        utama.setLayout(new BoxLayout(utama, BoxLayout.Y_AXIS));
        utama.setBorder(new EmptyBorder(25, 30, 30, 30));

        utama.add(buatPanelInformasi());
        utama.add(Box.createVerticalStrut(20));
        utama.add(buatPanelPassword());

        JScrollPane scroll = new JScrollPane(utama);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        return scroll;
    }

    // INFORMASI PROFIL
    private JPanel buatPanelInformasi() {

        JPanel panel = new JPanel(new BorderLayout(25, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel fotoPanel = new JPanel();
        fotoPanel.setBackground(Color.WHITE);
        fotoPanel.setLayout(new BoxLayout(fotoPanel, BoxLayout.Y_AXIS));

        lblFoto = new JLabel("FOTO");
        lblFoto.setPreferredSize(new Dimension(145, 145));
        lblFoto.setMinimumSize(new Dimension(145, 145));
        lblFoto.setMaximumSize(new Dimension(145, 145));
        lblFoto.setOpaque(true);
        lblFoto.setBackground(new Color(235, 238, 243));
        lblFoto.setForeground(MUTED);
        lblFoto.setFont(new Font("Arial", Font.BOLD, 15));
        lblFoto.setHorizontalAlignment(SwingConstants.CENTER);
        lblFoto.setVerticalAlignment(SwingConstants.CENTER);
        lblFoto.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnFoto = new JButton("Pilih Foto");
        btnFoto.setFont(new Font("Arial", Font.BOLD, 11));
        btnFoto.setBackground(ORANGE);
        btnFoto.setForeground(Color.WHITE);
        btnFoto.setFocusPainted(false);
        btnFoto.setBorderPainted(false);
        btnFoto.setAlignmentX(Component.CENTER_ALIGNMENT);

        btnFoto.addActionListener(e -> pilihFoto());

        fotoPanel.add(lblFoto);
        fotoPanel.add(Box.createVerticalStrut(12));
        fotoPanel.add(btnFoto);

        JPanel form = new JPanel(new GridLayout(0, 2, 15, 12));
        form.setOpaque(false);

        txtUsername = buatField();
        txtRole = buatField();
        txtStatus = buatField();
        txtNama = buatField();
        txtEmail = buatField();
        txtNoHp = buatField();
        txtFoto = buatField();

        // Username dapat diedit
        txtUsername.setEditable(true);

        // Role dan status tetap tidak dapat diedit
        txtRole.setEditable(false);
        txtStatus.setEditable(false);

        // Lokasi foto hanya ditampilkan
        txtFoto.setEditable(false);

        tambahField(form, "Username", txtUsername);
        tambahField(form, "Role", txtRole);
        tambahField(form, "Status Akun", txtStatus);
        tambahField(form, "Nama Lengkap", txtNama);
        tambahField(form, "Email", txtEmail);
        tambahField(form, "Nomor HP", txtNoHp);
        tambahField(form, "Lokasi Foto", txtFoto);

        panel.add(fotoPanel, BorderLayout.WEST);
        panel.add(form, BorderLayout.CENTER);

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.setOpaque(false);

        JButton btnSimpan = buatTombol("Simpan Perubahan");
        btnSimpan.addActionListener(e -> simpanProfil());

        bawah.add(btnSimpan);

        panel.add(bawah, BorderLayout.SOUTH);

        return panel;
    }

    // PANEL PASSWORD
    private JPanel buatPanelPassword() {

        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel isi = new JPanel(new GridLayout(0, 2, 15, 12));
        isi.setOpaque(false);

        txtPasswordLama = buatPasswordField();
        txtPasswordBaru = buatPasswordField();
        txtKonfirmasi = buatPasswordField();

        tambahField(isi, "Password Lama", txtPasswordLama);
        tambahField(isi, "Password Baru", txtPasswordBaru);
        tambahField(isi, "Konfirmasi Password", txtKonfirmasi);

        JLabel judul = new JLabel("Keamanan Akun");
        judul.setFont(new Font("Arial", Font.BOLD, 18));
        judul.setForeground(TEXT);

        chkLihatPassword = new JCheckBox("Lihat Password");
        chkLihatPassword.setFont(new Font("Arial", Font.PLAIN, 12));
        chkLihatPassword.setForeground(TEXT);
        chkLihatPassword.setBackground(Color.WHITE);
        chkLihatPassword.setFocusPainted(false);

        chkLihatPassword.addActionListener(e -> {
            if (chkLihatPassword.isSelected()) {
                txtPasswordLama.setEchoChar((char) 0);
                txtPasswordBaru.setEchoChar((char) 0);
                txtKonfirmasi.setEchoChar((char) 0);
            } else {
                txtPasswordLama.setEchoChar('\u2022');
                txtPasswordBaru.setEchoChar('\u2022');
                txtKonfirmasi.setEchoChar('\u2022');
            }
        });

        JButton btnGanti = buatTombol("Ganti Password");
        btnGanti.addActionListener(e -> gantiPassword());

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setOpaque(false);

        bawah.add(chkLihatPassword, BorderLayout.WEST);

        JPanel tombolPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );
        tombolPanel.setOpaque(false);
        tombolPanel.add(btnGanti);

        bawah.add(tombolPanel, BorderLayout.EAST);

        panel.add(judul, BorderLayout.NORTH);
        panel.add(isi, BorderLayout.CENTER);
        panel.add(bawah, BorderLayout.SOUTH);

        return panel;
    }

    // FIELD
    private JTextField buatField() {

        JTextField field = new JTextField();

        field.setFont(new Font("Arial", Font.PLAIN, 12));
        field.setForeground(TEXT);
        field.setBackground(Color.WHITE);

        field.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(215, 220, 230)
                ),
                new EmptyBorder(8, 10, 8, 10)
            )
        );

        return field;
    }

    private JPasswordField buatPasswordField() {

        JPasswordField field = new JPasswordField();

        field.setFont(new Font("Arial", Font.PLAIN, 12));
        field.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(215, 220, 230)
                ),
                new EmptyBorder(8, 10, 8, 10)
            )
        );

        return field;
    }

    private void tambahField(
        JPanel panel,
        String label,
        JComponent field
    ) {

        JPanel item = new JPanel(new BorderLayout(5, 5));
        item.setOpaque(false);

        JLabel judul = new JLabel(label);
        judul.setFont(new Font("Arial", Font.BOLD, 11));
        judul.setForeground(TEXT);

        item.add(judul, BorderLayout.NORTH);
        item.add(field, BorderLayout.CENTER);

        panel.add(item);
    }

    private JButton buatTombol(String teks) {

        JButton button = new JButton(teks);

        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(ORANGE);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(160, 38));

        return button;
    }

    // ISI DATA PROFIL
    private void isiDataProfil() {

        User data = userDAO.getUserById(user.getId());

        if (data == null) {
            JOptionPane.showMessageDialog(
                this,
                "Gagal mengambil data profil dari database.",
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        user = data;

        txtUsername.setText(data.getUsername());
        txtRole.setText(data.getRole());
        txtStatus.setText(data.getStatusAkun());
        txtNama.setText(data.getNamaLengkap());
        txtEmail.setText(data.getEmail());
        txtNoHp.setText(data.getNoHp());

        fotoProfil = data.getFotoProfil() == null
            ? "" : data.getFotoProfil();

        txtFoto.setText(fotoProfil);

        tampilkanFoto();
    }

    // PILIH FOTO
    private void pilihFoto() {

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Foto Profil");

        int hasil = chooser.showOpenDialog(this);

        if (hasil == JFileChooser.APPROVE_OPTION) {

            File file = chooser.getSelectedFile();
            String nama = file.getName().toLowerCase();

            if (!nama.endsWith(".jpg")
                && !nama.endsWith(".jpeg")
                && !nama.endsWith(".png")) {

                JOptionPane.showMessageDialog(
                    this,
                    "Pilih foto berformat JPG, JPEG, atau PNG."
                );

                return;
            }

            fotoProfil = file.getAbsolutePath();
            txtFoto.setText(fotoProfil);

            tampilkanFoto();
        }
    }

    // TAMPILKAN FOTO
    private void tampilkanFoto() {

        if (fotoProfil == null || fotoProfil.trim().isEmpty()) {
            lblFoto.setIcon(null);
            lblFoto.setText("FOTO");
            return;
        }

        try {
            BufferedImage image = ImageIO.read(
                new File(fotoProfil)
            );

            if (image == null) {
                throw new Exception("File foto tidak valid.");
            }

            Image scaled = image.getScaledInstance(
                145, 145, Image.SCALE_SMOOTH
            );

            lblFoto.setText("");
            lblFoto.setIcon(new ImageIcon(scaled));

        } catch (Exception e) {
            lblFoto.setIcon(null);
            lblFoto.setText("FOTO");
        }
    }

    // SIMPAN PROFIL
    private void simpanProfil() {

        String username = txtUsername.getText().trim();
        String nama = txtNama.getText().trim();
        String email = txtEmail.getText().trim();
        String noHp = txtNoHp.getText().trim();

        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Username harus diisi."
            );
            txtUsername.requestFocus();
            return;
        }

        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Nama lengkap harus diisi."
            );
            txtNama.requestFocus();
            return;
        }

        if (!email.isEmpty()
            && !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

            JOptionPane.showMessageDialog(
                this,
                "Format email tidak valid."
            );
            txtEmail.requestFocus();
            return;
        }

        boolean berhasil = userDAO.updateProfile(
            user.getId(),
            username,
            nama,
            email,
            noHp,
            fotoProfil
        );

        if (berhasil) {

            User dataTerbaru = userDAO.getUserById(user.getId());

            if (dataTerbaru != null) {
                UserSession.setCurrentUser(dataTerbaru);
                user = dataTerbaru;
            }

            JOptionPane.showMessageDialog(
                this,
                "Perubahan profil berhasil disimpan.",
                "Berhasil",
                JOptionPane.INFORMATION_MESSAGE
            );

            isiDataProfil();

        } else {

            JOptionPane.showMessageDialog(
                this,
                "Gagal menyimpan perubahan profil. "
                + "Pastikan username belum digunakan akun lain.",
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // GANTI PASSWORD
    private void gantiPassword() {

        String lama = new String(txtPasswordLama.getPassword());
        String baru = new String(txtPasswordBaru.getPassword());
        String konfirmasi = new String(txtKonfirmasi.getPassword());

        if (lama.trim().isEmpty()
            || baru.trim().isEmpty()
            || konfirmasi.trim().isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Semua kolom password harus diisi."
            );
            return;
        }

        if (!baru.equals(konfirmasi)) {
            JOptionPane.showMessageDialog(
                this,
                "Konfirmasi password tidak cocok."
            );
            return;
        }

        if (lama.equals(baru)) {
            JOptionPane.showMessageDialog(
                this,
                "Password baru tidak boleh sama dengan password lama."
            );
            return;
        }

        boolean berhasil = userDAO.changePassword(
            user.getId(),
            lama,
            baru,
            konfirmasi
        );

        if (berhasil) {

            JOptionPane.showMessageDialog(
                this,
                "Password berhasil diperbarui.\n"
                + "Anda akan diarahkan ke halaman login.\n"
                + "Silakan login menggunakan password baru.",
                "Password Berhasil Diubah",
                JOptionPane.INFORMATION_MESSAGE
            );

            kembaliKeLogin();

        } else {

            JOptionPane.showMessageDialog(
                this,
                "Gagal mengganti password. "
                + "Pastikan password lama benar dan data baru valid.",
                "Ganti Password",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // KEMBALI KE LOGIN SETELAH PASSWORD BERHASIL DIUBAH
    private void kembaliKeLogin() {

        // Hapus sesi pengguna
        UserSession.logout();

        // Buat dan tampilkan halaman login baru
        LoginFrame login = new LoginFrame();
        login.setVisible(true);

        // Tutup seluruh jendela aplikasi selain halaman login
        Window[] semuaJendela = Window.getWindows();

        for (Window jendela : semuaJendela) {
            if (jendela != login) {
                jendela.dispose();
            }
        }
    }
}
