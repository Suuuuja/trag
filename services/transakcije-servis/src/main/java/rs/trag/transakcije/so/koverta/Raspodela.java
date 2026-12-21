package rs.trag.transakcije.so.koverta;

import java.util.List;

public record Raspodela(Long korisnikId, List<StavkaRaspodele> stavke) {
}
