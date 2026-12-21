package rs.trag.transakcije.kontroler.dto;

import java.math.BigDecimal;

public record PovracajZahtev(Long kovertaId, BigDecimal iznos) {
}
