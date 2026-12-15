package rs.trag.transakcije.so.novcanik;

import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import rs.trag.transakcije.domen.Novcanik;
import rs.trag.transakcije.paterni.Patern;
import rs.trag.transakcije.repozitorijum.NovcanikRepository;
import rs.trag.transakcije.so.OpstaSistemskaOperacija;

@Component
@Patern(naziv = "TemplateMethod", uloga = "ConcreteClass", instanca = "sistemske-operacije")
public class IzmeniNovcanikSO extends OpstaSistemskaOperacija<IzmenaNovcanika, Novcanik> {

    private final NovcanikRepository novcanici;

    public IzmeniNovcanikSO(TransactionTemplate transakcija, NovcanikRepository novcanici) {
        super(transakcija);
        this.novcanici = novcanici;
    }

    @Override
    protected void proveriPreduslove(IzmenaNovcanika ulaz) {
        zahtevaj(ulaz != null, "Izmena mora biti zadata");
        zahtevaj(ulaz.novcanikId() != null, "Novčanik je obavezan");
        zahtevaj(ulaz.korisnikId() != null, "Korisnik je obavezan");
        zahtevaj(ulaz.naziv() != null && !ulaz.naziv().isBlank(),
                "Naziv novčanika je obavezan");
        zahtevaj(ulaz.naziv().length() <= Novcanik.MAKS_DUZINA_NAZIVA,
                "Naziv može imati najviše " + Novcanik.MAKS_DUZINA_NAZIVA + " znakova");
        zahtevaj(ulaz.tip() != null, "Tip novčanika je obavezan");
        Novcanik postojeci = novcanici.findById(ulaz.novcanikId()).orElse(null);
        zahtevaj(postojeci != null, "Novčanik ne postoji");
        zahtevaj(postojeci.pripada(ulaz.korisnikId()), "Novčanik ne pripada korisniku");
        zahtevaj(!novcanici.existsByKorisnikIdAndNazivAndIdNot(
                        ulaz.korisnikId(), ulaz.naziv(), ulaz.novcanikId()),
                "Korisnik već ima drugi novčanik sa tim nazivom");
    }

    @Override
    protected Novcanik izvrsiOperaciju(IzmenaNovcanika ulaz) {
        Novcanik novcanik = novcanici.findById(ulaz.novcanikId()).orElseThrow();
        novcanik.izmeni(ulaz.naziv(), ulaz.tip());
        return novcanici.save(novcanik);
    }

    @Override
    protected void proveriPostuslove(IzmenaNovcanika ulaz, Novcanik rezultat) {
        zahtevaj(rezultat.getId().equals(ulaz.novcanikId()),
                "Izmenjen mora biti isti novčanik");
        zahtevaj(rezultat.getNaziv().equals(ulaz.naziv()),
                "Naziv mora biti jednak novom nazivu");
        zahtevaj(rezultat.getTip() == ulaz.tip(),
                "Tip mora biti jednak novom tipu");
        zahtevaj(rezultat.pripada(ulaz.korisnikId()),
                "Novčanik i dalje mora pripadati istom korisniku");
    }
}