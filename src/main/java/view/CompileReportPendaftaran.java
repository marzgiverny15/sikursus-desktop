
package view;

import net.sf.jasperreports.engine.JasperCompileManager;
import javax.swing.JOptionPane;

public class CompileReportPendaftaran {

    public static void main(String[] args) {
        try {
            String source = "src/main/resources/report/Laporan_Data_Pendaftaran.jrxml";
            String destination = "src/main/resources/report/Laporan_Data_Pendaftaran.jasper";

            JasperCompileManager.compileReportToFile(
                source,
                destination
            );

            JOptionPane.showMessageDialog(
                null,
                "Laporan pendaftaran berhasil dikompilasi!\n"
                + destination
            );

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                null,
                "Gagal kompilasi laporan:\n" + e.getMessage(),
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
            );
            e.printStackTrace();
        }
    }
}
