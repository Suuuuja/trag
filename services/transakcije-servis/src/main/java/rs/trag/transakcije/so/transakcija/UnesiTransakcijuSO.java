package rs.trag.transakcije.so.transakcija;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import rs.trag.transakcije.domen.Kategorija;
import rs.trag.transakcije.domen.Novcanik;
import rs.trag.transakcije.domen.Transakcija;
import rs.trag.transakcije.domen.VrstaTransakcije;
import rs.trag.transakcije.obavestenja.DogadjajTransakcije;
import rs.trag.transakcije.obavestenja.ObjavljivacTransakcija;
import rs.trag.transakcije.paterni.Patern;
import rs.trag.transakcije.repozitorijum.KategorijaRepository;
import rs.trag.transakcije.repozitorijum.NovcanikRepository;
import rs.trag.transakcije.repozitorijum.TransakcijaRepository;
import rs.trag.transakcije.so.OpstaSistemskaOperacija;

@Component
@Patern(naziv = "TemplateMethod", uloga = "ConcreteClass", instanca = "sistemske-operacije")
public class UnesiTransakcijuSO extends OpstaSistemskaOperacija<NovaTransakcija, UnosTransakcije> {

    private final TransakcijaRepository transakcije;
    private final NovcanikRepository novcanici;
    private final KategorijaRepository kategorije;
    private final ObjavljivacTransakcija objavljivac;

    public UnesiTransakcijuSO(TransactionTemplate transakcija, TransakcijaRepository transakcije,
                              NovcanikRepository novcanici, KategorijaRepository kategorije,
                              ObjavljivacTransakcija objavljivac) {
        super(transakcija);
        this.transakcije = transakcije;
        this.novcanici = novcanici;
        this.kategorije = kategorije;
        this.objavljivac = objavljivac;
    }

    @Override
    protected void proveriPreduslove(NovaTransakcija ulaz) {
        zahtevaj(ulaz != null, "Transakcija mora biti zadata");
        zahtevaj(ulaz.korisnikId() != null, "Korisnik je obavezan");
        zahtevaj(ulaz.vrsta() != null, "Vrsta transakcije je obavezna");
        zahtevaj(ulaz.datum() != null, "Datum je obavezan");
        zahtevaj(ulaz.iznos() != null && ulaz.iznos().signum() > 0, "Iznos mora biti veći od nule");
        zahtevaj(!ulaz.datum().isAfter(LocalDate.now()), "Datum ne sme biti u budućnosti");
        zahtevaj(ulaz.opis() == null || ulaz.opis().length() <= Transakcija.MAKS_DUZINA_OPISA,
                "Opis može imati najviše " + Transakcija.MAKS_DUZINA_OPISA + " znakova");
        zahtevaj(ulaz.novcanikId() != null, "Novčanik je obavezan");
        zahtevaj(ulaz.kategorijaId() != null, "Kategorija je obavezna");
        Novcanik novcanik = novcanici.findById(ulaz.novcanikId()).orElse(null);
        zahtevaj(novcanik != null, "Novčanik ne postoji");
        zahtevaj(novcanik.pripada(ulaz.korisnikId()), "Novčanik ne pripada korisniku");
        Kategorija kategorija = kategorije.findById(ulaz.kategorijaId()).orElse(null);
        zahtevaj(kategorija != null, "Kategorija ne postoji");
        zahtevaj(kategorija.pripada(ulaz.korisnikId()), "Kategorija ne pripada korisniku");
        zahtevaj(kategorija.getVrsta() == ulaz.vrsta(), "Kategorija mora biti iste vrste kao transakcija");
        if (ulaz.vrsta() == VrstaTransakcije.TROSAK) {
            zahtevaj(ulaz.iznos().compareTo(novcanik.getStanje()) <= 0,
                    "Iznos troška je veći od stanja novčanika");
        }
    }

    @Override
    protected UnosTransakcije izvrsiOperaciju(NovaTransakcija ulaz) {
        Novcanik novcanik = novcanici.findById(ulaz.novcanikId()).orElseThrow();
        Kategorija kategorija = kategorije.findById(ulaz.kategorijaId()).orElseThrow();
        BigDecimal stanjePre = novcanik.getStanje();
        novcanik.primeni(ulaz.vrsta(), ulaz.iznos());
        novcanici.save(novcanik);
        Transakcija sacuvana = transakcije.save(new Transakcija(ulaz.korisnikId(), ulaz.vrsta(), ulaz.iznos(),
                ulaz.datum(), ulaz.opis(), novcanik, kategorija));
        objavljivac.objavi(DogadjajTransakcije.uneta(sacuvana));
        return new UnosTransakcije(sacuvana, stanjePre, novcanik.getStanje());
    }

    @Override
    protected void proveriPostuslove(NovaTransakcija ulaz, UnosTransakcije rezultat) {
        zahtevaj(rezultat.transakcija().getId() != null, "Transakcija mora dobiti identifikator");
        BigDecimal ocekivano = ulaz.vrsta() == VrstaTransakcije.TROSAK
                ? rezultat.stanjePre().subtract(ulaz.iznos())
                : rezultat.stanjePre().add(ulaz.iznos());
        zahtevaj(rezultat.stanjePosle().compareTo(ocekivano) == 0,
                "Stanje novčanika mora biti promenjeno tačno za iznos transakcije");
        zahtevaj(rezultat.stanjePosle().signum() >= 0, "Stanje novčanika ne sme biti negativno");
    }
}
