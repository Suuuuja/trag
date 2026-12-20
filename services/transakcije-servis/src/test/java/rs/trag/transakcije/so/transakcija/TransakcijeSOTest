package rs.trag.transakcije.so.transakcija;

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
import rs.trag.transakcije.domen.VrstaTransakcije;
import rs.trag.transakcije.repozitorijum.KategorijaRepository;
import rs.trag.transakcije.repozitorijum.NovcanikRepository;
import rs.trag.transakcije.repozitorijum.TransakcijaRepository;
import rs.trag.transakcije.so.PrekrsenUgovorException;
import rs.trag.transakcije.so.novcanik.BrisanjeNovcanika;
import rs.trag.transakcije.so.novcanik.ObrisiNovcanikSO;

@SpringBootTest
class TransakcijeSOTest {

    private static final Long ANA = 1L;
    private static final Long MARKO = 2L;
    private static final LocalDate DANAS = LocalDate.now();

    @Autowired
    private UnesiTransakcijuSO unesi;

    @Autowired
    private ObrisiTransakcijuSO obrisi;

    @Autowired
    private ObrisiNovcanikSO obrisiNovcanik;

    @Autowired
    private TransakcijaRepository transakcije;

    @Autowired
    private NovcanikRepository novcanici;

    @Autowired
    private KategorijaRepository kategorije;

    private Novcanik kes;
    private Kategorija hrana;
    private Kategorija plata;

    @BeforeEach
    void pripremi() {
        transakcije.deleteAllInBatch();
        novcanici.deleteAllInBatch();
        kategorije.deleteAllInBatch();
        kes = novcanici.save(new Novcanik(ANA, "Kes", TipNovcanika.GOTOVINA, new BigDecimal("1000.00")));
        hrana = kategorije.save(Kategorija.glavna(ANA, "Hrana", VrstaTransakcije.TROSAK));
        plata = kategorije.save(Kategorija.glavna(ANA, "Plata", VrstaTransakcije.PRIHOD));
    }

    @AfterEach
    void pocisti() {
        transakcije.deleteAllInBatch();
    }

    private UnosTransakcije trosak(String iznos) {
        return unesi.izvrsi(new NovaTransakcija(ANA, VrstaTransakcije.TROSAK, new BigDecimal(iznos),
                DANAS, "test", kes.getId(), hrana.getId()));
    }

    private UnosTransakcije prihod(String iznos) {
        return unesi.izvrsi(new NovaTransakcija(ANA, VrstaTransakcije.PRIHOD, new BigDecimal(iznos),
                DANAS, "test", kes.getId(), plata.getId()));
    }

    private BigDecimal stanjeUBazi() {
        return novcanici.findById(kes.getId()).orElseThrow().getStanje();
    }

    @Test
    void trosakUmanjujeStanje() {
        UnosTransakcije rezultat = trosak("450");

        assertEquals(0, rezultat.stanjePosle().compareTo(new BigDecimal("550")));
        assertEquals(0, stanjeUBazi().compareTo(new BigDecimal("550")));
    }

    @Test
    void prihodUvecavaStanje() {
        prihod("2000");

        assertEquals(0, stanjeUBazi().compareTo(new BigDecimal("3000")));
    }

    @Test
    void odbijaTrosakVeciOdStanja() {
        assertThrows(PrekrsenUgovorException.class, () -> trosak("1500"));

        assertEquals(0, stanjeUBazi().compareTo(new BigDecimal("1000")));
        assertEquals(0, transakcije.count());
    }

    @Test
    void odbijaKategorijuPogresneVrste() {
        NovaTransakcija trosakNaPlatu = new NovaTransakcija(ANA, VrstaTransakcije.TROSAK, new BigDecimal("100"),
                DANAS, "kafa", kes.getId(), plata.getId());

        assertThrows(PrekrsenUgovorException.class, () -> unesi.izvrsi(trosakNaPlatu));
    }

    @Test
    void odbijaDatumUBuducnosti() {
        NovaTransakcija sutra = new NovaTransakcija(ANA, VrstaTransakcije.TROSAK, new BigDecimal("100"),
                DANAS.plusDays(1), "kafa", kes.getId(), hrana.getId());

        assertThrows(PrekrsenUgovorException.class, () -> unesi.izvrsi(sutra));
    }

    @Test
    void odbijaTudjiNovcanik() {
        NovaTransakcija markova = new NovaTransakcija(MARKO, VrstaTransakcije.TROSAK, new BigDecimal("100"),
                DANAS, "kafa", kes.getId(), hrana.getId());

        assertThrows(PrekrsenUgovorException.class, () -> unesi.izvrsi(markova));
        assertEquals(0, stanjeUBazi().compareTo(new BigDecimal("1000")));
    }

    @Test
    void brisanjeTroskaVracaNovac() {
        UnosTransakcije kafa = trosak("450");

        obrisi.izvrsi(new BrisanjeTransakcije(ANA, kafa.transakcija().getId()));

        assertEquals(0, stanjeUBazi().compareTo(new BigDecimal("1000")));
        assertFalse(transakcije.existsById(kafa.transakcija().getId()));
    }

    @Test
    void odbijaBrisanjePrihodaKadaJeNovacPotrosen() {
        UnosTransakcije stipendija = prihod("2000");
        trosak("2500");

        assertThrows(PrekrsenUgovorException.class,
                () -> obrisi.izvrsi(new BrisanjeTransakcije(ANA, stipendija.transakcija().getId())));
        assertEquals(0, stanjeUBazi().compareTo(new BigDecimal("500")));
    }

    @Test
    void novcanikSaTransakcijamaNeMozeDaSeObrise() {
        prihod("500");
        trosak("1500");

        assertThrows(PrekrsenUgovorException.class,
                () -> obrisiNovcanik.izvrsi(new BrisanjeNovcanika(kes.getId(), ANA)));
    }
}