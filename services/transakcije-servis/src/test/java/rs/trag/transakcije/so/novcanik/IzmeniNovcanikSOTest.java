package rs.trag.transakcije.so.novcanik;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import rs.trag.transakcije.domen.Novcanik;
import rs.trag.transakcije.domen.TipNovcanika;
import rs.trag.transakcije.repozitorijum.NovcanikRepository;
import rs.trag.transakcije.so.PrekrsenUgovorException;

@SpringBootTest
class IzmeniNovcanikSOTest {

    private static final Long ANA = 1L;
    private static final Long MARKO = 2L;

    @Autowired
    private IzmeniNovcanikSO so;

    @Autowired
    private KreirajNovcanikSO kreiraj;

    @Autowired
    private NovcanikRepository novcanici;

    private Novcanik aninKes;

    @BeforeEach
    void pripremi() {
        novcanici.deleteAll();
        aninKes = kreiraj.izvrsi(new Novcanik(ANA, "Keš", TipNovcanika.GOTOVINA, new BigDecimal("500.00")));
    }

    @Test
    void menjaNazivITip() {
        Novcanik rezultat = so.izvrsi(
                new IzmenaNovcanika(aninKes.getId(), ANA, "Kartica Intesa", TipNovcanika.KARTICA));

        assertEquals("Kartica Intesa", rezultat.getNaziv());
        assertEquals(TipNovcanika.KARTICA, rezultat.getTip());
    }

    @Test
    void neMenjaStanje() {
        so.izvrsi(new IzmenaNovcanika(aninKes.getId(), ANA, "Novčanik", TipNovcanika.GOTOVINA));

        Novcanik izBaze = novcanici.findById(aninKes.getId()).orElseThrow();
        assertEquals(0, izBaze.getStanje().compareTo(new BigDecimal("500.00")));
    }

    @Test
    void odbijaTudjiNovcanik() {
        IzmenaNovcanika izmena = new IzmenaNovcanika(aninKes.getId(), MARKO, "Moj", TipNovcanika.GOTOVINA);

        assertThrows(PrekrsenUgovorException.class, () -> so.izvrsi(izmena));
        assertEquals("Keš", novcanici.findById(aninKes.getId()).orElseThrow().getNaziv());
    }

    @Test
    void odbijaNazivKojiKorisnikVecIma() {
        kreiraj.izvrsi(new Novcanik(ANA, "Tekući", TipNovcanika.TEKUCI_RACUN, BigDecimal.ZERO));

        IzmenaNovcanika izmena = new IzmenaNovcanika(aninKes.getId(), ANA, "Tekući", TipNovcanika.GOTOVINA);

        assertThrows(PrekrsenUgovorException.class, () -> so.izvrsi(izmena));
    }

    @Test
    void dozvoljavaIstiNazivKaoPre() {
        Novcanik rezultat = so.izvrsi(
                new IzmenaNovcanika(aninKes.getId(), ANA, "Keš", TipNovcanika.KARTICA));

        assertEquals(TipNovcanika.KARTICA, rezultat.getTip());
    }

    @Test
    void odbijaNepostojeciNovcanik() {
        IzmenaNovcanika izmena = new IzmenaNovcanika(999_999L, ANA, "Keš", TipNovcanika.GOTOVINA);

        assertThrows(PrekrsenUgovorException.class, () -> so.izvrsi(izmena));
    }
}