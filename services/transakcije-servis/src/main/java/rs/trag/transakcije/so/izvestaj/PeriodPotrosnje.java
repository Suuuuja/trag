package rs.trag.transakcije.so.izvestaj;

import java.time.LocalDate;

public record PeriodPotrosnje(Long korisnikId, LocalDate od, LocalDate doDatuma) {
}