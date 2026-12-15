package rs.trag.transakcije.kontroler.dto;

import java.math.BigDecimal;
import rs.trag.transakcije.domen.TipNovcanika;

public record NovcanikZahtev(String naziv, TipNovcanika tip, BigDecimal pocetnoStanje) {
}