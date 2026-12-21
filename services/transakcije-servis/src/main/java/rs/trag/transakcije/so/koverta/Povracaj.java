package rs.trag.transakcije.so.koverta;

import java.math.BigDecimal;

public record Povracaj(Long korisnikId, Long kovertaId, BigDecimal iznos) {
}
