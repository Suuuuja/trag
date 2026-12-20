package rs.trag.transakcije.domen;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;

@Entity
@Table(name = "novcanik",
        uniqueConstraints = @UniqueConstraint(columnNames = {"korisnik_id", "naziv"}))
public class Novcanik {

    public static final int MAKS_DUZINA_NAZIVA = 50;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "korisnik_id", nullable = false)
    private Long korisnikId;

    @Column(nullable = false, length = MAKS_DUZINA_NAZIVA)
    private String naziv;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipNovcanika tip;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal stanje;

    protected Novcanik() {
    }

    public Novcanik(Long korisnikId, String naziv, TipNovcanika tip, BigDecimal stanje) {
        this.korisnikId = korisnikId;
        this.naziv = naziv;
        this.tip = tip;
        this.stanje = stanje;
    }

    public void izmeni(String noviNaziv, TipNovcanika noviTip) {
        this.naziv = noviNaziv;
        this.tip = noviTip;
    }

    public void primeni(VrstaTransakcije vrsta, BigDecimal iznos) {
        if (vrsta == VrstaTransakcije.TROSAK) {
            stanje = stanje.subtract(iznos);
        } else {
            stanje = stanje.add(iznos);
        }
    }

    public void ponisti(VrstaTransakcije vrsta, BigDecimal iznos) {
        if (vrsta == VrstaTransakcije.TROSAK) {
            stanje = stanje.add(iznos);
        } else {
            stanje = stanje.subtract(iznos);
        }
    }

    public boolean pripada(Long korisnik) {
        return korisnikId.equals(korisnik);
    }

    public Long getId() {
        return id;
    }

    public Long getKorisnikId() {
        return korisnikId;
    }

    public String getNaziv() {
        return naziv;
    }

    public TipNovcanika getTip() {
        return tip;
    }

    public BigDecimal getStanje() {
        return stanje;
    }
}