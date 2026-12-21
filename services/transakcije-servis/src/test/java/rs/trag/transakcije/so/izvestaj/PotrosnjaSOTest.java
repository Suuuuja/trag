package rs.trag.transakcije.so.izvestaj;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import rs.trag.transakcije.domen.Kategorija;
import rs.trag.transakcije.domen.Novcanik;
import rs.trag.transakcije.domen.TipNovcanika;
import rs.trag.transakcije.domen.VrstaTransakcije;
import rs.trag.transakcije.potrosnja.PotrosnjaKategorije;
import rs.trag.transakcije.repozitorijum.KategorijaRepository;
import rs.trag.transakcije.repozitorijum.NovcanikRepository;
import rs.trag.transakcije.repozitorijum.TransakcijaRepository;
import rs.trag.transakcije.so.PrekrsenUgovorException;
import rs.trag.transakcije.so.transakcija.NovaTransakcija;
import rs.trag.transakcije.so.transakcija.UnesiTransakcijuSO;

@SpringBootTest
class PotrosnjaSOTest {

    private static final Long ANA = 1L;
    private static final Long MARKO = 2L;
    private static final LocalDate DANAS = LocalDate.now();
    private static final PeriodPotrosnje POSLEDNJA_NEDELJA = new PeriodPotrosnje(ANA, DANAS.minusDays(7), DANAS);

    @Autowired
    private VratiPotrosnjuPoKategorijamaSO potrosnja;

    @Autowired
    private UnesiTransakcijuSO unesi;

    @Autowired
    private TransakcijaRepository transakcije;

    @Autowired
    private NovcanikRepository novcanici;

    @Autowired
    private KategorijaRepository kategorije;

    private Novcanik kes;
    private Kategorija hrana;
    private Kategorija namirnice;
    private Kategorija restorani;
    private Kategorija prevoz;
    private Kategorija plata;

    @BeforeEach
    void pripremi() {
        transakcije.deleteAllInBatch();
        novcanici.deleteAllInBatch();
        kategorije.deleteAllInBatch();
        kes = novcanici.save(new Novcanik(ANA, "Kes", TipNovcanika.GOTOVINA, new BigDecimal("10000.00")));
        hrana = kategorije.save(Kategorija.glavna(ANA, "Hrana", VrstaTransakcije.TROSAK));
        namirnice = kategorije.save(Kategorija.podkategorija("Namirnice", hrana));
        restorani = kategorije.save(Kategorija.podkategorija("Restorani", hrana));
        prevoz = kategorije.save(Kategorija.glavna(ANA, "Prevoz", VrstaTransakcije.TROSAK));
        plata = kategorije.save(Kategorija.glavna(ANA, "Plata", VrstaTransakcije.PRIHOD));
    }

    @AfterEach
    void pocisti() {
        transakcije.deleteAllInBatch();
    }

    private void unesi(Kategorija kategorija, String iznos, LocalDate datum) {
        unesi.izvrsi(new NovaTransakcija(ANA, kategorija.getVrsta(), new BigDecimal(iznos), datum, "test",
                kes.getId(), kategorija.getId()));
    }

    private static PotrosnjaKategorije nadji(List<PotrosnjaKategorije> stablo, String naziv) {
        return stablo.stream().filter(k -> k.naziv().equals(naziv)).findFirst().orElseThrow();
    }

    private static void jednako(String ocekivano, BigDecimal stvarno) {
        assertEquals(0, new BigDecimal(ocekivano).compareTo(stvarno),
                "Očekivano " + ocekivano + ", dobijeno " + stvarno);
    }

    @Test
    void zbirGlavneKategorijeObuhvataPodkategorijeIDirektneTroskove() {
        unesi(namirnice, "1200", DANAS);
        unesi(restorani, "800", DANAS);
        unesi(hrana, "300", DANAS);

        PotrosnjaKategorije hranaUIzvestaju = nadji(potrosnja.izvrsi(POSLEDNJA_NEDELJA), "Hrana");

        jednako("2300", hranaUIzvestaju.ukupno());
        jednako("1200", nadji(hranaUIzvestaju.podkategorije(), "Namirnice").ukupno());
        assertEquals(2, hranaUIzvestaju.podkategorije().size());
    }

    @Test
    void racunaSamoTroskoveIzPerioda() {
        unesi(namirnice, "500", DANAS.minusDays(40));
        unesi(namirnice, "200", DANAS);

        jednako("200", nadji(potrosnja.izvrsi(POSLEDNJA_NEDELJA), "Hrana").ukupno());
    }

    @Test
    void prihodiNisuUIzvestaju() {
        unesi(plata, "5000", DANAS);
        unesi(prevoz, "100", DANAS);

        List<PotrosnjaKategorije> izvestaj = potrosnja.izvrsi(POSLEDNJA_NEDELJA);

        assertEquals(2, izvestaj.size());
        jednako("100", nadji(izvestaj, "Prevoz").ukupno());
    }

    @Test
    void kategorijaBezTroskovaImaNulu() {
        jednako("0", nadji(potrosnja.izvrsi(POSLEDNJA_NEDELJA), "Prevoz").ukupno());
    }

    @Test
    void tudjiTroskoviNisuUIzvestaju() {
        Novcanik markov = novcanici.save(new Novcanik(MARKO, "Markov", TipNovcanika.GOTOVINA, new BigDecimal("5000")));
        Kategorija markovaHrana = kategorije.save(Kategorija.glavna(MARKO, "Hrana", VrstaTransakcije.TROSAK));
        unesi.izvrsi(new NovaTransakcija(MARKO, VrstaTransakcije.TROSAK, new BigDecimal("999"), DANAS, "test",
                markov.getId(), markovaHrana.getId()));
        unesi(namirnice, "100", DANAS);

        List<PotrosnjaKategorije> izvestaj = potrosnja.izvrsi(POSLEDNJA_NEDELJA);

        assertEquals(2, izvestaj.size());
        jednako("100", nadji(izvestaj, "Hrana").ukupno());
    }

    @Test
    void odbijaPeriodKadaJeOdPosleDo() {
        assertThrows(PrekrsenUgovorException.class,
                () -> potrosnja.izvrsi(new PeriodPotrosnje(ANA, DANAS, DANAS.minusDays(1))));
    }
}