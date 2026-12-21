package rs.trag.transakcije.kontroler;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import rs.trag.transakcije.domen.Kategorija;
import rs.trag.transakcije.domen.Novcanik;
import rs.trag.transakcije.domen.TipNovcanika;
import rs.trag.transakcije.domen.VrstaTransakcije;
import rs.trag.transakcije.repozitorijum.KategorijaRepository;
import rs.trag.transakcije.repozitorijum.NovcanikRepository;
import rs.trag.transakcije.repozitorijum.TransakcijaRepository;
import rs.trag.transakcije.so.transakcija.NovaTransakcija;
import rs.trag.transakcije.so.transakcija.UnesiTransakcijuSO;
import rs.trag.transakcije.so.transakcija.UnosTransakcije;

@SpringBootTest
@AutoConfigureMockMvc
class TransakcijaKontrolerTest {

    @Autowired
    private MockMvc mvc;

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

    @BeforeEach
    void pripremi() {
        transakcije.deleteAllInBatch();
        novcanici.deleteAllInBatch();
        kategorije.deleteAllInBatch();
        kes = novcanici.save(new Novcanik(1L, "Kes", TipNovcanika.GOTOVINA, new BigDecimal("1000.00")));
        hrana = kategorije.save(Kategorija.glavna(1L, "Hrana", VrstaTransakcije.TROSAK));
    }

    @AfterEach
    void pocisti() {
        transakcije.deleteAllInBatch();
    }

    private String trosak(String iznos) {
        return """
                {"vrsta": "TROSAK", "iznos": %s, "datum": "%s", "opis": "Maxi",
                 "novcanikId": %d, "kategorijaId": %d}
                """.formatted(iznos, LocalDate.now(), kes.getId(), hrana.getId());
    }

    private BigDecimal stanjeUBazi() {
        return novcanici.findById(kes.getId()).orElseThrow().getStanje();
    }

    @Test
    void unosTroskaVraca201IUmanjujeStanje() throws Exception {
        mvc.perform(post("/api/transakcije")
                        .header("X-Korisnik-Id", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(trosak("450")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.vrsta").value("TROSAK"));

        assertEquals(0, stanjeUBazi().compareTo(new BigDecimal("550")));
    }

    @Test
    void trosakVeciOdStanjaVraca422SaPorukom() throws Exception {
        mvc.perform(post("/api/transakcije")
                        .header("X-Korisnik-Id", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(trosak("1500")))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.poruka").value(containsString("stanja")));
    }

    @Test
    void brisanjeVraca204IVracaNovac() throws Exception {
        UnosTransakcije kafa = unesi.izvrsi(new NovaTransakcija(1L, VrstaTransakcije.TROSAK, new BigDecimal("200"),
                LocalDate.now(), "kafa", kes.getId(), hrana.getId()));

        mvc.perform(delete("/api/transakcije/{id}", kafa.transakcija().getId()).header("X-Korisnik-Id", 1))
                .andExpect(status().isNoContent());

        assertEquals(0, stanjeUBazi().compareTo(new BigDecimal("1000")));
    }
}