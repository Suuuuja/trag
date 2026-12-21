package rs.trag.transakcije.so.koverta;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import rs.trag.transakcije.domen.Kategorija;
import rs.trag.transakcije.domen.Koverta;
import rs.trag.transakcije.domen.Novcanik;
import rs.trag.transakcije.domen.TipNovcanika;
import rs.trag.transakcije.domen.Upozorenje;
import rs.trag.transakcije.domen.VrstaTransakcije;
import rs.trag.transakcije.koverte.PregledKoverti;
import rs.trag.transakcije.koverte.StanjeKoverte;
import rs.trag.transakcije.obavestenja.ObjavljivacTransakcija;
import rs.trag.transakcije.obavestenja.PosmatracKoverti;
import rs.trag.transakcije.obavestenja.PosmatracTransakcija;
import rs.trag.transakcije.obavestenja.PosmatracUpozorenja;
import rs.trag.transakcije.repozitorijum.KategorijaRepository;
import rs.trag.transakcije.repozitorijum.KovertaRepository;
import rs.trag.transakcije.repozitorijum.NovcanikRepository;
import rs.trag.transakcije.repozitorijum.TransakcijaRepository;
import rs.trag.transakcije.repozitorijum.UpozorenjeRepository;
import rs.trag.transakcije.so.PrekrsenUgovorException;
import rs.trag.transakcije.so.kategorija.BrisanjeKategorije;
import rs.trag.transakcije.so.kategorija.ObrisiKategorijuSO;
import rs.trag.transakcije.so.transakcija.BrisanjeTransakcije;
import rs.trag.transakcije.so.transakcija.NovaTransakcija;
import rs.trag.transakcije.so.transakcija.ObrisiTransakcijuSO;
import rs.trag.transakcije.so.transakcija.UnesiTransakcijuSO;
import rs.trag.transakcije.so.transakcija.UnosTransakcije;

@SpringBootTest
class KoverteSOTest {

    private static final Long ANA = 1L;
    private static final Long MARKO = 2L;
    private static final LocalDate DANAS = LocalDate.now();
    private static final String STEDNJA = Koverta.NAZIV_STEDNJE;

    @Autowired
    private VratiKoverteSO vrati;

    @Autowired
    private RasporediNovacSO rasporedi;

    @Autowired
    private PremestiNovacSO premesti;

    @Autowired
    private VratiUNerasporedjenoSO vratiUNerasporedjeno;

    @Autowired
    private PokrijManjakSO pokrijManjak;

    @Autowired
    private UnesiTransakcijuSO unesi;

    @Autowired
    private ObrisiTransakcijuSO obrisiTransakciju;

    @Autowired
    private ObrisiKategorijuSO obrisiKategoriju;

    @Autowired
    private ObjavljivacTransakcija objavljivac;

    @Autowired
    private KovertaRepository koverte;

    @Autowired
    private UpozorenjeRepository upozorenja;

    @Autowired
    private TransakcijaRepository transakcije;

    @Autowired
    private NovcanikRepository novcanici;

    @Autowired
    private KategorijaRepository kategorije;

    private Novcanik kes;
    private Kategorija hrana;
    private Kategorija namirnice;
    private Kategorija plata;

    @BeforeEach
    void pripremi() {
        upozorenja.deleteAllInBatch();
        transakcije.deleteAllInBatch();
        koverte.deleteAllInBatch();
        novcanici.deleteAllInBatch();
        kategorije.deleteAllInBatch();
        kes = novcanici.save(new Novcanik(ANA, "Kes", TipNovcanika.GOTOVINA, new BigDecimal("50000")));
        hrana = kategorije.save(Kategorija.glavna(ANA, "Hrana", VrstaTransakcije.TROSAK));
        namirnice = kategorije.save(Kategorija.podkategorija("Namirnice", hrana));
        kategorije.save(Kategorija.glavna(ANA, "Prevoz", VrstaTransakcije.TROSAK));
        plata = kategorije.save(Kategorija.glavna(ANA, "Plata", VrstaTransakcije.PRIHOD));
    }

    @AfterEach
    void pocisti() {
        upozorenja.deleteAllInBatch();
        transakcije.deleteAllInBatch();
        koverte.deleteAllInBatch();
    }

