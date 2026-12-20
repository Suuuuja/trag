package rs.trag.transakcije.so.transakcija;

import java.math.BigDecimal;
import java.time.LocalDate;
import rs.trag.transakcije.domen.VrstaTransakcije;

public record NovaTransakcija(Long korisnikId, VrstaTransakcije vrsta, BigDecimal iznos, LocalDate datum,
                              String opis, Long novcanikId, Long kategorijaId) {
}