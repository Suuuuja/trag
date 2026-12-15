package rs.trag.transakcije.kontroler.dto;

import java.math.BigDecimal;
import rs.trag.transakcije.domen.Novcanik;
import rs.trag.transakcije.domen.TipNovcanika;

public record NovcanikOdgovor(Long id, String naziv, TipNovcanika tip, BigDecimal stanje) {

    public static NovcanikOdgovor iz(Novcanik novcanik) {
        return new NovcanikOdgovor(novcanik.getId(), novcanik.getNaziv(),
                novcanik.getTip(), novcanik.getStanje());
    }
}