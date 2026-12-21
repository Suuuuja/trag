package rs.trag.transakcije.kontroler.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import rs.trag.transakcije.domen.Transakcija;
import rs.trag.transakcije.domen.VrstaTransakcije;
import rs.trag.transakcije.so.transakcija.UnosTransakcije;

public record TransakcijaOdgovor(Long id, VrstaTransakcije vrsta, BigDecimal iznos, LocalDate datum, String opis,
                                 Long novcanikId, Long kategorijaId, BigDecimal stanjeNovcanika) {

    public static TransakcijaOdgovor iz(UnosTransakcije unos) {
        Transakcija t = unos.transakcija();
        return new TransakcijaOdgovor(t.getId(), t.getVrsta(), t.getIznos(), t.getDatum(), t.getOpis(),
                t.getNovcanik().getId(), t.getKategorija().getId(), unos.stanjePosle());
    }
}