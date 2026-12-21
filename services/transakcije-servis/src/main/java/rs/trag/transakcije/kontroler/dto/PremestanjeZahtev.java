package rs.trag.transakcije.kontroler.dto;

import java.math.BigDecimal;

public record PremestanjeZahtev(Long izKoverteId, Long uKovertuId, BigDecimal iznos) {
}
