
package view;

import id.ac.uinbukittinggi.sikursus.auth.User;
import id.ac.uinbukittinggi.sikursus.auth.UserSession;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class FormPengaturan extends JFrame {

    private final Color NAVY = new Color(25, 35, 55);
    private final Color ORANGE = new Color(244, 81, 30);
    private final Color BACKGROUND = new Color(245, 247, 251);
    private final Color TEXT = new Color(45, 55, 72);
    private final Color MUTED = new Color(120, 130, 148);

    private JPanel panelUtama;
    private JPanel panelKonten;

    private JLabel lblUsername;
    private JLabel lblRole;

    public FormPengaturan() {

        User user = UserSession.getCurrentUser();

        setTitle("SIKURSUS - Pengaturan");
        setSize(850, 650);
        setMinimumSize(new Dimension(750, 550));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        panelUtama = new JPanel(new BorderLayout());
        panelUtama.setBackground(BACKGROUND);

        panelUtama.add(buatHeader(), BorderLayout.NORTH);
        panelUtama.add(buatKonten(user), BorderLayout.CENTER);

        add(panelUtama);
    }

    private JPanel buatHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(22, 28, 22, 28));

        JLabel judul = new JLabel("Pengaturan");
        judul.setFont(new Font("Arial", Font.BOLD, 24));
        judul.setForeground(TEXT);

        JLabel deskripsi = new JLabel(
                "Pengaturan aplikasi SIKURSUS"
        );
        deskripsi.setFont(new Font("Arial", Font.PLAIN, 12));
        deskripsi.setForeground(MUTED);

        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));

        kiri.add(judul);
        kiri.add(Box.createVerticalStrut(5));
        kiri.add(deskripsi);

        header.add(kiri, BorderLayout.WEST);

        return header;
    }

    private JPanel buatKonten(User user) {

        panelKonten = new JPanel();
        panelKonten.setLayout(new BoxLayout(panelKonten, BoxLayout.Y_AXIS));
        panelKonten.setBackground(BACKGROUND);
        panelKonten.setBorder(new EmptyBorder(25, 28, 25, 28));

        panelKonten.add(buatPanelAkun(user));
        panelKonten.add(Box.createVerticalStrut(20));

        panelKonten.add(buatPanelTampilan());
        panelKonten.add(Box.createVerticalStrut(20));

        panelKonten.add(buatPanelInformasi());

        JScrollPane scroll = new JScrollPane(panelKonten);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(scroll);

        return wrapper;
    }

    private JPanel buatPanelAkun(User user) {

        JPanel panel = buatKartu();

        panel.add(judulBagian("Informasi Akun"));
        panel.add(Box.createVerticalStrut(15));

        String username = user != null
                ? user.getUsername() : "Tidak tersedia";

        String role = user != null
                ? user.getRole() : "Tidak tersedia";

        lblUsername = new JLabel(username);
        lblRole = new JLabel(role);

        tambahInformasi(panel, "Username", lblUsername);
        tambahInformasi(panel, "Role", lblRole);

        return panel;
    }

    private JPanel buatPanelTampilan() {

        JPanel panel = buatKartu();

        panel.add(judulBagian("Pengaturan Tampilan"));
        panel.add(Box.createVerticalStrut(15));

        JLabel keterangan = new JLabel(
                "Pilih tema tampilan aplikasi."
        );

        keterangan.setFont(new Font("Arial", Font.PLAIN, 12));
        keterangan.setForeground(MUTED);

        panel.add(keterangan);
        panel.add(Box.createVerticalStrut(12));

        JRadioButton temaTerang =
                new JRadioButton("Tema Terang", true);

        JRadioButton temaGelap =
                new JRadioButton("Tema Gelap");

        temaTerang.setBackground(Color.WHITE);
        temaGelap.setBackground(Color.WHITE);

        temaTerang.setFont(new Font("Arial", Font.PLAIN, 12));
        temaGelap.setFont(new Font("Arial", Font.PLAIN, 12));

        ButtonGroup grupTema = new ButtonGroup();
        grupTema.add(temaTerang);
        grupTema.add(temaGelap);

        temaTerang.setEnabled(false);
        temaGelap.setEnabled(false);

        panel.add(temaTerang);
        panel.add(temaGelap);

        JLabel catatan = new JLabel(
                "Pengaturan tema belum diaktifkan."
        );

        catatan.setFont(new Font("Arial", Font.ITALIC, 10));
        catatan.setForeground(MUTED);

        panel.add(Box.createVerticalStrut(8));
        panel.add(catatan);

        return panel;
    }

    private JPanel buatPanelInformasi() {

        JPanel panel = buatKartu();

        panel.add(judulBagian("Informasi Aplikasi"));
        panel.add(Box.createVerticalStrut(15));

        tambahInformasi(
                panel,
                "Nama Aplikasi",
                new JLabel("SIKURSUS Desktop")
        );

        tambahInformasi(
                panel,
                "Versi",
                new JLabel("1.0")
        );

        tambahInformasi(
                panel,
                "Deskripsi",
                new JLabel("Sistem Informasi Manajemen Kursus")
        );

        return panel;
    }

    private JPanel buatKartu() {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 22, 20, 22));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);

        return panel;
    }

    private JLabel judulBagian(String teks) {

        JLabel label = new JLabel(teks);
        label.setFont(new Font("Arial", Font.BOLD, 16));
        label.setForeground(TEXT);

        return label;
    }

    private void tambahInformasi(
            JPanel panel,
            String judul,
            JLabel nilai) {

        JPanel baris = new JPanel(new BorderLayout());
        baris.setBackground(Color.WHITE);
        baris.setBorder(new EmptyBorder(7, 0, 7, 0));
        baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        JLabel label = new JLabel(judul);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        label.setForeground(MUTED);

        nilai.setFont(new Font("Arial", Font.PLAIN, 12));
        nilai.setForeground(TEXT);

        baris.add(label, BorderLayout.WEST);
        baris.add(nilai, BorderLayout.EAST);

        panel.add(baris);
    }
}
