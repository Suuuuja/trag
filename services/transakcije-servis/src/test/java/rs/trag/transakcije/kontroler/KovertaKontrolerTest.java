package rs.trag.transakcije.kontroler;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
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
import rs.trag.transakcije.repozitorijum.KovertaRepository;
import rs.trag.transakcije.repozitorijum.NovcanikRepository;
import rs.trag.transakcije.repozitorijum.TransakcijaRepository;
import rs.trag.transakcije.repozitorijum.UpozorenjeRepository;
import rs.trag.transakcije.so.koverta.VratiKoverteSO;

@SpringBootTest
@AutoConfigureMockMvc
class KovertaKontrolerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private VratiKoverteSO vrati;

    @Autowired
    private UpozorenjeRepository upozorenja;

    @Autowired
    private TransakcijaRepository transakcije;

    @Autowired
    private KovertaRepository koverte;

    @Autowired
    private NovcanikRepository novcanici;

    @Autowired
    private KategorijaRepository kategorije;

    @BeforeEach
    void pripremi() {
        upozorenja.deleteAllInBatch();
        transakcije.deleteAllInBatch();
        koverte.deleteAllInBatch();
        novcanici.deleteAllInBatch();
        kategorije.deleteAllInBatch();
        novcanici.save(new Novcanik(1L, "Kes", TipNovcanika.GOTOVINA, new BigDecimal("1000")));
        kategorije.save(Kategorija.glavna(1L, "Hrana", VrstaTransakcije.TROSAK));
    }

    @AfterEach
    void pocisti() {
        koverte.deleteAllInBatch();
    }

    @Test
    void pregledVracaKoverteINerasporedjeno() throws Exception {
        mvc.perform(get("/api/koverte").header("X-Korisnik-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.koverte.length()").value(2))
                .andExpect(jsonPath("$.koverte[0].naziv").value("Hrana"))
                .andExpect(jsonPath("$.koverte[1].naziv").value("Štednja"))
                .andExpect(jsonPath("$.nerasporedjeno").value(1000.0));
    }

    @Test
    void raspodelaViseNegoStoImaVraca422() throws Exception {
        Long hrana = vrati.izvrsi(1L).koverte().get(0).id();

        mvc.perform(post("/api/koverte/raspodela")
                        .header("X-Korisnik-Id", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"stavke": [{"kovertaId": %d, "iznos": 5000}]}
                                """.formatted(hrana)))
                .andExpect(status().is(422));
    }

    @Test
    void neispravanJsonVraca400SaPorukom() throws Exception {
        mvc.perform(post("/api/koverte/raspodela")
                        .header("X-Korisnik-Id", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                [{"kovertaId": 1, "iznos": 100}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.poruka").value(containsString("nije ispravno zapisano")));
    }

    @Test
    void bezZaglavljaKorisnikaVraca400SaPorukom() throws Exception {
        mvc.perform(get("/api/koverte"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.poruka").value(containsString("X-Korisnik-Id")));
    }

    @Test
    void upozorenjaSuPraznaNaPocetku() throws Exception {
        mvc.perform(get("/api/upozorenja").header("X-Korisnik-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
