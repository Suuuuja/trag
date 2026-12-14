package rs.trag.transakcije.paterni;

import org.junit.jupiter.api.Test;
import rs.trag.transakcije.so.OpstaSistemskaOperacija;
import rs.trag.transakcije.so.novcanik.KreirajNovcanikSO;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaternAnotacijeTest {

    @Test
    void opstaSistemskaOperacijaJeApstraktnaKlasaTemplateMethoda() {
        Patern[] oznake = OpstaSistemskaOperacija.class.getAnnotationsByType(Patern.class);
        assertEquals(1, oznake.length);
        assertEquals("TemplateMethod", oznake[0].naziv());
        assertEquals("AbstractClass", oznake[0].uloga());
        assertEquals("sistemske-operacije", oznake[0].instanca());
    }

    @Test
    void kreirajNovcanikJeKonkretnaKlasaIsteInstance() {
        Patern[] oznake = KreirajNovcanikSO.class.getAnnotationsByType(Patern.class);
        assertEquals(1, oznake.length);
        assertEquals("ConcreteClass", oznake[0].uloga());
        assertEquals("sistemske-operacije", oznake[0].instanca());
    }
}