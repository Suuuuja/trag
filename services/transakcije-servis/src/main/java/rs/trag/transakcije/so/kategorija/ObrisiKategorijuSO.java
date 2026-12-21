package rs.trag.transakcije.so.kategorija;

import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import rs.trag.transakcije.domen.Kategorija;
import rs.trag.transakcije.paterni.Patern;
import rs.trag.transakcije.repozitorijum.KategorijaRepository;
import rs.trag.transakcije.repozitorijum.KovertaRepository;
import rs.trag.transakcije.repozitorijum.TransakcijaRepository;
import rs.trag.transakcije.so.OpstaSistemskaOperacija;

@Component
@Patern(naziv = "TemplateMethod", uloga = "ConcreteClass", instanca = "sistemske-operacije")
public class ObrisiKategorijuSO extends OpstaSistemskaOperacija<BrisanjeKategorije, Void> {

    private final KategorijaRepository kategorije;
    private final TransakcijaRepository transakcije;
    private final KovertaRepository koverte;

    public ObrisiKategorijuSO(TransactionTemplate transakcija, KategorijaRepository kategorije,
                              TransakcijaRepository transakcije, KovertaRepository koverte) {
        super(transakcija);
        this.kategorije = kategorije;
        this.transakcije = transakcije;
        this.koverte = koverte;
    }

    @Override
    protected void proveriPreduslove(BrisanjeKategorije ulaz) {
        zahtevaj(ulaz != null, "Brisanje mora biti zadato");
        zahtevaj(ulaz.korisnikId() != null, "Korisnik je obavezan");
        zahtevaj(ulaz.kategorijaId() != null, "Kategorija je obavezna");
        Kategorija postojeca = kategorije.findById(ulaz.kategorijaId()).orElse(null);
        zahtevaj(postojeca != null, "Kategorija ne postoji");
        zahtevaj(postojeca.pripada(ulaz.korisnikId()), "Kategorija ne pripada korisniku");
        zahtevaj(!kategorije.existsByNadkategorija_Id(ulaz.kategorijaId()),
                "Kategorija koja ima podkategorije ne može da se obriše; prvo obrišite podkategorije");
        zahtevaj(!transakcije.existsByKategorija_Id(ulaz.kategorijaId()),
                "Kategorija na koju su upisane transakcije ne može da se obriše");
    }

    @Override
    protected Void izvrsiOperaciju(BrisanjeKategorije ulaz) {
        koverte.findByKategorija_Id(ulaz.kategorijaId()).ifPresent(koverte::delete);
        kategorije.deleteById(ulaz.kategorijaId());
        return null;
    }

    @Override
    protected void proveriPostuslove(BrisanjeKategorije ulaz, Void rezultat) {
        zahtevaj(!kategorije.existsById(ulaz.kategorijaId()), "Kategorija više ne sme postojati");
        zahtevaj(!koverte.existsByKategorija_Id(ulaz.kategorijaId()), "Koverta kategorije više ne sme postojati");
    }
}
