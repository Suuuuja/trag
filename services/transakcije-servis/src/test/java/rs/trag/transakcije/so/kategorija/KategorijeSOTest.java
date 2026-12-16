package rs.trag.transakcije.so.kategorija;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import rs.trag.transakcije.domen.Kategorija;
import rs.trag.transakcije.domen.VrstaTransakcije;
import rs.trag.transakcije.repozitorijum.KategorijaRepository;
import rs.trag.transakcije.so.PrekrsenUgovorException;

@SpringBootTest
class KategorijeSOTest {

    private static final Long ANA = 1L;
    private static final Long MARKO = 2L;
    private static final int POCETNI_SKUP = 57;

    @Autowired
    private KreirajPocetneKategorijeSO pocetne;

    @Autowired
    private KreirajKategorijuSO kreiraj;

    @Autowired
    private VratiKategorijeSO vrati;

    @Autowired
    private KategorijaRepository kategorije;

    @BeforeEach
    void ocistiBazu() {
        kategorije.deleteAllInBatch();
    }

    @Test
    void kreiraCeoPocetniSkup() {
        pocetne.izvrsi(ANA);

        assertEquals(POCETNI_SKUP, kategorije.countByKorisnikId(ANA));
    }

    @Test
    void pocetniSkupSeKreiraSamoJednom() {
        pocetne.izvrsi(ANA);

        assertThrows(PrekrsenUgovorException.class, () -> pocetne.izvrsi(ANA));
        assertEquals(POCETNI_SKUP, kategorije.countByKorisnikId(ANA));
    }

    @Test
    void podkategorijaNasledjujeVrstuNadkategorije() {
        Kategorija hrana = kreiraj.izvrsi(new NovaKategorija(ANA, "Hrana", VrstaTransakcije.TROSAK, null));

        Kategorija dostava = kreiraj.izvrsi(new NovaKategorija(ANA, "Dostava", VrstaTransakcije.PRIHOD, hrana.getId()));

        assertEquals(VrstaTransakcije.TROSAK, dostava.getVrsta());
        assertEquals(hrana.getId(), dostava.getNadkategorijaId());
    }

    @Test
    void odbijaIstiNazivPodIstomNadkategorijom() {
        Kategorija hrana = kreiraj.izvrsi(new NovaKategorija(ANA, "Hrana", VrstaTransakcije.TROSAK, null));
        kreiraj.izvrsi(new NovaKategorija(ANA, "Dostava", null, hrana.getId()));

        assertThrows(PrekrsenUgovorException.class,
                () -> kreiraj.izvrsi(new NovaKategorija(ANA, "Dostava", null, hrana.getId())));
    }

    @Test
    void dozvoljavaIstiNazivPodRazlicitimNadkategorijama() {
        Kategorija hrana = kreiraj.izvrsi(new NovaKategorija(ANA, "Hrana", VrstaTransakcije.TROSAK, null));
        Kategorija prevoz = kreiraj.izvrsi(new NovaKategorija(ANA, "Prevoz", VrstaTransakcije.TROSAK, null));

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
        Kategorija aninaHrana = kreiraj.izvrsi(new NovaKategorija(ANA, "Hrana", VrstaTransakcije.TROSAK, null));

        assertThrows(PrekrsenUgovorException.class,
                () -> kreiraj.izvrsi(new NovaKategorija(MARKO, "Moja", null, aninaHrana.getId())));
    }

    @Test
    void vracaSamoKategorijeKorisnika() {
        pocetne.izvrsi(ANA);
        kreiraj.izvrsi(new NovaKategorija(MARKO, "Plata", VrstaTransakcije.PRIHOD, null));

        assertEquals(POCETNI_SKUP, vrati.izvrsi(ANA).size());
        assertEquals(1, vrati.izvrsi(MARKO).size());
    }
}