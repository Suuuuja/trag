package rs.trag.transakcije.koverte;

import java.math.BigDecimal;
import java.util.List;

public record PregledKoverti(List<StanjeKoverte> koverte, BigDecimal nerasporedjeno) {

    public BigDecimal stanjeKoverte(Long kovertaId) {
        return koverte.stream()
                .filter(k -> k.id().equals(kovertaId))
                .map(StanjeKoverte::stanje)
                .findFirst()
                .orElseThrow();
    }

    public BigDecimal zbirKoverti() {
        return koverte.stream().map(StanjeKoverte::stanje).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
