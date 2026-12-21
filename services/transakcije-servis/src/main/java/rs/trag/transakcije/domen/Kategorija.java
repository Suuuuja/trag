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
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "kategorija",
        uniqueConstraints = @UniqueConstraint(columnNames = {"korisnik_id", "nadkategorija_id", "naziv"}))
public class Kategorija {

    public static final int MAKS_DUZINA_NAZIVA = 50;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "korisnik_id", nullable = false)
    private Long korisnikId;

    @Column(nullable = false, length = MAKS_DUZINA_NAZIVA)
    private String naziv;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private VrstaTransakcije vrsta;

    @ManyToOne
    @JoinColumn(name = "nadkategorija_id")
    private Kategorija nadkategorija;

    protected Kategorija() {
    }

    private Kategorija(Long korisnikId, String naziv, VrstaTransakcije vrsta, Kategorija nadkategorija) {
        this.korisnikId = korisnikId;
        this.naziv = naziv;
        this.vrsta = vrsta;
        this.nadkategorija = nadkategorija;
    }

    public static Kategorija glavna(Long korisnikId, String naziv, VrstaTransakcije vrsta) {
        return new Kategorija(korisnikId, naziv, vrsta, null);
    }

    public static Kategorija podkategorija(String naziv, Kategorija nadkategorija) {
        return new Kategorija(nadkategorija.korisnikId, naziv, nadkategorija.vrsta, nadkategorija);
    }

    public void preimenuj(String noviNaziv) {
        this.naziv = noviNaziv;
    }

    public Kategorija glavnaKategorija() {
        Kategorija trenutna = this;
        while (trenutna.nadkategorija != null) {
            trenutna = trenutna.nadkategorija;
        }
        return trenutna;
    }

    public boolean pripada(Long korisnik) {
        return korisnikId.equals(korisnik);
    }

    public Long getNadkategorijaId() {
        return nadkategorija == null ? null : nadkategorija.getId();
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

    public VrstaTransakcije getVrsta() {
        return vrsta;
    }

    public Kategorija getNadkategorija() {
        return nadkategorija;
    }
}
