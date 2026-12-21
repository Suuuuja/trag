package rs.trag.transakcije.kontroler.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import rs.trag.transakcije.domen.VrstaTransakcije;

public record TransakcijaZahtev(VrstaTransakcije vrsta, BigDecimal iznos, LocalDate datum, String opis,
                                Long novcanikId, Long kategorijaId) {
}