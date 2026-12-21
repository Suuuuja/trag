package rs.trag.transakcije.obavestenja;

import java.math.BigDecimal;
import rs.trag.transakcije.domen.Kategorija;
import rs.trag.transakcije.domen.Transakcija;
import rs.trag.transakcije.domen.VrstaTransakcije;

public record DogadjajTransakcije(VrstaDogadjaja dogadjaj, Long korisnikId, VrstaTransakcije vrstaTransakcije,
                                  BigDecimal iznos, Kategorija kategorija) {

    public static DogadjajTransakcije uneta(Transakcija t) {
        return new DogadjajTransakcije(VrstaDogadjaja.UNETA, t.getKorisnikId(), t.getVrsta(), t.getIznos(),
                t.getKategorija());
    }

    public static DogadjajTransakcije obrisana(Transakcija t) {
        return new DogadjajTransakcije(VrstaDogadjaja.OBRISANA, t.getKorisnikId(), t.getVrsta(), t.getIznos(),
                t.getKategorija());
    }
}
