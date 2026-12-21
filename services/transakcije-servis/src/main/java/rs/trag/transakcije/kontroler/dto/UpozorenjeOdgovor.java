package rs.trag.transakcije.kontroler.dto;

import java.time.LocalDateTime;
import rs.trag.transakcije.domen.Upozorenje;

public record UpozorenjeOdgovor(Long id, String poruka, LocalDateTime vreme, Long kovertaId) {

    public static UpozorenjeOdgovor iz(Upozorenje upozorenje) {
        return new UpozorenjeOdgovor(upozorenje.getId(), upozorenje.getPoruka(), upozorenje.getVreme(),
                upozorenje.getKovertaId());
    }
}
