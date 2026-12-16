package rs.trag.transakcije.so.kategorija;

import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import rs.trag.transakcije.domen.Kategorija;
import rs.trag.transakcije.paterni.Patern;
import rs.trag.transakcije.repozitorijum.KategorijaRepository;
import rs.trag.transakcije.so.OpstaSistemskaOperacija;

@Component
@Patern(naziv = "TemplateMethod", uloga = "ConcreteClass", instanca = "sistemske-operacije")
public class KreirajKategorijuSO extends OpstaSistemskaOperacija<NovaKategorija, Kategorija> {

    private final KategorijaRepository kategorije;

    public KreirajKategorijuSO(TransactionTemplate transakcija, KategorijaRepository kategorije) {
        super(transakcija);
        this.kategorije = kategorije;
    }

    @Override
    protected void proveriPreduslove(NovaKategorija ulaz) {
        zahtevaj(ulaz != null, "Kategorija mora biti zadata");
        zahtevaj(ulaz.korisnikId() != null, "Korisnik je obavezan");
        zahtevaj(ulaz.naziv() != null && !ulaz.naziv().isBlank(), "Naziv kategorije je obavezan");
        zahtevaj(ulaz.naziv().length() <= Kategorija.MAKS_DUZINA_NAZIVA,
                "Naziv može imati najviše " + Kategorija.MAKS_DUZINA_NAZIVA + " znakova");
        if (ulaz.nadkategorijaId() == null) {
            zahtevaj(ulaz.vrsta() != null, "Glavna kategorija mora imati vrstu");
            zahtevaj(!kategorije.existsByKorisnikIdAndNadkategorijaIsNullAndNaziv(
                            ulaz.korisnikId(), ulaz.naziv()),
                    "Korisnik već ima glavnu kategoriju sa tim nazivom");
        } else {
            Kategorija nadkategorija = kategorije.findById(ulaz.nadkategorijaId()).orElse(null);
            zahtevaj(nadkategorija != null, "Nadkategorija ne postoji");
            zahtevaj(nadkategorija.pripada(ulaz.korisnikId()), "Nadkategorija ne pripada korisniku");
            zahtevaj(!kategorije.existsByNadkategorija_IdAndNaziv(ulaz.nadkategorijaId(), ulaz.naziv()),
                    "Pod ovom kategorijom već postoji kategorija sa tim nazivom");
        }
    }

    @Override
    protected Kategorija izvrsiOperaciju(NovaKategorija ulaz) {
        if (ulaz.nadkategorijaId() == null) {
            return kategorije.save(Kategorija.glavna(ulaz.korisnikId(), ulaz.naziv(), ulaz.vrsta()));
        }
        Kategorija nadkategorija = kategorije.findById(ulaz.nadkategorijaId()).orElseThrow();
        return kategorije.save(Kategorija.podkategorija(ulaz.naziv(), nadkategorija));
    }

    @Override
    protected void proveriPostuslove(NovaKategorija ulaz, Kategorija rezultat) {
        zahtevaj(rezultat.getId() != null, "Kategorija mora dobiti identifikator");
        zahtevaj(rezultat.pripada(ulaz.korisnikId()), "Kategorija mora pripadati korisniku");
        if (ulaz.nadkategorijaId() != null) {
            zahtevaj(ulaz.nadkategorijaId().equals(rezultat.getNadkategorijaId()),
                    "Kategorija mora biti podkategorija zadate nadkategorije");
            zahtevaj(rezultat.getVrsta() == rezultat.getNadkategorija().getVrsta(),
                    "Podkategorija mora biti iste vrste kao nadkategorija");
        }
    }
}