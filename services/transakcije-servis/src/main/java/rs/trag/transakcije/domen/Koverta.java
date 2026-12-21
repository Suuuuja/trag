package rs.trag.transakcije.domen;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Entity
@Table(name = "koverta", uniqueConstraints = @UniqueConstraint(columnNames = {"kategorija_id"}))
public class Koverta {

    public static final String NAZIV_STEDNJE = "Štednja";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "korisnik_id", nullable = false)
    private Long korisnikId;

    @ManyToOne
    @JoinColumn(name = "kategorija_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Kategorija kategorija;

    @Column(nullable = false)
    private boolean stednja;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal stanje;

    protected Koverta() {
    }

    private Koverta(Long korisnikId, Kategorija kategorija, boolean stednja) {
        this.korisnikId = korisnikId;
        this.kategorija = kategorija;
        this.stednja = stednja;
        this.stanje = BigDecimal.ZERO;
    }

    public static Koverta za(Kategorija glavnaKategorija) {
        return new Koverta(glavnaKategorija.getKorisnikId(), glavnaKategorija, false);
    }

    public static Koverta stednja(Long korisnikId) {
        return new Koverta(korisnikId, null, true);
    }

    public void uplati(BigDecimal iznos) {
        stanje = stanje.add(iznos);
    }

    public void isplati(BigDecimal iznos) {
        stanje = stanje.subtract(iznos);
    }

    public boolean pripada(Long korisnik) {
        return korisnikId.equals(korisnik);
    }

    public String getNaziv() {
        return stednja ? NAZIV_STEDNJE : kategorija.getNaziv();
    }

    public Long getId() {
        return id;
    }

    public Long getKorisnikId() {
        return korisnikId;
    }

    public Kategorija getKategorija() {
        return kategorija;
    }

    public boolean isStednja() {
        return stednja;
    }

    public BigDecimal getStanje() {
        return stanje;
    }
}
