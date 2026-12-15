package rs.trag.transakcije.so.novcanik;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
class ObrisiNovcanikSOTest {

    private static final Long ANA = 1L;
    private static final Long MARKO = 2L;

    @Autowired
    private ObrisiNovcanikSO so;

    @Autowired
    private KreirajNovcanikSO kreiraj;

    @Autowired
    private NovcanikRepository novcanici;

    @BeforeEach
    void ocistiBazu() {
        novcanici.deleteAll();
    }

    @Test
    void briseNovcanikBezNovca() {
        Novcanik prazan = kreiraj.izvrsi(new Novcanik(ANA, "Stari", TipNovcanika.GOTOVINA, BigDecimal.ZERO));

        so.izvrsi(new BrisanjeNovcanika(prazan.getId(), ANA));

        assertFalse(novcanici.existsById(prazan.getId()));
    }

    @Test
    void odbijaNovcanikSaNovcem() {
        Novcanik pun = kreiraj.izvrsi(new Novcanik(ANA, "Keš", TipNovcanika.GOTOVINA, new BigDecimal("200.00")));

        assertThrows(PrekrsenUgovorException.class,
                () -> so.izvrsi(new BrisanjeNovcanika(pun.getId(), ANA)));
        assertEquals(1, novcanici.count());
    }

    @Test
    void odbijaTudjiNovcanik() {
        Novcanik anin = kreiraj.izvrsi(new Novcanik(ANA, "Stari", TipNovcanika.GOTOVINA, BigDecimal.ZERO));

        assertThrows(PrekrsenUgovorException.class,
                () -> so.izvrsi(new BrisanjeNovcanika(anin.getId(), MARKO)));
        assertEquals(1, novcanici.count());
    }
}