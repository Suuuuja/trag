package rs.trag.transakcije.koverte;

import java.math.BigDecimal;
import rs.trag.transakcije.domen.Koverta;

public record StanjeKoverte(Long id, String naziv, boolean stednja, BigDecimal stanje) {

    public static StanjeKoverte iz(Koverta koverta) {
        return new StanjeKoverte(koverta.getId(), koverta.getNaziv(), koverta.isStednja(), koverta.getStanje());
    }
}
