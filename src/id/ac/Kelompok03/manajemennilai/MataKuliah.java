package id.ac.kelompok03.manajemennilai.model;

public class MataKuliah {

    private int idMk;
    private String kodeMk;
    private String namaMk;
    private int sks;

    public MataKuliah(
            int idMk,
            String kodeMk,
            String namaMk,
            int sks) {

        this.idMk = idMk;
        this.kodeMk = kodeMk;
        this.namaMk = namaMk;
        this.sks = sks;
    }

    public int getIdMk() {
        return idMk;
    }

    public void setIdMk(int idMk) {
        this.idMk = idMk;
    }

    public String getKodeMk() {
        return kodeMk;
    }

    public void setKodeMk(String kodeMk) {
        this.kodeMk = kodeMk;
    }

    public String getNamaMk() {
        return namaMk;
    }

    public void setNamaMk(String namaMk) {
        this.namaMk = namaMk;
    }

    public int getSks() {
        return sks;
    }

    public void setSks(int sks) {
        this.sks = sks;
    }
}