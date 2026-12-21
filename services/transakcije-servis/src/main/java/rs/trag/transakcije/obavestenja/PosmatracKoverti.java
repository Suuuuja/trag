package rs.trag.transakcije.obavestenja;

import java.math.BigDecimal;
import org.springframework.stereotype.Component;
import rs.trag.transakcije.domen.Koverta;
import rs.trag.transakcije.domen.VrstaTransakcije;
import rs.trag.transakcije.koverte.EvidencijaKoverti;
import rs.trag.transakcije.paterni.Patern;
import rs.trag.transakcije.repozitorijum.KovertaRepository;

@Component
@Patern(naziv = "Observer", uloga = "ConcreteObserver", instanca = "posle-transakcije")
public class PosmatracKoverti implements PosmatracTransakcija {

    private final EvidencijaKoverti evidencija;
    private final KovertaRepository koverte;

    public PosmatracKoverti(EvidencijaKoverti evidencija, KovertaRepository koverte) {
        this.evidencija = evidencija;
        this.koverte = koverte;
    }

    @Override
    public void azuriraj(DogadjajTransakcije dogadjaj) {
        if (dogadjaj.vrstaTransakcije() != VrstaTransakcije.TROSAK) {
            return;
        }
        Koverta koverta = evidencija.zaKategoriju(dogadjaj.kategorija());
        if (dogadjaj.dogadjaj() == VrstaDogadjaja.OBRISANA) {
            koverta.uplati(dogadjaj.iznos());
        } else {
            koverta.isplati(deoKojiSkidaKoverta(koverta, dogadjaj));
        }
        koverte.save(koverta);
    }

    private BigDecimal deoKojiSkidaKoverta(Koverta koverta, DogadjajTransakcije dogadjaj) {
        BigDecimal iznos = dogadjaj.iznos();
        BigDecimal izKoverte = iznos.min(koverta.getStanje().max(BigDecimal.ZERO));
        BigDecimal ostatak = iznos.subtract(izKoverte);
        BigDecimal nerasporedjenoPre = evidencija.nerasporedjeno(dogadjaj.korisnikId()).add(iznos);
        BigDecimal izNerasporedjenog = ostatak.min(nerasporedjenoPre.max(BigDecimal.ZERO));
        BigDecimal uMinus = ostatak.subtract(izNerasporedjenog);
        return izKoverte.add(uMinus);
    }
}
