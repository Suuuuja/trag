package rs.trag.transakcije.so.transakcija;

import java.math.BigDecimal;
import rs.trag.transakcije.domen.Transakcija;

public record UnosTransakcije(Transakcija transakcija, BigDecimal stanjePre, BigDecimal stanjePosle) {
}