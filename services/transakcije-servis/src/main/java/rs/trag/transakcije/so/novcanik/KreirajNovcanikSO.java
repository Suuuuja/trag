package rs.trag.transakcije.so.novcanik;

import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import rs.trag.transakcije.domen.Novcanik;
import rs.trag.transakcije.paterni.Patern;
import rs.trag.transakcije.repozitorijum.NovcanikRepository;
import rs.trag.transakcije.so.OpstaSistemskaOperacija;

@Component
@Patern(naziv = "TemplateMethod", uloga = "ConcreteClass", instanca = "sistemske-operacije")
public class KreirajNovcanikSO extends OpstaSistemskaOperacija<Novcanik, Novcanik> {

    private final NovcanikRepository novcanici;

    public KreirajNovcanikSO(TransactionTemplate transakcija, NovcanikRepository novcanici) {
        super(transakcija);
        this.novcanici = novcanici;
    }

    @Override
    protected void proveriPreduslove(Novcanik ulaz) {
        zahtevaj(ulaz != null, "Novčanik mora biti zadat");
        zahtevaj(ulaz.getKorisnikId() != null, "Korisnik je obavezan");
        zahtevaj(ulaz.getNaziv() != null && !ulaz.getNaziv().isBlank(),
                "Naziv novčanika je obavezan");
        zahtevaj(ulaz.getNaziv().length() <= Novcanik.MAKS_DUZINA_NAZIVA,
                "Naziv može imati najviše " + Novcanik.MAKS_DUZINA_NAZIVA + " znakova");
        zahtevaj(ulaz.getTip() != null, "Tip novčanika je obavezan");
        zahtevaj(ulaz.getStanje() != null && ulaz.getStanje().signum() >= 0,
                "Početno stanje ne sme biti negativno");
        zahtevaj(!novcanici.existsByKorisnikIdAndNaziv(ulaz.getKorisnikId(), ulaz.getNaziv()),
                "Korisnik već ima novčanik sa tim nazivom");
    }

    @Override
    protected Novcanik izvrsiOperaciju(Novcanik ulaz) {
        return novcanici.save(ulaz);
    }

    @Override
    protected void proveriPostuslove(Novcanik ulaz, Novcanik rezultat) {
        zahtevaj(rezultat.getId() != null,
                "Novčanik mora dobiti identifikator");
        zahtevaj(rezultat.pripada(ulaz.getKorisnikId()),
                "Novčanik mora pripadati korisniku koji ga je kreirao");
        zahtevaj(rezultat.getStanje().compareTo(ulaz.getStanje()) == 0,
                "Stanje mora biti jednako početnom stanju");
    }
}