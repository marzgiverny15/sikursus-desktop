
package report;

import java.awt.Color;
import java.math.BigDecimal;
import java.sql.Date;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.JasperCompileManager;

import net.sf.jasperreports.engine.design.JRDesignBand;
import net.sf.jasperreports.engine.design.JRDesignExpression;
import net.sf.jasperreports.engine.design.JRDesignField;
import net.sf.jasperreports.engine.design.JRDesignParameter;
import net.sf.jasperreports.engine.design.JRDesignQuery;
import net.sf.jasperreports.engine.design.JRDesignSection;
import net.sf.jasperreports.engine.design.JRDesignStaticText;
import net.sf.jasperreports.engine.design.JRDesignTextField;
import net.sf.jasperreports.engine.design.JasperDesign;

import net.sf.jasperreports.engine.type.HorizontalTextAlignEnum;
import net.sf.jasperreports.engine.type.WhenNoDataTypeEnum;

public class KuitansiPembayaran {

    private static final Color ORANGE =
            new Color(244, 81, 30);

    private static final Color DARK =
            new Color(35, 45, 65);

    private static final Color MUTED =
            new Color(120, 130, 145);

    public static JasperReport buatLaporan() throws JRException {

        JasperDesign design = new JasperDesign();

        // PENGATURAN HALAMAN
        design.setName("KuitansiPembayaran");
        design.setPageWidth(595);
        design.setPageHeight(842);
        design.setColumnWidth(525);
        design.setLeftMargin(35);
        design.setRightMargin(35);
        design.setTopMargin(35);
        design.setBottomMargin(35);

        design.setWhenNoDataType(
                WhenNoDataTypeEnum.NO_DATA_SECTION
        );

        // PARAMETER ID PEMBAYARAN
        JRDesignParameter parameter =
                new JRDesignParameter();

        parameter.setName("P_ID_PEMBAYARAN");
        parameter.setValueClass(Integer.class);

        design.addParameter(parameter);

        // QUERY DATA KUITANSI
        String sql =
                "SELECT " +
                "pb.id_pembayaran, " +
                "ps.nama AS nama_peserta, " +
                "ps.nim, " +
                "k.nama_kursus, " +
                "COALESCE(kl.nama_kelas, 'Belum ditentukan') AS nama_kelas, " +
                "pb.tanggal_bayar, " +
                "pb.nominal, " +
                "pb.metode, " +
                "pb.status " +
                "FROM pembayaran pb " +
                "JOIN pendaftaran pd " +
                "ON pb.id_pendaftaran = pd.id_pendaftaran " +
                "JOIN peserta ps " +
                "ON pd.id_peserta = ps.id_peserta " +
                "JOIN kursus k " +
                "ON pd.id_kursus = k.id_kursus " +
                "LEFT JOIN kelas kl " +
                "ON pd.id_kelas = kl.id_kelas " +
                "WHERE pb.id_pembayaran = $P{P_ID_PEMBAYARAN}";

        JRDesignQuery query = new JRDesignQuery();
        query.setText(sql);

        design.setQuery(query);

        // FIELD DATA
        tambahField(design, "id_pembayaran", Integer.class);
        tambahField(design, "nama_peserta", String.class);
        tambahField(design, "nim", String.class);
        tambahField(design, "nama_kursus", String.class);
        tambahField(design, "nama_kelas", String.class);
        tambahField(design, "tanggal_bayar", Date.class);
        tambahField(design, "nominal", BigDecimal.class);
        tambahField(design, "metode", String.class);
        tambahField(design, "status", String.class);

        // DETAIL BAND
        JRDesignBand detail = new JRDesignBand();
        detail.setHeight(640);

        // HEADER
        tambahTeks(
                detail,
                "SIKURSUS",
                0, 0, 525, 32,
                24, true, ORANGE
        );

        tambahTeks(
                detail,
                "BUKTI PEMBAYARAN",
                0, 42, 525, 30,
                19, true, DARK
        );

        tambahTeks(
                detail,
                "Kuitansi resmi pembayaran kursus",
                0, 75, 525, 22,
                11, false, MUTED
        );

        // NOMOR KUITANSI
        tambahTeks(
                detail,
                "Nomor Kuitansi",
                0, 125, 150, 25,
                11, true, DARK
        );

        tambahFieldTeks(
                detail,
                "\"KWT-\" + $F{id_pembayaran}",
                165, 125, 350, 25,
                12, true, ORANGE
        );

        // INFORMASI PESERTA
        tambahTeks(
                detail,
                "INFORMASI PESERTA",
                0, 175, 525, 25,
                13, true, ORANGE
        );

        tambahPasangan(
                detail,
                "Nama Peserta",
                "$F{nama_peserta}",
                215
        );

        tambahPasangan(
                detail,
                "NIM",
                "$F{nim}",
                250
        );

        // INFORMASI KURSUS
        tambahTeks(
                detail,
                "INFORMASI KURSUS",
                0, 305, 525, 25,
                13, true, ORANGE
        );

        tambahPasangan(
                detail,
                "Nama Kursus",
                "$F{nama_kursus}",
                345
        );

        tambahPasangan(
                detail,
                "Nama Kelas",
                "$F{nama_kelas}",
                380
        );

        // INFORMASI PEMBAYARAN
        tambahTeks(
                detail,
                "INFORMASI PEMBAYARAN",
                0, 435, 525, 25,
                13, true, ORANGE
        );

        tambahPasangan(
                detail,
                "Tanggal Bayar",
                "$F{tanggal_bayar}",
                475
        );

        // NOMINAL RUPIAH
        tambahTeks(
                detail,
                "Nominal",
                0, 510, 155, 25,
                11, true, DARK
        );

        tambahTeks(
                detail,
                ":",
                155, 510, 10, 25,
                11, true, DARK
        );

        tambahFieldTeks(
                detail,
                "\"Rp \" + new java.text.DecimalFormat(" +
                "\"#,##0\", " +
                "new java.text.DecimalFormatSymbols(" +
                "java.util.Locale.forLanguageTag(\"id-ID\")))" +
                ".format($F{nominal})",
                170, 510, 345, 25,
                11, false, DARK
        );

        tambahPasangan(
                detail,
                "Metode",
                "$F{metode}",
                545
        );

        tambahPasangan(
                detail,
                "Status",
                "$F{status}",
                580
        );

        // UCAPAN TERIMA KASIH
        tambahTeks(
                detail,
                "Terima kasih telah melakukan pembayaran.",
                0, 615, 525, 22,
                10, false, MUTED
        );

        // TAMBAHKAN DETAIL KE LAPORAN
        JRDesignSection section =
                (JRDesignSection) design.getDetailSection();

        section.addBand(detail);

        // KOMPILE DESAIN MENJADI JASPER REPORT
        return JasperCompileManager.compileReport(design);
    }

