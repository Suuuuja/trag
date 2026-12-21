package rs.trag.transakcije.so.koverta;

import java.math.BigDecimal;

public record Premestanje(Long korisnikId, Long izKoverteId, Long uKovertuId, BigDecimal iznos) {
}
