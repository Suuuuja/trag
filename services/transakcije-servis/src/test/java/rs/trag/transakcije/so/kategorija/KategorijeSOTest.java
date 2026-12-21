package rs.trag.transakcije.so.kategorija;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import rs.trag.transakcije.domen.Kategorija;
import rs.trag.transakcije.domen.Novcanik;
import rs.trag.transakcije.domen.TipNovcanika;
import rs.trag.transakcije.domen.Transakcija;
import rs.trag.transakcije.domen.VrstaTransakcije;
import rs.trag.transakcije.repozitorijum.KategorijaRepository;
import rs.trag.transakcije.repozitorijum.NovcanikRepository;
import rs.trag.transakcije.repozitorijum.TransakcijaRepository;
import rs.trag.transakcije.so.PrekrsenUgovorException;

@SpringBootTest
class KategorijeSOTest {

    private static final Long ANA = 1L;
    private static final Long MARKO = 2L;
    private static final int POCETNI_SKUP = 57;

    @Autowired
    private VratiKategorijeSO vrati;

    @Autowired
    private KreirajKategorijuSO kreiraj;

    @Autowired
    private IzmeniKategorijuSO izmeni;

    @Autowired
    private ObrisiKategorijuSO obrisi;

    @Autowired
    private KategorijaRepository kategorije;

    @Autowired
    private NovcanikRepository novcanici;

    @Autowired
    private TransakcijaRepository transakcije;

    @BeforeEach
    void ocistiBazu() {
        transakcije.deleteAllInBatch();
        novcanici.deleteAllInBatch();
        kategorije.deleteAllInBatch();
    }

    @AfterEach
    void pocisti() {
        transakcije.deleteAllInBatch();
    }

    private Kategorija glavna(String naziv) {
        return kreiraj.izvrsi(new NovaKategorija(ANA, naziv, VrstaTransakcije.TROSAK, null));
    }

    @Test
    void prvoOtvaranjeDajePocetniSkup() {
        assertEquals(POCETNI_SKUP, vrati.izvrsi(ANA).size());
    }

    @Test
    void ponovnoOtvaranjeNeDupliraSkup() {
        vrati.izvrsi(ANA);
        vrati.izvrsi(ANA);

        assertEquals(POCETNI_SKUP, kategorije.countByKorisnikId(ANA));
    }

    @Test
    void korisnikKojiVecImaKategorijeNeDobijaPocetniSkup() {
        kreiraj.izvrsi(new NovaKategorija(MARKO, "Plata", VrstaTransakcije.PRIHOD, null));

        assertEquals(1, vrati.izvrsi(MARKO).size());
        assertEquals(POCETNI_SKUP, vrati.izvrsi(ANA).size());
    }

    @Test
    void podkategorijaNasledjujeVrstuNadkategorije() {
        Kategorija hrana = glavna("Hrana");

        Kategorija dostava = kreiraj.izvrsi(new NovaKategorija(ANA, "Dostava", VrstaTransakcije.PRIHOD, hrana.getId()));

        assertEquals(VrstaTransakcije.TROSAK, dostava.getVrsta());
        assertEquals(hrana.getId(), dostava.getNadkategorijaId());
    }

    @Test
    void odbijaIstiNazivPodIstomNadkategorijom() {
        Kategorija hrana = glavna("Hrana");
        kreiraj.izvrsi(new NovaKategorija(ANA, "Dostava", null, hrana.getId()));

        assertThrows(PrekrsenUgovorException.class,
                () -> kreiraj.izvrsi(new NovaKategorija(ANA, "Dostava", null, hrana.getId())));
    }

    @Test
    void dozvoljavaIstiNazivPodRazlicitimNadkategorijama() {
        Kategorija hrana = glavna("Hrana");
        Kategorija prevoz = glavna("Prevoz");

        kreiraj.izvrsi(new NovaKategorija(ANA, "Ostalo", null, hrana.getId()));
        kreiraj.izvrsi(new NovaKategorija(ANA, "Ostalo", null, prevoz.getId()));

        assertEquals(4, kategorije.countByKorisnikId(ANA));
    }

    @Test
    void odbijaGlavnuKategorijuBezVrste() {
        assertThrows(PrekrsenUgovorException.class,
                () -> kreiraj.izvrsi(new NovaKategorija(ANA, "Hrana", null, null)));
    }

    @Test
    void odbijaTudjuNadkategoriju() {
        Kategorija aninaHrana = glavna("Hrana");

        assertThrows(PrekrsenUgovorException.class,
                () -> kreiraj.izvrsi(new NovaKategorija(MARKO, "Moja", null, aninaHrana.getId())));
    }

    @Test
    void preimenujeKategoriju() {
        Kategorija hrana = glavna("Hrana");

        izmeni.izvrsi(new IzmenaKategorije(ANA, hrana.getId(), "Hrana i piće"));

        assertEquals("Hrana i piće", kategorije.findById(hrana.getId()).orElseThrow().getNaziv());
    }

    @Test
    void odbijaPreimenovanjeUNazivKojiVecPostojiNaIstomMestu() {
        glavna("Hrana");
        Kategorija prevoz = glavna("Prevoz");

        assertThrows(PrekrsenUgovorException.class,
                () -> izmeni.izvrsi(new IzmenaKategorije(ANA, prevoz.getId(), "Hrana")));
    }

    @Test
    void dozvoljavaDaNazivOstaneIsti() {
        Kategorija hrana = glavna("Hrana");

        assertDoesNotThrow(() -> izmeni.izvrsi(new IzmenaKategorije(ANA, hrana.getId(), "Hrana")));
    }

    @Test
    void odbijaIzmenuTudjeKategorije() {
        Kategorija aninaHrana = glavna("Hrana");

        assertThrows(PrekrsenUgovorException.class,
                () -> izmeni.izvrsi(new IzmenaKategorije(MARKO, aninaHrana.getId(), "Markova")));
    }

    @Test
    void brisePraznuKategoriju() {
        Kategorija hobi = glavna("Hobi");

        obrisi.izvrsi(new BrisanjeKategorije(ANA, hobi.getId()));

        assertFalse(kategorije.existsById(hobi.getId()));
    }

    @Test
    void odbijaBrisanjeKategorijeSaPodkategorijama() {
        Kategorija hrana = glavna("Hrana");
        kreiraj.izvrsi(new NovaKategorija(ANA, "Namirnice", null, hrana.getId()));

        assertThrows(PrekrsenUgovorException.class,
                () -> obrisi.izvrsi(new BrisanjeKategorije(ANA, hrana.getId())));
    }

    @Test
    void odbijaBrisanjeKategorijeSaTransakcijama() {
        Kategorija hrana = glavna("Hrana");
        Novcanik kes = novcanici.save(new Novcanik(ANA, "Kes", TipNovcanika.GOTOVINA, new BigDecimal("1000")));
        transakcije.save(new Transakcija(ANA, VrstaTransakcije.TROSAK, new BigDecimal("100"), LocalDate.now(),
                "test", kes, hrana));

        assertThrows(PrekrsenUgovorException.class,
                () -> obrisi.izvrsi(new BrisanjeKategorije(ANA, hrana.getId())));
        assertEquals(1, kategorije.countByKorisnikId(ANA));
    }
}