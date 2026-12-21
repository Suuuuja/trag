package rs.trag.transakcije.kontroler.dto;

import java.util.List;
import rs.trag.transakcije.so.koverta.StavkaRaspodele;

public record RaspodelaZahtev(List<StavkaRaspodele> stavke) {
}
