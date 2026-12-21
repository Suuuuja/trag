package rs.trag.transakcije.koverte;

import java.math.BigDecimal;
import rs.trag.transakcije.domen.Koverta;

public record Pozajmica(Koverta iz, BigDecimal iznos) {
}
