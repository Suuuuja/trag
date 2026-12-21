package rs.trag.transakcije.domen;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "upozorenje")
public class Upozorenje {

    public static final int MAKS_DUZINA_PORUKE = 300;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "korisnik_id", nullable = false)
    private Long korisnikId;

    @Column(nullable = false, length = MAKS_DUZINA_PORUKE)
    private String poruka;

    @Column(nullable = false)
    private LocalDateTime vreme;

    @Column(name = "koverta_id")
    private Long kovertaId;

    protected Upozorenje() {
    }

    public Upozorenje(Long korisnikId, String poruka) {
        this(korisnikId, poruka, null);
    }

    public Upozorenje(Long korisnikId, String poruka, Long kovertaId) {
        this.korisnikId = korisnikId;
        this.poruka = poruka;
        this.kovertaId = kovertaId;
        this.vreme = LocalDateTime.now();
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

    public String getPoruka() {
        return poruka;
    }

    public LocalDateTime getVreme() {
        return vreme;
    }

    public Long getKovertaId() {
        return kovertaId;
    }
}
