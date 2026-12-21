package rs.trag.transakcije.so.kategorija;

import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import rs.trag.transakcije.domen.Kategorija;
import rs.trag.transakcije.paterni.Patern;
import rs.trag.transakcije.repozitorijum.KategorijaRepository;
import rs.trag.transakcije.so.OpstaSistemskaOperacija;

@Component
@Patern(naziv = "TemplateMethod", uloga = "ConcreteClass", instanca = "sistemske-operacije")
public class VratiKategorijeSO extends OpstaSistemskaOperacija<Long, List<Kategorija>> {

    private final KategorijaRepository kategorije;

    public VratiKategorijeSO(TransactionTemplate transakcija, KategorijaRepository kategorije) {
        super(transakcija);
        this.kategorije = kategorije;
    }

    @Override
    protected void proveriPreduslove(Long korisnikId) {
        zahtevaj(korisnikId != null, "Korisnik je obavezan");
    }

    @Override
    protected List<Kategorija> izvrsiOperaciju(Long korisnikId) {
        if (!kategorije.existsByKorisnikId(korisnikId)) {
            PocetneKategorije.kreirajZa(korisnikId, kategorije);
        }
        return kategorije.findByKorisnikIdOrderByNazivAsc(korisnikId);
    }

    @Override
    protected void proveriPostuslove(Long korisnikId, List<Kategorija> rezultat) {
        zahtevaj(!rezultat.isEmpty(), "Korisnik mora imati bar početni skup kategorija");
        zahtevaj(rezultat.stream().allMatch(k -> k.pripada(korisnikId)),
                "Sve vraćene kategorije moraju pripadati korisniku");
        zahtevaj(rezultat.size() == kategorije.countByKorisnikId(korisnikId),
                "Moraju biti vraćene sve kategorije korisnika");
        zahtevaj(rezultat.stream().allMatch(k -> k.getNadkategorija() == null
                        || k.getVrsta() == k.getNadkategorija().getVrsta()),
                "Svaka podkategorija mora biti iste vrste kao nadkategorija");
    }
}