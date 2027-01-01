package id.ac.kelompok03.manajemennilai.model;
import java.math.BigDecimal;

public class Nilai {
    private int idNilai;
    private BigDecimal nilaiTugas, nilaiUts, nilaiUas, nilaiAkhir;
    private String nilaiHuruf;
    private String statusPublikasi = "DRAFT";

    public Nilai(BigDecimal tugas, BigDecimal uts, BigDecimal uas) {
        this.nilaiTugas = tugas; this.nilaiUts = uts; this.nilaiUas = uas;
    }
    public BigDecimal getNilaiTugas() { return nilaiTugas; }
    public BigDecimal getNilaiUts() { return nilaiUts; }
    public BigDecimal getNilaiUas() { return nilaiUas; }
}
