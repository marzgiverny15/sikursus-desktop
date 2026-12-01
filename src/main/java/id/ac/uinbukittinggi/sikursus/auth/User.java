
package id.ac.uinbukittinggi.sikursus.auth;

public class User {

    private int id;
    private String username;
    private String password;
    private String role;
    private String namaLengkap;
    private String email;
    private String noHp;
    private String fotoProfil;
    private String statusAkun;

    public User(int id, String username, String password, String role) {
        this(id, username, password, role,
             "", "", "", "", "AKTIF");
    }

    public User(int id, String username, String password, String role,
                String namaLengkap, String email, String noHp,
                String fotoProfil, String statusAkun) {

        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.namaLengkap = namaLengkap;
        this.email = email;
        this.noHp = noHp;
        this.fotoProfil = fotoProfil;
        this.statusAkun = statusAkun;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public String getEmail() {
        return email;
    }

    public String getNoHp() {
        return noHp;
    }

    public String getFotoProfil() {
        return fotoProfil;
    }

    public String getStatusAkun() {
        return statusAkun;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public void setFotoProfil(String fotoProfil) {
        this.fotoProfil = fotoProfil;
    }

    public void setStatusAkun(String statusAkun) {
        this.statusAkun = statusAkun;
    }
}
