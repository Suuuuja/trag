package rs.trag.transakcije.kontroler;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import rs.trag.transakcije.domen.Kategorija;
import rs.trag.transakcije.domen.VrstaTransakcije;
import rs.trag.transakcije.repozitorijum.KategorijaRepository;
import rs.trag.transakcije.repozitorijum.NovcanikRepository;
import rs.trag.transakcije.repozitorijum.TransakcijaRepository;

@SpringBootTest
@AutoConfigureMockMvc
class KategorijaKontrolerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private TransakcijaRepository transakcije;

    @Autowired
    private NovcanikRepository novcanici;

    @Autowired
    private KategorijaRepository kategorije;

    @BeforeEach
    void ocistiBazu() {
        transakcije.deleteAllInBatch();
        novcanici.deleteAllInBatch();
        kategorije.deleteAllInBatch();
    }

    @Test
    void prvoOtvaranjeVraca57Kategorija() throws Exception {
        mvc.perform(get("/api/kategorije").header("X-Korisnik-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(57));
    }

    @Test
    void podkategorijaDobijaVrstuNadkategorije() throws Exception {
        Kategorija hrana = kategorije.save(Kategorija.glavna(1L, "Hrana", VrstaTransakcije.TROSAK));

        mvc.perform(post("/api/kategorije")
                        .header("X-Korisnik-Id", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"naziv": "Kafa", "nadkategorijaId": %d}
                                """.formatted(hrana.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.vrsta").value("TROSAK"))
                .andExpect(jsonPath("$.nadkategorijaId").value(hrana.getId()));
    }

    @Test
    void istiNazivNaIstomMestuVraca422() throws Exception {
        kategorije.save(Kategorija.glavna(1L, "Hrana", VrstaTransakcije.TROSAK));

        mvc.perform(post("/api/kategorije")
                        .header("X-Korisnik-Id", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"naziv": "Hrana", "vrsta": "TROSAK"}
                                """))
                .andExpect(status().is(422));
    }

    @Test
    void preimenovanjeVraca200SaNovimNazivom() throws Exception {
        Kategorija hrana = kategorije.save(Kategorija.glavna(1L, "Hrana", VrstaTransakcije.TROSAK));

        mvc.perform(put("/api/kategorije/{id}", hrana.getId())
                        .header("X-Korisnik-Id", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"naziv": "Hrana i piće"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.naziv").value("Hrana i piće"));
    }

    @Test
    void brisanjeVraca204() throws Exception {
        Kategorija hobi = kategorije.save(Kategorija.glavna(1L, "Hobi", VrstaTransakcije.TROSAK));

        mvc.perform(delete("/api/kategorije/{id}", hobi.getId()).header("X-Korisnik-Id", 1))
                .andExpect(status().isNoContent());

        assertFalse(kategorije.existsById(hobi.getId()));
    }
}