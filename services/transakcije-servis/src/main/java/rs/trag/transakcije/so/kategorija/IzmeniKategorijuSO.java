package rs.trag.transakcije.so.kategorija;

import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import rs.trag.transakcije.domen.Kategorija;
import rs.trag.transakcije.paterni.Patern;
import rs.trag.transakcije.repozitorijum.KategorijaRepository;
import rs.trag.transakcije.so.OpstaSistemskaOperacija;

@Component
@Patern(naziv = "TemplateMethod", uloga = "ConcreteClass", instanca = "sistemske-operacije")
public class IzmeniKategorijuSO extends OpstaSistemskaOperacija<IzmenaKategorije, Kategorija> {

    private final KategorijaRepository kategorije;

    public IzmeniKategorijuSO(TransactionTemplate transakcija, KategorijaRepository kategorije) {
        super(transakcija);
        this.kategorije = kategorije;
    }

    @Override
    protected void proveriPreduslove(IzmenaKategorije ulaz) {
        zahtevaj(ulaz != null, "Izmena mora biti zadata");
        zahtevaj(ulaz.korisnikId() != null, "Korisnik je obavezan");
        zahtevaj(ulaz.kategorijaId() != null, "Kategorija je obavezna");
        zahtevaj(ulaz.noviNaziv() != null && !ulaz.noviNaziv().isBlank(), "Naziv kategorije je obavezan");
        zahtevaj(ulaz.noviNaziv().length() <= Kategorija.MAKS_DUZINA_NAZIVA,
                "Naziv može imati najviše " + Kategorija.MAKS_DUZINA_NAZIVA + " znakova");
        Kategorija postojeca = kategorije.findById(ulaz.kategorijaId()).orElse(null);
        zahtevaj(postojeca != null, "Kategorija ne postoji");
        zahtevaj(postojeca.pripada(ulaz.korisnikId()), "Kategorija ne pripada korisniku");
        if (postojeca.getNadkategorijaId() == null) {
            zahtevaj(!kategorije.existsByKorisnikIdAndNadkategorijaIsNullAndNazivAndIdNot(
                            ulaz.korisnikId(), ulaz.noviNaziv(), ulaz.kategorijaId()),
                    "Korisnik već ima glavnu kategoriju sa tim nazivom");
        } else {
            zahtevaj(!kategorije.existsByNadkategorija_IdAndNazivAndIdNot(
                            postojeca.getNadkategorijaId(), ulaz.noviNaziv(), ulaz.kategorijaId()),
                    "Pod ovom kategorijom već postoji kategorija sa tim nazivom");
        }
    }

    @Override
    protected Kategorija izvrsiOperaciju(IzmenaKategorije ulaz) {
        Kategorija kategorija = kategorije.findById(ulaz.kategorijaId()).orElseThrow();
        kategorija.preimenuj(ulaz.noviNaziv());
        return kategorije.save(kategorija);
    }

    @Override
    protected void proveriPostuslove(IzmenaKategorije ulaz, Kategorija rezultat) {
        zahtevaj(rezultat.getId().equals(ulaz.kategorijaId()), "Mora biti izmenjena zadata kategorija");
        zahtevaj(rezultat.getNaziv().equals(ulaz.noviNaziv()), "Kategorija mora imati novi naziv");
        zahtevaj(rezultat.pripada(ulaz.korisnikId()), "Kategorija mora i dalje pripadati korisniku");
    }
}