    private PregledKoverti pregled() {
        return vrati.izvrsi(ANA);
    }

    private StanjeKoverte koverta(String naziv) {
        return pregled().koverte().stream().filter(k -> k.naziv().equals(naziv)).findFirst().orElseThrow();
    }

    private StavkaRaspodele stavka(String naziv, String iznos) {
        return new StavkaRaspodele(koverta(naziv).id(), new BigDecimal(iznos));
    }

    private void rasporedi(StavkaRaspodele... stavke) {
        rasporedi.izvrsi(new Raspodela(ANA, List.of(stavke)));
    }

    private UnosTransakcije unesi(Kategorija kategorija, String iznos) {
        return unesi.izvrsi(new NovaTransakcija(ANA, kategorija.getVrsta(), new BigDecimal(iznos), DANAS, "test",
                kes.getId(), kategorija.getId()));
    }

    private static void jednako(String ocekivano, BigDecimal stvarno) {
        assertEquals(0, new BigDecimal(ocekivano).compareTo(stvarno),
                "Očekivano " + ocekivano + ", dobijeno " + stvarno);
    }

    @Test
    void prvoOtvaranjeDajeKovertuZaSvakuGlavnuKategorijuTroskaIStednju() {
        PregledKoverti pregled = pregled();

        assertEquals(List.of("Hrana", "Prevoz", STEDNJA),
                pregled.koverte().stream().map(StanjeKoverte::naziv).toList());
        jednako("50000", pregled.nerasporedjeno());
    }

    @Test
    void raspodelaUmanjujeNerasporedjeno() {
        rasporedi(stavka("Hrana", "2000"), stavka(STEDNJA, "10000"));

        jednako("2000", koverta("Hrana").stanje());
        jednako("10000", koverta(STEDNJA).stanje());
        jednako("38000", pregled().nerasporedjeno());
    }

    @Test
    void odbijaRaspodeluVecuOdNerasporedjenog() {
        assertThrows(PrekrsenUgovorException.class, () -> rasporedi(stavka("Hrana", "60000")));

        jednako("0", koverta("Hrana").stanje());
    }

    @Test
    void prihodPostajeNerasporedjen() {
        unesi(plata, "10000");

        jednako("60000", pregled().nerasporedjeno());
    }

    @Test
    void premestanjeMenjaSamoDveKoverteINerasporedjenoOstaje() {
        rasporedi(stavka("Hrana", "2000"));

        premesti.izvrsi(new Premestanje(ANA, koverta("Hrana").id(), koverta("Prevoz").id(), new BigDecimal("500")));

        jednako("1500", koverta("Hrana").stanje());
        jednako("500", koverta("Prevoz").stanje());
        jednako("48000", pregled().nerasporedjeno());
    }

    @Test
    void odbijaPremestanjeViseNegoStoKovertaIma() {
        rasporedi(stavka("Hrana", "500"));

        assertThrows(PrekrsenUgovorException.class, () -> premesti.izvrsi(
                new Premestanje(ANA, koverta("Hrana").id(), koverta("Prevoz").id(), new BigDecimal("800"))));
    }

    @Test
    void povracajVracaNovacIzKoverteUNerasporedjeno() {
        rasporedi(stavka("Hrana", "2000"));

        vratiUNerasporedjeno.izvrsi(new Povracaj(ANA, koverta("Hrana").id(), new BigDecimal("500")));

        jednako("1500", koverta("Hrana").stanje());
        jednako("48500", pregled().nerasporedjeno());
    }

    @Test
    void odbijaPovracajViseNegoStoKovertaIma() {
        rasporedi(stavka("Hrana", "500"));

        assertThrows(PrekrsenUgovorException.class, () -> vratiUNerasporedjeno.izvrsi(
                new Povracaj(ANA, koverta("Hrana").id(), new BigDecimal("800"))));
        jednako("500", koverta("Hrana").stanje());
    }

    @Test
    void trosakSeSkidaSaKoverteGlavneKategorije() {
        rasporedi(stavka("Hrana", "2000"));

        unesi(namirnice, "1500");

        jednako("500", koverta("Hrana").stanje());
        jednako("48000", pregled().nerasporedjeno());
    }

