
package model;

import java.math.BigDecimal;
import java.sql.Date;

public class Pembayaran {
    private int idPembayaran;
    private Date tanggalBayar;
    private BigDecimal nominal;
    private String metode;
    private String status;
    private int idPendaftaran;

    // Constructor untuk mengambil data pembayaran
    public Pembayaran(int idPembayaran, Date tanggalBayar,
                      BigDecimal nominal, String metode,
                      String status, int idPendaftaran) {
        this.idPembayaran = idPembayaran;
        this.tanggalBayar = tanggalBayar;
        this.nominal = nominal;
        this.metode = metode;
        this.status = status;
        this.idPendaftaran = idPendaftaran;
    }

    // Constructor untuk menyimpan pembayaran baru
    public Pembayaran(Date tanggalBayar, BigDecimal nominal,
                      String metode, String status,
                      int idPendaftaran) {
        this.tanggalBayar = tanggalBayar;
        this.nominal = nominal;
        this.metode = metode;
        this.status = status;
        this.idPendaftaran = idPendaftaran;
    }

    public int getIdPembayaran() {
        return idPembayaran;
    }

    public void setIdPembayaran(int idPembayaran) {
        this.idPembayaran = idPembayaran;
    }

    public Date getTanggalBayar() {
        return tanggalBayar;
    }

    public void setTanggalBayar(Date tanggalBayar) {
        this.tanggalBayar = tanggalBayar;
    }

    public BigDecimal getNominal() {
        return nominal;
    }

    public void setNominal(BigDecimal nominal) {
        this.nominal = nominal;
    }

    public String getMetode() {
        return metode;
    }

    public void setMetode(String metode) {
        this.metode = metode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getIdPendaftaran() {
        return idPendaftaran;
    }

    public void setIdPendaftaran(int idPendaftaran) {
        this.idPendaftaran = idPendaftaran;
    }
}
