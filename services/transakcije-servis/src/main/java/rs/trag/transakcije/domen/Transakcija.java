package rs.trag.transakcije.domen;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "transakcija")
public class Transakcija {

    public static final int MAKS_DUZINA_OPISA = 200;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "korisnik_id", nullable = false)
    private Long korisnikId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private VrstaTransakcije vrsta;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal iznos;

    @Column(nullable = false)
    private LocalDate datum;

    @Column(length = MAKS_DUZINA_OPISA)
    private String opis;

    @ManyToOne(optional = false)
    @JoinColumn(name = "novcanik_id", nullable = false)
    private Novcanik novcanik;

    @ManyToOne(optional = false)
    @JoinColumn(name = "kategorija_id", nullable = false)
    private Kategorija kategorija;

    protected Transakcija() {
    }

    public Transakcija(Long korisnikId, VrstaTransakcije vrsta, BigDecimal iznos, LocalDate datum,
                       String opis, Novcanik novcanik, Kategorija kategorija) {
        this.korisnikId = korisnikId;
        this.vrsta = vrsta;
        this.iznos = iznos;
        this.datum = datum;
        this.opis = opis;
        this.novcanik = novcanik;
        this.kategorija = kategorija;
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

    public VrstaTransakcije getVrsta() {
        return vrsta;
    }

    public BigDecimal getIznos() {
        return iznos;
    }

    public LocalDate getDatum() {
        return datum;
    }

    public String getOpis() {
        return opis;
    }

    public Novcanik getNovcanik() {
        return novcanik;
    }

    public Kategorija getKategorija() {
        return kategorija;
    }
}