    @Test
    void prekoracenjeSePokrivaIzNerasporedjenog() {
        rasporedi(stavka("Hrana", "2000"));

        unesi(namirnice, "3000");

        jednako("0", koverta("Hrana").stanje());
        jednako("47000", pregled().nerasporedjeno());
        assertTrue(upozorenja.findByKorisnikIdOrderByVremeDescIdDesc(ANA).isEmpty());
    }

    @Test
    void bezNerasporedjenogKovertaIdeUMinusADrugeSeNeDirajuDokKorisnikNePotvrdi() {
        rasporedi(stavka("Hrana", "2000"), stavka("Prevoz", "1000"), stavka(STEDNJA, "47000"));

        unesi(namirnice, "3000");

        jednako("-1000", koverta("Hrana").stanje());
        jednako("1000", koverta("Prevoz").stanje());
        jednako("47000", koverta(STEDNJA).stanje());
        List<Upozorenje> lista = upozorenja.findByKorisnikIdOrderByVremeDescIdDesc(ANA);
        assertEquals(1, lista.size());
        assertTrue(lista.get(0).getPoruka().contains("Hrana"));
        assertTrue(lista.get(0).getPoruka().contains("Prevoz"));
        assertEquals(koverta("Hrana").id(), lista.get(0).getKovertaId());
    }

    @Test
    void potvrdaPokrivaManjakPrvoIzKoverteSaNajviseNovcaAStednjuPoslednju() {
        rasporedi(stavka("Hrana", "2000"), stavka("Prevoz", "500"), stavka(STEDNJA, "47500"));
        unesi(namirnice, "3000");

        pokrijManjak.izvrsi(new Pokrivanje(ANA, koverta("Hrana").id()));

        jednako("0", koverta("Hrana").stanje());
        jednako("0", koverta("Prevoz").stanje());
        jednako("47000", koverta(STEDNJA).stanje());
        jednako("0", pregled().nerasporedjeno());
    }

    @Test
    void odbijaPokrivanjeKoverteKojaNijeUMinusu() {
        rasporedi(stavka("Hrana", "2000"), stavka("Prevoz", "1000"));

        assertThrows(PrekrsenUgovorException.class,
                () -> pokrijManjak.izvrsi(new Pokrivanje(ANA, koverta("Hrana").id())));
        jednako("1000", koverta("Prevoz").stanje());
    }

    @Test
    void brisanjeTroskaVracaNovacUKovertu() {
        rasporedi(stavka("Hrana", "2000"));
        UnosTransakcije kafa = unesi(namirnice, "500");

        obrisiTransakciju.izvrsi(new BrisanjeTransakcije(ANA, kafa.transakcija().getId()));

        jednako("2000", koverta("Hrana").stanje());
    }

    @Test
    void brisanjeKategorijeVracaNovacKoverteUNerasporedjeno() {
        Kategorija hobi = kategorije.save(Kategorija.glavna(ANA, "Hobi", VrstaTransakcije.TROSAK));
        rasporedi(stavka("Hobi", "1000"));
        jednako("49000", pregled().nerasporedjeno());

        obrisiKategoriju.izvrsi(new BrisanjeKategorije(ANA, hobi.getId()));

        assertFalse(koverte.existsByKategorija_Id(hobi.getId()));
        jednako("50000", pregled().nerasporedjeno());
    }

    @Test
    void odbijaTudjuKovertu() {
        Long aninaHrana = koverta("Hrana").id();

        assertThrows(PrekrsenUgovorException.class, () -> rasporedi.izvrsi(
                new Raspodela(MARKO, List.of(new StavkaRaspodele(aninaHrana, new BigDecimal("100"))))));
    }

    @Test
    void posmatraciSuPrijavljeniPravimRedom() {
        List<PosmatracTransakcija> posmatraci = objavljivac.posmatraci();

        assertEquals(2, posmatraci.size());
        assertInstanceOf(PosmatracKoverti.class, posmatraci.get(0));
        assertInstanceOf(PosmatracUpozorenja.class, posmatraci.get(1));
    }
}
