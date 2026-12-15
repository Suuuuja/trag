package rs.trag.transakcije.kontroler;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import rs.trag.transakcije.domen.Novcanik;
import rs.trag.transakcije.domen.TipNovcanika;
import rs.trag.transakcije.repozitorijum.NovcanikRepository;
import rs.trag.transakcije.so.novcanik.KreirajNovcanikSO;

@SpringBootTest
@AutoConfigureMockMvc
class NovcanikKontrolerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private NovcanikRepository novcanici;

    @Autowired
    private KreirajNovcanikSO kreiraj;

    @BeforeEach
    void ocistiBazu() {
        novcanici.deleteAll();
    }

    @Test
    void kreiraNovcanikIVraca201() throws Exception {
        mvc.perform(post("/api/novcanici")
                        .header("X-Korisnik-Id", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"naziv": "Kes", "tip": "GOTOVINA", "pocetnoStanje": 1000}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.naziv").value("Kes"));
    }

    @Test
    void prekrsenUgovorVraca422SaPorukom() throws Exception {
        mvc.perform(post("/api/novcanici")
                        .header("X-Korisnik-Id", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"naziv": "Kes", "tip": "GOTOVINA", "pocetnoStanje": -50}
                                """))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.poruka").value(containsString("negativno")));
    }

    @Test
    void korisnikVidiSamoSvojeNovcanike() throws Exception {
        kreiraj.izvrsi(new Novcanik(1L, "Anin", TipNovcanika.GOTOVINA, BigDecimal.ZERO));
        kreiraj.izvrsi(new Novcanik(2L, "Markov", TipNovcanika.GOTOVINA, BigDecimal.ZERO));

        mvc.perform(get("/api/novcanici").header("X-Korisnik-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].naziv").value("Anin"));
    }
}