    // MENAMBAHKAN FIELD DATABASE
    private static void tambahField(
            JasperDesign design,
            String nama,
            Class<?> tipe
    ) throws JRException {

        JRDesignField field = new JRDesignField();

        field.setName(nama);
        field.setValueClass(tipe);

        design.addField(field);
    }

    // MENAMBAHKAN TEKS STATIS
    private static void tambahTeks(
            JRDesignBand band,
            String isi,
            int x,
            int y,
            int width,
            int height,
            int ukuran,
            boolean bold,
            Color warna
    ) {

        JRDesignStaticText text =
                new JRDesignStaticText();

        text.setX(x);
        text.setY(y);
        text.setWidth(width);
        text.setHeight(height);
        text.setText(isi);

        text.setFontName("SansSerif");
        text.setFontSize((float) ukuran);
        text.setBold(bold);
        text.setForecolor(warna);

        text.setHorizontalTextAlign(
                HorizontalTextAlignEnum.LEFT
        );

        band.addElement(text);
    }

    // MENAMBAHKAN FIELD DINAMIS
    private static void tambahFieldTeks(
            JRDesignBand band,
            String expression,
            int x,
            int y,
            int width,
            int height,
            int ukuran,
            boolean bold,
            Color warna
    ) {

        JRDesignTextField field =
                new JRDesignTextField();

        field.setX(x);
        field.setY(y);
        field.setWidth(width);
        field.setHeight(height);

        field.setExpression(
                new JRDesignExpression(expression)
        );

        field.setFontName("SansSerif");
        field.setFontSize((float) ukuran);
        field.setBold(bold);
        field.setForecolor(warna);
        field.setBlankWhenNull(true);

        band.addElement(field);
    }

    // MENAMBAHKAN LABEL DAN NILAI
    private static void tambahPasangan(
            JRDesignBand band,
            String label,
            String expression,
            int y
    ) {

        tambahTeks(
                band,
                label,
                0, y, 155, 25,
                11, true, DARK
        );

        tambahTeks(
                band,
                ":",
                155, y, 10, 25,
                11, true, DARK
        );

        tambahFieldTeks(
                band,
                expression,
                170, y, 345, 25,
                11, false, DARK
        );
    }
}
