package rs.trag.transakcije.kontroler;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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

@SpringBootTest
@AutoConfigureMockMvc
class IzvestajKontrolerTest {

    private static final LocalDate DANAS = LocalDate.now();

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

    @BeforeEach
    void pripremi() {
        transakcije.deleteAllInBatch();
        novcanici.deleteAllInBatch();
        kategorije.deleteAllInBatch();
    }

    @AfterEach
    void pocisti() {
        transakcije.deleteAllInBatch();
    }

    @Test
    void vracaStabloSaZbirovima() throws Exception {
        Novcanik kes = novcanici.save(new Novcanik(1L, "Kes", TipNovcanika.GOTOVINA, new BigDecimal("1000")));
        Kategorija hrana = kategorije.save(Kategorija.glavna(1L, "Hrana", VrstaTransakcije.TROSAK));
        Kategorija namirnice = kategorije.save(Kategorija.podkategorija("Namirnice", hrana));
        unesi.izvrsi(new NovaTransakcija(1L, VrstaTransakcije.TROSAK, new BigDecimal("300"), DANAS, "Maxi",
                kes.getId(), namirnice.getId()));

        mvc.perform(get("/api/izvestaji/potrosnja")
                        .header("X-Korisnik-Id", 1)
                        .param("od", DANAS.minusDays(30).toString())
                        .param("do", DANAS.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].naziv").value("Hrana"))
                .andExpect(jsonPath("$[0].ukupno").value(300.0))
                .andExpect(jsonPath("$[0].podkategorije[0].naziv").value("Namirnice"));
    }

    @Test
    void odPosleDoVraca422() throws Exception {
        mvc.perform(get("/api/izvestaji/potrosnja")
                        .header("X-Korisnik-Id", 1)
                        .param("od", DANAS.toString())
                        .param("do", DANAS.minusDays(1).toString()))
                .andExpect(status().is(422));
    }
}