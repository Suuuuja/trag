package rs.trag.transakcije.obavestenja;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Component;
import rs.trag.transakcije.domen.Koverta;
import rs.trag.transakcije.domen.Upozorenje;
import rs.trag.transakcije.domen.VrstaTransakcije;
import rs.trag.transakcije.koverte.EvidencijaKoverti;
import rs.trag.transakcije.koverte.Pozajmica;
import rs.trag.transakcije.paterni.Patern;
import rs.trag.transakcije.repozitorijum.UpozorenjeRepository;

@Component
@Patern(naziv = "Observer", uloga = "ConcreteObserver", instanca = "posle-transakcije")
public class PosmatracUpozorenja implements PosmatracTransakcija {

    private final EvidencijaKoverti evidencija;
    private final UpozorenjeRepository upozorenja;

    public PosmatracUpozorenja(EvidencijaKoverti evidencija, UpozorenjeRepository upozorenja) {
        this.evidencija = evidencija;
        this.upozorenja = upozorenja;
    }

    @Override
    public void azuriraj(DogadjajTransakcije dogadjaj) {
        boolean trosak = dogadjaj.vrstaTransakcije() == VrstaTransakcije.TROSAK;
        if (dogadjaj.dogadjaj() == VrstaDogadjaja.UNETA && trosak) {
            proveriKovertu(dogadjaj);
        } else if (dogadjaj.dogadjaj() == VrstaDogadjaja.OBRISANA && !trosak) {
            proveriNerasporedjeno(dogadjaj);
        }
    }

    private void proveriKovertu(DogadjajTransakcije dogadjaj) {
        Koverta koverta = evidencija.zaKategoriju(dogadjaj.kategorija());
        if (koverta.getStanje().signum() >= 0) {
            return;
        }
        List<Pozajmica> predlog = evidencija.predlogPokrivanja(koverta);
        String poruka = "Koverta " + koverta.getNaziv() + " je u minusu " + din(koverta.getStanje().negate()) + ".";
        if (predlog.isEmpty()) {
            poruka += " Nijedna druga koverta nema slobodnog novca; manjak pokrij kada stigne prihod.";
        } else {
            poruka += " Predlog: pokrij iz " + opis(predlog) + ". Potvrdi predlog ili izaberi odakle pokrivaš.";
        }
        upozorenja.save(new Upozorenje(dogadjaj.korisnikId(), poruka, koverta.getId()));
    }

    private void proveriNerasporedjeno(DogadjajTransakcije dogadjaj) {
        BigDecimal nerasporedjeno = evidencija.nerasporedjeno(dogadjaj.korisnikId());
        if (nerasporedjeno.signum() >= 0) {
            return;
        }
        upozorenja.save(new Upozorenje(dogadjaj.korisnikId(),
                "U kovertama je raspoređeno više novca nego što imaš u novčanicima (manjak "
                        + din(nerasporedjeno.negate()) + "). Vrati deo novca iz neke koverte."));
    }

    private static String opis(List<Pozajmica> predlog) {
        return String.join(", ", predlog.stream()
                .map(p -> p.iz().getNaziv() + " " + din(p.iznos()))
                .toList());
    }

    static String din(BigDecimal iznos) {
        return iznos.setScale(2, RoundingMode.HALF_UP).toPlainString() + " din";
    }
}
