package rs.trag.transakcije.potrosnja;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class StabloKategorijaTest {

    private static final List<OpisKategorije> KATEGORIJE = List.of(
            new OpisKategorije(1L, null, "Hrana"),
            new OpisKategorije(2L, 1L, "Namirnice"),
            new OpisKategorije(3L, 1L, "Restorani"),
            new OpisKategorije(4L, null, "Prevoz"));

    @Test
    void grupaSabiraSvojeTroskoveIPodkategorije() {
        Map<Long, BigDecimal> zbirovi = Map.of(
                1L, new BigDecimal("300"), 2L, new BigDecimal("5000"),
                3L, new BigDecimal("2000"), 4L, new BigDecimal("1500"));

        List<CvorKategorije> stablo = StabloKategorija.izgradi(KATEGORIJE, zbirovi);
        PotrosnjaKategorije hrana = stablo.get(0).potrosnja();

        assertEquals("Hrana", hrana.naziv());
        assertEquals(0, hrana.ukupno().compareTo(new BigDecimal("7300")));
        assertEquals(2, hrana.podkategorije().size());
        assertEquals("Namirnice", hrana.podkategorije().get(0).naziv());
    }

    @Test
    void listVracaSamoSvojeTroskove() {
        Map<Long, BigDecimal> zbirovi = Map.of(4L, new BigDecimal("1500"));

        PotrosnjaKategorije prevoz = StabloKategorija.izgradi(KATEGORIJE, zbirovi).get(1).potrosnja();

        assertEquals(0, prevoz.ukupno().compareTo(new BigDecimal("1500")));
        assertTrue(prevoz.podkategorije().isEmpty());
    }

    @Test
    void kategorijaBezTroskovaImaNulu() {
        PotrosnjaKategorije hrana = StabloKategorija.izgradi(KATEGORIJE, Map.of()).get(0).potrosnja();

        assertEquals(0, hrana.ukupno().compareTo(BigDecimal.ZERO));
    }

    @Test
    void listPostajeGrupaKadDobijePodkategoriju() {
        List<OpisKategorije> saDostavom = new java.util.ArrayList<>(KATEGORIJE);
        saDostavom.add(new OpisKategorije(5L, 3L, "Dostava"));
        Map<Long, BigDecimal> zbirovi = Map.of(
                1L, new BigDecimal("300"), 2L, new BigDecimal("5000"),
                3L, new BigDecimal("2000"), 5L, new BigDecimal("800"));

        PotrosnjaKategorije hrana = StabloKategorija.izgradi(saDostavom, zbirovi).get(0).potrosnja();
        PotrosnjaKategorije restorani = hrana.podkategorije().get(1);

        assertEquals(0, restorani.ukupno().compareTo(new BigDecimal("2800")));
        assertEquals(0, hrana.ukupno().compareTo(new BigDecimal("8100")));
    }
}