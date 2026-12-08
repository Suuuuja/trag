package rs.trag.transakcije.so.novcanik;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
class KreirajNovcanikSOTest {

    @Autowired
    private KreirajNovcanikSO so;

    @Autowired
    private NovcanikRepository novcanici;

    @BeforeEach
    void ocistiBazu() {
        novcanici.deleteAll();
    }

    @Test
    void kreiraNovcanikKadaSuPodaciIspravni() {
        Novcanik ulaz = new Novcanik("Keš", TipNovcanika.GOTOVINA, new BigDecimal("10000.00"));

        Novcanik rezultat = so.izvrsi(ulaz);

        assertNotNull(rezultat.getId());
        assertEquals(1, novcanici.count());
    }

    @Test
    void odbijaNegativnoPocetnoStanje() {
        Novcanik ulaz = new Novcanik("Keš", TipNovcanika.GOTOVINA, new BigDecimal("-100.00"));

        assertThrows(PrekrsenUgovorException.class, () -> so.izvrsi(ulaz));
        assertEquals(0, novcanici.count());
    }

    @Test
    void odbijaDupliNaziv() {
        so.izvrsi(new Novcanik("Keš", TipNovcanika.GOTOVINA, BigDecimal.ZERO));

        Novcanik drugi = new Novcanik("Keš", TipNovcanika.KARTICA, BigDecimal.ZERO);

        assertThrows(PrekrsenUgovorException.class, () -> so.izvrsi(drugi));
        assertEquals(1, novcanici.count());
    }
}