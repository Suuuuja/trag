package rs.trag.transakcije.potrosnja;

import java.math.BigDecimal;
import java.util.List;

public record PotrosnjaKategorije(Long kategorijaId, String naziv, BigDecimal ukupno,
List<PotrosnjaKategorije> podkategorije) {
}